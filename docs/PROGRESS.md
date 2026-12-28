# PROGRESS — Personal Life OS v2

## 2.0.0-dev.15 — BLOCKED_DEVICE (کامپایل و اجرا نشده)
- فایل‌ها: `SmsRecord.kt` (جدید)، `SmsCardsSection.kt`، `androidApp/build.gradle.kts`.
- رفتار: ثبت تراکنش از نتیجهٔ پیامک فقط با تأیید کاربر؛ هش پیامک کلید تکرارناپذیری است. انتخاب دستی کارت (رابط D-48).
- D-51 — وضعیت فعلی: اگر کاربر همان تراکنش را قبلاً دستی ثبت کرده باشد، تشخیص داده نمی‌شود؛ نتیجهٔ بدون مبلغ قابل ثبت نیست؛ فقط ۵۰ پیامک آخر نگه داشته می‌شود. راه اصلاح: هشدار تراکنش مشابه و ورود دستی مبلغ. کجا: `SmsRecord.kt`. مهلت: پیش از انتشار.

## 2.0.0-dev.14 — BLOCKED_DEVICE (کامپایل و اجرا نشده)
- فایل‌ها: `FinanceRecords.kt` (جدید)، `FinanceEntry.kt`، `androidApp/build.gradle.kts`.
- رفتار: فهرست، جست‌وجو، ویرایش و حذف تراکنش؛ بدهی/طلب و پرداخت جزئی؛ ساخت بودجه و گزارش ماه جاری. رفع احتمال کرش فرم تراکنش (اسکرول تو در تو).
- D-50 — وضعیت فعلی: سررسید بدهی، ویرایش/حذف بدهی و بودجه در رابط نیست. راه اصلاح: افزودن به فرم و فهرست. کجا: `FinanceRecords.kt`. مهلت: پیش از انتشار.
- باقی: اتصال پیامک به تراکنش، انتخاب دستی کارت (D-48)، اجرای بیلد.

## 2.0.0-dev.13 — BLOCKED_DEVICE (کامپایل و اجرا نشده)
- فایل‌ها: `FinanceEntry.kt`، `DashboardHome.kt`، `AndroidStorage.kt`، `androidApp/build.gradle.kts`.
- رفتار: دکمهٔ «مالی و حساب‌ها» در خانه؛ ساخت، ویرایش و بایگانی حساب؛ ثبت تراکنش؛ خلاصهٔ مالی.
- باقی: فهرست و ویرایش تراکنش، بدهی و بودجه، اتصال پیامک به تراکنش، انتخاب دستی کارت (D-48).

## 2.0.0-dev.12 — BLOCKED_DEVICE (CI اجرا نشده)
- فایل‌ها: `.github/workflows/ci.yml`، `START-HERE-FA.md`، شمارهٔ نسخه.
- رفتار قبلی → جدید: APK پس از همهٔ آزمون‌ها ساخته می‌شد؛ حالا اول ساخته و بارگذاری می‌شود و هنگام خطا گزارش‌ها هم ذخیره می‌شوند.
- تست: فقط خوانده‌شدن YAML بررسی شد؛ روی GitHub اجرا نشده.
- بعدی: job پیش‌انتشار (`prerelease`) از فایل صاحب پروژه به CI اضافه شد؛ روی هر push به main یک Release آزمایشی می‌سازد. فقط YAML خوانده شد؛ اجرا نشده.

## 2.0.0-dev.11 — BLOCKED_DEVICE (کامپایل و اجرا نشده)
- فایل‌ها: `BackupDocuments.kt`، `SecurityModel.kt`، `SECURITY-REVIEW.md`، شمارهٔ نسخه.
- رفتار قبلی → جدید: انصراف از پشتیبان‌گیری پس از انتخاب مقصد، فایل خالی باقی می‌گذاشت؛ حالا فقط اگر خالی باشد حذف می‌شود.
- تست: آزمون خودکار نوشته نشد (وابسته به ContentResolver) و اجرا نشده. روی گوشی: انصراف، رفتن به پس‌زمینه در صفحهٔ رمز، و پشتیبان موفق (فایل باید بماند).
- D-49 — وضعیت فعلی: اگر ارائه‌دهنده اجازهٔ خواندن یا حذف ندهد، یا فرایند برنامه بسته شود، فایل خالی می‌ماند. راه اصلاح: پیام به کاربر. کجا: `BackupDocuments.kt`. مهلت: P5-5.

## 2.0.0-dev.10 — BLOCKED_DEVICE (کامپایل و اجرا نشده)
- فایل‌ها: `SmsCardMatch.kt`، `SmsCardMatchTest.kt`، شمارهٔ نسخه.
- رفتار: پیامک‌ها معمولاً شمارهٔ کارت ندارند (گزارش صاحب پروژه). اگر سرشماره فقط یک کارت دارد، نتیجه به همان کارت می‌رسد. با چند کارت، فقط رقم برابر؛ وگرنه «کارت نامشخص».
- D-48 (به‌روز) — وضعیت فعلی: پیامک کارتِ ثبت‌نشدهٔ همان بانک به تنها کارت ثبت‌شده نسبت داده می‌شود؛ انتخاب دستی کارت وجود ندارد. راه اصلاح: انتخاب/اصلاح کارت توسط کاربر. کجا: `SmsCardMatch.kt`، `SmsCardsSection.kt`. مهلت: پیش از اتصال به دفتر مالی.
- تست: نوشته شد؛ اجرا نشده.

## 2.0.0-dev.9 — BLOCKED_DEVICE (کامپایل و اجرا نشده)
- فایل‌ها: `SmsCardMatch.kt`، `SmsCardMatchTest.kt`، `SmsCards.kt`، `SmsCardsSection.kt`، شمارهٔ نسخه.
- رفتار قبلی → جدید: پیامکی که رقم کارتش با هیچ کارت ثبت‌شده نمی‌خواند به اولین کارت آن سرشماره نسبت داده می‌شد؛ حالا «کارت نامشخص» است. پیام‌های «نیاز به بررسی» هم با رقم کارت تطبیق داده می‌شوند.
- تست: ۵ مورد نوشته شد؛ **اجرا نشده** (محیط بدون Kotlin/Gradle).
- گام بعدی: `./gradlew build allTests :androidApp:assemblePreview` و آزمون روی گوشی.
- D-48 — وضعیت فعلی: برای نتیجهٔ «کارت نامشخص» امکان انتخاب دستی کارت نیست؛ و اگر شمارهٔ پیامک مربوط به طرف مقابل باشد (D-46) نتیجه نامشخص می‌ماند. راه اصلاح: انتخاب کارت توسط کاربر. کجا: `SmsCardsSection.kt`. مهلت: پیش از اتصال به دفتر مالی.

## 2.0.0-dev.8 — BLOCKED_DEVICE (کامپایل و اجرا نشده)

- «کارت‌های من» در صفحهٔ «بررسی پیامک»: بانک، سرشماره و ۴ رقم آخر. نوار پایین تغییر نکرد.
- `BankSmsReceiver` با مجوز اختیاری `RECEIVE_SMS`؛ نتیجه فقط نمایش داده می‌شود و تراکنشی ثبت نمی‌شود.
- باقی: آزمون روی گوشی، اتصال به حساب و دفتر مالی، بررسی سیاست پیامک Google Play.

## 2.0.0-dev.7 — BLOCKED_DEVICE (کامپایل و اجرا نشده)

- از موتور banksms: پوشاندن تاریخ/ساعت/کارت/موبایل/حساب پیش از خواندن مبلغ، رد فرستندهٔ شخصی، بررسی لینک و چند مبلغ (`SmsGuards.kt`).
- `parseBankSms` (`SmsParse.kt`، P2-1q) نوشته شد و هنوز به رابط وصل نیست.
- فهرست سرشماره‌ها منتقل نشد (تأییدنشده و با `BankType` تداخل دارد). مجوز پیامک اضافه نشد.

## 2.0.0-dev.6 — BLOCKED_DEVICE (کامپایل و اجرا نشده)

- `targetSdk` از ۳۵ به ۳۶ رفت. رفتار روی اندروید ۱۶ (ژست بازگشت، صفحه‌های بزرگ) آزمایش شود.
- تلاش مجدد زمان‌بندی پس از خطا: ۱، ۲، ۴، ۸ و سپس حداکثر ۱۵ دقیقه (`ReminderRetry.kt`). پیامد: پس از خطای موقت ممکن است یادآور تا ۱۵ دقیقه دیر برسد.
- مستندات پشتیبان (قالب ۲) و ارجاع به `legacy/` اصلاح شد.
- باقی: `./gradlew build allTests :androidApp:assemblePreview` و آزمون روی گوشی.

## پیش‌نمایش 2.0.0-dev.5 — BLOCKED_DEVICE

- گفت‌وگو و پیوست محلی، هدف مقداری عادت، دستهٔ دلخواه کار، تقویم میلادی و اعلان روز، قفل محدود به صندوق یادداشت‌های خصوصی و ارتقای طرح پایگاه به ۷ در [راهنمای موتور‌ها](../ENGINES.md) ثبت شدند.
- ۶۳۸ آزمون JVM بدون شکست و مورد ردشده اجرا شدند. بررسی ارتقای نسخهٔ نصب‌شده، مجوز میکروفون، پخش ویس، قفل صندوق و نمایش عدد روز روی گوشی واقعی باقی مانده است.
- D-47 (انتقال جریانی در `StreamArchive` نوشته شد). پیش از انتشار عمومی، بازیابی فایل‌های بزرگ روی گوشی کم‌حافظه بررسی شود.

وضعیت‌ها: `TODO` · `IN_PROGRESS` · `DONE` · `FAIL` · `BLOCKED` · `BLOCKED_DEVICE`

## فاز ۰ — پایه

### P0-1 اسکلت ریپو و ماژول‌ها — IN_PROGRESS
- فایل‌ها: `settings.gradle.kts`, `build.gradle.kts`, `gradle/libs.versions.toml`, `shared/*`, `androidApp/*`
- رفتار جدید: ۴ ماژول KMP (`core-common`, `core-domain`, `core-data`, `feature-sms`) با هدف `android` و `jvm`، به‌اضافه‌ی `androidApp` (Compose، RTL).
- تست‌ها: **اجرا نشده.** کد در محیطی بدون شبکه/Gradle نوشته شد؛ هیچ بیلدی انجام نشده است.
- شرط DONE: `./gradlew build allTests` و `./gradlew :androidApp:assembleDebug` روی ماشین واقعی یا CI سبز و خروجی اینجا ثبت شود.
- ریسک: ترکیب `com.android.kotlin.multiplatform.library` با AGP 9.1.1 و Kotlin 2.2.10 تأیید نشده. اگر خطا داد، **متن کامل خطا** را گزارش کن؛ نسخه‌ها را حدسی عوض نکن.
- گام بعدی: اجرای بیلد؛ سپس P0-2.

### P0-2 CI — IN_PROGRESS
- `.github/workflows/ci.yml` نوشته شده (build + allTests + debug APK). تا اولین اجرای سبز DONE نیست.

### P0-3 مستندات — DONE
- `docs/ROADMAP.md`, `docs/PROGRESS.md`, `docs/ADR/ADR-001-kmp-android-first.md`, `AGENTS.md`.

### P0-4 پورت JalaliDate + CalendarDateEngine — IN_PROGRESS (کد و تست نوشته شد؛ تست اجرا نشده)
- فایل‌ها: `shared/core-common/src/commonMain/kotlin/com/lifeos/core/common/calendar/{JalaliDate,CalendarDateEngine}.kt`، `shared/core-common/src/commonTest/.../calendar/CalendarDateEngineTest.kt`، `gradle/libs.versions.toml` (kotlinx-datetime 0.7.1)، `shared/core-common/build.gradle.kts` (`api(libs.kotlinx.datetime)`).
- رفتار قبلی → جدید: منطق از `ap-main` (`util/JalaliDate.kt`، `util/calendar/CalendarDateEngine.kt`) به commonMain پورت شد؛ `java.time`/`ZoneId`/`String.format`/`Math.floorDiv` با `kotlinx-datetime`/`padStart`/`floorDiv` جایگزین شدند. الگوریتم تبدیل دست‌نخورده است.
- تفاوت‌های آگاهانه با کد قدیمی:
  - توابع وابسته به زمان (`todayJalali`, `parseTaskDate`) حالا `zone` و `epochMillis` را **صریح** می‌گیرند (بدون ساعت/منطقه‌ی پنهان)؛ مقدار پیش‌فرض ندارند. `Clock` مرکزی در core-common هنوز ساخته نشده.
  - حذف‌شده از `JalaliDate`: `parse` (تکراری با `parseStrict`)، `nextMonth` (تکراری با `shiftMonth` و برای دلتای منفی غلط بود)، و `today/daysFromNow/isBeforeToday/reminderEpoch` (وابسته به ساعت/یادآور؛ در P4-3 با `ReminderScheduler` بازطراحی شود).
  - `DEFAULT_ZONE` اکنون getter است تا نبودِ tzdata هنگام init شیء کرش نکند.
