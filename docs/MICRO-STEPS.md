# MICRO-STEPS — ریزگام‌های Personal Life OS v2 (برای AIهای رایگان و کوچک)

> این فایل **جایگزین** `ROADMAP.md` نیست؛ همان تسک‌های P0…P5 را به گام‌های خیلی کوچک شکسته است.
> اگر با ROADMAP تضاد داشت، ROADMAP برنده است. محل پیشنهادی: `docs/MICRO-STEPS.md`.
> `AGENTS.md` را اصلاح کن: «به‌جای کل ROADMAP، فقط یک ریزگام از `MICRO-STEPS.md` بردار».

---

## ۱. چرا گام‌ها کوچک شدند؟

AIهای رایگان معمولاً: کانتکست کوتاه دارند، ROADMAP + کد را هم‌زمان در ذهن نگه نمی‌دارند، نمی‌توانند Gradle اجرا کنند، و وقتی چند کار با هم بخواهی نام‌ها را حدس می‌زنند. پس هر ریزگام:

| قانون | مقدار |
|---|---|
| تعداد فایل‌های تغییرکرده | **حداکثر ۲** (یک فایل کد + یک فایل تست) |
| حجم کد جدید | **حداکثر ~۱۲۰ خط** |
| مفهوم | **فقط یکی** (یک تابع، یک Entity، یک کارت UI) |
| تصمیم معماری | **صفر** (تصمیم‌ها قبلاً گرفته شده‌اند، بخش ۴) |
| راستی‌آزمایی | **یک دستور Gradle محدود** (فقط همان چیزی که دست خورده) |
| کانتکستی که به AI می‌دهی | بلوک همان ریزگام + فقط فایل‌های ستون «بده به AI» + برگه‌ی تقلب (بخش ۳) |

**درجه‌ی سختی هر گام:**
- 🟢 آسان: هر AI رایگانی از پسش برمی‌آید.
- 🟡 متوسط: AI رایگان با یک نمونه‌ی مشابه (فایلی که قبلاً ساخته شده) خوب کار می‌کند.
- 🔴 تصمیم/تحقیق: انسان یا AI قوی. **AI رایگان نباید این‌ها را انجام دهد** (نسخه‌ی کتابخانه، فرمول، طراحی).

---

## ۲. روش کار با هر ریزگام (۵ مرحله)

1. یک ریزگام `TODO` بردار (به ترتیب جدول).
2. پرامپت بخش ۵ را بساز: برگه‌ی تقلب + بلوک ریزگام + محتوای فایل‌های «بده به AI».
3. خروجی AI (فقط محتوای کامل فایل‌ها) را در پروژه بگذار.
4. دستور ستون «تست» را اجرا کن (فقط همان یکی، نه کل پروژه).
5. سبز بود ⇒ commit با پیام `[ID] عنوان`. قرمز بود ⇒ پرامپت رفع خطا (بخش ۶) با **متن کامل خطا**.

> `docs/PROGRESS.md` را برای هر ریزگام کامل نکن. فقط وقتی **همه‌ی ریزگام‌های یک تسک** (مثلاً همه‌ی P1-2x) تمام شد، قالب بخش ۷ ROADMAP را با خروجی واقعی پر کن.
> کل پروژه (`./gradlew build allTests`) را فقط در «گیت‌ها» (🚧) اجرا کن.
> **ثبت مصالحه‌ها (الزامی در هر ریزگام):** هر چیزِ موقت/تقریبی/ساخته‌نشده را همان لحظه در KDoc و در «تصمیم‌های باز» `docs/PROGRESS.md` با `D-xx` ثبت کن (ROADMAP §3 قانون ۱۳)؛ حتی اگر بقیه‌ی PROGRESS را برای این ریزگام پر نمی‌کنی.

---

## ۳. برگه‌ی تقلب (همیشه اول هر پرامپت paste شود)

```
پروژه: Kotlin Multiplatform، اندروید اول، فارسی، local-first. ماژول‌ها:
shared/core-common ← core-domain ← core-data / feature-*  (وابستگی فقط یک‌طرفه)
پکیج‌ها: com.lifeos.core.common / com.lifeos.core.domain.model / com.lifeos.core.data / com.lifeos.feature.sms

قوانین سخت:
1. پول فقط Money(amountMinor: Long) به ریال. Double/Float/BigDecimal ممنوع. قدیمی=تومان، جدید=ریال (×۱۰).
2. در commonMain هیچ import از java.* / javax.* / android.* مجاز نیست. تاریخ = kotlinx.datetime.LocalDate.
3. Transfer نه درآمد است نه هزینه.
4. داده‌ی نامعلوم ⇒ null یا NEEDS_REVIEW؛ هرگز صفر یا حدس.
5. نام فایل/کلاس/تابع را حدس نزن؛ فقط از فایل‌هایی که به تو داده شده استفاده کن. چیزی کم بود بپرس.
6. تست را تغییر نده تا سبز شود؛ باگ کد را درست کن.
7. فقط فایل‌های همین گام را بنویس؛ چیزی را تغییر نام نده؛ قابلیت اضافه نساز.
8. متن فارسی UI داخل منطق/دامنه نیست (در resource می‌رود).
9. هیچ مبلغ/شماره‌کارت/متن پیامک در لاگ نباید برود.
10. هر فایل کمتر از ۴۰۰ خط.

مدل‌های موجود (دامنه): Account، Transaction (sealed: Expense/Income/Transfer، مبلغ همیشه مثبت)،
Debt (paid/remaining/isSettled مشتق از payments)، DebtPayment، Budget(category: String)، Task/Subtask،
Topic، Habit/HabitCheckIn، Reminder. شناسه‌ها typed (AccountId, DebtId …). IdempotencyKey = ۶۴ حرف hex کوچک.
```

---

## ۴. تصمیم‌هایی که باید **قبل** از گام‌های وابسته بگیری (🔴)

AI رایگان این‌ها را تصمیم نمی‌گیرد. هر کدام را یک بار بنویس و در یک ADR کوتاه ثبت کن.

| ID | سؤال | پیشنهاد پیش‌فرض (قابل‌تغییر توسط تو) | گام‌هایی که منتظرش هستند |
|---|---|---|---|
| D-08 | دسته‌بندی: `String` یا Entity؟ | `String` بماند (ساده‌تر؛ مهاجرت بعداً ممکن) | P1-3 به بعد |
| D-09 | فرمول Safe-to-Spend | بخش «P1-2a» پایین | P1-2f و P3-1 |
| D-10 | جدول تراکنش: یک جدول با ستون `type` یا سه جدول؟ | یک جدول `transactions` با `type` و دو ستون حساب nullable | P1-3c |
| D-11 | ذخیره‌ی کاندیدای پیامک `NEEDS_REVIEW` | جدول جدا `sms_candidates` | P2-4 |
| D-12 | نسخه‌ی Room KMP / KSP / کتابخانه‌ی SHA-256 و AES | از **مستندات رسمی روز** بگیر، از حافظه نه | P1-3a، P1-4d، P1-6c |
| D-07 | `applicationId` نهایی | قبل از انتشار | P5-5 |

