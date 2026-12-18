# ADR-001 — معماری Backend، همگام‌سازی انتخابی و طبقه‌بندی داده (ARCH-01)

- **شناسه وظیفه:** `ARCH-01`
- **وضعیت:** `PROPOSED` (نیازمند بررسی و تأیید مالک محصول)
- **تاریخ:** `2026-12-18`
- **خط مبنای واقعی کد:** `main @ f261b9a07a71f8ec1e20648b6ebd04e0db7531b5` (پس از ادغام PR #2 / `hotfix/v1.7.1-critical`)
- **وضعیت بخش Finance:** `FROZEN` — هیچ داده مالی، پیامک بانکی، OTP یا پیکربندی بانکی در محدوده همگام‌سازی یا سرور قرار نمی‌گیرد.

> این سند جایگزین `docs/mdr/PRODUCTION_ARCHITECTURE.md` نیست؛ بلکه پیش‌نویس اجرایی تصمیم‌های A01 تا A06 برای بازبینی مالک و پیش‌نیاز `SERVER-01`، `SEC-01`، `AUTH-01` و `SYNC-01` است.

---

## 1. تغییرات خط مبنا پس از `v1.7.1` (`f261b9a`)

نسبت به snapshot اولیه `BASELINE.md` (`06c1b5f`):

| حوزه | وضعیت جدید در `main@f261b9a` | ریسک/شکاف باقی‌مانده برای فاز بعدی |
|---|---|---|
| دیتابیس محلی | Room schema **v10** با حذف `fallbackToDestructiveMigration` و اضافه شدن مهاجرت 9→10 | `exportSchema = false` هنوز برقرار است؛ `GoalEntity`، `HabitLogEntity` و `SyncOutboxEntity` جدول مجزا ندارند (`DB-01`). |
| رمزنگاری Vault | پیاده‌سازی `VaultCrypto` (Android Keystore AES-GCM) و الزام احراز هویت دستگاه | کلید دستگاه غیرقابل بازیابی است؛ در uninstall یا تعویض گوشی داده رمزنگاری‌شده از دست می‌رود مگر راهبرد backup امن طراحی شود (`SEC-01`). |
| تقویم شمسی | افزوده‌شدن `JalaliDate.kt` و حذف تاریخ‌های ثابت | اعتبارسنجی سال کبیسه در `parse()` (`1404/12/30`)، محاسبه هفته واقعی شمسی و نگه‌داری وضعیت در چرخش صفحه در `CAL-01` تکمیل می‌شود. |
| تنظیمات و داده‌های کمکی | افزوده‌شدن `LocalPreferences.kt` برای ذخیره محلی | بکاپ JSON هنوز جزئی است و بازیابی کامل (restore) تایید نشده است. |
| Backend و Sync | همچنان هیچ پوشه `server/` عملیاتی یا جدول outbox در Room وجود ندارد | پیاده‌سازی `SERVER-01` / `AUTH-01` / `SYNC-01` نیازمند تأیید این ADR و قرارداد `openapi-v1.yaml` است. |

---

## 2. تصمیم‌های پیشنهادی (A01–A06)

### A01 — معماری Backend، مالکیت و Region
- **پیشنهاد:** یک **Modular Monolith** مبتنی بر Node.js LTS (TypeScript + Fastify) با **PostgreSQL** به‌عنوان منبع حقیقت مشترک و **Stateless HTTPS API**.
- **تفکیک ماژول‌ها:** `auth`, `sync`, `entitlement`, `jobs` (worker جدا از API برای پردازش‌های طولانی و AI). Redis تا زمان اثبات نیاز با benchmark وارد stack نمی‌شود.
- **اجتناب از پیچیدگی زودرس:** بدون microservice و بدون Kubernetes در فاز MVP/Pilot.
- **وابسته به مالک:** انتخاب provider/region قابل دسترسی، محل نگهداری داده و بودجه ماهانه.

### A02 — طبقه‌بندی داده و رضایت کاربر (Data Taxonomy & Consent)

| دسته داده | محل ذخیره مجاز | مجاز برای Sync؟ | الزام امنیتی |
|---|---|---|---|
| `task`, `topic`, `goal`, `habit` | Room + اختیاری PostgreSQL | فقط **opt-in** با رضایت کاربر | Tenant isolation از توکن تأییدشده، بدون متن حساس در لاگ |
| تنظیمات ظاهری غیرحساس | `LocalPreferences` | اختیاری | فقط کلیدهای allowlist |
| `Finance`, `Expense`, `Debt`, `BankConfig`, SMS خام, OTP, `SmsProcessingHistory` | **فقط محلی (دستگاه)** | **ممنوع (FROZEN)** | خارج از allowlist سرور، outbox و telemetry |
| `VaultNote` | **فقط محلی** با AES-GCM (Keystore) | **ممنوع** تا ADR رمزنگاری E2EE جدا | عدم ارسال plaintext به سرور یا AI |
| `HealthLog`, فایل‌های صوتی | **فقط محلی** به‌صورت پیش‌فرض | **ممنوع** تا رضایت صریح و بررسی حریم خصوصی | بدون تله‌متری محتوا |
| توکن جلسه و وضعیت اشتراک | Android Keystore / Encrypted storage | بله (Authoritative on server) | کوتاه‌عمر، rotation، قابل revoke |

### A03 — پروتکل Sync، حل تعارض و Retention
- **اصول:**
  - **Local-first / Delta-only:** UI فقط از Room/Flow می‌خواند؛ هیچ‌وقت کل دیتابیس یا cache به سرور ارسال نمی‌شود.
  - **Atomic Outbox:** هر mutation محلی مجاز و درج در `sync_outbox` داخل یک تراکنش Room انجام می‌شود.
  - **Idempotency:** هر عملیات دارای `operationId` (UUIDv4) و `payloadHash` (SHA-256) تغییرناپذیر است. تکرار با hash یکسان همان نتیجه commit‌شده را برمی‌گرداند؛ تکرار با hash متفاوت پاسخ `409 Conflict` می‌دهد.
  - **Commit-ordered Cursor:** سرور از `tenant_seq` صعودی (تخصیص سری در scope هر tenant) استفاده می‌کند، نه timestamp گوشی.
  - **Conflict Policy:** بدون Last-Write-Wins کور. پاسخ `409` شامل `serverVersion` و `serverSnapshot` است تا کلاینت یا فقط فیلدهای مستقل را ادغام کند یا تعارض را به کاربر نشان دهد.
  - **Retention:** Tombstone اولیه **90 روز**؛ حداکثر آفلاین پشتیبانی‌شده **60 روز**؛ پس از انقضای cursor، `/v1/sync/bootstrap` با حفظ outbox در انتظار اجرا می‌شود.
  - **Retry Policy:** احترام به `Retry-After`، backoff نمایی با full jitter (سقف 15 دقیقه)، عدم حذف داده در خطاهای مکرر، نمایش وضعیت در UI پس از 24 ساعت خطا.

### A04 — احراز هویت، اشتراک و توزیع
- **Auth:** Access token کوتاه‌عمر (مثلاً 15 دقیقه) + Refresh token چرخشی (rotation + reuse detection). یک درخواست refresh هم‌زمان به ازای هر حساب.
- **Tenant Binding:** شناسه `tenant_id` **فقط** از claims تأییدشده توکن استخراج می‌شود؛ هر فیلد `tenantId`/`userId` در بدنه درخواست نادیده گرفته یا رد می‌شود.
- **Billing (`BILL-01`):** کاملاً مستقل از بخش `Finance` داخلی اپ؛ خرید/تمدید/لغو فقط از طریق تأیید server-side و webhook/receipt idempotent.
- **Distribution:** کلید امضای انتشار فقط در secrets مدیریت‌شده مالک؛ هیچ کلید یا توکنی در Git قرار نمی‌گیرد.

### A05 — SLO، بکاپ و امنیت عملیاتی (Provisional)
- **اهداف موقت پایلوت (نیازمند تأیید با load test 2× پیک):**
  - API غیر-AI: `p95 <= 500ms`, `p99 <= 1500ms`
  - نرخ خطای 5xx: `<= 1%` (`429` جدا گزارش می‌شود)
  - Sync پس از enqueue در foreground: `p95 < 60s`
  - هدف بازیابی پس از تست واقعی restore: `RPO <= 15m`, `RTO <= 4h` (قبل از تست واقعی ادعا نشود).
- **Backup سرور:** رمزنگاری‌شده در فضای off-site + PITR + تست restore دوره‌ای در محیط ایزوله.
- **Observability:** RED metrics + DB pool wait + queue backlog + correlation ID غیرشخصی؛ بدون payload یا PII در لاگ‌ها.

### A06 — سازگاری نسخه و مهاجرت Schema
- **API Versioning:** تغییرات فقط additive در `/v1`؛ پشتیبانی هم‌زمان از کلاینت `N` و `N-1`.
- **Client Schema:** ارسال `clientSchemaVersion` در هر درخواست sync؛ فیلدهای ناشناخته به‌صورت امن نادیده گرفته می‌شوند.
- **Room Migrations:** فقط مهاجرت افزایشی و سری با یک writer در هر لحظه، همراه با `exportSchema = true` در `DB-01`.

---

## 3. جدول تصمیم‌ها و ابهام‌های باز (نیازمند تأیید مالک)

| ID | موضوع | گزینه‌ها | اثر بر کارهای بعدی | وضعیت |
|---|---|---|---|---|
| `Q-01` | تعیین `Coordinator` رسمی پروژه | انتخاب یک نفر / یک عامل هماهنگ‌کننده | آزادسازی laneهای مشترک (`CORE-01`, `DB-01`) | `OPEN` |
| `Q-02` | مدل درآمد و فروشگاه هدف | خرید یکباره / اشتراک / freemium؛ Play / بازار / مستقیم | قفل `BILL-01` و سیاست حریم خصوصی | `OPEN` |
| `Q-03` | provider و region سرور | VPS پایلوت / Cloud Managed DB؛ region | قفل `SERVER-01` و `OPS-01` | `OPEN` |
| `Q-04` | سطح sync پیش‌فرض برای `Task`/`Topic`/`Goal`/`Habit` | خاموش (opt-in صریح) / روشن پس از login | قفل `SYNC-01` و متن رضایت‌نامه | `OPEN` |
| `Q-05` | بازیابی کلید/بکاپ `Vault` در تعویض گوشی | بدون بازیابی ابری / رمزنگاری با passphrase کاربر | قفل `SEC-01` | `OPEN` |
| `Q-06` | SLO و بودجه ماهانه پایلوت | تایید سقف هزینه و RPO/RTO | قفل `OPS-01` و `PERF-01` | `OPEN` |
| `Q-07` | سیاست پاک‌سازی آرتیفکت‌های قدیمی در مخزن public | حذف ZIP/logها از ردیابی Git یا نگهداری | قفل `RELEASE-01` و review امنیتی | `OPEN` |