- تست‌ها: ۶ تست قدیمی منتقل شد + ۸ تست جدید (مرز سال در shiftMonth، هفته با لنگر شنبه، ستون روز اول ماه در گرید، لنگرهای نوروز ۱۴۰۳/۱۴۰۴/۱۴۰۵ و ۱۴۰۳/۱۲/۳۰، round-trip ۲۱ ساله، کلمات نسبی فردا/دیروز، رقم‌ها، برچسب بازه‌ی میلادی).
- **اجرا نشده:** این محیط Gradle/kotlinc/شبکه ندارد. مقدارهای مورد انتظار تست‌ها فقط با بازتولید الگوریتم در Python تأیید شدند (۱۴۰۵/۰۹/۲۷ = جمعه ۲۰۲۶-۱۲-۱۸؛ ۱۴۰۳ کبیسه، ۱۴۰۴ نه؛ round-trip ۲۰۰ ساله بدون خطا؛ epoch تست منطقه‌ی زمانی). این **جایگزین** اجرای واقعی نیست.
- ریسک‌ها: (۱) `kotlin.time.Instant` در Kotlin 2.2.10 هنوز `@ExperimentalTime` است (opt-in در سطح فایل). (۲) `LocalDate.dayOfMonth` در kotlinx-datetime 0.7 ممکن است deprecated-warning بدهد؛ اگر بیلد هشدار داد متن کامل را گزارش کن، نه حدس. (۳) ترکیب پلاگین KMP با AGP 9.1.1 هنوز از P0-1 تأیید نشده.
- شرط DONE: `./gradlew :shared:core-common:jvmTest` و `./gradlew build allTests` سبز و خروجی واقعی اینجا ثبت شود.
- گام بعدی: اجرای تست‌ها؛ سپس P0-5 (Money).
### P0-5 Money و تبدیل واحد — IN_PROGRESS (کد و تست نوشته شد؛ تست اجرا نشده)
- فایل‌ها (همه در `shared/core-common`): `…/common/money/{Money,MoneyUnit,MoneyParsing}.kt`، `…/common/PersianDigits.kt`؛ تست‌ها: `…/money/{MoneyTest,MoneyParsingTest}.kt`، `…/PersianDigitsTest.kt`.
- رفتار جدید:
  - `Money(amountMinor: Long, currency = IRR)` — فقط ریال، بدون `Double`/`BigDecimal`؛ `plus/minus/unaryMinus` با تشخیص سرریز (`ArithmeticException`)؛ `compareTo`.
  - `MoneyUnit` (ریال، تومان، هزار تومان، میلیون تومان) تنها منبع ضرایب تبدیل: ۱ / ۱۰ / ۱۰٬۰۰۰ / ۱۰٬۰۰۰٬۰۰۰ ریال.
  - `Money.of(Long, unit)` (سرریز ⇒ استثنا)، `Money.parse(text, unit)` (دقیق؛ هرچه ریز‌تر از ۱ ریال یا نامعتبر یا سرریز ⇒ `null`، **هرگز صفر**)، `exactIn(unit)` (null اگر مضرب کامل نباشد)، `roundedIn(unit, DOWN|HALF_UP)`.
  - **گردکردن (مستند):** فقط هنگام تبدیل به واحد درشت‌تر برای نمایش؛ `HALF_UP` = نزدیک‌ترین با تساوی به‌سمت دورتر از صفر (متقارن)، معادل `BigDecimal HALF_UP` قدیمی؛ `DOWN` = به‌سمت صفر. مبلغ ذخیره‌شده هرگز گرد نمی‌شود.
- پورت‌نشده عمداً از `PersianUtils` قدیمی:
  - نرخ‌های ثابت USD/EUR/AED (۶۸٬۰۰۰ و …): عدد ساختگی (❌۴ بخش ۳)؛ ارز خارجی = نیاز به منبع نرخ واقعی + ADR.
  - `normalizeColloquialTomanAmount` («عدد ۱ تا ۹۹۹ یعنی ×۱۰۰۰»، `Double` برای «X میلیون»): حدس است و دقیقاً خطای ×۱۰۰۰ را می‌سازد؛ در فاز SMS/ورودی با وضعیت `NEEDS_REVIEW` بازطراحی شود.
  - `convertToTomanBigDecimal` که ورودی خراب را بی‌صدا ۰ می‌کرد ⇒ جایگزین `Money.parse` که `null` می‌دهد.
  - فرمت نمایش (`formatToman`)، تجمیع تراکنش/بدهی، Safe-to-Spend، رمزنگاری بکاپ: متعلق به P1-2 / P1-6 / P3 هستند.
- دیگر: `PersianDigits` منبع واحد نرمال‌سازی ارقام شد و `CalendarDateEngine.normalizeDigits/toPersianDigits` به آن ارجاع می‌دهند (جلوگیری از دو پیاده‌سازی موازی، قانون ❌۹)؛ رفتار P0-4 تغییر نکرد.
- `CoreInfo` (نشانگر smoke) هنوز در `MainActivity` استفاده می‌شود؛ حذفش به `androidApp` دست می‌زند و در این تسک نیست.
- تست‌ها: **اجرا نشده** (بدون Gradle/شبکه). الگوریتم‌های گردکردن و پارس در Python با oracle مستقل (`Fraction`/`Decimal`) روی ۲۰۰٬۰۰۰ ورودی تصادفی پارس و ۱۰۰٬۰۰۰ مورد گردکردن، **بدون هیچ اختلافی** تأیید شدند؛ این جایگزین اجرای واقعی نیست.
- شرط DONE: `./gradlew :shared:core-common:jvmTest` و `./gradlew build allTests` سبز و خروجی واقعی اینجا ثبت شود.
- گام بعدی: اجرای تست‌های P0-4 و P0-5 و بستن P0-1/P0-2؛ سپس فاز ۱ (P1-1 مدل‌های دامنه).


## فاز ۱ — هسته‌ی دامنه و داده

> **هشدار گیت فاز ۰:** هنوز هیچ بیلد/تست واقعی اجرا نشده (P0-1/P0-2/P0-4/P0-5 همه `IN_PROGRESS`). P1-1 بر پایه‌ی کد اجرانشده نوشته شد؛ اگر بیلد خطا داد، اول آن را رفع کن.

### P1-1 مدل‌های دامنه — IN_PROGRESS (کد و تست نوشته شد؛ تست اجرا نشده)
- فایل‌ها: `shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/model/{Ids,Account,Transaction,Debt,Budget,Task,Topic,Habit,Reminder}.kt` (حذف `Module.kt` جایگزین‌شده)، تست‌ها: `…/commonTest/…/model/{TransactionTest,AccountBudgetDebtTest,WorkModelsTest}.kt`؛ تصمیم‌ها: `docs/ADR/ADR-003-domain-model-conventions.md`.
- رفتار جدید: ۸ مدل خواسته‌شده + `DebtPayment`, `Subtask`, `HabitCheckIn`, `ReminderTarget`. شناسه‌های تایپ‌شده، تاریخ `LocalDate`، پول `Money`، `Transaction` به‌صورت sealed، حالت‌های مشتق ذخیره نمی‌شوند، ورودی نامعتبر در سازنده `IllegalArgumentException` می‌دهد.
- معیار پذیرش «بدون وابستگی به Room/Android»: `core-domain` فقط به `core-common` وابسته است؛ `grep` برای `java.*|javax.*|android*|room|BigDecimal|Double|Float` در `commonMain` **خالی** بود.
- تست‌ها: ۲۲ تست نوشته شد (۶ تراکنش، ۷ حساب/بودجه/بدهی، ۹ کار/تاپیک/عادت/یادآور). **اجرا نشده** (بدون Gradle/شبکه).
- مشکلات باز/ریسک: (۱) دسته‌بندی String یا Entity؟ (۲) ذخیره‌ی کاندیداهای SMS و ترتیب هم‌روز؛ هر دو پیش از schema v1 در P1-3 (ADR-003). (۳) `@JvmInline value class` با `init` به Kotlin ≥ 1.9 نیاز دارد (پروژه 2.2.10).
- شرط DONE: `./gradlew :shared:core-domain:jvmTest` و `./gradlew build allTests` سبز و خروجی واقعی ثبت شود.
- گام بعدی: P1-2 (قوانین مالی: TRANSFER مستثنا، remaining بدهی، Safe-to-Spend با توضیح فرمول).

### P1-6a,b,c بکاپ: تصمیم کتابخانه، BackupSnapshot، BackupSerializer — IN_PROGRESS (کد و تست نوشته شد؛ تست اجرا نشده)
- تصمیم‌ها: `docs/ADR/ADR-006-backup-crypto-and-format.md` (رمزنگاری = `javax.crypto` پشت expect/actual، بدون وابستگی؛ سریال‌سازی = `kotlinx-serialization-json` 1.9.0 + پلاگین هم‌نسخه‌ی Kotlin؛ فرمت = JSON از DTOهای جدا).
- فایل‌ها: `core-data/.../backup/{BackupSnapshot,BackupDtos,BackupMapping,BackupSerializer}.kt`؛ تست: `BackupSerializerTest.kt` (۱۰ تست)؛ تغییر Gradle: `libs.versions.toml`، `build.gradle.kts` ریشه، `shared/core-data/build.gradle.kts`.
- رفتار: رفت‌وبرگشت هر ۹ جدول؛ نسخه‌ی ناشناخته رد؛ داده‌ی خراب/دست‌کاری‌شده با قوانین دامنه رد؛ پیام خطا ثابت و بدون محتوای فایل.
- ریسک باز: وصل‌شدن پلاگین serialization کنار KSP/Room 3 و AGP 9.1.1 تأییدنشده؛ نسخه‌ی 1.9.0 ممکن است قدیمی باشد (قبل از ارتقا از صفحه‌ی رسمی بررسی شود).
- شرط DONE: `./gradlew :shared:core-data:jvmTest --tests "*BackupSerializerTest*"` سبز و خروجی واقعی ثبت شود.
- گام بعدی: اتپ ۵ (BackupCrypto: PBKDF2 + AES-GCM).

### P1-5j,k Repository: Habit و Reminder — IN_PROGRESS (کد و تست نوشته شد؛ تست اجرا نشده)
- فایل‌ها: `core-data/.../repository/{HabitRepositoryImpl,ReminderRepositoryImpl}.kt`؛ تست‌ها: `{HabitRepositoryImplTest,ReminderRepositoryImplTest,FakeHabitReminderDaos}.kt` (۱۰ + ۱۰ تست).
- رفتار: چک‌این تکراری در همان روز بی‌اثر و موفق؛ عادت ناموجود ⇒ `NotFound`؛ حذف چک‌این ناموجود موفق؛ هر ۵ نوع target یادآور رفت‌وبرگشت می‌شود؛ ردیف خراب ⇒ `Storage`.
- باز: P1-5l (`internal` کردن DAO/Entity) عمداً به بعد از اولین بیلد سبز موکول شد؛ چون روی `AppDatabase`، mapperها، سازنده‌ی Implها و Fakeها اثر می‌گذارد و Room 3/KSP هنوز بیلد واقعی ندیده.
- شرط DONE: `./gradlew :shared:core-data:jvmTest --tests "*RepositoryImplTest*"` سبز و خروجی واقعی ثبت شود.
- گام بعدی: اتپ ۴ (بکاپ: کتابخانه‌ی رمزنگاری، BackupSnapshot، BackupSerializer).

### P1-5f–i Repository: Task و Topic — IN_PROGRESS (کد و تست نوشته شد؛ تست اجرا نشده)
- فایل‌ها: `core-data/.../repository/{TaskRepositoryImpl,TopicRepositoryImpl}.kt`؛ تست‌ها: `{TaskRepositoryImplTest,TopicRepositoryImplTest,FakeTaskTopicDaos}.kt` (۱۱ + ۵ تست).
- رفتار: `upsert` تسک (هدر + زیرکارها) و `delete` در یک `TransactionRunner`؛ `getByTopic` فعلاً در حافظه فیلتر می‌کند؛ ردیف خراب ⇒ `Storage` نه کرش.
- تصمیم باز: `TopicRepository.delete` عمداً `Validation` برمی‌گرداند و چیزی تغییر نمی‌دهد (سرنوشت تسک‌های یک تاپیک حذف‌شده هنوز تصمیم نشده)؛ برای مخفی‌کردن: `upsert(topic.copy(isArchived = true))`.
- شرط DONE: `./gradlew :shared:core-data:jvmTest --tests "*RepositoryImplTest*"` سبز و خروجی واقعی ثبت شود.
- گام بعدی: اتپ ۳ (Habit و Reminder + internal کردن DAO/Entity).

### P3-4b budgetUsage — IN_PROGRESS (کد و تست نوشته شد؛ تست اجرا نشده)
- فایل: `core-domain/.../finance/BudgetUsage.kt`؛ تست: `BudgetUsageTest.kt` (۷ تست).
- رفتار: فقط `Expense` با همان `category` و داخل بازه‌ی بسته؛ Income، Transfer و بدون‌دسته حساب نمی‌شوند. `remaining` می‌تواند منفی باشد، درصد رو به پایین گرد می‌شود و بالای ۱۰۰ هم ممکن است.
- شرط DONE: `./gradlew :shared:core-domain:jvmTest --tests "*BudgetUsageTest*"` سبز و خروجی واقعی ثبت شود.
- گام بعدی: P3-4c (فرم بودجه) نیازمند P3-0a..c؛ یا P3-1a.

### P1-5d,e Repository: Debt و Budget — IN_PROGRESS (کد و تست نوشته شد؛ تست اجرا نشده)
- فایل‌ها: `core-data/.../repository/{DebtRepositoryImpl,BudgetRepositoryImpl,TransactionRunner}.kt`؛ تست‌ها: `{DebtRepositoryImplTest,BudgetRepositoryImplTest,FakeDebtBudgetDaos}.kt`.
- رفتار: `upsert` بدهی (هدر + پرداخت‌ها) و `delete` در یک `TransactionRunner`؛ `addPayment` با شناسه‌ی تکراری دوباره اعمال نمی‌شود، بیش از `remaining` ⇒ `Validation`، بدهی ناموجود ⇒ `NotFound`.
- باز: پیاده‌سازی `TransactionRunner` برای Room 3 در DI وصل نشده (API دقیق تأیید نشده، حدس زده نشد).
- شرط DONE: `./gradlew :shared:core-data:jvmTest --tests "*RepositoryImplTest*"` سبز و خروجی واقعی ثبت شود.
- گام بعدی: اتپ ۲ (Task و Topic).

### P1-2 … P1-6 — TODO

## فاز ۲ — موتور SMS

> وضعیت کلی: P2-1a تا P2-1i نوشته شده‌اند (و با بیلد Gradle اجرا نشده‌اند؛ منطق regex سه گام آخر روی موتور واقعی `java.util.regex` اجرا شد). بقیه‌ی توابع P2-1 (j تا r)، قوانین `parse` (P2-2)، گیرنده‌ی اندروید (P2-3)، پیامک چندبخشی/تاریخچه (P2-4) و تست روی گوشی (P2-5، `BLOCKED_DEVICE`) هنوز شروع نشده‌اند؛ `feature-sms` فقط این فایل‌ها را دارد: `SmsModels`، `SmsText`، `SmsRejectRules`، `SmsDirection`، `SmsBankDetect`، `SmsAmount`، `SmsBalance`، `SmsCard` (و `Module.kt`).