---

## ۵. پرامپت آماده (برای هر ریزگام)

```
[برگه‌ی تقلب بخش ۳ را اینجا paste کن]

وظیفه: فقط ریزگام «<ID>» را انجام بده.
شرح: <ستون «کار»>
فایل(های) خروجی: <ستون «خروجی»>
معیار قبول: <ستون «تست»>

فایل‌های موجود (فقط همین‌ها را مبنا بگیر):
<محتوای فایل‌های ستون «بده به AI»>

خروجی را به این شکل بده: برای هر فایل، مسیر کامل + محتوای کامل فایل. توضیح اضافه ننویس.
اگر اطلاعاتی کم است، فقط سؤال بپرس.
```

## ۶. پرامپت رفع خطا (وقتی تست قرمز شد)

```
[برگه‌ی تقلب]
ریزگام <ID> این خطا را داد (متن کامل و بدون خلاصه):
<خطا>

فایل‌های همین گام:
<محتوای فایل‌ها>

فقط علت همین خطا را رفع کن. فایل دیگری را عوض نکن. تست را عوض نکن مگر اینکه خودِ تست غلط‌نوشته باشد
(در آن صورت بگو چرا). محتوای کامل فایل‌های اصلاح‌شده را بده.
```

> اگر بعد از **دو** تلاش سبز نشد، به AI قوی‌تر بده یا همان گام را به دو گام کوچک‌تر بشکن.

---

## فاز ۰ — بستن پایه (اول از همه!)

> هیچ‌کدام از P0/P1-1 تا حالا **اجرا نشده‌اند** (طبق PROGRESS). تا این‌ها سبز نشوند، ساختن روی آن‌ها خطرناک است.

| ID | کار | بده به AI | تست / معیار | سختی |
|---|---|---|---|---|
| M0-1 | اجرای تست core-common | — (انسان) | `./gradlew :shared:core-common:jvmTest` | 🔴 انسان |
| M0-2 | اگر قرمز: رفع **یک** خطا در هر نوبت (پرامپت بخش ۶) | فایل‌ِ مرتبط با اولین خطا | همان دستور | 🟡 |
| M0-3 | اجرای تست core-domain | — | `./gradlew :shared:core-domain:jvmTest` | 🔴 انسان |
| M0-4 | رفع خطاهای core-domain (یکی‌یکی) | فایل مرتبط | همان دستور | 🟡 |
| M0-5 | اجرای دیباگ APK | — | `./gradlew :androidApp:assembleDebug` | 🔴 انسان |
| M0-6 | push و دیدن اولین CI | — | workflow سبز | 🔴 انسان |
| M0-7 🚧 | گیت فاز ۰: `build allTests` سبز ⇒ P0-1/2/4/5 و P1-1 در PROGRESS `DONE` با خروجی واقعی | — | `./gradlew build allTests` | 🔴 انسان |

> اگر خطا مربوط به نسخه‌ی AGP/Kotlin/پلاگین KMP بود (ریسک ثبت‌شده در P0-1): **متن کامل** را نگه دار و به AI قوی/انسان بده؛ نسخه‌ها را حدسی عوض نکن.

---

## فاز ۱ — هسته‌ی دامنه و داده

### P1-2 قوانین مالی (همه در `core-domain`، پکیج `com.lifeos.core.domain.finance`)

| ID | کار | بده به AI | خروجی | تست | سختی |
|---|---|---|---|---|---|
| P1-2a ⚠️ پیش‌نویس نوشته شد، **منتظر تأیید تو** | نوشتن فرمول Safe-to-Spend در `ADR-004` (متن، بدون کد) | کد قدیمی `calculateSafeToSpend` | `docs/ADR/ADR-004-safe-to-spend.md` | تأیید انسان | 🔴 |
| P1-2b ✅ کد و تست نوشته شد (اجرا نشده) | `DateRange(start, end)` (هر دو شامل) + `contains(date)`؛ `end >= start` | — | `DateRange.kt` + تست | `:shared:core-domain:jvmTest --tests "*DateRangeTest*"` | 🟢 |
| P1-2c ✅ کد و تست نوشته شد (اجرا نشده) — تست‌های P1-2d هم داخلش است | `accountBalance(account, transactions): Money` = opening + درآمدِ به آن − هزینه‌ی از آن + انتقالِ ورودی − انتقالِ خروجی | `Account.kt`, `Transaction.kt` | `AccountBalance.kt` + تست | `--tests "*AccountBalanceTest*"` | 🟡 |
| P1-2d ✅ (ادغام در P1-2c) | تست‌های c: حساب بدون تراکنش، فقط هزینه، انتقال دو طرف، انتقال به حساب دیگر اثری ندارد | `AccountBalance.kt` | (ادامه‌ی تست c) | همان | 🟢 |
| P1-2e ✅ کد و تست نوشته شد (اجرا نشده) — تست‌های P1-2f هم داخلش است | `totalIncome(transactions, range): Money` و `totalExpense(...)`؛ **Transfer شمرده نشود** | `Transaction.kt`, `DateRange.kt` | `Totals.kt` + تست | `--tests "*TotalsTest*"` | 🟢 |
| P1-2f ✅ (ادغام در P1-2e) | تست مرز: روز اول/آخر بازه شمرده شود، روز بعد نه؛ انتقال شمرده نشود | `Totals.kt` | تست‌های `TotalsTest` | همان | 🟢 |
| P1-2g ✅ کد و تست نوشته شد (اجرا نشده) | `totalRemaining(debts, kind): Money` (فقط بدهی‌های تسویه‌نشده‌ی همان نوع) | `Debt.kt` | `DebtTotals.kt` + تست | `--tests "*DebtTotalsTest*"` | 🟢 |
| P1-2h ✅ (طبق پیش‌نویس ADR-004) | `SafeToSpendResult` = `InsufficientData` یا `Ready(...)`؛ فیلدها فقط `Money` و عدد (نه متن فارسی) | ADR-004 | `SafeToSpend.kt` (مدل فقط) | کامپایل | 🟡 |
| P1-2i ✅ کد و تست نوشته شد (اجرا نشده؛ وابسته به تأیید ADR-004) | تابع `calculateSafeToSpend(...)` طبق ADR-004؛ بدون تراکنش ⇒ `InsufficientData` (**نه صفر**) | ADR-004, `Totals.kt`, `DebtTotals.kt` | همان فایل + تست | `--tests "*SafeToSpendTest*"` | 🟡 |
| P1-2j ✅ کد و تست نوشته شد (اجرا نشده) | پورت تست قدیمیِ «TRANSFER از درآمد/هزینه مستثنی + remaining دقیق» (`regression 7`) با مقدارهای ×۱۰ | تست قدیمی regression 7 | `FinanceRulesRegressionTest.kt` | `--tests "*FinanceRulesRegression*"` | 🟡 |

