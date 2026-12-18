# Threat Model — Personal Life OS (`ARCH-01`)

- **مرجع استاندارد:** OWASP MASVS (STORAGE / CRYPTO / AUTH / NETWORK / PRIVACY)
- **وضعیت:** `DRAFT` برای بازبینی امنیتی پیش از `SEC-01`، `SERVER-01`، `AUTH-01` و `SYNC-01`
- **خط مبنا:** `main @ f261b9a` (پس از ادغام `v1.7.1`)

## 1. دارایی‌های حساس و مرز اعتماد (Trust Boundaries)

| دارایی | محل فعلی | سطح حساسیت | قانون مرز اعتماد |
|---|---|---|---|
| داده‌های مالی (`Expense`, `Debt`, `BankConfig`, SMS بانکی، OTP) | محلی در Room | بسیار بالا | **FROZEN** — هرگز نباید از دستگاه خارج یا به سرور/AI ارسال شود. |
| یادداشت‌های `VaultNote` | محلی با `VaultCrypto` (Keystore AES-GCM) | بسیار بالا | نیازمند احراز هویت دستگاه؛ عدم ذخیره plaintext در لاگ/بکاپ. |
| تاریخچه سلامت و فایل‌های صوتی | محلی | بالا | ارسال به سرور بدون رضایت صریح و ADR جدا ممنوع. |
| `Task`, `Topic`, `Goal`, `Habit` | محلی (در آینده opt-in sync) | متوسط | جداسازی قطعی tenant در سرور (`tenant_id` فقط از توکن تأییدشده). |
| کلیدهای امضا و توکن‌ها | Actions Secrets / Keystore | بحرانی | ممنوعیت قطعی قرار گرفتن در Git، PR، Markdown یا لاگ. |

## 2. تهدیدهای کلیدی و کنترل‌های طراحی

| ID | تهدید | شدت | کنترل طراحی پیشنهادی | تست تأیید مورد نیاز |
|---|---|---|---|---|
| `T-01` | **سرقت دستگاه / دسترسی فیزیکی** | بالا | رمزنگاری `VaultNote` با Android Keystore AES-GCM + الزام قفل دستگاه (موجود از v1.7.1)؛ پاک‌سازی cache RAM در logout؛ ممنوعیت ذخیره توکن plaintext. | تست instrumentation قفل/بازگشایی vault و عدم وجود plaintext در فایل DB. |
| `T-02` | **نشت بین کاربران (Cross-tenant leakage)** | بحرانی | استخراج `tenant_id` فقط از JWT تأییدشده؛ فیلتر اجباری `tenant_id` در تمام کوئری‌های DB و cursorهای opaque؛ هدر `Cache-Control: private, no-store`. | تست دو کاربر هم‌زمان با جعل `entityId`/`cursor`/`operationId`. |
| `T-03` | **کلاینت مخرب / Replay و تغییر payload** | بالا | `unique(tenant_id, operation_id)` + مقایسه `payloadHash` (SHA-256)؛ رد hash متفاوت با `409`؛ اعتبارسنجی schema و allowlist `entityType`؛ محدودیت سایز قبل و بعد از decompress. | تست replay ثابت (idempotent) و replay تغییریافته (`409`) و payload خارج از allowlist (`400`). |
| `T-04` | **خروج ناخواسته داده Finance/SMS/OTP** | بحرانی | Allowlist بسته در `openapi-v1.yaml`؛ مسدودسازی ساختاری در serializer کلاینت و schema سرور؛ حذف PII از correlation/log/metrics. | تست قرارداد که ارسال `expense`/`sms`/`vault` را صریحاً رد می‌کند. |
| `T-05` | **سوءاستفاده از Refresh Token** | بالا | Access token کوتاه‌عمر (15m)، rotation در هر refresh، تشخیص reuse و revoke کل خانواده جلسه. | تست reuse توکن قبلی → `401` و باطل‌شدن جلسه. |
| `T-06` | **حمله DoS / Retry Storm** | متوسط | Rate limit برحسب tenant/device/IP، سقف 50 op / 128 KiB در push، پاسخ `429` با `Retry-After`، exponential backoff با full jitter در کلاینت. | آزمون بار با `2×` پیک فرضی و شبیه‌سازی قطع/وصل گروهی. |
| `T-07` | **خطای مهاجرت دیتابیس و از دست رفتن داده** | بحرانی | حذف `fallbackToDestructiveMigration` (انجام‌شده در v1.7.1)، فعال‌سازی `exportSchema = true` و تست زنجیره کامل مهاجرت با داده مصنوعی (`DB-01`). | تست upgrade از تمام نسخه‌های پشتیبانی‌شده تا جدیدترین نسخه بدون کاهش رکورد. |
| `T-08` | **نشت کلید یا زنجیره تأمین (Supply Chain)** | بحرانی | عدم نگهداری keystore/secret در Git، کنترل دقیق artifact signature (Fingerprint check در CI)، بازبینی مجوز دارایی‌ها و dependency scan قبل از انتشار. | بررسی CI روی PR بدون مجوز release و بررسی امضای artifact انتشار. |
| `T-09` | **نشت داده در Backup و Log** | بالا | ممنوعیت رمز پیش‌فرض ضعیف در backup (اصلاح‌شده در v1.7.1)، نسخه بندی قالب رمزنگاری، redaction خودکار در لاگ و crash report. | تست grep/inspection روی لاگ‌های مصنوعی و بازبینی فایل export. |

## 3. گیت‌های بازدارنده (No-Go Conditions)
تا رفع یا تأیید موارد زیر، **فعال‌سازی Sync ابری یا انتشار تجاری مجاز نیست**:
1. هیچ مورد `Critical`/`High` باز در تست‌های `T-02`، `T-03`، `T-04`، `T-07` یا `T-08`.
2. اثبات تست restore بکاپ سرور و تایید سیاست حفظ/حذف داده کاربر (Data Deletion & Retention).
3. تأیید کتبی مالک برای متن حریم خصوصی و بازار هدف (`Q-02` تا `Q-05` در `ADR-001`).