### P2-1b,c رد پیامک OTP/خدماتی و تراکنش ناموفق — IN_PROGRESS (نوشته شد؛ اجرا نشد)
- تاریخ/commit: 2026-12-20؛ commit ثبت نشد.
- فایل‌های تغییرکرده: `feature-sms/src/commonMain/kotlin/com/lifeos/feature/sms/SmsRejectRules.kt` (جدید)، `feature-sms/src/commonTest/kotlin/com/lifeos/feature/sms/SmsRejectTest.kt` (جدید، ۸ تست).
- رفتار قبلی → رفتار جدید: `isOtpOrServiceSms` و `isFailedTransactionSms` از `IranianBankSmsEngine` قدیمی به `commonMain` پورت شدند؛ فهرست عبارت‌ها (۱۴ + ۵) با اسکریپت **بایت‌به‌بایت** از فایل قدیمی بیرون کشیده شد، نه دستی تایپ. تفاوت آگاهانه: تبدیل «ك/ي» عربی به «ک/ی» فارسی داخل خود تابع انجام می‌شود (قدیمی این را اول `parse` و داخل `normalizeDigits` می‌کرد؛ D-39). متن خالی/فاصله ⇒ `false` (تصمیم درباره‌ی آن با `parse` است).
- تست‌های اجراشده و خروجی واقعی: **اجرا نشد** (بدون Gradle/kotlinc). بازتولید همان الگوریتم در Python با همان فهرست‌ها (تأیید شد فهرست‌های قانون و تست برابرند) روی هر ۱۹ عبارت و ۸ سناریو (از جمله regression 6 قدیمی، OTP با حروف بزرگ، «ك/ي» عربی، پیامک عادی، متن خالی) سبز بود؛ بررسی ایستا: پرانتز/آکولاد متوازن، بدون `java.*`/`android.*`. این **جایگزین** `./gradlew` نیست.
- مشکلات باز / ریسک: D-39 و D-40. از سقف MICRO-STEPS (یک فایل کد + یک فایل تست) فقط دو تابع در یک فایل است. P2-1a (مدل‌ها) هنوز نیست و این دو تابع به آن نیازی ندارند.
- شرط DONE: `./gradlew :shared:feature-sms:jvmTest --tests "*SmsRejectTest*"` سبز و خروجی واقعی اینجا ثبت شود.
- گام بعدی: P2-1a (مدل‌ها) و سپس P2-1d (`detectDirection`، جهتِ مبهم ⇒ `UNKNOWN`).

### P2-1a,d,e,f مدل‌ها، جهت تراکنش، بانک از روی متن، مبلغ خام — IN_PROGRESS (نوشته شد؛ اجرا نشد)
- تاریخ/commit: 2026-12-20؛ commit ثبت نشد. از سقف MICRO-STEPS (یک فایل کد + یک فایل تست) بیشتر شد چون چهار ریزگام با هم آمدند و یک نرمال‌ساز مشترک لازم شد.
- فایل‌های تغییرکرده (`shared/feature-sms/src`):
  - P2-1a: `commonMain/…/SmsModels.kt` (جدید: `BankType`، `SmsTransactionDirection`، `DetectedCurrencyUnit`) + `SmsModelsTest` (۵).
  - مشترک (بستن بخشی از D-39): `SmsText.kt` (جدید: `internal fun normalizeSmsText`) و `SmsRejectRules.kt` (کپی خصوصی `foldArabicLetters` حذف شد؛ همان تابع مشترک را صدا می‌زند).
  - P2-1d: `SmsDirection.kt` (`detectDirection`) + `SmsDirectionTest` (۱۴).
  - P2-1e: `SmsBankDetect.kt` (`detectBankFromText`) + `SmsBankDetectTest` (۱۱).
  - P2-1f: `SmsAmount.kt` (`RawAmount`، `extractAmount`) + `SmsAmountTest` (۱۳).
- رفتار قبلی → جدید:
  - مدل‌ها: فقط داده‌ی منطقی ماند. نام فارسی/رنگ بانک‌ها و `isExpense` (که برای `TRANSFER_*` هم `true` بود، خلاف «انتقال نه درآمد است نه هزینه») پورت نشد (D-43).
  - هر سه تابع خودشان متن را با `normalizeSmsText` نرمال می‌کنند؛ پس فراخواننده نمی‌تواند فراموش کند. ترتیب بررسی‌ها و عبارت‌ها همان قدیمی است: ۷۷ رشته‌ی `detectBank` با اسکریپت با نسخه‌ی قدیمی مقایسه شد و دنباله‌شان **یکسان** بود.
  - `detectDirection`: مبهم ⇒ `UNKNOWN` (هرگز هزینه). `detectBankFromText`: فقط متن؛ بی‌نام ⇒ `UNKNOWN` (D-42). `extractAmount` ⇒ `RawAmount(عدد، واحد)` یا `null`؛ هرگز `0`؛ عدد صفر یا بزرگ‌تر از Long ⇒ `null` و به الگوی بعدی نمی‌افتد.
  - تفاوت‌های آگاهانه با قدیمی (D-41): علامت `+/-` بعد از عدد نباید بعدش رقم داشته باشد؛ «پایانه» پیش از بررسی «پایا» کنار گذاشته می‌شود؛ جستجوی آخر مبلغ موقعیت خودِ هر عدد را می‌سنجد.
- تست‌ها: نوشته شد، **اجرا نشد** (بدون Gradle/kotlinc/شبکه): ۵ + ۱۴ + ۱۱ + ۱۳ = ۴۳ تست جدید؛ ۸ تست قدیمی `SmsRejectTest` دست نخورد.
  - به‌جای اجرا: regexها و زنجیره‌ی `if` **مستقیماً از متن فایل‌های Kotlin** بیرون کشیده و در Python اجرا شدند. خروجی واقعی: جهت ۲۵ از ۲۵ مورد برابر انتظار تست‌ها؛ مبلغ ۲۷ از ۲۷؛ بانک ۲۳ از ۲۳. نسخه‌ی قدیمی (بازتولید حرفی) روی ۵ مورد جهت و ۳ مورد مبلغ فرق داشت و **همه** همان موارد D-41 بودند (تاریخ «۱۴۰۳-۰۹-۱۸» ⇒ برداشت و مبلغ ۱۴۰۳؛ تلفن «۰۹۱۲-…» ⇒ مبلغ ۹۱۲؛ خرید پایانه‌ای ⇒ `TRANSFER_PAYA`؛ مبلغ برابر مانده ⇒ ۰).
  - این فقط منطق را می‌سنجد، **نه** نحو/نوع Kotlin؛ جایگزین `./gradlew` نیست. بررسی ایستا: پرانتز/آکولاد متوازن، بدون `java.*`/`android.*` در `commonMain`، هر فایل < ۴۰۰ خط.
- مشکلات باز / ریسک: D-41، D-42، D-43، D-44 (پایین) و D-39 (تا حدی بسته شد). ریسک کامپایل: lookahead در regex و `BankType.entries` (Kotlin ≥ ۱٫۹) فرض شده‌اند.
- شرط DONE: `./gradlew :shared:feature-sms:jvmTest` سبز و خروجی واقعی اینجا ثبت شود.
- گام بعدی: (انجام شد؛ پایین، بخش «P2-1g,h,i»).

### P2-1g,h,i تبدیل مبلغ به Money، مانده، چهار رقم آخر کارت — IN_PROGRESS (نوشته شد؛ بیلد Gradle اجرا نشد)
- تاریخ/commit: 2026-12-20؛ commit ثبت نشد. هر ریزگام در سقف MICRO-STEPS ماند (یک فایل کد + یک فایل تست؛ P2-1g فایل‌های موجود را تغییر داد).
- فایل‌های تغییرکرده (`shared/feature-sms/src`):
  - **P2-1g:** `commonMain/…/SmsAmount.kt` (`RawAmount.toMoney()`، `internal moneyOrNull(value, unit)`؛ `unitOfWord` و `unitMentionedIn` از `private` به `internal` رفتند تا `SmsBalance.kt` همان‌ها را صدا بزند) + ۴ تست جدید در `SmsAmountTest.kt`.
  - **P2-1h:** `commonMain/…/SmsBalance.kt` (جدید: `extractBalance(text): Money?`) + `SmsBalanceTest.kt` (جدید، ۸ تست / ۳۱ ادعا).
  - **P2-1i:** `commonMain/…/SmsCard.kt` (جدید: `extractCardLastFour(text): String?`) + `SmsCardTest.kt` (جدید، ۱۰ تست / ۳۴ ادعا).
- رفتار قبلی → جدید:
  - `toMoney()`: ریال ×۱، تومان ×۱۰ (ضریب‌ها فقط از `MoneyUnit`)؛ واحد `UNKNOWN` ⇒ `null` (برای NEEDS_REVIEW، نه حدس)؛ سرریز Long ⇒ `null` (استثنای `Money.of` گرفته می‌شود). هرگز صفر، هرگز گرد نمی‌شود.
  - `extractBalance`: خروجی `Money?` به ریال؛ **صفرِ نوشته‌شده** (`مانده: 0 ریال`) مانده‌ی واقعی است و `Money(0)` می‌دهد، ولی «پیدا نشد/نامطمئن» همیشه `null` است. اولین الگوی منطبق تصمیم می‌گیرد و عدد خراب به الگوی بعدی نمی‌افتد. تفاوت‌های آگاهانه با قدیمی = D-45.
  - `extractCardLastFour`: فقط **چهار رقم آخر** به‌صورت چهار رقم ASCII (دقیقاً شکلی که `Account.cardLastFour` می‌پذیرد؛ یک تست همین را با ساخت `Account` می‌سنجد)؛ شماره‌ی کامل هیچ‌جا برنمی‌گردد. تفاوت‌های آگاهانه با قدیمی = D-46.
- تست‌ها: نوشته شد، **با Gradle اجرا نشد** (این محیط Gradle/kotlinc/شبکه ندارد): ۴ + ۸ + ۱۰ = ۲۲ تست جدید. به‌جای آن، **regexهای هر دو فایل Kotlin و همه‌ی ۶۵ ادعای دو فایل تست (۳۱ مانده + ۳۴ کارت) مستقیماً از متن فایل‌های `.kt` بیرون کشیده شدند** و با یک پورت جاوای ۱۵ خطی از منطق، روی موتور واقعی `java.util.regex` (همان موتور `Regex` در Kotlin/JVM) اجرا شدند: **۶۵ از ۶۵ سبز**. ۴ تست `toMoney` فقط با استدلال دستی بازبینی شدند (ضرب/سرریز همان شرط `Money.of`). همان ورودی‌ها روی regex قدیمی هم اجرا شد و **همه‌ی اختلاف‌ها** فقط همان موارد D-45/D-46 بودند. این فقط منطق regex را می‌سنجد، **نه** نحو/نوع Kotlin؛ جایگزین `./gradlew` نیست.
- مشکلات باز / ریسک: D-45 و D-46 (پایین). ریسک کامپایل: `catch (e: ArithmeticException)` بدون استفاده از `e` (هشدار بی‌خطر، مثل `FinanceCard.kt`)؛ `String.trimEnd(vararg Char)` و `takeLast` فرض شده‌اند (Kotlin استاندارد).
- شرط DONE: `./gradlew :shared:feature-sms:jvmTest` سبز و خروجی واقعی اینجا ثبت شود.
- گام بعدی: P2-1j (`extractTrackingCode`)، P2-1k (`extractDateTime` ⇒ `LocalDate?`)، P2-1l (`extractMerchant`/`extractDestination`).

## فاز ۳ — مالی (UI)

### P3-0a,b,c ماژول feature-finance — IN_PROGRESS (نوشته شد؛ بیلد نشده)
- فایل‌ها: `settings.gradle.kts` (include)، `shared/feature-finance/build.gradle.kts`، `…/src/androidMain/res/values/strings.xml`، `…/androidMain/…/ui/FinanceRtlProbe.kt`.
- رفتار: ماژول KMP با هدف `android` و `jvm` که فقط به `core-domain` (و coroutines) وابسته است؛ Compose فقط در `androidMain` و با همان BOM که `androidApp` دارد (هیچ نسخه‌ی جدیدی اضافه نشد)؛ متن فارسی فقط در `strings.xml`؛ `androidApp` عمداً دست نخورد (وصل‌کردن در P3-1g). `FinanceRtlProbe` فقط smoke است و بعد از P3-1g حذف شود.
- P3-0b (🔴): نسخه‌ی Compose از مستندات رسمی تأیید نشد (محیط شبکه نداشت)؛ BOM `2024.09.00` از پروژه‌ی قدیمی است و ممکن است قدیمی باشد. چیزی حدسی تغییر نکرد.
- ریسک‌های تأییدنشده: (۱) `androidResources { enable = true }` در پلاگین KMP-library؛ (۲) `project.dependencies.platform(libs.androidx.compose.bom)` داخل `androidMain.dependencies`؛ (۳) پلاگین `kotlin.compose` روی ماژول KMP کنار AGP 9.1.1؛ (۴) نام کلاس `R` (`com.lifeos.feature.finance.R`). اگر بیلد خطا داد **متن کامل خطا** را گزارش کن.
- شرط DONE: `./gradlew :shared:feature-finance:build` سبز و خروجی واقعی ثبت شود.

### P3-1a–e خانه‌ی مالی (state، ViewModel، سه کارت) — IN_PROGRESS (کد و تست نوشته شد؛ تست اجرا نشده)
- فایل‌ها (`feature-finance/commonMain`): `FinanceHomeState.kt`، `FinanceHomeStateBuilder.kt`، `FinanceHomeViewModel.kt`، `SafeToSpendFormula.kt`. (`core-common`): `money/MoneyFormat.kt`. (`androidMain/…/ui`): `FinanceFormat.kt`، `AccountsBalanceCard.kt`، `MonthIncomeExpenseCard.kt`، `SafeToSpendCard.kt`. تست‌ها: `FinanceHomeViewModelTest` (۱۰)، `SafeToSpendFormulaTest` (۶)، `FakeFinanceRepositories.kt`، `MoneyFormatTest` (۸).
- رفتار: `FinanceHomeState` = `Loading` / `NotEnoughData(month, accounts)` / `Ready(month, accounts, income, expense, safeToSpend)` / `Failed(error)`. ماه جاری = کل ماه جلالی‌ای که `today` در آن است (`jalaliMonthRange`). ماه بدون درآمد و هزینه ⇒ `NotEnoughData` (نه صفر) ولی موجودی حساب‌ها حفظ می‌شود. کسری Safe-to-Spend منفی می‌ماند و قرمز نشان داده می‌شود. فرمول با `toFormula()` ساخته می‌شود (منطق در commonMain، نه در Composable). ارقام را `MoneyFormat.digits` فارسی و با «٬» می‌کند؛ واحد «تومان» از resource می‌آید.
- تصمیم‌های کوچک که ADR نداشتند و **تأیید تو را می‌خواهند**: (۱) سقف بودجه‌ی Safe-to-Spend = **جمع** سقف همه‌ی بودجه‌ها (بدون بودجه ⇒ `null`)؛ (۲) حساب‌های آرشیوشده نه نمایش داده می‌شوند نه در مجموع می‌آیند؛ (۳) موجودی از **همه‌ی** تراکنش‌ها حساب می‌شود (حتی تاریخ آینده)؛ (۴) حالت چهارم `Failed` به سه حالت مصوب اضافه شد تا خطای Repository بی‌صدا بلعیده نشود؛ (۵) `FinanceHomeViewModel` کلاس ساده است نه `androidx.lifecycle.ViewModel` (نسخه‌ی کتابخانه تأیید نشده)؛ (۶) `MoneyFormat` به `core-common` رفت چون P3-2/P3-3 هم لازمش دارند.
- سرریز `Money` (`ArithmeticException`) به `Failed(Validation)` تبدیل می‌شود، نه کرش.
- تست‌ها: **اجرا نشده** (بدون Gradle/kotlinc). مقدارهای مورد انتظار با بازتولید مستقل در Python (الگوریتم `JalaliDate.fromGregorian`: ۱۴۰۵/۰۹ = ۲۰۲۶-۱۱-۲۲ تا ۲۰۲۶-۱۲-۲۱؛ حساب سناریوی اصلی؛ ۱۲ رشته‌ی `MoneyFormat`) تأیید شد؛ این **جایگزین** اجرای واقعی نیست. برای Composableها تست UI نوشته نشد و کامپایل هم نشده‌اند.
- شرط DONE: `./gradlew :shared:feature-finance:jvmTest` و `./gradlew :shared:core-common:jvmTest --tests "*MoneyFormatTest*"` سبز؛ سپس `./gradlew :shared:feature-finance:build` برای androidMain.
- گام بعدی: P3-1f (نمایش حالت «داده کافی نیست» در UI) و P3-1g (مونتاژ صفحه + بسته‌بندی در ViewModel اندروید + وصل به `androidApp`).