**پیشنهاد فرمول برای P1-2a (تأیید یا اصلاح با توست):**
قدیمی: `max(0, min(درآمد، سقف‌بودجه) − هزینه − کل‌بدهی‌ِ‌تسویه‌نشده)` و `hasEnoughData = لیست خالی نیست`.
مشکلاتش: کل بدهی را از موجودی ماه کم می‌کند (حتی سررسیدِ سال بعد)، و صفر را با «داده کافی نیست» اشتباه می‌گیرد.
پیشنهاد: بدهی‌هایی که `dueDate` شان در همین ماه است یا ندارند را کم کن؛ بدون تراکنشِ ماه ⇒ `InsufficientData`؛ نتیجه‌ی منفی را **منفی** نشان بده (نه ۰) تا کاربر کسری را ببیند — یا طبق سلیقه‌ات ۰ کن، ولی در ADR بنویس.

🚧 **گیت P1-2:** `./gradlew :shared:core-domain:jvmTest`

### P1-3 Room KMP (`core-data`)

> هر Entity یک گام، mapper و تست رفت‌وبرگشتش همان گام. نام جدول‌ها snake_case.

| ID | کار | بده به AI | خروجی | تست | سختی |
|---|---|---|---|---|---|
| P1-3a ✅ نسخه‌ها در `libs.versions.toml` و `ADR-005` ثبت شد (**Room 3**: پکیج `androidx.room3`!) | `libs.versions.toml`, `core-data/build.gradle.kts` | فقط این دو فایل | `./gradlew help` | 🔴 |
| P1-3b ✅ نوشته شد (**اجرا نشده؛ نام کانفیگ‌های `kspAndroid`/`kspJvm` تأییدنشده**) | پیکربندی KSP و Room فقط در `core-data/build.gradle.kts` (`exportSchema`، مسیر `docs/schemas`) | همان فایل | همان | `./gradlew :shared:core-data:compileKotlinJvm` | 🔴/🟡 |
| P1-3c ✅ کد و تست نوشته شد (اجرا نشده؛ `androidx.room3.Entity/PrimaryKey` تأییدنشده) | `AccountEntity` + `toDomain()/toEntity()` + تست رفت‌وبرگشت | `Account.kt` | `AccountEntity.kt`, `AccountMapperTest.kt` | `--tests "*AccountMapperTest*"` | 🟢 |
| P1-3d ✅ کد و تست نوشته شد (اجرا نشده؛ Expense=from، Income=to، Transfer=هر دو) | `TransactionEntity` (طبق D-10) + mapper سه نوع + تست | `Transaction.kt` | `TransactionEntity.kt` + تست | `--tests "*TransactionMapperTest*"` | 🟡 |
| P1-3e ✅ کد و تست نوشته شد (اجرا نشده؛ `androidx.room3.ForeignKey/Index` تأییدنشده) | `DebtEntity` + `DebtPaymentEntity` + mapper (payments جدول جدا) | `Debt.kt` | دو Entity + تست | `--tests "*DebtMapperTest*"` | 🟡 |
| P1-3f ✅ کد و تست نوشته شد (اجرا نشده) | `BudgetEntity` + mapper | `Budget.kt` | `BudgetEntity.kt` + تست | `--tests "*BudgetMapperTest*"` | 🟢 |
| P1-3g ✅ کد و تست نوشته شد (اجرا نشده؛ بدون FK روی topicId/linkedDebtId) | `TaskEntity` + `SubtaskEntity` + mapper | `Task.kt` | دو Entity + تست | `--tests "*TaskMapperTest*"` | 🟡 |
| P1-3h ✅ کد و تست نوشته شد (اجرا نشده) | `TopicEntity` + mapper | `Topic.kt` | Entity + تست | `--tests "*TopicMapperTest*"` | 🟢 |
| P1-3i ✅ کد و تست نوشته شد (اجرا نشده؛ PK ترکیبی habitId+date برای یک چک‌این در روز) | `HabitEntity` + `HabitCheckInEntity` + mapper | `Habit.kt` | دو Entity + تست | `--tests "*HabitMapperTest*"` | 🟢 |
| P1-3j ✅ کد و تست نوشته شد (اجرا نشده؛ targetType+targetId، بدون FK) | `ReminderEntity` + mapper (مبلغ ذخیره نشود) | `Reminder.kt` | Entity + تست | `--tests "*ReminderMapperTest*"` | 🟡 |
| P1-3k ✅ نوشته شد (فقط کامپایل؛ اجرا نشده؛ `androidx.room3.Dao/Insert/Update/Query` تأییدنشده) | `AccountDao` (insert/update/getAll/getById/archive) | `AccountEntity.kt` | `AccountDao.kt` | کامپایل | 🟢 |
| P1-3l…s ✅ هر ۷ Dao نوشته شد (فقط نوشته شد؛ کامپایل نشده) | یک Dao برای هر Entity بالا (همان الگوی P1-3k): Transaction، Debt(+Payment)، Budget، Task(+Subtask)، Topic، Habit(+CheckIn)، Reminder | Entity مربوطه + `AccountDao.kt` به‌عنوان نمونه | `XxxDao.kt` | کامپایل | 🟢 |
| P1-3t ✅ نوشته شد (کامپایل نشده؛ `@ConstructedBy`/`RoomDatabaseConstructor` در Room 3 تأییدنشده) | `AppDatabase` نسخه‌ی ۱ با همه‌ی Entityها؛ **بدون** `fallbackToDestructiveMigration` | همه‌ی Entityها | `AppDatabase.kt` | `./gradlew :shared:core-data:compileKotlinJvm` | 🟡 |
| P1-3u ✅ نوشته شد (اجرا نشده؛ API سازنده‌ی درون‌حافظه‌ی Room 3 تأییدنشده) | ساخت DB درون‌حافظه در تست jvm + درج/خواندن یک `Account` | `AppDatabase.kt`, `AccountDao.kt` | `AppDatabaseSmokeTest.kt` | `--tests "*AppDatabaseSmokeTest*"` | 🔴/🟡 |
| P1-3v ⛔ BLOCKED: فایل schema فقط با بیلد واقعی ساخته می‌شود | commit فایل schema خروجی (`docs/schemas/.../1.json`) | — | فایل JSON در git | وجود فایل | 🟢 |

