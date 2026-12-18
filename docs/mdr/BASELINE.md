# Baseline — وضعیت واقعی کد در شروع تجاری‌سازی
Snapshot: 2026-12-18 | main commit 06c1b5f21a078d6bd60d04458d128d9f9a1d7853
Repo: https://github.com/asisskpggame-create/ap (public). بررسی از GitHub، فقط خواندن؛ هیچ اجرای محلی، benchmark، تست دستگاه یا اعتبارسنجی محیط Firebase انجام نشده است.

## 1. ساختار و شواهد
- درخت شامل 136 blob (فایل)، 43 فایل با پسوند kt (شامل تست و کپی public)، دو پشته Android و Web.
- [Gradle Android](../../app/build.gradle.kts): versionName 1.7.0R, versionCode 8, minSdk 26, compile/target 35, JVM 21. [Version catalog](../../gradle/libs.versions.toml): AGP 8.7.2، Kotlin 2.0.21، Room library 2.6.1، Coroutines 1.9.0. شماره schema دیتابیس را با نسخه کتابخانه Room اشتباه نگیرید.
- [MainActivity.kt](../../app/src/main/java/com/example/personallifeos/MainActivity.kt) -> [PersonalLifeOsApp.kt](../../app/src/main/java/com/example/personallifeos/ui/PersonalLifeOsApp.kt) -> [MainViewModel.kt](../../app/src/main/java/com/example/personallifeos/ui/viewmodel/MainViewModel.kt) -> [LifeOsRepository.kt](../../app/src/main/java/com/example/personallifeos/data/repository/LifeOsRepository.kt) -> [LifeOsDao.kt](../../app/src/main/java/com/example/personallifeos/data/local/LifeOsDao.kt) -> [AppDatabase.kt](../../app/src/main/java/com/example/personallifeos/data/local/AppDatabase.kt).
- Navigation پنج ستون خانه / وظایف / تاپیک‌ها / مالی / بیشتر است. مسیرها با state و callbacks در PersonalLifeOsApp مدیریت می‌شوند. تغییر امضای composable مشترک روی این فایل و featureهای دیگر اثر می‌گذارد.
- فایل MainViewModel حدود 1804 خط دارد و goals, tasks, topics, habits, health, assistant, Finance, SMS, backup, notification و state را مشترک مدیریت می‌کند؛ monolithic viewmodel. Models.kt، Entities.kt، LifeOsDao.kt و PersianUtils.kt به‌طور همزمان توسط چند دامنه استفاده می‌شوند.
- Room schema v9 با 10 entity: Task, Topic, Reminder, Habit, Expense, Debt, HealthLog, VaultNote, BankConfig, SmsProcessingHistory. Goal/HabitLog/SyncQueue طبق annotation فعلی DB جدول مجزا ندارند. exportSchema=false و fallbackToDestructiveMigration در builder مشاهده شد؛ برخلاف ادعاهای قدیمی، مسیر ناموجود migration می‌تواند داده را از بین ببرد. خود مسیر migrationها و نسخه نصب‌شده باید تست شوند، نه اینکه صرف وجود چند Migration را تضمین تلقی کنیم.
- وب در src/App.tsx (React/Vite) با state نمونه است. [package.json](../../package.json) dev را به release server متصل می‌کند. فایل‌های android_release_server.cjs و .js سرویس HTTP برای health/ping, status و دانلود APK/source هستند، نه backend چندکاربره عملیاتی. هیچ پوشه server/ با API احراز هویت و sync یا datastore تاییدشده برای production در درخت فعلی دیده نشد.
- فایل‌های firestore.rules و firebase-blueprint و workflow دارای تنظیمات Firebase هستند؛ در Gradle native dependency مستقیم Auth/Firestore/WorkManager و در Room جدول outbox مشاهده نشد. صرف وجود rules/config دلیل فعال‌بودن sync نیست. قبل از انتخاب backend، وضعیت واقعی Firebase در پروژه و حساب مالک را بدون انتشار اطلاعات محرمانه راستی‌آزمایی کنید.
- تست repo در app/src/test/.../BankSmsEngineAuditTest.kt و firestore.test.js دیده شد؛ پوشش غیرمالی محدود/نامشخص. [آخرین CI مشاهده‌شده](https://github.com/asisskpggame-create/ap/actions/runs/41895082391) روی همین SHA success است؛ از آن نمی‌توان موفقیت تمام رفتارها، امنیت یا مقیاس‌پذیری را نتیجه گرفت.
- Workflow [android-apk.yml](../../.github/workflows/android-apk.yml) on push به main/master و v* tags و workflow_dispatch دارد، تست و APK و انتشار GitHub Release انجام می‌دهد؛ PR validation مستقل ندارد. انتشار حتی با commit مستندات محتمل است. branch coord/mdr برای همکاری بدون trigger انتشار ساخته می‌شود؛ پیش از merge bootstrap به main مالک باید release guard را حل کند.
- repo شامل .vite/deps، .aistudio، public/assets/... و ZIP/logهای تولیدشده است. قبل از انتشار بازبینی secret scanning، license/مالکیت دارایی‌ها، و در صورت نیاز پاک‌سازی با اجازه مالک؛ هیچ داده واقعی به نمونه تست وارد نشود. Public بودن کد/عدم وجود LICENSE در درخت بررسی‌شده به معنای مجوز بازتوزیع شخص ثالث نیست؛ مالک باید مسیر مالکیت/مجوز را روشن کند.

## 2. وضعیت قابلیت‌ها (خواندن کد، نه آزمایش)
| دامنه | آنچه دیده شد | خطر / حالت واقعی |
|---|---|---|
| Calendar / date | CalendarScreen.kt و PersianUtils.getPersianDateString() | تاریخ/ماه ثابت؛ اصلاح helper مشترک به Finance نیز اثر می‌گذارد |
| Tasks / Topics | Repository و DAO؛ UI بزرگ TasksScreen/TopicManagementSheets | Room واقعی؛ اعتبارسنجی، reminder و روابط task/topic نیاز به تست، linkedDebtId قفل مالی |
| Goals | MainViewModel._goals و add/update/delete | حافظه، seed، فاقد GoalEntity در schema فعلی؛ عدم persistence |
| Habits | HabitEntity و HabitStreakHeatmap.generate30DaysData | streak و completedToday بدون log روزانه؛ heatmap با hash عنوان بخشی از روزها را می‌سازد و تاریخ ثابت |
| Health | HealthLogEntity و DAO SELECT ... LIMIT 1 و state نمونه | تاریخچه روزانه ناقص؛ خواندن از ردیف واحد |
| Dashboard | DashboardScreen و HabitStreakHeatmap | محاسبات و تاریخ وابسته به داده‌های بالا؛ بخش مالی قفل |
| Reminders | SmartReminderManager / ReminderBroadcastReceiver | AlarmManager؛ رفتار Doze، راه‌اندازی مجدد و مجوز نوتیفیکیشن نیازمند تست واقعی؛ link به Finance محافظت شود |
| Assistant | MainViewModel.sendChatMessage و PersianUtils.detectTransactionIntent | parser محلی و پیام ثابت/ساختار draft، نه LLM native متصل؛ نیازمند guardrail و محدودیت داده |
| Vault | VaultNoteEntity.content + isEncrypted، MainViewModel.addVaultNote | مقدار content همان متن ورودی ذخیره می‌شود؛ فلگ encrypted رمزنگاری نیست. تا رفع، ادعای vault رمزنگاری‌شده ممنوع |
| Settings / backup | exportBackupJson و exportEncryptedAesBackup | خروجی همه entityها/فیلدها را پوشش نمی‌دهد، مسیر restore کامل تایید نشده، passphrase پیش‌فرض ضعیف؛ در محصول به‌عنوان بکاپ کامل فروخته نشود |
| Release | build.gradle.kts signing release مانند debug و minify خاموش | کلید امضای پایدار و به‌روزرسانی APK باید قبل از انتشار تجاری حل شود؛ هیچ کلید یا رمز در این سند ذکر نشود |

## 3. نقشه اشتراک مسیرها
نماد A = app/src/main/java/com/example/personallifeos/
- A/ui/viewmodel/MainViewModel.kt، A/ui/PersonalLifeOsApp.kt، A/data/model/Models.kt، A/data/local/{AppDatabase,Entities,LifeOsDao}.kt، A/data/repository/LifeOsRepository.kt، A/util/PersianUtils.kt: HOT/SHARED. مسیر مشترک انحصاری؛ concurrent writes ممنوع.
- A/ui/screens/CalendarScreen.kt: مستقل در حد UI + قرارداد فعلی TaskItem. ایجاد pure helper جدید خارج از PersianUtils برای CAL-01 مجاز پس از claim.
- A/ui/screens/TopicsScreen.kt و TopicManagementSheets.kt: مستقل از Calendar در حد UI و ثابت نگه‌داشتن signatures/state/data؛ TopicManagement شامل task flow نیز هست؛ همزمان با TASK-01 مجاز نیست.
- A/ui/components/HabitStreakHeatmap.kt: مشترک Dashboard و Health؛ تغییر API آن با هر دو لازم است.
- A/notification/**، MainActivity.kt، Manifest، widget/service مشترک؛ یادآوری تسک و Finance و quick action ممکن است هم‌پوشانی داشته باشد.
- A/ui/screens/ExpensesScreen.kt، BankSms*، BankVisualSelectorSheet.kt، A/sms/**، A/ui/components/{SmsScanner,RecurringExpenseModal}.kt، تست BankSms و بخش مالی فایل‌های مشترک: FROZEN.
- A/ui/theme/** و AppDesignSystem.kt، AppSvgIcons.kt: تغییر بصری سراسری دارد و نیازمند قفل.
- src/**، public/** و server/ آینده: web prototype/release مستقلاً قابل بررسی است، اما قرارداد sync یا UI مشترک باید هماهنگ شود. تغییر release server یا workflow فقط lane CI/Release.
- هیچ مسیر مشتق‌شده از wildcard به تنهایی امن نیست: scope معنایی و قرارداد read-only نیز بررسی می‌شود.

## 4. شواهد برای بازبینی مجدد
Anchorهای ثابت کمیت‌های پیش‌فرض یا ریسک‌های بالا را در commit مبنا ببینید:
- [schema v9](https://github.com/asisskpggame-create/ap/blob/06c1b5f21a078d6bd60d04458d128d9f9a1d7853/app/src/main/java/com/example/personallifeos/data/local/AppDatabase.kt)
- [ViewModel](https://github.com/asisskpggame-create/ap/blob/06c1b5f21a078d6bd60d04458d128d9f9a1d7853/app/src/main/java/com/example/personallifeos/ui/viewmodel/MainViewModel.kt)
- [date helper](https://github.com/asisskpggame-create/ap/blob/06c1b5f21a078d6bd60d04458d128d9f9a1d7853/app/src/main/java/com/example/personallifeos/util/PersianUtils.kt)
- [heatmap](https://github.com/asisskpggame-create/ap/blob/06c1b5f21a078d6bd60d04458d128d9f9a1d7853/app/src/main/java/com/example/personallifeos/ui/components/HabitStreakHeatmap.kt)
- [calendar](https://github.com/asisskpggame-create/ap/blob/06c1b5f21a078d6bd60d04458d128d9f9a1d7853/app/src/main/java/com/example/personallifeos/ui/screens/CalendarScreen.kt)
- [workflow](https://github.com/asisskpggame-create/ap/blob/06c1b5f21a078d6bd60d04458d128d9f9a1d7853/.github/workflows/android-apk.yml)