### P3-1f,g · P3-2a,c · P3-3c,d — IN_PROGRESS (کد و تست نوشته شد؛ تست با stub اجرا شد، بیلد واقعی نه)
- فایل‌ها: `feature-finance/androidMain/…/ui/FinanceHomeScreen.kt` (+ سه رشته در `strings.xml`)؛ `feature-finance/commonMain/…/{AddTransactionState,RecordDebtPayment}.kt`؛ تست‌ها: `AddTransactionStateTest` (۱۳)، `RecordDebtPaymentTest` (۸).
- P3-1f/g: `FinanceHomeScreen` بی‌حالت است و چهار حالت `FinanceHomeState` را نشان می‌دهد؛ `NotEnoughData` کارت توضیحی بدون هیچ مبلغی می‌دهد (نه صفر) و موجودی حساب‌ها دیده می‌شود؛ `Failed` فقط پیام ثابت فارسی + «تلاش دوباره» (متن `AppError` به کاربر نمی‌رسد). **به `androidApp` وصل نشده** (قاعده‌ی ≤۲ فایل؛ پوشش‌دهنده‌ی `lifecycle ViewModel` نسخه‌ی تأییدنشده می‌خواهد). `FinanceRtlProbe` هنوز حذف نشده تا وصل‌شدن واقعی.
- P3-2a/c: `validateAddTransaction(input, newId, unit=TOMAN)`؛ مبلغ با `Money.parse`؛ خالی ⇒ `REQUIRED`، نامعتبر/صفر/منفی/کسر ریال/سرریز ⇒ `INVALID_AMOUNT` (هرگز صفر)؛ همه‌ی خطاهای فیلدها هم‌زمان برمی‌گردند؛ فرم انتقال فقط `Transfer` می‌سازد و دو حساب باید متفاوت باشند. **تصمیم‌های کوچک که تأیید تو را می‌خواهند:** (۱) دسته‌ی واردشده برای انتقال دور ریخته می‌شود؛ (۲) واحد پیش‌فرض ورودی = تومان؛ (۳) وجود/آرشیو‌نبودن حساب انتخابی اینجا بررسی نمی‌شود (UI فقط حساب‌های فعال را نشان دهد).
- P3-3c/d: `RecordDebtPayment(debts)(debtId, text, date, paymentId)`؛ بدهی را دوباره از Repository می‌خواند (مانده‌ی فعلی، نه مقدار کهنه‌ی صفحه)؛ همان `DebtPaymentId` دوبار ⇒ یک‌بار اعمال و `Recorded`؛ بیش از مانده ⇒ `EXCEEDS_REMAINING`؛ بدهی تسویه‌شده ⇒ `ALREADY_SETTLED`. تسویه‌ی کامل = پرداخت برابر مانده (`isSettled` مشتق می‌شود، P3-3e فقط UI می‌خواهد).
- تست‌ها: بیلد Gradle **اجرا نشد** (بدون شبکه). به‌جایش فقط منطق خالص این سه فایل + تست‌هایشان با کامپایلر Kotlin 2.0.21 (نه 2.2.10) و stub برای `kotlinx.datetime.LocalDate`، `kotlin.test` و `runTest` کامپایل و اجرا شد: ۲۱ از ۲۱ سبز. `FinanceHomeScreen` (Compose) کامپایل نشده. این **جایگزین** `./gradlew` نیست.
- شرط DONE: `./gradlew :shared:feature-finance:jvmTest` و `./gradlew :shared:feature-finance:build` سبز و خروجی واقعی اینجا ثبت شود.
- گام بعدی: اجرای بیلد؛ سپس P3-2b/d (فرم و لیست تراکنش‌ها)، P3-3a/b/e و P3-4c–e (UI)، P3-5.

### P3-3a,b,e · P3-4c,e (منطق) — IN_PROGRESS (کد و تست نوشته شد؛ با stub اجرا شد، بیلد واقعی نه)
- فایل‌ها (`feature-finance/commonMain`): `DebtForm.kt` (`buildDebtList`, `validateAddDebt`)، `BudgetForm.kt` (`validateBudgetForm`)، `MonthlyReport.kt` (`buildMonthlyReport`)؛ تست: `FinanceFormsTest` (۷).
- رفتار: لیست بدهی = تسویه‌نشده‌ها اول (زودترین سررسید، بدون سررسید آخر) بعد تسویه‌شده‌ها؛ فرم بدهی و بودجه مبلغ را با `Money.parse` می‌گیرند (بد ⇒ خطا، نه صفر)؛ بودجه‌ی تکراری برای یک دسته رد می‌شود (ویرایش با همان id مجاز)؛ گزارش ماهانه فقط بازه‌ی داده‌شده، Transfer حساب نمی‌شود، دسته‌ی بودجه‌دار بدون هزینه هم با صفر دیده می‌شود، هزینه‌ی بی‌دسته ردیف جدا دارد. `buildMonthlyReport` خودش `range` می‌گیرد؛ ساخت آن با `jalaliMonthRange` کار فراخواننده است.
- تصمیم کوچک برای تأیید: «یک بودجه برای هر دسته» (تکراری ⇒ `DUPLICATE_CATEGORY`).
- UI (Composable) این گام‌ها **نوشته نشده**؛ فقط منطق/state. P3-5 (پیامک) مسدود است: `feature-sms` هنوز `ParsedSms` ندارد.
- تست: منطق با کامپایلر Kotlin 2.0.21 و stub برای `LocalDate`/`kotlin.test` کامپایل و اجرا شد: ۷ از ۷ سبز؛ `jalaliMonthRange` در این اجرا نبود. جایگزین `./gradlew` نیست.
- شرط DONE: `./gradlew :shared:feature-finance:jvmTest` سبز و خروجی واقعی ثبت شود.

### P3-2d,e,f · P3-3a · P3-4d,e (UI) — IN_PROGRESS (نوشته شد؛ Composableها کامپایل نشده)
- فایل‌ها: `commonMain/…/TransactionFilter.kt` (+ `TransactionFilterTest`، ۷ تست)؛ `androidMain/…/ui/{TransactionListScreen,DebtListScreen,BudgetReportScreen}.kt` (`BudgetReportScreen.kt` شامل `BudgetProgressCard` و `MonthlyReportScreen`)؛ ۲۰ رشته‌ی جدید در `strings.xml`.
- رفتار: `filterTransactions(list, TransactionFilter(query, category, accountId, range))`؛ جدیدترین اول؛ جستجو بدون حساسیت به حروف روی عنوان/دسته/یادداشت؛ فیلتر حساب هر دو طرف Transfer را می‌گیرد؛ بازه بسته. صفحه‌ها بی‌حالت‌اند و فقط state می‌گیرند؛ Transfer با برچسب «انتقال» نمایش داده می‌شود نه درآمد/هزینه؛ نوار پیشرفت بودجه در ۱۰۰٪ سقف می‌خورد ولی متن درصد بالای ۱۰۰ را نشان می‌دهد.
- باز: UI فیلتر دسته/حساب/بازه (فقط منطق آن هست)، ویرایش/حذف (P3-2g)، فرم‌ها (P3-2b/2c، P3-3b/3c، P3-4c)، وصل‌کردن همه به `androidApp`.
- ریسک: `LinearProgressIndicator(progress = { })` نیاز به material3 ≥ 1.2 دارد (BOM 2024.09.00 باید پوشش دهد؛ تأییدنشده).
- تست: منطق فیلتر با stub اجرا شد: ۷ از ۷ سبز. Composableها فقط نوشته شده‌اند.
- شرط DONE: `./gradlew :shared:feature-finance:build` سبز.

### P3-2b,c · P3-3b,c,d · P3-4c (فرم‌های UI) — IN_PROGRESS (نوشته شد؛ کامپایل نشده)
- فایل‌ها (`androidMain/…/ui`): `FormParts.kt` (نگاشت کد خطا ⇒ رشته‌ی فارسی، `FormField`، `ChoiceChips`)، `FinanceForms.kt` (`AddTransactionForm`، `AddDebtForm` + `AddDebtDraft`، `DebtPaymentForm`، `BudgetForm`)؛ ۱۸ رشته‌ی جدید.
- رفتار: همه بی‌حالت؛ کاربر state و خطاها را می‌دهد و بعد از `onSubmit` تابع اعتبارسنجی commonMain را صدا می‌زند؛ هیچ قانون مالی در Composable نیست. فرم انتقال دسته را مخفی می‌کند و «از/به حساب» نشان می‌دهد.
- **باز/ریسک:** (۱) انتخاب تاریخ ساخته نشد؛ فقط تاریخ جلالی نمایش داده می‌شود. (۲) `androidx.annotation.StringRes` فرض شده transitively از Compose می‌آید (تأییدنشده). (۳) `supportingText`/`FilterChip` به material3 جدید نیاز دارند (BOM 2024.09.00، تأییدنشده). (۴) هنوز هیچ‌کدام به ViewModel/ناوبری/`androidApp` وصل نیست؛ شناسه‌ی تراکنش/بدهی/پرداخت باید هنگام باز شدن فرم ساخته شود، نه در هر submit (برای idempotency).
- تست: Composable ها کامپایل/اجرا نشده‌اند؛ هر کلید `R.string.*` استفاده‌شده در `strings.xml` وجود دارد (با اسکریپت بررسی شد).
- شرط DONE: `./gradlew :shared:feature-finance:build` سبز.

### P3-2g ویرایش و حذف تراکنش — IN_PROGRESS (منطق با stub اجرا شد؛ UI کامپایل نشده)
- فایل‌ها: `commonMain/…/EditTransaction.kt` (`Transaction.toInput`, `editTransaction`, `deleteTransaction`) + `EditTransactionTest` (۶)؛ `androidMain/…/ui/{TransactionListScreen,FormParts}.kt` (کلیک ردیف ⇒ ویرایش، دکمه‌ی حذف ⇒ `ConfirmDeleteDialog`)؛ ۴ رشته.
- رفتار: ویرایش با همان قوانین افزودن اعتبارسنجی می‌شود و `id`، `source` و `idempotencyKey` اصلی حفظ می‌شود (تراکنش SMS با ویرایش دوباره‌وارد‌شدنی نمی‌شود). حذف بدون `confirmed = true` هیچ‌کاری نمی‌کند. مبلغی که مضرب کامل تومان نیست در فرم خالی پر می‌شود (گرد نشده نمایش داده نمی‌شود).
- تست: ۶ از ۶ سبز با stub (Kotlin 2.0.21). Composableها کامپایل نشده.
- **وصل‌کردن به `androidApp` (P3-1g) هنوز BLOCKED:** ساخت `AppDatabase` و پیاده‌سازی Room 3 برای `TransactionRunner` در DI وصل نشده (API دقیق تأیید نشده، حدس زده نشد؛ P1-5d,e). تا اولین بیلد سبز و تأیید این API، `MainActivity` عمداً دست نخورد.
- شرط DONE: `./gradlew :shared:feature-finance:jvmTest` و `build` سبز.

### P3-2f UI فیلتر — IN_PROGRESS (نوشته شد؛ کامپایل نشده)
- `androidMain/…/ui/TransactionFilterBar.kt`: چیپ‌های «این ماه» / حساب / دسته؛ لمس چیپ انتخاب‌شده آن محدودیت را برمی‌دارد. بی‌حالت؛ منطق در `filterTransactions` (تست‌شده). بازه‌ی «این ماه» را فراخواننده با `jalaliMonthRange` می‌دهد. انتخاب بازه‌ی دلخواه و انتخاب‌گر تاریخ ساخته نشد.

## فاز ۴ — کار، هدف، یادآور

> وضعیت کلی: همه‌ی ریزگام‌ها به‌جز P4-3g نوشته شده‌اند، ولی **هیچ‌کدام کامپایل یا اجرا نشده** (در محیط نوشتن نه Gradle بود نه کامپایلر Kotlin). پس هیچ تسکی `DONE` نیست. گیت فاز ۴ (`./gradlew build allTests`) اجرا نشده. مصالحه‌ها و کارهای معوق فقط در «تصمیم‌های باز» (D-13 تا D-19) ثبت‌اند.
> دستور تأیید یکجا: `./gradlew :shared:core-common:jvmTest :shared:core-domain:jvmTest :shared:feature-tasks:build :androidApp:assembleDebug`

### P4-1 تسک، تاپیک (لیست، فرم، صفحه‌ی تاپیک) — IN_PROGRESS
- تاریخ/commit: commit ثبت نشد.
- فایل‌ها (ماژول جدید `:shared:feature-tasks`، در `settings.gradle.kts` اضافه شد):
  - `TaskList.kt` + `ui/TaskListScreen.kt` (P4-1d): فیلتر تاپیک/وضعیت/جستجو؛ ترتیب: باز قبل از بسته، عقب‌افتاده اول، اولویت، سررسید، عنوان.
  - `TaskForm.kt` + `ui/TaskFormScreen.kt` (P4-1e): اعتبارسنجی عنوان/زیرکار؛ ویرایش `status` و `completedOn` را نگه می‌دارد.
  - `TaskFormPickers.kt` (D-14، P4-4a): `topicOptions`، `debtOptions` (فقط بدهی تسویه‌نشده یا انتخاب‌شده)، `parseDueDate` روی `CalendarDateEngine`.
  - `TopicPage.kt` + `ui/TopicPageScreen.kt` (P4-1f): آمار فقط از `topicDashboardStats`؛ بدون تسک ⇒ «کاری ثبت نشده» نه ۰٪؛ لغوشده در لیست هست ولی شمرده نمی‌شود.
  - P4-1c: کد جدید لازم نبود (`getByTopic` و تستش از قبل بودند).