🚧 **گیت P1-3:** `./gradlew :shared:core-data:jvmTest`

### P1-4 Idempotency

| ID | کار | بده به AI | خروجی | تست | سختی |
|---|---|---|---|---|---|
| P1-4a ✅ (اجرا نشده) | `unique index` روی `idempotencyKey` در `TransactionEntity` (null ها تداخل ندارند) | `TransactionEntity.kt` | همان فایل | کامپایل | 🟢 |
| P1-4b ✅ (اجرا نشده) | متد DAO: `insertIgnore(entity): Long` (برگرداندن `-1` یعنی رد شد) | `TransactionDao.kt` | همان فایل | کامپایل | 🟡 |
| P1-4c ✅ نوشته شد (اجرا نشده) | تست روی DB واقعی: همان کلید دو بار ⇒ فقط یک ردیف | `AppDatabase.kt`, DAO | `IdempotencyDbTest.kt` | `--tests "*IdempotencyDbTest*"` | 🟡 |
| P1-4d ✅ (داخل IdempotencyDbTest؛ اجرا نشده) | تست: دو تراکنش بدون کلید (null) هر دو ذخیره شوند | همان | همان تست | همان | 🟢 |
| P1-4e ✅ okio 3.18.2 (از central.sonatype.com؛ بیلد نشده) | انتخاب و افزودن کتابخانه‌ی SHA-256 چندپلتفرمی (از مستندات رسمی) | `libs.versions.toml` | فقط ورژن‌کاتالوگ + build | `./gradlew help` | 🔴 |
| P1-4f ✅ نوشته شد (اجرا نشده) | `IdempotencyKeys.sha256Hex(text)`؛ تست با بردار شناخته‌شده: `"abc"` ⇒ `ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad` | `Ids.kt` | `IdempotencyKeys.kt` + تست | `--tests "*IdempotencyKeysTest*"` | 🟡 |
| P1-4g ✅ نوشته شد (اجرا نشده؛ فرمول payload مثل قدیمی ولی ورودی typed) | `IdempotencyKeys.forSms(sender, body, ...)` قطعی؛ تست: ورودی یکسان ⇒ کلید یکسان؛ مبلغ/کارت/کد پیگیری متفاوت ⇒ کلید متفاوت (طبق regression 13/16/17 قدیمی) | تست‌های 13،16،17 قدیمی | همان فایل | همان | 🟡 |

### P1-5 Repository و Result

| ID | کار | بده به AI | خروجی | تست | سختی |
|---|---|---|---|---|---|
| P1-5a ✅ (اجرا نشده) | `AppResult<T>` (Success / Failure(error)) + `AppError` (sealed: Validation, NotFound, Storage) در `core-common` | — | `AppResult.kt` + تست `map/fold` | `:shared:core-common:jvmTest --tests "*AppResultTest*"` | 🟢 |
| P1-5b ✅ (+ interface هر ۷ Repository دیگر هم نوشته شد؛ Impl ها هنوز نه) | `interface AccountRepository` در `core-domain` (فقط امضا) | `Account.kt`, `AppResult.kt` | `AccountRepository.kt` | کامپایل | 🟢 |
| P1-5c ✅ نوشته شد (اجرا نشده) | پیاده‌سازی `AccountRepositoryImpl` در `core-data` | `AccountDao.kt`, mapper, interface | Impl + تست با Fake DAO | `--tests "*AccountRepositoryImplTest*"` | 🟡 |
| P1-5d…k ⏳ انجام‌شده (همه نوشته شد، اجرا نشده): Transaction، Debt، Budget، Task، Topic، Habit، Reminder (همه‌ی Implها تمام؛ P1-5l هنوز نه). ریسک: upsert بدهی/کار هنوز در یک تراکنش DB نیست؛ `TopicRepository.delete` فعلاً archive می‌کند (تصمیم باز)؛ `getByTopic` در حافظه فیلتر می‌کند | همان دو گام (interface + Impl) برای: Transaction، Debt، Budget، Task، Topic، Habit، Reminder | نمونه‌ی `AccountRepository*` | ۲ فایل هر کدام | تست مربوطه | 🟡 |
| P1-5l | همه‌ی DAOها و Entityها را `internal` کن تا UI به آن‌ها دسترسی نداشته باشد | فایل‌های `core-data` (یکی‌یکی) | تغییر visibility | `:shared:core-data:compileKotlinJvm` | 🟢 |

### P1-6 بکاپ رمزنگاری‌شده

> رمزنگاری را از صفر ننویس؛ فقط کتابخانه‌ی معتبر (D-12).

| ID | کار | خروجی | تست | سختی |
|---|---|---|---|---|
| P1-6a ✅ (اجرا نشده) | انتخاب کتابخانه‌ی AES-GCM و PBKDF2 از مستندات رسمی | `libs.versions.toml` | `./gradlew help` | 🔴 |
| P1-6b ✅ نوشته شد (اجرا نشده؛ در `core-data/…/data/backup`) | `BackupSnapshot` (data class شامل لیست همه‌ی جدول‌ها) + `version = 1` | `BackupSnapshot.kt` | کامپایل | 🟡 |
| P1-6c ✅ (اجرا نشده) | `BackupSerializer`: `BackupSnapshot` ⇄ بایت؛ تست رفت‌وبرگشت با داده‌ی نمونه | `BackupSerializer.kt` + تست | `*BackupSerializerTest*` | 🟡 |
| P1-6d | `deriveKey(password, salt)` با PBKDF2؛ تست: همان ورودی ⇒ همان کلید؛ salt متفاوت ⇒ کلید متفاوت؛ رمز خالی ⇒ خطا (بدون رمز پیش‌فرض) | `BackupCrypto.kt` + تست | `*BackupCryptoTest*` | 🔴/🟡 |
| P1-6e | `encrypt/decrypt` AES-GCM؛ تست: رفت‌وبرگشت؛ رمز غلط ⇒ خطا؛ دست‌کاری یک بایت ⇒ خطا | همان | همان | 🟡 |
| P1-6f ✅ نوشته شد (اجرا نشده؛ فقط چینش بایت، بدون crypto؛ اندازه‌ی salt=16/iv=12 فرض است و در P1-6d/e باید تأیید شود) | قالب فایل: `magic + version + salt + iv + ciphertext`؛ تست: نسخه‌ی ناشناخته رد شود | `BackupFile.kt` + تست | `*BackupFileTest*` | 🟡 |
| P1-6g ✅ نوشته شد (اجرا نشده؛ تست با Impl واقعی + Fake DAO) | `exportAll()` از Repositoryها ⇒ `BackupSnapshot` | `BackupExporter.kt` | تست با Fake | 🟡 |
| P1-6h ✅ نوشته شد (اجرا نشده؛ قبل از نوشتن اعتبارسنجی می‌شود؛ تراکنش واحد DB ندارد) | `restore(snapshot)` فقط روی DB **خالی** (وگرنه خطا) | `BackupRestorer.kt` | تست | 🟡 |
| P1-6i | تست نهایی: export ⇒ encrypt ⇒ decrypt ⇒ restore؛ همه‌ی جدول‌ها برابر | `BackupRoundTripTest.kt` | `*BackupRoundTripTest*` | 🟡 |

