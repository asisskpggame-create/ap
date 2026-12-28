# ADR-005 — نسخه‌ی Room / SQLite / KSP (P1-3a، D-12)

**وضعیت:** نسخه‌ها از صفحه‌های رسمی تأیید شد (۱۹ دسامبر ۲۰۲۶). **هنوز هیچ بیلدی انجام نشده.**

## یافته‌ی مهم: Room 3
Room KMP اکنون `Room 3.0` با پکیج و group جدید است؛ نام قدیمی `androidx.room:room-*` (نسخه‌ی ۲) نیست.

| مورد | مقدار تأییدشده | منبع |
|---|---|---|
| Room (پایدار) | `androidx.room3:room3-runtime` / `room3-compiler` **3.0.3** (۹ سپتامبر ۲۰۲۶) | developer.android.com/jetpack/androidx/releases/room3 |
| Room (RC، فعلاً استفاده نشود) | 3.1.0-rc01 (۱۸ دسامبر ۲۰۲۶) | همان صفحه |
| پلاگین Gradle Room | `id("androidx.room3")` با بلوک `room3 { schemaDirectory("$projectDir/schemas") }`؛ `schemaDirectory` **الزامی** است | همان صفحه |
| SQLite | `androidx.sqlite:sqlite-bundled` **2.7.1** (پایدار) | developer.android.com/jetpack/androidx/releases/sqlite |
| KSP | `com.google.devtools.ksp` **2.3.4** (نمونه‌ی مستندات رسمی اندروید؛ از 2.3.0 به بعد به نسخه‌ی Kotlin گره نیست؛ پشتیبانی AGP 9 از 2.3.1) | developer.android.com/build/migrate-to-ksp |

## اثر روی ROADMAP و MICRO-STEPS
- هر `import androidx.room.*` در گام‌ها باید `androidx.room3.*` باشد؛ `exportSchema` از طریق `room3 { schemaDirectory }` تأمین می‌شود (نه `@Database(exportSchema=...)` به‌تنهایی).
- `SQLiteDriver` اجباری است: برای تست JVM و اندروید `BundledSQLiteDriver` (`sqlite-bundled`) را روی builder بگذار.
- **همه‌ی توابع DAO باید `suspend` باشند** (یا `Flow` برگردانند). Repositoryهایی که قبلاً `suspend` نوشتیم با این سازگارند.
- فقط KSP؛ KAPT ممکن نیست. تنها Room کامپایلر (`room3-compiler`) باید به KSP داده شود.
- Room 3.1.0-alpha03 اعلام کرده «کتابخانه‌ها Kotlin 2.2 را هدف می‌گیرند و kotlinc 2.2 می‌خواهند»؛ پروژه‌ی ما 2.2.10 است، پس ظاهراً سازگار است، اما **تأییدنشده**.

## هنوز تأییدنشده (فقط با بیلد واقعی روشن می‌شود)
1. ترکیب `com.android.kotlin.multiplatform.library` (AGP 9.1.1) + `ksp` + `androidx.room3` در ماژول KMP: پیکربندی‌های KSP برای هر هدف (`kspJvm`، `kspAndroid`، …) از صفحه‌ی راه‌اندازی KMP Room تأیید نشد.
2. آخرین نسخه‌ی KSP: 2.3.4 تأییدشده است؛ نسخه‌های جدیدتر (مثلاً 2.3.5/2.3.10) در منابع دیده شد ولی از صفحه‌ی رسمی تأیید نشد.
3. اگر بیلد خطا داد، **متن کامل خطا** را گزارش کن؛ نسخه را حدسی عوض نکن.