- رفتار قبلی → جدید: UI/منطق تسک وجود نداشت → منطق خالص تست‌دار + Composable بی‌حالت. به ناوبری/ViewModel/`androidApp` وصل نیست.
- تست‌ها: نوشته شد، **اجرا نشد**: `TaskListTest` ۵، `TaskFormTest` ۶، `TaskFormPickersTest` ۷، `TopicPageTest` ۵ (در گزارش‌های قبلی ۸ نوشته بودم؛ شمارش درست ۷ است).
- باز/ریسک: امضای `TaskFormScreen` پارامتر جدید دارد؛ انتخابگر تقویم گرافیکی نیست (D-14)؛ `supportingText`/`FilterChip` به material3 جدید نیاز دارند (تأییدنشده)؛ `androidResources { enable = true }` تأییدنشده (کپی از feature-finance).
- گام بعدی: وصل‌کردن به ViewModel/ناوبری بعد از اولین بیلد سبز.

### P4-2 عادت — IN_PROGRESS
- فایل‌ها: `feature-tasks/…/HabitList.kt` + `ui/HabitListScreen.kt` (P4-2d)؛ `core-common/…/CalendarDateEngine.today(epochMillis, zone = Asia/Tehran)` (P4-2c). P4-2a/b (`currentStreak` و تستش) از قبل بودند.
- رفتار: رشته و «امروز انجام شد» مشتق می‌شوند؛ بایگانی‌شده مخفی؛ انجام‌نشده‌ی امروز اول؛ `toggleTodayAction` ⇒ Add/Remove. مرز روز: ۲۳:۵۹:۵۹ تهران ⇒ روز قبل، ۰۰:۰۰:۰۰ ⇒ روز بعد.
- تست‌ها: **اجرا نشد**: `HabitListTest` ۵، `TodayBoundaryTest` ۴.
- باز/ریسک: عادتِ با `startDate` آینده نشان داده می‌شود (D-18). هیچ ViewModel هنوز `today(...)` را صدا نمی‌زند (D-19؛ نسخه‌ی قبلی D-19 اشتباه بود و اصلاح شد).
- گام بعدی: ViewModel عادت با `Clock` تزریقی.

### P4-3 یادآور (زمان‌بند، اعلان، Snooze، لغو، ریبوت) — IN_PROGRESS
- فایل‌ها (دامنه، `core-domain/…/reminder/`): `ReminderScheduler.kt` (P4-3a، مستقل کامپایل شد)، `ReminderTrigger.kt` (`effectiveTriggerAtEpochMillis`)، `ReminderSnooze.kt` (`snooze`)، `SnoozeReminder.kt` (use case: بارگذاری ⇒ snooze ⇒ **ذخیره** ⇒ schedule)، `RescheduleReminders.kt` (P4-3f)، `task/TaskCompletion.kt` (P4-3e: تکمیل تسک + لغو آلارم‌ها؛ اول خواندن یادآورها، بعد ذخیره‌ی تسک، بعد لغو؛ یادآور با `completedAt` و بدون snooze ذخیره می‌شود).
- فایل‌ها (اندروید، فعلاً در `androidApp/…/reminder/` ← D-17): `AlarmManagerReminderScheduler.kt` (P4-3b)، `ReminderReceiver.kt` (P4-3c، ۵۶ خط؛ اعلان فقط با `title`، بدون مبلغ/لاگ)؛ مانیفست: `POST_NOTIFICATIONS` + receiver غیر‌export؛ رشته‌ی `reminder_channel_name`. `core-domain/build.gradle.kts`: افزودن `coroutines-test`.
- تست‌ها: **اجرا نشد**: `TaskCompletionTest` ۷، `ReminderTriggerTest` ۴، `ReminderSnoozeTest` ۴، `SnoozeReminderTest` ۴، `RescheduleRemindersTest` ۳. کلاس‌های Fake در `TaskCompletionTest` از `private` به `internal` تغییر کرد.
- باز/ریسک: آلارم غیردقیق (D-13)؛ دکمه‌ی Snooze روی اعلان، `BootReceiver`، تکمیل/تکرار یادآور پس از اعلان و درخواست مجوز اعلان منتظر DI (D-15)؛ کد اندروید در ماژول غیرمعماری (D-17)؛ `androidx.core` فرض‌شده از `libs.androidx.core.ktx`؛ P4-3g (تست روی گوشی) `BLOCKED_DEVICE`.
- گام بعدی: وصل‌شدن `AppDatabase`/DI (P3-1g)، بعد `BootReceiver` و دکمه‌ی Snooze.

### P4-4 لینک تسک به بدهی — IN_PROGRESS
- P4-4a: `linkedDebtId` در `TaskFormInput` + دراپ‌داون بدهی در `TaskFormScreen` (فقط اشاره‌گر؛ هیچ پرداختی نمی‌سازد).
- P4-4b: `core-domain/…/task/TaskDebtLinkTest` (۱، **اجرا نشد**). محدودیت: `TaskCompletion` به `DebtRepository` وصل نیست، پس این تست فقط نگهبان است (D-16).
- گام بعدی: وقتی منطق بین تسک و بدهی ساخته شد، `DebtRepository` را به `TaskCompletion` تزریق و تست را روی آن اجرا کن.

## فاز ۵ — داشبورد، vault، تثبیت

> وضعیت کلی: P5-1a تا P5-1i و P5-2a تا P5-2c و P5-2e (بخش‌های کد: فرم، احراز هویت، FLAG_SECURE، تایمر) و P5-2f تا P5-2o نوشته شده‌اند و **هیچ‌کدام کامپایل یا اجرا نشده‌اند** (در این محیط نه Gradle هست نه کامپایلر Kotlin، و شبکه خاموش است). پس هیچ تسکی `DONE` نیست. باقی‌مانده: **وصل‌کردن صفحه‌های vault به `androidApp`** (ViewModel/DI/ناوبری + `ActivityResultBridge` + `checkAutoLock` در `onResume`؛ منتظر D-15)، UI داشبورد (Compose)، P5-2d (دستگاه)، P5-3 (R8/امضا/نصب)، P5-4 (انسان) و P5-5 (انسان). مصالحه‌ها در «تصمیم‌های باز» (D-20 و D-34 بسته شدند؛ D-21 تا D-33 و D-35 تا D-38 باز).

### P5-1a–e داشبورد: state و چهار کارت (منطق خالص) — IN_PROGRESS (نوشته شد؛ کامپایل/اجرا نشد)
- ماژول جدید `:shared:feature-dashboard` (در `settings.gradle.kts` اضافه شد؛ فقط به `core-domain` وابسته است، به هیچ `feature-*` دیگر نه؛ بدون Compose و بدون `androidResources`، چون هنوز UI ندارد). ماژول‌سازی خودش بیرون از قانون «حداکثر ۲ فایل» بود و در همین گام P5-1a آمد.
- **P5-1a:** `DashboardState.kt`: `CardState` (`NoData` / `Ready` / `Failed`)، `DashboardCardId`، `DashboardCard` (sealed)، `DashboardState` (شناسه‌ی تکراری کارت ⇒ خطا) + `DashboardStateTest` (۴). «داده نیست» با صفرِ واقعی یکی نیست.
- **P5-1b:** `FinanceCard.kt` (`buildFinanceCard`): جمع موجودی حساب‌های غیربایگانی‌شده + Safe-to-Spend ماه جلالی جاری؛ بدون حساب ⇒ `NoData`؛ ماه بدون درآمد/هزینه ⇒ موجودی هست و `safeToSpend == null` (نه صفر) + `FinanceCardTest` (۴).
- **P5-1c:** `TasksTodayCard.kt`: `dueToday`/`overdue` فقط تسک‌های باز، `completedToday` از `completedOn`؛ لغوشده نادیده؛ بدون تسک ⇒ `NoData`؛ تسک هست ولی چیزی سررسید ندارد ⇒ صفر واقعی + `TasksTodayCardTest` (۴).
- **P5-1d:** `HabitsCard.kt`: عادت فعال = بایگانی‌نشده و `startDate <= today`؛ `doneToday` و بهترین رشته‌ی جاری با `currentStreak`؛ بدون عادت فعال ⇒ `NoData` + `HabitsCardTest` (۴).
- **P5-1e:** `DebtCard.kt`: نزدیک‌ترین بدهیِ من (`OWED_BY_ME`)، تسویه‌نشده و دارای سررسید؛ مانده از پرداخت‌ها مشتق می‌شود؛ عقب‌افتاده (سررسید < امروز) اول می‌آید؛ مساوی بودن تاریخ با شناسه شکسته می‌شود + `DebtCardTest` (۵).
- تست‌ها: نوشته شد، **اجرا نشد**: ۴ + ۴ + ۴ + ۴ + ۵ = ۲۱.
- باز/ریسک: (۱) `DashboardState.init` شناسه‌ی تکراری را رد می‌کند ولی هنوز تستی ندارد (نیاز به دو کارت هم‌شناسه دارد؛ در P5-1f تست می‌شود). (۲) تست‌ها فقط با تحلیل ایستا بازبینی شدند؛ تخمین‌های مبلغ (مثلاً Safe-to-Spend = ۳٬۰۰۰ تومان) دستی محاسبه شده‌اند. (۳) به ViewModel/ناوبری/`androidApp` وصل نیست و UI کارت‌ها ساخته نشده.
- شرط DONE: `./gradlew :shared:feature-dashboard:jvmTest` سبز.
- گام بعدی: ادامه در بخش بعد (P5-1f/g).

### P5-1f,g مخفی/نمایش کارت و لینک کارت‌ها — IN_PROGRESS (نوشته شد؛ کامپایل/اجرا نشد)
- **P5-1f:** `CardVisibility.kt`: `DashboardState.withoutHidden`، `Set.toggled`، واسط `CardVisibilityStore` (load/save) و `ToggleCardVisibility` (بارگذاری ⇒ برعکس‌کردن ⇒ ذخیره؛ اگر بارگذاری شکست بخورد چیزی ذخیره نمی‌شود) + `CardVisibilityTest` (۶، از جمله تست نگهبانِ شناسه‌ی تکراری که در P5-1a جا مانده بود). به `build.gradle.kts` ماژول `coroutines-test` اضافه شد.
- **P5-1g:** `CardDestination.kt`: `DashboardDestination` (`FINANCE_HOME`، `TASKS`، `HABITS`، `DEBTS`) و `DashboardCard.destination`؛ فقط نام، بدون ناوبری واقعی + `CardDestinationTest` (۳). لینک به وضعیت کارت (خالی/خطا) وابسته نیست.
- باز/ریسک: ذخیره‌ی واقعی انتخاب کاربر وجود ندارد، فقط واسطش (D-23)؛ ناوبری هنوز نیست (D-15).
- شرط DONE: `./gradlew :shared:feature-dashboard:jvmTest` سبز.

### P5-2a,b,c vault: Cipher، Keystore، مدل و جدول رمزشده — IN_PROGRESS (نوشته شد؛ کامپایل/اجرا نشد)
- **P5-2a:** ماژول جدید `:shared:feature-vault` (در `settings.gradle.kts`): `VaultCipher` (`encrypt/decrypt(text, purpose)` ⇒ `AppResult`)، `VaultRecordFormat.PREFIX` (`vault:v1:`) + `VaultCipherContractTest` (کلاس انتزاعی «قرارداد» با ۷ تست: رفت‌وبرگشت، نبودن متن ساده، تفاوت دو رمزنگاری یک متن، `purpose` اشتباه، متن بدون پیشوند، دست‌خوردگی، نبودن متن ساده در پیام خطا) + `FakeVaultCipher` (ناامن؛ فقط برای تست) که قرارداد را روی JVM می‌گذراند.
- **P5-2b:** `androidMain/AndroidKeystoreVaultCipher.kt`: AES-256-GCM با کلید غیرقابل‌استخراج Keystore (الگوی `VaultCrypto.kt` قدیمی)؛ رکورد = پیشوند + Base64(IV ۱۲ بایت + متن رمزشده + تگ ۱۶ بایت)؛ `purpose` داده‌ی همراه GCM؛ نبودِ کلید هنگام رمزگشایی ⇒ `NotFound` (کلید جدید نمی‌سازد)؛ پیام خطاها ثابت‌اند. نام alias جدید است (`life_os_vault_v2`) تا با کلید اپ قدیمی قاطی نشود. **این گام 🔴/🟡 بود (رمزنگاری)؛ بدون کامپایلر، بدون دستگاه و بدون مرور انسانی نوشته شد.**
- **P5-2c:** `core-domain/…/model/VaultNote.kt` (مدل متن‌ساده فقط در حافظه) + `VaultNoteTest` (۴)؛ `core-data`: `VaultNoteEntity` (فقط ستون‌های رمزشده)، `VaultNoteDao`، `AppDatabase` نسخه‌ی **۲** با `vaultNoteDao()`، `migration/Migrations.kt` (`MIGRATION_1_2` + SQL) + `VaultNoteDaoTest` (۲) + `VaultMigrationSqlTest` (۱). **این گام از سقف «حداکثر ۲ فایل» بیشتر شد** (۸ فایل جدید/تغییریافته)، چون مدل، جدول و migration به‌هم وابسته‌اند.
- تست‌ها: نوشته شد، **اجرا نشد**: ۶ + ۳ + ۷ + ۴ + ۲ + ۱ = ۲۳.
- باز/ریسک: مدل‌به‌Entity (رمزنگاری با `VaultCipher`) و `VaultRepository` ساخته نشد؛ UI قفل (P5-2e) هنوز نیست. `MIGRATION_1_2` روی هیچ builder ثبت نشده، چون builder تولیدی نیست (D-15). `Migration` و `androidx.sqlite` در Room 3 تأییدنشده‌اند.
- شرط DONE: `./gradlew :shared:feature-vault:jvmTest :shared:core-domain:jvmTest :shared:core-data:jvmTest` سبز؛ و P5-2d روی دستگاه.
- گام بعدی: P5-2d (قرارداد روی دستگاه، `BLOCKED_DEVICE`)، سپس P5-2e.