🚧 **گیت فاز ۱:** `./gradlew build allTests` + commit فایل schema

---

## فاز ۲ — موتور SMS (`feature-sms`)

> قدیمی: یک `object` با حدود ۱۰۷۰ خط و **وضعیت سراسری قابل‌تغییر** (نقشه‌ی تأیید قالب، مجموعه‌ی کلیدهای پردازش‌شده، بانک‌های پیکربندی‌شده).
> جدید: توابع **خالص** (ورودی ⇒ خروجی) + یک `SmsEngineConfig` **غیرقابل‌تغییر** که از بیرون داده می‌شود. مجموعه‌ی کلیدهای پردازش‌شده حذف می‌شود چون جایش `unique index` دیتابیس است (P1-4).
> مبلغ: قدیمی تومان/`Pair<Long,Long>` ⇒ جدید `Money` ریالی. متن فارسی `titleFa` و رنگ badge از مدل‌ها حذف می‌شود.

| ID | کار (هر کدام: تابع + تست همان تابع) | بده به AI | تست | سختی |
|---|---|---|---|---|
| P2-1a ✅ نوشته شد (اجرا نشده)؛ بدون نام فارسی/رنگ/`isExpense` = D-43 | مدل‌های `BankType`, `SmsTransactionDirection`, `DetectedCurrencyUnit` بدون فیلد UI | `BankSmsModels.kt` (قدیمی) | کامپایل | 🟢 |
| P2-1b ✅ نوشته شد (اجرا نشده)؛ D-39، D-40 | `isOtpOrServiceSms(text)` | تابع قدیمی + regression 6 | `*SmsRejectTest*` | 🟢 |
| P2-1c ✅ نوشته شد (اجرا نشده)؛ D-39، D-40 | `isFailedTransactionSms(text)` | تابع قدیمی + regression 6 | همان | 🟢 |
| P2-1d ✅ نوشته شد (اجرا نشده)؛ D-41، D-44 | `detectDirection(text)`؛ مبهم ⇒ `UNKNOWN` (هرگز پیش‌فرض هزینه نه) | تابع قدیمی + regression 1,14,15 | `*DirectionTest*` | 🟡 |
| P2-1e ✅ نوشته شد (اجرا نشده)؛ نام `detectBankFromText`، فقط متن = D-42؛ D-44 | `detectBank(text, sender)` | تابع قدیمی + regression 9 | `*BankDetectTest*` | 🟡 |
| P2-1f ✅ نوشته شد (اجرا نشده)؛ خروجی `RawAmount?`؛ D-41 | `extractAmount(text)` ⇒ `RawAmount(value, unit)`؛ نامشخص ⇒ `null` | تابع قدیمی + regression 8,23 | `*AmountTest*` | 🟡 |
| P2-1g ✅ نوشته شد (اجرا نشده)؛ `internal moneyOrNull` مشترک با P2-1h | `RawAmount.toMoney()`؛ واحد نامشخص ⇒ `null` (برای NEEDS_REVIEW) | `Money.kt` | همان | 🟡 |
| P2-1h ✅ نوشته شد (regex روی `java.util.regex` اجرا شد؛ Gradle نه)؛ D-45 | `extractBalance(text)` ⇒ `Money?` | تابع قدیمی | `*BalanceTest*` | 🟢 |
| P2-1i ✅ نوشته شد (regex روی `java.util.regex` اجرا شد؛ Gradle نه)؛ D-46 | `extractCardLastFour(text)` ⇒ فقط ۴ رقم آخر (نه شماره‌ی کامل) | `extractAccountOrCard` قدیمی | `*CardTest*` | 🟢 |
| P2-1j | `extractTrackingCode(text)` | تابع قدیمی | `*TrackingTest*` | 🟢 |
| P2-1k | `extractDateTime(text)` ⇒ `LocalDate?` (کمک: `CalendarDateEngine` موجود) | تابع قدیمی + `CalendarDateEngine.kt` | `*DateTimeTest*` | 🟡 |
| P2-1l | `extractMerchant(text)` و `extractDestination(text)` | دو تابع قدیمی | `*MerchantTest*` | 🟢 |
| P2-1m | `guessCategory(...)` ⇒ `String?` | تابع قدیمی | `*CategoryTest*` | 🟢 |
| P2-1n | `SmsEngineConfig` (immutable): بانک‌های فعال، فرستنده‌ی قفل‌شده، قالب‌های تأییدشده | قدیمی `BankUserConfig` | کامپایل | 🟡 |
| P2-1o | `evaluateSenderPolicy(config, bank, sender)` | تابع قدیمی + regression 4,9 | `*SenderPolicyTest*` | 🟡 |
| P2-1p | `ParsedSms` (sealed: `Confirmed`, `NeedsReview(reason)`, `Rejected(reason)`) | — | کامپایل | 🟡 |
| P2-1q | `parse(text, sender, config)` که فقط توابع بالا را به هم وصل می‌کند | همه‌ی فایل‌های بالا (امضاها) | `*ParseSmokeTest*` | 🟡 |
| P2-1r | `idempotencyKeyFor(parsed)` با `IdempotencyKeys` (P1-4g) | `IdempotencyKeys.kt` | `*SmsKeyTest*` | 🟢 |

### P2-2 قوانین (هر قانون = یک تست + حداکثر چند خط تغییر در `parse`)

| ID | قانون | تست |
|---|---|---|
| P2-2a | OTP ⇒ `Rejected(OTP)` | `*RuleOtpTest*` |
| P2-2b | ناموفق/برگشتی ⇒ `Rejected(FAILED)` | `*RuleFailedTest*` |
| P2-2c | مانده‌گیری/تبلیغ ⇒ `Rejected` | `*RuleInfoTest*` |
| P2-2d | واحد پول نامشخص ⇒ `NeedsReview(UNKNOWN_CURRENCY)` | `*RuleCurrencyTest*` |
| P2-2e | جهت نامشخص ⇒ `NeedsReview(UNKNOWN_DIRECTION)`؛ هرگز `Confirmed` | `*RuleDirectionTest*` |
| P2-2f | بانک مبهم/سرشماره‌ی مشترک ⇒ تشخیص با متن؛ اگر نشد `NeedsReview` | `*RuleBankTest*` |
| P2-2g | انتقال ⇒ `Transfer` (نه هزینه/درآمد) | `*RuleTransferTest*` |