### P5-1h,i منطق «ماه جاری و سقف بودجه» یک‌جا شد (بستن D-20) — IN_PROGRESS (نوشته شد؛ کامپایل/اجرا نشد)
- فایل‌ها: `core-domain/…/finance/CurrentMonth.kt` (`currentJalaliMonth(today)`, `monthlyBudgetCap(budgets)`) + `CurrentMonthTest` (۵)؛ `feature-dashboard/…/FinanceCard.kt` و `feature-finance/…/FinanceHomeStateBuilder.kt` حالا همین دو تابع را صدا می‌زنند (نسخه‌ی کپی‌شده حذف شد).
- رفتار: **تغییری در خروجی نیست** (بازآرایی)؛ `FinanceCardTest` و `FinanceHomeViewModelTest` موجود همان انتظارها را دارند و دست نخوردند. `ArithmeticException` سرریز همچنان داخل `try` هر دو گرفته می‌شود.
- تست‌ها: **اجرا نشد**: ۵ جدید. شرط DONE: `./gradlew :shared:core-domain:jvmTest :shared:feature-dashboard:jvmTest :shared:feature-finance:jvmTest` سبز.

### P5-2f…m vault: پورت، ریپازیتوری، قفل، احراز هویت، state، فرم، کنترلر — IN_PROGRESS (نوشته شد؛ کامپایل/اجرا نشد)
- تصمیم معماری (نیازمند تأیید تو): `docs/ADR/ADR-007-vault-architecture.md` = D-29.
- **P5-2f** `core-domain/…/repository/{VaultNoteRepository,EncryptedVaultStore}.kt`: دو واسط + `EncryptedVaultRecord`.
- **P5-2g** `core-data/…/repository/RoomEncryptedVaultStore.kt` + `RoomEncryptedVaultStoreTest` (۷، شامل `FakeVaultNoteDao`): ردیف خراب ⇒ `Storage`؛ پیام خطا محتوای ردیف را ندارد.
- **P5-2h** `feature-vault/…/VaultNoteRepositoryImpl.kt` + `VaultNoteRepositoryImplTest` (۱۰): store هرگز متن ساده نمی‌بیند؛ ستون‌های جابه‌جاشده/بدون پیشوند/قانون‌شکن ⇒ `Storage` ثابت؛ شکست رمزنگاری ⇒ چیزی ذخیره نمی‌شود. `build.gradle.kts` ماژول: `coroutines-core` (api) و `coroutines-test` (تست) اضافه شد.
- **P5-2i** `VaultLock.kt` + `VaultLockTest` (۸): `Locked`/`Unlocked(lastActive)`، `VaultLockPolicy` بدون مقدار پیش‌فرض؛ دقیقاً در timeout و با ساعتِ برگشته ⇒ بسته؛ فعالیت قفل را باز نمی‌کند.
- **P5-2j** `DeviceAuth.kt` + `UnlockVaultTest` (۴): فقط `Success` صریح باز می‌کند؛ استثنا ⇒ `FAILED`؛ `CancellationException` بلعیده نمی‌شود؛ ساعت بعد از احراز هویت خوانده می‌شود.
- **P5-2k** `VaultUiState.kt` + `VaultUiStateTest` (۵): قفل اول سنجیده می‌شود؛ بسته ⇒ داده‌ی یادداشت کامل نادیده؛ لیست فقط عنوان.
- **P5-2l** `VaultNoteForm.kt` + `VaultNoteFormTest` (۶): عنوان trim و غیرخالی؛ متن دست‌نخورده؛ ویرایش `id`/`createdAt` را نگه می‌دارد و `updatedAt = max(now, قبلی)`.
- **P5-2m** `VaultController.kt` + `VaultControllerTest` (۱۳): `unlock / lockNow / checkAutoLock / onActivity / refresh / open / save / delete`؛ هر عملیات اول نشست را می‌سنجد و بعد از خواندن دوباره؛ قفل‌شدن `state` را از عنوان‌ها پاک می‌کند.
- تست‌ها: نوشته شد، **اجرا نشد**: ۷ + ۱۰ + ۸ + ۴ + ۵ + ۶ + ۱۳ = ۵۳ (به‌اضافه‌ی ۵ تست P5-1h = ۵۸ تست جدید در این دور). منطق قفل و کنترلر با بازتولید جداگانه در Python (همان توالی و همان سناریوها) بازبینی شد؛ این فقط منطق را می‌سنجد، **نه** نحو/نوع Kotlin، و جایگزین `./gradlew` نیست.
- **نوشته نشد (P5-2e هنوز کامل نیست):** صفحه‌ی فرم یادداشت (قفل و لیست در P5-2n/o آمد)، پیاده‌سازی اندروید `DeviceAuthenticator`، وصل‌کردن به `androidApp`/DI، `FLAG_SECURE`. دلیل: `androidx.biometric` نسخه‌ی تأییدشده ندارد و DI/`AppDatabase` هنوز وصل نیست (D-15).
- شرط DONE: `./gradlew :shared:feature-vault:jvmTest :shared:core-domain:jvmTest :shared:core-data:jvmTest` سبز و خروجی واقعی اینجا ثبت شود.
- گام بعدی: اجرای بیلد؛ سپس P5-2e (Compose + احراز هویت اندروید) و P5-2d روی دستگاه.

### P5-2n,o vault: صفحه‌ی قفل و صفحه‌ی لیست (Compose) — IN_PROGRESS (نوشته شد؛ کامپایل نشد)
- فایل‌ها (`feature-vault/androidMain`): `ui/VaultLockedScreen.kt`، `ui/VaultListScreen.kt`، `res/values/strings.xml` (۱۲ رشته‌ی فارسی)؛ `build.gradle.kts` ماژول: پلاگین `kotlin.compose`، `androidResources { enable = true }`، وابستگی‌های Compose در `androidMain` (کپی از `feature-finance`، **هیچ نسخه‌ی جدیدی اضافه نشد**). از سقف «حداکثر ۲ فایل» بیشتر شد (۴ فایل) چون ماژول تا اینجا Compose نداشت.
- رفتار: هر دو صفحه بی‌حالت‌اند و فقط `VaultUiState` می‌گیرند. `Locked` فقط `VaultLockedScreen` را نشان می‌دهد (بدون عنوان، تعداد یا داده)؛ دلیل آخرین رد احراز هویت (`UnlockDenial`) با یک جمله‌ی ثابت فارسی؛ هیچ متنی از authenticator نمایش داده نمی‌شود. لیست فقط عنوان و تاریخ آخرین ویرایش (جلالی، منطقه‌ی تهران) را نشان می‌دهد، نه متن یادداشت. `Failed` فقط پیام ثابت + «تلاش دوباره» + «قفل کردن»؛ متن `AppError` نمایش داده نمی‌شود. دکمه‌ی «یادداشت جدید» در `Failed` نیست.
- تست: برای Composableها نوشته نشد و کامپایل هم نشده‌اند. هر کلید `R.string.*` استفاده‌شده در `strings.xml` هست و کلید بی‌استفاده‌ای نیست (با اسکریپت بررسی شد)؛ پرانتز/آکولاد متوازن است.
- ریسک‌های تأییدنشده: (۱) `androidResources { enable = true }` و `kotlin.compose` روی ماژول KMP کنار AGP 9.1.1 (همان ریسک P3-0b)؛ (۲) `Card(onClick = …)` به material3 جدید نیاز دارد (BOM 2024.09.00 تأییدنشده)؛ (۳) `CalendarDateEngine.todayJalali(DEFAULT_ZONE, epoch)` از `core-common` و نوع `TimeZone` به‌صورت transitive از `api` دیده می‌شود (تأییدنشده).
- باز: صفحه‌ی فرم یادداشت (عنوان/متن + خطای `TITLE_REQUIRED`)، `DeviceAuthenticator` اندروید، `FLAG_SECURE`، تایمر `checkAutoLock`، وصل به `androidApp` (D-32، D-35).
- شرط DONE: `./gradlew :shared:feature-vault:build` سبز.

### P5-2e (بخش‌های کد) + بستن D-34 — IN_PROGRESS (نوشته شد؛ کامپایل/اجرا نشد)
- تاریخ/commit: 2026-12-20؛ commit ثبت نشد. از سقف «حداکثر ۲ فایل» بیشتر شد چون پنج ریزگام به‌هم مربوط‌اند (هر کدام جدا در MICRO-STEPS آمده).
- فایل‌های تغییرکرده (`feature-vault`):
  - **فرم یادداشت:** `androidMain/…/ui/VaultNoteFormScreen.kt` (جدید) + ۱۱ رشته‌ی فارسی در `strings.xml`.
  - **احراز هویت اندروید (D-32):** `commonMain/…/CredentialDeviceAuthenticator.kt` (منطق، جدید) + `CredentialDeviceAuthenticatorTest.kt` (۶)؛ `androidMain/…/KeyguardDeviceAuthenticator.kt` (پوسته‌ی نازک با `KeyguardManager` و واسط `ActivityResultBridge`، جدید).
  - **FLAG_SECURE:** `androidMain/…/ui/SecureWindow.kt` (جدید)؛ `VaultListScreen.kt` و فرم خودشان آن را صدا می‌زنند.
  - **تایمر قفل خودکار (D-35):** `VaultController.millisUntilLock()` + یک تست در `VaultControllerTest`؛ `androidMain/…/ui/VaultAutoLock.kt` (`VaultAutoLockEffect`، `Modifier.reportVaultActivity`، جدید)؛ `VaultListScreen` پارامتر `onActivity` (پیش‌فرض خالی) گرفت.
  - **D-34:** `VaultNoteRepositoryImpl.kt` (`VaultPurpose.title(id)` / `body(id)` به‌جای ثابت‌های ثابت) + یک تست جدید و اصلاح یک تست قدیمی در `VaultNoteRepositoryImplTest.kt`؛ کامنت `VaultNoteEntity.kt`.
- رفتار قبلی → جدید:
  - فرم: عنوان (الزامی) و متن، ذخیره/انصراف؛ حذف فقط با تأیید و با جمله‌ی ثابت (بدون عنوان/متن یادداشت، چون Dialog پنجره‌ی جدا و بدون FLAG_SECURE است). بی‌حالت؛ هر کلید `onActivity` را صدا می‌زند چون تایپ رویداد لمسی نیست. خطا فقط جمله‌ی ثابت فارسی.
  - احراز هویت: فقط `true` صریح از صفحه‌ی سیستم ⇒ `Success`؛ بدون قفل صفحه ⇒ `NO_DEVICE_LOCK` و صفحه‌ی سیستم اصلاً باز نمی‌شود؛ انصراف ⇒ `CANCELLED`؛ استثنا ⇒ `FAILED` (از طریق `UnlockVault`). `androidx.biometric` اضافه نشد، پس نسخه‌ای حدس زده نشد.
  - FLAG_SECURE: شمارنده‌ای است تا جابه‌جایی لیست ⇄ فرم پرچم را میانه‌ی راه برنندارد.
  - تایمر: دقیقاً تا انقضا می‌خوابد، `checkAutoLock` را صدا می‌زند و اگر نشست زنده بود دوباره با باقی‌مانده‌ی جدید می‌خوابد؛ `millisUntilLock` فقط می‌خواند (نه قفل می‌کند نه نشست را تمدید).
  - D-34: کپی‌کردن ستون‌های رمزشده‌ی یادداشت A زیر شناسه‌ی B دیگر رمزگشایی نمی‌شود (`Storage` ثابت).
- تست‌ها: نوشته شد، **اجرا نشد** (بدون Gradle/kotlinc): ۶ + ۱ + ۱ = ۸ تست جدید. فقط بررسی ایستا انجام شد: همه‌ی ۲۳ کلید `R.string.*` در `strings.xml` هست و کلید بی‌استفاده‌ای نیست، XML معتبر است، پرانتز/آکولاد همه‌ی فایل‌ها متوازن است، هر فایل < ۴۰۰ خط، در `commonMain` هیچ `java.*`/`android.*` نیست. این **نحو و نوع Kotlin را نمی‌سنجد** و جایگزین `./gradlew` نیست. Composableها و پوسته‌ی اندروید کامپایل نشده‌اند.
- مشکلات باز / ریسک:
  - هیچ‌کدام از این‌ها به `androidApp` وصل نیست (D-15). کار وصل‌شدن: ساخت `VaultController` با `policy` (D-31)، پیاده‌کردن `ActivityResultBridge` در Activity، دور‌انداختن پیش‌نویس فرم وقتی state به `Locked` رفت، و صدا زدن `checkAutoLock()` در `onResume` (D-36).
  - D-34 اگر نسخه‌ی تست قبلی جایی یادداشت ذخیره کرده باشد، آن یادداشت‌ها دیگر خوانده نمی‌شوند (purpose عوض شد)؛ تا امروز هیچ یادداشت واقعی‌ای وجود ندارد.
  - API‌های تأییدنشده: `KeyguardManager.createConfirmDeviceCredentialIntent`/`isDeviceSecure` و رفتارشان روی دستگاه (D-38)، `pointerInput`/`PointerEventPass.Initial`، `supportingText`/`minLines` با BOM 2024.09.00.
  - بالاتر از همه: **کیبورد** (D-37) و **تایمر روی خواب گوشی** (D-36).
- شرط DONE: `./gradlew :shared:feature-vault:jvmTest` و `./gradlew :shared:feature-vault:build` سبز و خروجی واقعی اینجا ثبت شود؛ سپس P5-2d روی دستگاه.
- گام بعدی: اجرای بیلد؛ سپس وصل‌کردن به `androidApp` پس از DI (P3-1g).

## ریپوی قدیمی
- `legacy/ap-main/` نگه‌داری می‌شود (فقط‌خواندنی، ADR-002). ریسک: مبالغ قدیمی **تومان** بودند، جدید **ریال**؛ هنگام پورت تست‌های SMS/مالی مقدارها را صریحاً ×۱۰ کن.

## تصمیم‌های باز
- D-07: `applicationId` نهایی (فعلاً `com.lifeos.app` موقت).
- D-13: دقت آلارم یادآورها. فعلاً **غیردقیق** (`setAndAllowWhileIdle`، بدون مجوز؛ ممکن است چند دقیقه دیر برسد). اگر دقیق لازم شد: `setExactAndAllowWhileIdle` + مجوز `SCHEDULE_EXACT_ALARM` (اندروید ۱۲+، با بررسی `canScheduleExactAlarms()` و هدایت کاربر به تنظیمات) فقط در `AlarmManagerReminderScheduler.schedule`؛ بقیه‌ی کد تغییر نمی‌کند. قبل از P5-5 تصمیم بگیر.
- D-14 (**نوشته شد، اجرا نشده**): انتخابگرهای فرم تسک. تاریخ سررسید با متن جلالی (`parseDueDate` روی `CalendarDateEngine`)، دراپ‌داون تاپیک و بدهی (`topicOptions`/`debtOptions`) در `TaskFormScreen` اضافه شد. **باز می‌ماند:** (۱) انتخابگر تقویم گرافیکی ساخته نشد؛ فقط متن (`۱۴۰۵/۰۹/۲۸` یا امروز/فردا). (۲) `parseTaskDate` موجود پسوند نامعتبر بعد از تاریخ را قبول می‌کند (مثلاً `1405/09/28x`)؛ تغییرش در `core-common` تصمیم جدا. **راه اصلاح:** ویجت تقویم + سخت‌گیری regex. **کجا:** `TaskFormScreen.kt`، `CalendarDateEngine.parseStrict`. **مهلت:** قبل از وصل‌شدن فرم به ناوبری.
- D-15: سه کار منتظر DI/دیتابیس (BLOCKED با P3-1g): دکمه‌ی Snooze روی اعلان، `BootReceiver` (P4-3f)، و تکمیل/تکرار یادآور بعد از نمایش اعلان. همچنین درخواست مجوز اعلان اندروید ۱۳+ در UI نیست (بدون آن اعلان نمایش داده نمی‌شود). **وضعیت فعلی:** منطق دامنه و تست‌ها هست (از جمله `SnoozeReminder` برای دکمه‌ی Snooze)، سیم‌کشی اندروید نیست. **راه اصلاح:** بعد از وصل‌شدن `AppDatabase`/DI در `androidApp`. **کجا:** `androidApp/…/reminder/`، مانیفست. **مهلت:** قبل از P4-3g (تست روی گوشی).
- D-16: تست P4-4b فقط نگهبان است (`TaskCompletion` به `DebtRepository` وصل نیست). **راه اصلاح:** هر وقت منطقی بین تسک و بدهی ساخته شد، `DebtRepository` را به `TaskCompletion` تزریق کن و تست را روی آن اجرا کن. **کجا:** `TaskDebtLinkTest.kt`. **مهلت:** همان لحظه‌ی ساخت آن منطق.
- D-17: محل کد اندروید یادآور. ROADMAP (جدول نگاشت) `notification/*` را در `feature-tasks` (androidMain) می‌خواهد، ولی `AlarmManagerReminderScheduler` و `ReminderReceiver` فعلاً در `androidApp/…/reminder/` هستند. **وضعیت فعلی:** کار می‌کند ولی با معماری هدف نمی‌خواند (بقیه‌ی feature-* در ماژول خودشان‌اند). **راه اصلاح:** انتقال دو فایل (و ورودی مانیفست) به `feature-tasks/androidMain`. **کجا:** فقط جابه‌جایی فایل/پکیج + مانیفست؛ منطق تغییر نمی‌کند. **مهلت:** قبل از گیت فاز ۴.
- D-18: عادتی که `startDate`اش در آینده است همچنان در لیست عادت‌ها نشان داده می‌شود (حدس نزدم که مخفی شود). **راه اصلاح:** فیلتر `startDate <= today` در `buildHabitList` + تست. **کجا:** `HabitList.kt`. **مهلت:** با تصمیم UX عادت.
- D-19 (**اصلاح‌شده**): در گزارش قبلی نوشتم «ساخت امروز با منطقه‌ی تهران هیچ‌جا نیست»؛ این **اشتباه** بود: `CalendarDateEngine.todayJalali` و تست مرز از قبل در core-common بودند. P4-2c حالا `CalendarDateEngine.today(epochMillis, zone = Asia/Tehran)` + `TodayBoundaryTest` (۲۳:۵۹:۵۹ ⇒ روز قبل، ۰۰:۰۰:۰۰ ⇒ روز بعد) دارد. **باز می‌ماند:** هیچ ViewModel/Screen هنوز این تابع را صدا نمی‌زند (`today` را فراخواننده می‌سازد). **راه اصلاح:** هنگام ساخت ViewModelهای تسک/عادت همین `today(...)` با `Clock` تزریقی استفاده شود. **مهلت:** وصل‌شدن UI.
- D-20 (**بسته شد در P5-1i، اجرا نشده**): منطق «ماه جلالی جاری + سقف بودجه» حالا فقط در `core-domain/finance/CurrentMonth.kt` است و کارت داشبورد و خانه‌ی مالی هر دو آن را صدا می‌زنند. **باقی:** تست‌ها اجرا نشده‌اند؛ با اولین بیلد سبز این مورد قطعاً بسته است.
- D-21: کارت عادت‌ها، عادتِ با `startDate` آینده را نمی‌شمارد، ولی لیست عادت‌ها هنوز نشانش می‌دهد (D-18 تصمیم‌نشده). **وضعیت فعلی:** دو صفحه عددهای ناهماهنگ می‌دهند. **راه اصلاح:** هر تصمیمی برای D-18 گرفته شد، هر دو را یکی کن. **کجا:** `HabitsCard.kt`، `HabitList.kt`. **مهلت:** همراه تصمیم UX عادت.
- D-22: کارت بدهی فقط بدهی‌های دارای سررسید را نشان می‌دهد؛ بدهیِ تسویه‌نشده‌ی بدون سررسید و طلب‌ها (`OWED_TO_ME`) در کارت نیستند. **وضعیت فعلی:** اگر فقط بدهی بدون سررسید باشد کارت «داده نیست» می‌دهد، نه «بدهی دارید». **راه اصلاح:** تصمیم محصول (کارت جدا برای مجموع بدهی‌ها یا نمایش بدهی بدون سررسید) و بعد افزودن تست. **کجا:** `DebtCard.kt`. **مهلت:** قبل از UI کارت‌ها.
- D-23: ذخیره‌ی انتخاب «کارت مخفی» فقط واسط `CardVisibilityStore` است؛ پیاده‌سازی واقعی (DataStore یا جدول Room) نیست. **وضعیت فعلی:** با بستن اپ انتخاب از بین می‌رود. **راه اصلاح:** پیاده‌سازی Store بعد از وصل‌شدن DI/دیتابیس (D-15). **کجا:** `CardVisibility.kt` + ماژول اندروید. **مهلت:** قبل از UI داشبورد.
- D-24: ROADMAP برای vault `expect/actual` می‌خواهد؛ من `VaultCipher` را `interface` ساده در `commonMain` گذاشتم و پیاده‌سازی اندروید جدا است، چون `expect interface` روی هدف `jvm()` هم `actual` می‌خواست و تست با Fake را سخت می‌کرد. **وضعیت فعلی:** با نیت ROADMAP (پیاده‌سازی Keystore فقط روی اندروید) می‌خواند، ولی لفظش را نه. **راه اصلاح:** اگر `expect/actual` اجباری است، یک `expect fun createVaultCipher()` اضافه کن. **کجا:** `VaultCipher.kt`. **مهلت:** قبل از افزودن هدف iOS.
- D-25: `AndroidKeystoreVaultCipher` (P5-2b، 🔴/🟡) **کامپایل و اجرا نشده و مرور انسانی نشده** است. کلید به احراز هویت کاربر بسته نیست (`setUserAuthenticationRequired` نیست)؛ قفل فقط لایه‌ی UI (P5-2e) خواهد بود، پس کسی که گوشیِ باز را دارد به یادداشت‌ها می‌رسد. **راه اصلاح:** مرور رمزنگاری توسط انسان، اجرای `VaultCipherContract` روی دستگاه (P5-2d)، و تصمیم درباره‌ی بستن کلید به قفل دستگاه. **کجا:** `AndroidKeystoreVaultCipher.kt`. **مهلت:** قبل از ذخیره‌ی هر یادداشت واقعی.
- D-26: MICRO-STEPS «نسخه‌ی ۳ Room» می‌گفت (با فرض اینکه P2-4d نسخه‌ی ۲ را برای SMS گرفته)، ولی P2-4d هنوز انجام نشده و `AppDatabase` روی ۱ بود؛ پس vault شد نسخه‌ی **۲**. **وضعیت فعلی:** وقتی P2-4d بیاید باید نسخه‌ی ۳ و migration ۲→۳ بسازد (یا اگر قبل از انتشار است، SQL را با هم ادغام کند). **راه اصلاح:** هنگام P2-4d نسخه را بالا ببر و `MIGRATION_2_3` اضافه کن. **کجا:** `AppDatabase.kt`، `Migrations.kt`. **مهلت:** P2-4d.
- D-27: هنوز هیچ بیلدی نبوده، پس `docs/schemas/` خالی است و تست واقعی migration (`MigrationTestHelper` با schema ۱ و ۲) ممکن نیست. `VaultMigrationSqlTest` فقط شکل SQL را روی SQLite بررسی می‌کند و برابری با schema تولیدشده‌ی Room را **ثابت نمی‌کند**. **راه اصلاح:** بعد از اولین بیلد، فایل‌های schema را commit کن و تست migration واقعی بنویس. **کجا:** `core-data` (تست). **مهلت:** قبل از انتشار.
- D-28: یادداشت‌های vault در `BackupSnapshot` نیستند. **وضعیت فعلی:** با بازیابی از بکاپ، یادداشت‌ها گم می‌شوند (و کلید Keystore هم به دستگاه دیگر منتقل نمی‌شود). **راه اصلاح:** ADR جدا برای بکاپ رمزشده‌ی vault (ADR-006 را ببین). **کجا:** `backup/`. **مهلت:** قبل از وعده‌ی «بکاپ کامل» به کاربر.
- D-29 (**نیازمند تأیید**): پورت `EncryptedVaultStore` در `core-domain` + `VaultNoteRepositoryImpl` در `feature-vault` + `RoomEncryptedVaultStore` در `core-data`. **وضعیت فعلی:** انتخاب من برای رعایت قانون ماژول‌ها (ADR-007). **راه اصلاح:** اگر `VaultCipher` باید در `core-domain` باشد، آن را جابه‌جا کن و `VaultNoteRepositoryImpl` را به `core-data` ببر. **کجا:** `core-domain/repository`، `feature-vault`. **مهلت:** قبل از وصل‌شدن DI.
- D-30: یک یادداشتِ غیرقابل‌رمزگشایی کل `getAll` را شکست می‌دهد (به‌جای نمایش لیست کوتاه‌تر). **وضعیت فعلی:** ایمن ولی ممکن است یک ردیف خراب دسترسی به بقیه را ببندد. **راه اصلاح:** ردیف خراب را جدا گزارش بده (مثلاً `VaultListItem` با وضعیت «خراب») بدون نمایش محتوا. **کجا:** `VaultNoteRepositoryImpl.getAll`، `buildVaultUiState`. **مهلت:** تصمیم UX vault.
- D-31: مقدار timeout قفل خودکار انتخاب نشده (`VaultLockPolicy` عمداً مقدار پیش‌فرض ندارد). **راه اصلاح:** یک مقدار از محصول بگیر و در لایه‌ی اندروید بده؛ در صورت نیاز قابل‌تنظیم. **کجا:** محل ساخت `VaultController`. **مهلت:** قبل از UI.
- D-32 (**نسخه‌ی اندروید نوشته شد؛ اجرا نشده**): `keyguardDeviceAuthenticator` با `KeyguardManager` (صفحه‌ی PIN/الگو/رمز خود سیستم) ساخته شد و تصمیم‌ها در `CredentialDeviceAuthenticator` (قابل‌تست روی JVM) است. `androidx.biometric` استفاده نشد چون نسخه‌ی تأییدشده ندارد؛ پس اثر انگشت/چهره فقط اگر خود صفحه‌ی سیستم عرضه کند. سیاست: بدون قفل دستگاه ⇒ vault باز نمی‌شود (`NO_DEVICE_LOCK`). اگر رمز جدا داخل اپ هم می‌خواهی، تصمیم جدا است. یادآوری D-25: کلید Keystore به احراز هویت بسته نیست، پس این قفل فقط لایه‌ی اپ است. **راه اصلاح:** در صورت نیاز جایگزینی با BiometricPrompt بعد از تأیید نسخه از مستندات رسمی. **کجا:** `KeyguardDeviceAuthenticator.kt`. **مهلت:** قبل از ذخیره‌ی هر یادداشت واقعی.
- D-33: سقف طول عنوان/متن یادداشت تعیین نشده. **راه اصلاح:** عدد را از محصول بگیر و در `validateVaultNoteForm` اعمال کن. **مهلت:** قبل از UI.
- D-34 (**بسته شد، اجرا نشده**): `purpose` رمزنگاری حالا `vault.title:<id>` / `vault.body:<id>` است (`VaultPurpose.title(id)` / `body(id)`)، پس ستون‌های رمزشده‌ی یک یادداشت زیر شناسه‌ی دیگر رمزگشایی نمی‌شوند؛ تست `encryptedColumnsCopiedUnderAnotherIdAreRejected`. **باقی:** تست‌ها اجرا نشده‌اند و این رشته‌ها بعد از ذخیره‌ی اولین یادداشت واقعی دیگر نباید عوض شوند (هر تغییر = همه‌ی یادداشت‌ها ناخوانا).
- D-35 (**بخش بزرگش نوشته شد؛ وصل‌نشده**): صفحه‌ی فرم (`VaultNoteFormScreen`)، `FLAG_SECURE` (`SecureWindowEffect`)، تایمر (`VaultAutoLockEffect` + `millisUntilLock`) و گزارش فعالیت (`reportVaultActivity` برای لمس؛ `onActivity` در هر کلید فرم) نوشته شد، همه بدون کامپایل. **باز:** وصل‌شدن به `androidApp`/DI (D-15)، و اینکه میزبان باید پیش‌نویس فرم را وقتی state به `Locked` رفت دور بیندازد. `FLAG_SECURE` فقط پنجره‌ی Activity را می‌پوشاند؛ هر Dialog در vault باید فقط جمله‌ی ثابت نشان دهد. **مهلت:** P5-2e (وصل‌شدن).
- D-36: تایمر قفل خودکار با `delay` کار می‌کند که زمانِ خواب گوشی را نمی‌شمارد؛ پس بعد از برگشت از خواب/پس‌زمینه ممکن است لیست قدیمی تا لحظه‌ی بیدارشدن تایمر دیده شود. **وضعیت فعلی:** فقط تایمر هست. **راه اصلاح:** `controller.checkAutoLock()` در `Activity.onResume` (و/یا observer چرخه‌ی عمر؛ API آن تأیید نشده، حدس نزدم). **کجا:** `androidApp` (وصل‌شدن). **مهلت:** قبل از ذخیره‌ی هر یادداشت واقعی.
- D-37: فیلد عنوان/متن یادداشت با `KeyboardOptions` پیش‌فرض ساخته شده؛ کیبورد ممکن است متن را برای پیشنهاد/یادگیری شخصی نگه دارد (و کلیپ‌بورد هم قابل‌دسترس است). **وضعیت فعلی:** هیچ کاری نشده، چون نام پارامتر `KeyboardOptions` (`autoCorrect` یا `autoCorrectEnabled`) و راه خاموش‌کردن یادگیری شخصی در نسخه‌ی پین‌شده‌ی Compose تأیید نشد. **راه اصلاح:** از مستندات رسمی همان نسخه بگیر و روی هر دو فیلد بگذار. **کجا:** `VaultNoteFormScreen.kt`. **مهلت:** قبل از ذخیره‌ی هر یادداشت واقعی.
- D-38: `ActivityResultBridge` فقط واسط است و رفتار صفحه‌ی سیستم تأیید نشده: (۱) اگر Activity هنگام باز بودن صفحه‌ی سیستم بازسازی شود (چرخش/kill) نتیجه‌ی در انتظار گم می‌شود و باید با «لغو» ادامه پیدا کند؛ (۲) ممکن است «تلاش‌های زیاد/قفل موقت» هم به‌صورت `RESULT_CANCELED` برگردد و کاربر پیام «لغو شد» ببیند. **راه اصلاح:** پیاده‌سازی پل با `CompletableDeferred` که در بازسازی لغو شود + تست روی دستگاه (P5-2d). **کجا:** `androidApp`، `KeyguardDeviceAuthenticator.kt`. **مهلت:** قبل از P5-2d.
- D-39 (**تا حدی بسته شد، اجرا نشده**): نرمال‌سازی متن SMS حالا فقط در یک تابع است: `normalizeSmsText` (`feature-sms/SmsText.kt`، ارقام + «ك/ي»)، و `SmsRejectRules`، `SmsDirection`، `SmsBankDetect`، `SmsAmount` همه همان را صدا می‌زنند؛ کپی خصوصی قبلی حذف شد. **باقی:** جایش `feature-sms` است (internal)، نه `core-common` که اینجا پیشنهاد شده بود؛ اگر ماژول دیگری هم لازمش شد منتقل شود. `parse` (P2-1q) نباید دوباره نرمال‌سازی جداگانه بسازد. **کجا:** `SmsText.kt`. **مهلت:** P2-1q.
- D-40: عبارت‌های ردِ OTP/ناموفق عیناً از کد قدیمی پورت شدند (قانون «اول پورت کن») و بعضی عام‌اند، مثلاً «لغو شد»، «رمز عبور»، «جشنواره»، «رمز دوم». **وضعیت فعلی:** پیامک بانکیِ واقعی که یکی از این عبارت‌ها را در متن بیاورد (مثلاً خریدی که در ادامه «لغو شد» دارد) رد می‌شود و ثبت نمی‌شود، بدون اینکه به `NEEDS_REVIEW` برود. **راه اصلاح:** بعد از جمع‌کردن پیامک‌های بانکی واقعی (P2-5) فهرست را دقیق‌تر کن و برای هر مورد تست اضافه کن؛ یا مورد مبهم را `NEEDS_REVIEW` کن نه `Rejected`. **کجا:** `SmsRejectRules.kt`، `SmsRejectTest.kt`. **مهلت:** P2-5 (پیش از انتشار).
- D-41 (**اعمال شد، با متن واقعی بانک‌ها دیده نشده**): سه تفاوت آگاهانه با کد قدیمی در `detectDirection` و `extractAmount`، چون قدیمی خطای واقعی داشت (با بازتولید مستقل نشان داده شد). (۱) الگوی علامت `+/-` بعد از عدد: قدیمی `1403-09-18` را «برداشت» و مبلغ ۱۴۰۳ ریال می‌دید و `0912-123-4567` را مبلغ ۹۱۲؛ حالا علامت نباید بعدش رقم داشته باشد و عدد باید رقم داشته باشد. (۲) «پایانه» شامل «پایا» است، پس هر خرید پایانه‌ای `TRANSFER_PAYA` می‌شد (یعنی نه هزینه نه درآمد)؛ حالا پیش از بررسی «پایا» حذف می‌شود. (۳) جستجوی آخر مبلغ موقعیت خودِ هر عدد را می‌سنجد (قدیمی اولین نسخه‌ی همان رقم‌ها را می‌سنجید، پس مبلغِ برابر مانده گم می‌شد). **وضعیت فعلی:** هر سه تست دارند ولی فقط با متن‌های ساختگی/قدیمی؛ اگر بانکی علامت را مثلاً به‌شکل دیگری بنویسد دیده نشده. **راه اصلاح:** با پیامک‌های واقعی P2-5 بررسی و برای هر مورد تست اضافه کن. **کجا:** `SmsDirection.kt`، `SmsAmount.kt`. **مهلت:** P2-5.
- D-42: `detectBankFromText` فقط از روی متن کار می‌کند. دو کاری که قدیمی با تنظیمات کاربر می‌کرد هنوز نیست: انتخاب `BLUBANK_POL` وقتی کاربر فرستنده‌ی پل را بسته، و نام‌گذاری بانکِ پیامکِ بی‌نام با شماره‌ی فرستنده. **وضعیت فعلی:** پیامک بی‌نام ⇒ `UNKNOWN`؛ پیامک بلو ⇒ `BLUBANK`. نام تابع هم با جدول MICRO-STEPS (`detectBank(text, sender)`) فرق دارد، چون فرستنده‌ی تنها هرگز بانک را تعیین نمی‌کند. **راه اصلاح:** `SmsEngineConfig` (P2-1n) و `evaluateSenderPolicy` (P2-1o)؛ `parse` (P2-1q) نتیجه‌ی متن را با فرستنده‌ی پیکربندی‌شده ترکیب کند. **کجا:** `SmsBankDetect.kt` + فایل‌های جدید. **مهلت:** P2-1q.
- D-43: نام فارسی و رنگ بانک‌ها و `isExpense` عمداً پورت نشدند. **وضعیت فعلی:** هیچ‌جا نام فارسی بانک نیست (قدیمی در عنوان تراکنش مثل «برداشت از ملت» می‌گذاشت)؛ و نگاشتِ «جهت ⇒ نوع تراکنش» هنوز نوشته نشده (قدیمی `isExpense` را برای انتقال هم `true` می‌گرفت). **راه اصلاح:** نگاشت `BankType` ⇒ رشته‌ی `strings.xml` در UI؛ نگاشت جهت ⇒ `Expense/Income/Transfer` یک‌بار و تست‌دار. **کجا:** صفحه‌ی پیش‌نمایش (P3-5b)؛ قانون انتقال (P2-2g). **مهلت:** P2-2g و P3-5b.
- D-44: عبارت‌های عام در `detectBankFromText` و `detectDirection` عیناً از قدیمی ماندند (مثل D-40). **وضعیت فعلی (با اجرای منطق در Python دیده شد):** «بانک توسعه صادرات» ⇒ `SADERAT` (پس `TOSEE_SADERAT` هرگز از متن نمی‌آید)، «سامانه» ⇒ `SAMAN`، «شهرداری» ⇒ `SHAHR`، «بین‌المللی» ⇒ `MELAL`؛ و در جهت، هر متنی با «نشست» یا «افزایش» کلمه‌ی واریز و با «کسر» کلمه‌ی برداشت دارد. **راه اصلاح:** بعد از پیامک‌های واقعی (P2-5) فهرست‌ها دقیق‌تر شود؛ تا آن موقع نگهبان `evaluateSenderPolicy` (P2-1o) و قانون «بانک مبهم ⇒ `NeedsReview`» (P2-2f) است. **کجا:** `SmsBankDetect.kt`، `SmsDirection.kt`. **مهلت:** P2-5 (پیش از انتشار).
- D-45 (**اعمال شد، با پیامک واقعی دیده نشده**): `extractBalance` در پنج نقطه با قدیمی فرق دارد، چون قدیمی خطای واقعی داشت (با اجرای هر دو روی همان ورودی‌ها نشان داده شد). (۱) **واحد نامعلوم ⇒ `null`**: قدیمی وقتی هیچ واحدی نبود «ریال» فرض می‌کرد؛ برای پیامکی که مبلغش تومان است این خطای ×۱۰ است. حالا واحد = کلمه‌ی بعد از عدد، وگرنه واحدی که پیامک جای دیگر می‌گوید (قاعده‌ی `extractAmount`: «تومان» بر «ریال» غلبه می‌کند، پس مبلغ و مانده‌ی یک پیامک هم‌واحد می‌شوند)، وگرنه `null`. (۲) الگوی رفاه (`بمانده…R`) حالا `R` را **اجباری** می‌خواهد؛ قدیمی `R` را اختیاری می‌گرفت و همیشه «ریال» جواب می‌داد (`بمانده 5,000 تومان` ⇒ ریال، غلط). (۳) هزارگان با `, / .` پذیرفته می‌شود (قدیمی `1/250/000` را ۱ می‌خواند). (۴) عدد نباید بعدش رقم یا (`, / . -` + رقم) داشته باشد؛ قدیمی `مانده: 1403/09/18` را ۱۴۰۳ و `9,100,0000` را ۹٬۱۰۰٬۰۰۰ می‌خواند. (۵) سرریز: قدیمی `num * 10` را بی‌کنترل ضرب می‌کرد و برای ۹۲۲۳۳۷۲۰۳۶۸۵۴۷۷۵۸۱ تومان عددی **منفی** می‌داد؛ حالا `null`. **وضعیت فعلی:** `null` یعنی «مانده‌ی قابل‌اعتماد نیست» و فراخواننده فرقِ «نبود» و «واحد نامعلوم» را نمی‌بیند. **ریسک:** اگر پیامک واقعی رفاه `R` نداشته باشد یا بانکی مانده را بدون واحد و بدون هیچ واحدی در کل متن بنویسد، مانده `null` می‌شود (امن، ولی از دست رفتن اطلاعات). **راه اصلاح:** با پیامک‌های واقعی P2-5 بررسی و برای هر مورد تست اضافه شود. **کجا:** `SmsBalance.kt`. **مهلت:** P2-5 (پیش از انتشار).
- D-46 (**اعمال شد، با پیامک واقعی دیده نشده**): `extractCardLastFour` (قدیمی: `extractAccountOrCard`، کل رشته) — تفاوت‌ها: (۱) فقط چهار رقم آخر و فقط وقتی عدد **به چهار رقم ختم شود**؛ عدد ماسک‌شده‌ی بی‌دُم (`610433******`) ⇒ `null` و هرگز رقم‌های اول (`0433`) نیست (قدیمی `****` یا `....` را هم «کارت» برمی‌گرداند). (۲) «به»/«از» تنها فقط وقتی کارت حساب می‌شود که عدد `*` داشته باشد (قدیمی بعد از هر «از» هر عددی را می‌گرفت: `از 50000 تومان` ⇒ «کارت» ۵۰۰۰۰؛ `به 0912-123-4567` ⇒ تلفن). (۳) عبارت‌های مانده (`مانده حساب: 9100000`، `موجودی کارت …`) کارت نیستند. (۴) عددی که بعدش `,` یا `/` یا رقم بیاید (`1500,000`) کارت نیست. (۵) نقطه/خط پایانیِ جمله حذف می‌شود. **اولین ذکر تصمیم می‌گیرد** و اگر دُم نداشت به ذکر بعدی نمی‌افتد (می‌تواند کارت دیگری باشد). **باز می‌ماند و حل نشد:** (الف) اولین ذکر ممکن است **طرف مقابل** انتقال باشد (`به حساب ۵۸۹۲۱۰` ⇒ «۹۲۱۰» که شماره‌ی حساب مقصد است، نه حساب کاربر؛ تست `theFirstMentionDecides` همین را ثبت کرده)؛ (ب) شماره‌ی حساب و شماره‌ی کارت تفکیک نمی‌شوند و هر دو در `cardLastFour` می‌نشینند؛ (ج) ماسک فقط `*` است (`X`، `•`، `×` پشتیبانی نمی‌شوند ⇒ `null`). **پس P2-2 نباید این خروجی را هویت حساب بگیرد:** فقط وقتی دقیقاً با `cardLastFour` یک حساب **موجود و فعال** برابر باشد به‌عنوان اشاره (hint) استفاده شود؛ در غیر این صورت `NeedsReview`. **راه اصلاح:** در P2-2 یک `kind` (CARD/ACCOUNT) و «طرف مقابل» را اضافه کن، یا بعد از پیامک‌های واقعی P2-5 قالب‌ها را جدا کن. **کجا:** `SmsCard.kt` + P2-2. **مهلت:** P2-2 و P2-5.