### P2-3 پوسته‌ی اندروید (`androidMain`)

| ID | کار | سختی |
|---|---|---|
| P2-3a | `interface SmsConsentStore { isEnabled(): Boolean; setEnabled(Boolean) }` (پیش‌فرض **خاموش**) در `commonMain` | 🟢 |
| P2-3b | پیاده‌سازی اندروید با SharedPreferences و تست ساده (Robolectric یا instrumentation؛ اگر سخت بود `BLOCKED_DEVICE`) | 🟡 |
| P2-3c | `BankSmsReceiver` ≤ ۶۰ خط: اگر consent خاموش بود فوراً `return`؛ وگرنه فقط `parse` را صدا بزند | 🟡 |
| P2-3d | ثبت Receiver در `AndroidManifest.xml` با `exported` فقط در صورت لزوم؛ بدون لاگ متن پیامک | 🟡 |
| P2-3e | اجرای دیباگ APK (`:androidApp:assembleDebug`) | 🔴 انسان |

### P2-4 پیامک چندبخشی و تاریخچه

| ID | کار | سختی |
|---|---|---|
| P2-4a | `combineMultipart(parts): String?` تابع خالص؛ تست: ترتیب غلط، بخش گم‌شده ⇒ `null` | 🟡 |
| P2-4b | `SmsHistoryEntity` (کلید، زمان، نتیجه؛ **بدون** متن کامل پیامک) + Dao + mapper | 🟡 |
| P2-4c | `SmsCandidateEntity` طبق D-11 + تست رفت‌وبرگشت | 🟡 |
| P2-4d | ⚠️ schema تغییر کرد ⇒ نسخه‌ی ۲ Room + migration + تست migration (طبق قانون ۹) | 🔴/🟡 |

### P2-5 تست روی گوشی واقعی — 🔴 `BLOCKED_DEVICE`
چک‌لیست انسانی: consent خاموش ⇒ هیچ پردازشی؛ روشن ⇒ پیامک بانکی واقعی ⇒ پیش‌نمایش؛ OTP رد شود؛ همان پیامک دوباره ⇒ دو بار ثبت نشود. نتیجه را در PROGRESS بنویس.

🚧 **گیت فاز ۲:** `./gradlew build allTests`

---

## فاز ۳ — مالی (UI)

**الگوی ثابت هر صفحه (برای هر ریزگام UI):** `UiState` ⟶ `ViewModel` (تست با Fake Repository) ⟶ Composable **بی‌حالت** (فقط state می‌گیرد و intent می‌دهد) ⟶ رشته‌های فارسی در `strings.xml`. هر فایل ≤ ۱۵۰ خط (سقف ROADMAP: ۴۰۰).

| ID | کار | سختی |
|---|---|---|
| P3-0a ✅ نوشته شد (اجرا نشده) | ساخت ماژول `feature-finance` (کپی ساختار `feature-sms` + ثبت در `settings.gradle.kts`) | 🟡 |
| P3-0b ✅ نوشته شد (اجرا نشده؛ نسخه‌ها از BOM موجود، تأییدنشده با پلاگین KMP) | افزودن Compose به این ماژول (نسخه از مستندات رسمی) | 🔴 |
| P3-0c ✅ نوشته شد (اجرا نشده؛ `androidResources { enable = true }` تأییدنشده) | `strings.xml` فارسی خالی + یک Composable آزمایشی با RTL | 🟢 |

### P3-1 خانه‌ی مالی
| ID | کار | سختی |
|---|---|---|
| P3-1a ✅ (اجرا نشده؛ + حالت `Failed` برای خطای Repository) | `FinanceHomeState` (sealed: Loading / NotEnoughData / Ready) | 🟢 |
| P3-1b ✅ کد و تست نوشته شد (اجرا نشده؛ کلاس ساده، نه `androidx.lifecycle.ViewModel`) | `FinanceHomeViewModel` که از Repositoryها و `calculateSafeToSpend` state می‌سازد + تست با Fake | 🟡 |
| P3-1c ✅ نوشته شد (کامپایل نشده؛ `MoneyFormat` در core-common اضافه شد) | کارت موجودی حساب‌ها (Composable بی‌حالت) | 🟢 |
| P3-1d ✅ نوشته شد (کامپایل نشده) | کارت درآمد/هزینه‌ی ماه | 🟢 |
| P3-1e ✅ نوشته شد (کامپایل نشده؛ منطق فرمول در `SafeToSpendFormula` + تست) | کارت Safe-to-Spend + دکمه‌ی «فرمول» (متن از state، نه ثابت) | 🟡 |
| P3-1f ✅ نوشته شد (کامپایل نشده) | حالت «داده کافی نیست» (به‌جای صفر) | 🟢 |
| P3-1g ✅ `FinanceHomeScreen` نوشته شد (به androidApp وصل نشده؛ کامپایل نشده) | مونتاژ صفحه | 🟢 |

### P3-2 تراکنش
| ID | کار | سختی |
|---|---|---|
| P3-2a ✅ (منطق؛ با stub اجرا شد) | `AddTransactionState` + اعتبارسنجی ورودی (مبلغ با `Money.parse`؛ نامعتبر ⇒ خطای فیلد، نه صفر) + تست | 🟡 |
| P3-2b ✅ فرم نوشته شد (کامپایل نشده؛ بدون انتخاب‌گر تاریخ) | فرم ثبت هزینه/درآمد | 🟡 |
| P3-2c ✅ (منطق + فرم؛ کامپایل نشده) | فرم انتقال (دو حساب متفاوت) + تست: Expense/Income ساخته نشود | 🟡 |
| P3-2d ✅ نوشته شد (کامپایل نشده) | لیست تراکنش‌ها (فقط نمایش) | 🟢 |
| P3-2e ✅ (منطق) | جستجو | 🟢 |
| P3-2f ✅ (منطق + `TransactionFilterBar`؛ کامپایل نشده؛ بازه‌ی دلخواه نه) | فیلتر (دسته/حساب/بازه) | 🟡 |
| P3-2g ✅ منطق با stub اجرا شد؛ UI کامپایل نشده | ویرایش و حذف (با تأیید) | 🟡 |