## یافته‌های ریپوی قدیمی (برای پورت)
- `.gitignore` قدیمی `strings.xml`، `colors.xml`، `themes.xml` را نادیده می‌گیرد؛ ممکن است روی clone تمیز بیلد نشود. در ریپوی جدید اصلاح شده.
- مستندات قدیمی (`FEATURE_INVENTORY`, `ROADMAP_PROGRESS`) با کد ناسازگارند؛ به آن‌ها اعتماد نکن، به کد و تست‌ها مراجعه کن.

## اصلاح چرخش صفحه و اعلان یادآور شخصی (کامپایل و اجرا نشده)
- `AndroidManifest.xml`: تغییرهای پیکربندی (چرخش، تم، اندازهٔ قلم و …) دیگر Activity را بازسازی نمی‌کنند. وضعیت صفحه همچنان در Bundle ذخیره نمی‌شود، پس با بسته شدن فرایند از بین می‌رود.
- `EventNotifications.kt` و `EventCalendar.kt`: هر یادآور تازه‌سررسیده صدا دارد و به‌روزرسانی‌های تکراری بی‌صدا هستند.
- باقی: بیلد، تست‌ها و آزمون روی دستگاه.

## پشتیبان تکه‌تکه، قالب ۲ (کامپایل و اجرا نشده)
- `StreamArchive.kt`: تکه‌های ۶۴ کیبی‌بایتی AES-GCM و خواندن پیوست‌ها یکی‌یکی. فایل‌های قالب ۱ هنوز بازیابی می‌شوند.
- باقی سطرها (متن و تاریخچه) یک‌جا در حافظه می‌مانند و سقفشان ۳۲ مگابایت است.
- فایل قالب ۲ در نسخه‌های قدیمی اپ باز نمی‌شود. `SECURITY-REVIEW.md` و ADR-006 هنوز قالب ۱ را شرح می‌دهند.
- باقی: اجرای `StreamArchiveTest`، آزمون حافظه روی گوشی کم‌حافظه و مرور رمزنگاری.