### P3-3 بدهی/طلب
| ID | کار | سختی |
|---|---|---|
| P3-3a ✅ (منطق + `DebtListScreen`؛ کامپایل نشده) | لیست بدهی‌ها با `remaining` | 🟢 |
| P3-3b ✅ (منطق + `AddDebtForm`؛ کامپایل نشده) | فرم افزودن بدهی | 🟢 |
| P3-3c ✅ (منطق + `DebtPaymentForm`؛ کامپایل نشده) | ثبت پرداخت جزئی؛ `DebtPaymentId` یکتا ⇒ دوبار ثبت نشود + تست | 🟡 |
| P3-3d ✅ (منطق + پیام فارسی؛ کامپایل نشده) | پرداخت بیشتر از مانده ⇒ خطا (مدل از قبل رد می‌کند؛ پیام UI) | 🟢 |
| P3-3e ✅ (`isSettled` در `DebtListItem`؛ UI نه) | تسویه‌ی کامل و نمایش `isSettled` | 🟢 |

### P3-4 بودجه و گزارش ماهانه (جلالی)
| ID | کار | سختی |
|---|---|---|
| P3-4a ✅ (اجرا نشده؛ در `core-domain/finance` چون `DateRange` آنجاست) | `jalaliMonthRange(year, month): DateRange` در `core-common`؛ تست: ماه‌های ۱–۶ سی‌ویک‌روزه، ۷–۱۱ سی‌روزه، اسفند ۲۹ (۱۴۰۴) و ۳۰ (۱۴۰۳ کبیسه)، ماه‌ها قاطی نشوند | 🟡 |
| P3-4b ✅ (اجرا نشده) | `budgetUsage(budget, transactions, range)` ⇒ مصرف و درصد؛ تست | 🟡 |
| P3-4c ✅ (منطق + `BudgetForm`؛ کامپایل نشده) | فرم بودجه‌ی دسته | 🟢 |
| P3-4d ✅ نوشته شد (کامپایل نشده) | کارت پیشرفت بودجه | 🟢 |
| P3-4e ✅ (منطق + `MonthlyReportScreen`؛ کامپایل نشده) | گزارش ماهانه (لیست دسته‌ها) | 🟡 |

### P3-5 پیش‌نمایش پیامک
| ID | کار | سختی |
|---|---|---|
| P3-5a | `SmsPreviewState` از `ParsedSms` | 🟢 |
| P3-5b | صفحه‌ی پیش‌نمایش (تأیید / رد / ویرایش) | 🟡 |
| P3-5c | تأیید ⇒ ذخیره با `idempotencyKey`؛ رد ⇒ ذخیره نشود؛ تست ViewModel | 🟡 |
| P3-5d | `NeedsReview` فقط با تأیید صریح کاربر | 🟡 |

🚧 **گیت فاز ۳:** `./gradlew build allTests` + بررسی دستی RTL و فونت بزرگ

---

## فاز ۴ — کار، هدف، یادآور

| ID | کار | سختی |
|---|---|---|
| P4-1a ✅ (اجرا نشده) | `TopicDashboardStats(percent, overdueCount, nearestDeadline)` تابع خالص | 🟡 |
| P4-1b ✅ (در همان تست P4-1a؛ اجرا نشده) | تست‌ها: ۶ از ۱۰ تسک ⇒ ۶۰٪ (regression 10)؛ بدون تسک ⇒ `null`/«داده نیست» نه ۰٪ | 🟡 |
| P4-1c ✅ (از قبل موجود: `getByTopic` + تستش در `TaskRepositoryImplTest`؛ اجرا نشده) | `TaskRepository` فیلتر بر اساس تاپیک (اگر از P1-5 کم است) | 🟢 |
| P4-1d ✅ نوشته شد (اجرا نشده) | UI: لیست تسک | 🟢 |
| P4-1e ✅ منطق + Composable نوشته شد (اجرا نشده)؛ انتخابگرها = D-14 | UI: فرم تسک + زیرتسک | 🟡 |
| P4-1f ✅ نوشته شد (اجرا نشده) | UI: صفحه‌ی تاپیک با آمار | 🟡 |
| P4-2a ✅ (اجرا نشده) | `currentStreak(checkIns, today)` خالص | 🟡 |
| P4-2b ✅ (در همان تست P4-2a؛ اجرا نشده) | تست: روزهای متوالی؛ یک روز خالی ⇒ شکست؛ «امروز هنوز تیک نخورده» streak را نمی‌شکند؛ دو تیک در یک روز یک‌بار شمرده شود | 🟡 |
| P4-2c ✅ نوشته شد (اجرا نشده) | تست مرز روز با منطقه‌ی زمانی (۲۳:۵۹ ⇒ ۰۰:۰۱ تهران) | 🔴/🟡 |
| P4-2d ✅ نوشته شد (اجرا نشده)؛ مرز روز = P4-2c باز | UI عادت | 🟢 |
| P4-3a ✅ نوشته و کامپایل‌شده با کامپایلر مستقل (بیلد Gradle نه) | `interface ReminderScheduler { schedule(reminder); cancel(id) }` در `commonMain` | 🟢 |
| P4-3b ✅ نوشته شد (اجرا نشده) | پیاده‌سازی اندروید با `AlarmManager` (فقط ثبت/لغو) | 🟡 |
| P4-3c ✅ نوشته شد (اجرا نشده) | `ReminderBroadcastReceiver` ≤ ۶۰ خط؛ اعلان؛ **بدون مبلغ در متن** | 🟡 |
| P4-3d 🟡 منطق + `SnoozeReminder` + تست نوشته شد (اجرا نشده)؛ دکمه‌ی اعلان منتظر DI (D-15) | Snooze | 🟡 |
| P4-3e ✅ نوشته شد (اجرا نشده) | لغو یادآور هنگام تکمیل تسک + تست (با Fake Scheduler) | 🟡 |
| P4-3f 🟡 منطق `rescheduleAllReminders` + تست نوشته شد (اجرا نشده)؛ `BootReceiver` منتظر DI | بازنشانی بعد از ریبوت (`BOOT_COMPLETED`) | 🟡 |
| P4-3g | تست دستی روی گوشی (اعلان تکراری نباشد) | 🔴 `BLOCKED_DEVICE` |
| P4-4a ✅ دراپ‌داون بدهی + منطق گزینه‌ها نوشته شد (اجرا نشده) | افزودن انتخابگر «بدهی مرتبط» به فرم تسک (فقط `linkedDebtId`) | 🟢 |
| P4-4b ✅ نوشته شد (اجرا نشده؛ ← محدودیت در PROGRESS) | تست: تیک‌زدن تسک **هیچ** `DebtPayment` نمی‌سازد | 🟡 |

🚧 **گیت فاز ۴:** `./gradlew build allTests`

---

## فاز ۵ — داشبورد، vault، تثبیت

| ID | کار | سختی |
|---|---|---|
| P5-1a ✅ نوشته شد (اجرا نشده) | `DashboardState`: لیست کارت‌ها؛ کارتِ بدون داده ⇒ «داده نیست»، نه ۰ | 🟡 |
| P5-1b ✅ نوشته شد (اجرا نشده) | کارت مالی (از P3-1) | 🟢 |
| P5-1c ✅ نوشته شد (اجرا نشده) | کارت تسک امروز | 🟢 |
| P5-1d ✅ نوشته شد (اجرا نشده) | کارت عادت | 🟢 |
| P5-1e ✅ نوشته شد (اجرا نشده) | کارت بدهی نزدیک‌ترین سررسید | 🟢 |
| P5-1f ✅ نوشته شد (اجرا نشده)؛ ذخیره‌ی واقعی = D-23 | مخفی/نمایش کارت + ذخیره‌ی انتخاب | 🟡 |
| P5-1g ✅ نوشته شد (اجرا نشده) | لینک هر کارت به صفحه‌ی اصلی‌اش | 🟢 |
| P5-2a ✅ نوشته شد (اجرا نشده)؛ `interface` ساده به‌جای `expect` = D-24 | ماژول `feature-vault` + `expect interface VaultCipher { encrypt(...); decrypt(...) }` | 🟡 |
| P5-2b 🟡 نوشته شد، **بدون کامپایل و دستگاه**؛ مرور انسانی لازم = D-25 | `actual` اندروید: Keystore + AES-GCM (از `VaultCrypto.kt` قدیمی الگو بگیر) | 🔴/🟡 |
| P5-2c ✅ نوشته شد (اجرا نشده)؛ نسخه‌ی ۲ نه ۳ = D-26؛ تست migration فقط شکل SQL = D-27 | `VaultNote` مدل + Entity + Dao (نسخه‌ی ۳ Room + migration + تست migration) | 🟡 |
| P5-2d | تست instrumentation: plaintext در فایل DB نیست | 🔴 `BLOCKED_DEVICE` |
| P5-1h,i ✅ نوشته شد (اجرا نشده) | منطق «ماه جاری + سقف بودجه» یک‌جا در `core-domain` (بستن D-20) | 🟢 |
| P5-2f ✅ نوشته شد (اجرا نشده)؛ تصمیم = D-29 / ADR-007 | `VaultNoteRepository` + پورت `EncryptedVaultStore` | 🟡 |
| P5-2g ✅ نوشته شد (اجرا نشده) | `RoomEncryptedVaultStore` (core-data) | 🟢 |
| P5-2h ✅ نوشته شد (اجرا نشده) | `VaultNoteRepositoryImpl` (رمز/رمزگشایی با `VaultCipher`) | 🟡 |
| P5-2i ✅ نوشته شد (اجرا نشده) | حالت قفل + timeout (fail closed) | 🟡 |
| P5-2j ✅ نوشته شد (اجرا نشده)؛ نسخه‌ی اندروید = D-32 | `DeviceAuthenticator` + `UnlockVault` | 🟡 |
| P5-2k ✅ نوشته شد (اجرا نشده) | `buildVaultUiState` (قفل اول، فقط عنوان) | 🟢 |
| P5-2l ✅ نوشته شد (اجرا نشده) | `validateVaultNoteForm` | 🟢 |
| P5-2m ✅ نوشته شد (اجرا نشده) | `VaultController` (state holder) | 🟡 |
| P5-2n ✅ نوشته شد (کامپایل نشده) | Compose در `feature-vault` + `VaultLockedScreen` | 🟡 |
| P5-2o ✅ نوشته شد (کامپایل نشده) | `VaultListScreen` (Locked/Empty/Ready/Failed) | 🟡 |
| P5-2e-1 ✅ نوشته شد (کامپایل نشده) | `VaultNoteFormScreen`: فرم یادداشت (عنوان/متن، حذف با تأیید، `onActivity` در هر کلید) | 🟡 |
| P5-2e-2 ✅ نوشته شد (اجرا نشده)؛ پوسته‌ی اندروید روی دستگاه امتحان نشده = D-32، D-38 | `CredentialDeviceAuthenticator` (منطق) + `keyguardDeviceAuthenticator` (`KeyguardManager`، بدون `androidx.biometric`) | 🟡/🔴 |
| P5-2e-3 ✅ نوشته شد (کامپایل نشده) | `SecureWindowEffect`: `FLAG_SECURE` با شمارنده؛ لیست و فرم صدایش می‌زنند | 🟡 |
| P5-2e-4 ✅ نوشته شد (اجرا نشده)؛ بررسی هنگام برگشت = D-36 | تایمر قفل خودکار: `millisUntilLock` + `VaultAutoLockEffect` + `reportVaultActivity` | 🟡 |
| P5-2e-5 ✅ نوشته شد (اجرا نشده)؛ بستن D-34 | `purpose` رمزنگاری وابسته به شناسه‌ی یادداشت | 🟡 |
| P5-2e (باقی‌مانده) | وصل‌کردن vault به `androidApp`: `VaultController` + `policy` (D-31)، `ActivityResultBridge` (D-38)، دور‌انداختن پیش‌نویس هنگام قفل، `checkAutoLock` در `onResume` (D-36)، ناوبری | 🔴 منتظر D-15 |
| P5-3a | روشن‌کردن R8/minify و رفع خطاهای proguard (یکی‌یکی) | 🔴/🟡 |
| P5-3b | امضای release از Secrets (نه فایل در git) | 🔴 انسان |
| P5-3c | نصب و ارتقای APK release روی گوشی | 🔴 `BLOCKED_DEVICE` |
| P5-4a | بررسی RTL | 🔴 انسان |
| P5-4b | بررسی فونت بزرگ | 🔴 انسان |
| P5-4c | بررسی صفحه‌ی کوچک | 🔴 انسان |
| P5-5 | انتشار v2.0 (بعد از D-07 و همه‌ی گیت‌ها) | 🔴 انسان |

فاز ۶ (iOS / وب / sync / AI ابری): **فقط بعد از کاربر واقعی** و با ADR جدا؛ به هیچ AI رایگانی داده نشود.

---

## ۷. چک‌لیست بعد از هر ریزگام (سه خط)

- [ ] فقط فایل‌های ریزگام تغییر کرده‌اند (`git status`).
- [ ] دستور محدودِ ستون «تست» سبز شد و خروجی را دیدم.
- [ ] commit با پیام `[ID] عنوان`.
