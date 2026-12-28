# راهنمای موتورهای Life OS برای توسعه‌دهنده

[فهرست کد و آزمون‌ها](ENGINE-INDEX.md) · [گزارش امنیت و آزمون دستگاه](SECURITY-REVIEW.md) · [طرح پایگاه داده](docs/schemas/com.lifeos.core.data.AppDatabase/7.json)

## نقطهٔ شروع

برنامهٔ فعلی اندرویدی است. منطق مشترک با Kotlin Multiplatform و رابط با Jetpack Compose نوشته شده است. برای تشخیص اتصال واقعی یک ماژول، ابتدا [وابستگی‌های برنامه](androidApp/build.gradle.kts) و سپس [MainActivity](androidApp/src/main/java/com/lifeos/app/MainActivity.kt) و [TasksHome](androidApp/src/main/java/com/lifeos/app/TasksHome.kt) را ببینید. وجود یک ماژول در [settings.gradle.kts](settings.gradle.kts) به‌تنهایی به معنی نمایش آن در برنامه نیست.

| لایه | مسئولیت | محل تغییر |
|---|---|---|
| androidApp | نمایش، مجوز، چرخهٔ حیات، اتصال به سیستم | [کد برنامه](ENGINE-INDEX.md#androidapp) |
| core-common | تاریخ، اعداد، پول، نتیجه و خطا | [ابزارهای پایه](ENGINE-INDEX.md#core-common) |
| core-domain | اعتبار مدل‌ها و قواعد مستقل از رابط | [منطق دامنه](ENGINE-INDEX.md#core-domain) |
| core-data | خواندن، نوشتن، تراکنش، مهاجرت و رمزگذاری | [داده‌ها](ENGINE-INDEX.md#core-data) |
| feature-* | تبدیل مدل‌ها به وضعیت قابل نمایش و فرم‌ها | [کار و برنامه‌ریزی](ENGINE-INDEX.md#feature-tasks)، [داشبورد](ENGINE-INDEX.md#feature-dashboard)، [گاوصندوق](ENGINE-INDEX.md#feature-vault)، [مالی](ENGINE-INDEX.md#feature-finance)، [پیامک](ENGINE-INDEX.md#feature-sms) |

## تغییرات نسخهٔ 2.0.0-dev.6

- فاصلهٔ تلاش مجدد زمان‌بندی پس از خطا در [ReminderRetry](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/reminder/ReminderRetry.kt) تعیین می‌شود. `targetSdk` برابر ۳۶ است.

## تغییرات نسخهٔ 2.0.0-dev.5

- [TopicThread](androidApp/src/main/java/com/lifeos/app/TopicThread.kt) گفت‌وگوی محلی را با بارگذاری ۴۰ پیام آخر باز می‌کند. جست‌وجو همهٔ متن‌های همان تاپیک را می‌خواند. [TopicMedia](androidApp/src/main/java/com/lifeos/app/TopicMedia.kt) عکس را به JPEG و صوت را به AAC تبدیل می‌کند. هر پیوست حداکثر ۹۰۰ هزار بایت است. ارسال به سرور وجود ندارد.
- [WorkspaceExtras](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/WorkspaceExtras.kt) پیام و پیوست را با هم می‌نویسد. انتقال تاپیک به سطل زباله پیوست‌ها را نگه می‌دارد. پاک‌سازی نهایی تاپیک یا حذف مستقیم پیام، پیوست را هم حذف می‌کند. [آزمون‌های ذخیره‌سازی](shared/core-data/src/jvmTest/kotlin/com/lifeos/core/data/WorkspaceExtrasTest.kt) این مسیر و انتقال پشتیبان را پوشش می‌دهند.
- [HabitTracker](androidApp/src/main/java/com/lifeos/app/HabitTracker.kt) مقدار ناقص را جدا از تیک کامل نگه می‌دارد. ثبت صفر هر دو را حذف می‌کند. کاربر می‌تواند مقدار روزهای مجاز را در گزارش ۲۸ روزه ویرایش کند. یادآور اختصاصی یک‌باره است.
- نام دستهٔ سفارشی همراه کار ذخیره می‌شود. فهرست پیشنهادها از کارهای موجود ساخته می‌شود. با حذف آخرین کار آن دسته، پیشنهاد هم حذف می‌شود.
- [GregorianPlanner](shared/feature-tasks/src/commonMain/kotlin/com/lifeos/feature/tasks/GregorianPlanner.kt) نمایش ماه و سال میلادی را روی همان تاریخ رویدادها تا پایان ۱۴۰۸ می‌سازد. [آزمون تقویم](shared/feature-tasks/src/commonTest/kotlin/com/lifeos/feature/tasks/GregorianPlannerTest.kt) سال کبیسه و مرز بازه را بررسی می‌کند.
- [DayNotice](androidApp/src/main/java/com/lifeos/app/reminder/DayNotice.kt) در کانال مستقل و بی‌صدا، عدد روز شمسی، تاریخ‌ها، مناسبت و آمار امروز را نشان می‌دهد. نوبت بعدی به‌روزرسانی با زمان‌بند یادآورها هماهنگ است. گزینهٔ «اعلان روز» در تقویم آن را کنترل می‌کند.

## ظاهر برنامه در نسخهٔ 2.0.0-dev.4

[LifeTheme.kt](androidApp/src/main/java/com/lifeos/app/LifeTheme.kt) رنگ‌های روز و شب و پنج وزن وزیرمتن را برای کل رابط تعریف می‌کند. [فونت وزیرمتن](https://github.com/rastikerdar/vazirmatn) همراه [مجوز OFL](androidApp/src/main/res/raw/vazirmatn_ofl.txt) در برنامه قرار دارد. سفید گرم تم روز با الهام از [Cloud Dancer پنتون ۲۰۲۶](https://www.pantone.com/color-of-the-year/2026) انتخاب شده است.

[Glass.kt](androidApp/src/main/java/com/lifeos/app/Glass.kt) پس‌زمینهٔ گرادیانی، لبه‌های نیمه‌شفاف و انتخاب ظاهر را پیاده می‌کند. انتخاب سیستم، روشن یا تاریک در تنظیمات محلی نگه داشته می‌شود. [LiquidArt.kt](androidApp/src/main/java/com/lifeos/app/LiquidArt.kt) عدسی شیشه‌ای را در اندروید ۱۳ به بالا با شیدر و در نسخه‌های قدیمی‌تر با گرادیان و بازتاب رسم می‌کند. تصویر صفحه و محتوای نوشته‌های کاربر وارد شیدر نمی‌شوند.

[WorkspaceNavigation.kt](androidApp/src/main/java/com/lifeos/app/WorkspaceNavigation.kt) پنج مقصد را از سمت راست نمایش می‌دهد. برای تغییر صفحه می‌توان گزینه را لمس کرد یا انگشت را روی نوار کشید و روی مقصد رها کرد. با تغییر ظاهر، خوانایی اعداد تقویم، یادداشت‌ها، صفحهٔ ورود و رنگ آیکون‌های نوار وضعیت را در هر دو حالت بررسی کنید.

## صفحهٔ خانه

[DashboardHome.kt](androidApp/src/main/java/com/lifeos/app/DashboardHome.kt) بعد از ورود باز می‌شود. [WorkspaceNavigation.kt](androidApp/src/main/java/com/lifeos/app/WorkspaceNavigation.kt) مسیر پنج صفحه را مدیریت می‌کند. [DashboardPanels.kt](androidApp/src/main/java/com/lifeos/app/DashboardPanels.kt) ترتیب و نمایش کارت‌ها را روی همین گوشی نگه می‌دارد. فقط نام و ترتیب کارت‌ها در تنظیمات ذخیره می‌شود.

[DayOverview.kt](shared/feature-dashboard/src/commonMain/kotlin/com/lifeos/feature/dashboard/DayOverview.kt) داده‌های محلی را بدون سرویس شبکه ترکیب می‌کند. پیشنهاد بعدی به ترتیب بر اساس جلسهٔ جاری یا نزدیک در ۳۰ دقیقه، کارهای عقب‌افتاده یا امروز، موعد هدف، رویداد بعدی، عادت باقی‌مانده و کار بدون موعد است. حلقهٔ روز مجموع کارهای انجام‌شده در امروز و عادت‌های ثبت‌شده را نسبت به همان کارها، کارهای باز با موعد امروز و عادت‌های برنامه‌ریزی‌شده نشان می‌دهد. کارهای عقب‌افتاده جداگانه دیده می‌شوند. [DayOverviewTest.kt](shared/feature-dashboard/src/commonTest/kotlin/com/lifeos/feature/dashboard/DayOverviewTest.kt) این قواعد را بررسی می‌کند.

[DashboardSearch.kt](androidApp/src/main/java/com/lifeos/app/DashboardSearch.kt) متن نوشته‌ها و بلوک‌ها، کار و زیرکار، عادت‌ها و رویدادها را جست‌وجو می‌کند. محتویات گاوصندوق، بانک و پیامک در این جست‌وجو نیستند. [PersonalReminders.kt](androidApp/src/main/java/com/lifeos/app/PersonalReminders.kt) ساخت یادآور یک‌باره و تعویق را به [PersonalQueue.kt](shared/feature-dashboard/src/commonMain/kotlin/com/lifeos/feature/dashboard/PersonalQueue.kt) وصل می‌کند. [VaultHome.kt](androidApp/src/main/java/com/lifeos/app/VaultHome.kt) تأیید رمز یادداشت‌ها یا بیومتریک، فهرست، ویرایش و قفل خودکار صندوق پس از یک دقیقه را مدیریت می‌کند.

## مسیرهای متصل به برنامه

### ۱. ورود و حفاظت از نشست

[MainActivity](androidApp/src/main/java/com/lifeos/app/MainActivity.kt) ورودی اعلان و اجرای عادی را از [SecurityModel](androidApp/src/main/java/com/lifeos/app/security/SecurityModel.kt) عبور می‌دهد. اجرای عادی و مشاهدهٔ تقویم آزاد است. فقط صندوق یادداشت‌های خصوصی به مجوز یک‌بارمصرف نیاز دارد. [SecurityScreens](androidApp/src/main/java/com/lifeos/app/security/SecurityScreens.kt) رمز را فقط در حافظهٔ فرم می‌گیرد. [Credentials](androidApp/src/main/java/com/lifeos/app/security/Credentials.kt) به کمک [LoginRecord](shared/core-data/src/crypto/kotlin/com/lifeos/core/data/LoginRecord.kt) و [DeviceKeys](shared/core-data/src/androidMain/kotlin/com/lifeos/core/data/DeviceKeys.kt) نتیجهٔ ورود را برمی‌گرداند. تغییر رمز و فعال‌سازی ورود زیستی به رمز فعلی نیاز دارند. خروج به پس‌زمینه یا یک دقیقه بی‌کاری صندوق را قفل می‌کند.

آزمون سیاست ورود در [LoginRecordTest](shared/core-data/src/jvmTest/kotlin/com/lifeos/core/data/LoginRecordTest.kt) قرار دارد. برای آزمایش بیومتریک و چرخهٔ حیات از [چک‌لیست دستگاه](SECURITY-REVIEW.md) استفاده کنید.

### ۲. تقویم ایران و نمایش روزها

[CalendarDateEngine](shared/core-common/src/commonMain/kotlin/com/lifeos/core/common/calendar/CalendarDateEngine.kt) تاریخ مدنی و منطقهٔ زمانی تهران را به تاریخ جلالی و شبکهٔ روزها تبدیل می‌کند. [IranCalendar](shared/core-common/src/commonMain/kotlin/com/lifeos/core/common/calendar/IranCalendar.kt) برای سال‌های ۱۴۰۵ و ۱۴۰۶ تاریخ قمری، تعطیلی و مناسبت برمی‌گرداند. خروجی خالی خارج از آن سال‌ها به معنای نبود دادهٔ منتشرشده در پروژه است. [IranPlanner](shared/feature-tasks/src/commonMain/kotlin/com/lifeos/feature/tasks/IranPlanner.kt) حرکت هفته و ماه و فهرست کارهای روز را تا آخر ۱۴۰۸ محدود می‌کند. صفحات [CalendarHome](androidApp/src/main/java/com/lifeos/app/CalendarHome.kt)، [CalendarViews](androidApp/src/main/java/com/lifeos/app/CalendarViews.kt)، [CalendarDetails](androidApp/src/main/java/com/lifeos/app/CalendarDetails.kt) و [CalendarSearch](androidApp/src/main/java/com/lifeos/app/CalendarSearch.kt) نمایش و جست‌وجو را انجام می‌دهند.

برای تغییر منبع مناسبت [راهنمای تقویم](docs/IRAN-CALENDAR.md) و آزمون‌های [IranCalendarTest](shared/core-common/src/commonTest/kotlin/com/lifeos/core/common/calendar/IranCalendarTest.kt)، [TodayBoundaryTest](shared/core-common/src/commonTest/kotlin/com/lifeos/core/common/calendar/TodayBoundaryTest.kt) و [IranPlannerTest](shared/feature-tasks/src/commonTest/kotlin/com/lifeos/feature/tasks/IranPlannerTest.kt) را ببینید.

### ۳. برنامه‌ریزی ساعتی، تکرار و استثناها

[EventForm](shared/feature-tasks/src/commonMain/kotlin/com/lifeos/feature/tasks/EventForm.kt) و [EventEditor](androidApp/src/main/java/com/lifeos/app/EventEditor.kt) دادهٔ فرم را به [CalendarEvent](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/planner/CalendarEvent.kt) تبدیل می‌کنند. ساعت شروع و پایان برحسب دقیقه است. قوانین روزانه، هفتگی، ماهانه و سالانه و روزهای مستثنا در مدل رویداد قرار دارند. [CalendarTimeline](shared/feature-tasks/src/commonMain/kotlin/com/lifeos/feature/tasks/CalendarTimeline.kt) زمان‌ها را برای [DaySchedule](androidApp/src/main/java/com/lifeos/app/DaySchedule.kt) آماده می‌کند. [CalendarStore](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/CalendarStore.kt) تغییر یک رخداد جداگانه و مستثنا کردن همان روز از سری اصلی را در یک تراکنش ثبت می‌کند. آزمون‌ها در [CalendarEventTest](shared/core-domain/src/commonTest/kotlin/com/lifeos/core/domain/planner/CalendarEventTest.kt)، [CalendarTimelineTest](shared/feature-tasks/src/commonTest/kotlin/com/lifeos/feature/tasks/CalendarTimelineTest.kt) و [CalendarStoreTest](shared/core-data/src/jvmTest/kotlin/com/lifeos/core/data/CalendarStoreTest.kt) هستند.

### ۴. اعلان، تعویق و زمان‌بندی مجدد

[EventAlarms](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/planner/EventAlarms.kt) از زمان فعلی، نوبت‌های هشدار، روزهای تعویق و آخرین زمان پردازش، اعلان‌های سررسیده و نزدیک‌ترین موعد بعدی را به دست می‌آورد. [EventCalendar](androidApp/src/main/java/com/lifeos/app/reminder/EventCalendar.kt) عملیات رابط و گیرنده را هماهنگ می‌کند. [AlarmManagerReminderScheduler](androidApp/src/main/java/com/lifeos/app/reminder/AlarmManagerReminderScheduler.kt) موعد را به اندروید می‌دهد. [ReminderReceiver](androidApp/src/main/java/com/lifeos/app/reminder/ReminderReceiver.kt) بعد از راه‌اندازی یا تغییر ساعت وضعیت را بازبینی می‌کند. [EventNotifications](androidApp/src/main/java/com/lifeos/app/reminder/EventNotifications.kt) اعلان عمومی و تعویق را ارائه می‌کند. مجوزها در [NotificationAccess](androidApp/src/main/java/com/lifeos/app/NotificationAccess.kt) مدیریت می‌شوند.

مسیر یادآور عمومی [ReminderTrigger](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/reminder/ReminderTrigger.kt)، [ReminderSnooze](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/reminder/ReminderSnooze.kt) و [RescheduleReminders](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/reminder/RescheduleReminders.kt) در صف یادآورهای شخصی به زمان‌بند تقویم متصل است. رویدادهای تکراری تقویم با EventAlarms مدیریت می‌شوند. برای بررسی قواعد عمومی [ReminderTriggerTest](shared/core-domain/src/commonTest/kotlin/com/lifeos/core/domain/reminder/ReminderTriggerTest.kt) و [SnoozeReminderTest](shared/core-domain/src/commonTest/kotlin/com/lifeos/core/domain/reminder/SnoozeReminderTest.kt) را اجرا کنید.

### ۵. کارها، زیرکارها و کانبان

[TasksModel](androidApp/src/main/java/com/lifeos/app/TasksModel.kt) وضعیت صفحه و عملیات ذخیره را هماهنگ می‌کند. [TaskForm](shared/feature-tasks/src/commonMain/kotlin/com/lifeos/feature/tasks/TaskForm.kt) و [TaskFormPickers](shared/feature-tasks/src/commonMain/kotlin/com/lifeos/feature/tasks/TaskFormPickers.kt) ورودی کار را اعتبارسنجی می‌کنند. [TaskList](shared/feature-tasks/src/commonMain/kotlin/com/lifeos/feature/tasks/TaskList.kt) خروجی جست‌وجو و فیلتر را می‌سازد. [TaskRepositoryImpl](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/repository/TaskRepositoryImpl.kt) کار و زیرکارها را با هم ذخیره می‌کند. [WorkspaceDrag](androidApp/src/main/java/com/lifeos/app/WorkspaceDrag.kt) و [Kanban](androidApp/src/main/java/com/lifeos/app/Kanban.kt) جابه‌جایی را به [Board](shared/feature-tasks/src/commonMain/kotlin/com/lifeos/feature/tasks/Board.kt) می‌رسانند. خروجی، کارت‌های تغییرکرده با ترتیب و تاریخ تکمیل تازه است. [BoardStore](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/BoardStore.kt) جابه‌جایی را به‌صورت یک تراکنش می‌نویسد. آزمون‌های مرجع شامل [TaskFormTest](shared/feature-tasks/src/commonTest/kotlin/com/lifeos/feature/tasks/TaskFormTest.kt)، [TaskListTest](shared/feature-tasks/src/commonTest/kotlin/com/lifeos/feature/tasks/TaskListTest.kt) و [WorkspaceStorageTest](shared/core-data/src/jvmTest/kotlin/com/lifeos/core/data/WorkspaceStorageTest.kt) هستند.

### ۶. پوشه‌ها، تاپیک‌ها و نوشته‌های بلوکی

[TopicTree](shared/feature-tasks/src/commonMain/kotlin/com/lifeos/feature/tasks/TopicTree.kt) از فهرست تاپیک‌ها مسیر پوشه و مقصدهای مجاز را می‌سازد و چرخه‌ها را رد می‌کند. [TopicNotes](shared/feature-tasks/src/commonMain/kotlin/com/lifeos/feature/tasks/TopicNotes.kt)، [TopicTemplates](shared/feature-tasks/src/commonMain/kotlin/com/lifeos/feature/tasks/TopicTemplates.kt) و [TopicPage](shared/feature-tasks/src/commonMain/kotlin/com/lifeos/feature/tasks/TopicPage.kt) محتوای یادداشت، قالب و اطلاعات صفحه را آماده می‌کنند. [TopicBrowser](androidApp/src/main/java/com/lifeos/app/TopicBrowser.kt)، [TopicEditor](androidApp/src/main/java/com/lifeos/app/TopicEditor.kt) و [BlockField](androidApp/src/main/java/com/lifeos/app/BlockField.kt) ورودی کاربر را می‌گیرند. [TopicEntity](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/entity/TopicEntity.kt) تبدیل دادهٔ بلوک‌ها را انجام می‌دهد. آزمون‌ها در [WorkspaceTest](shared/feature-tasks/src/commonTest/kotlin/com/lifeos/feature/tasks/WorkspaceTest.kt)، [TopicMapperTest](shared/core-data/src/commonTest/kotlin/com/lifeos/core/data/entity/TopicMapperTest.kt) و [TopicPageTest](shared/feature-tasks/src/commonTest/kotlin/com/lifeos/feature/tasks/TopicPageTest.kt) هستند.

### ۷. ذخیرهٔ خودکار، تاریخچه و سطل زباله

[TopicAutosave](androidApp/src/main/java/com/lifeos/app/TopicAutosave.kt) تغییرات را با فاصلهٔ ۶۰۰ میلی‌ثانیه و یک نویسنده پردازش می‌کند. ورودی ناقص به شکل پیش‌نویس می‌ماند. [WorkspaceJournal](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/WorkspaceJournal.kt) تغییرهای مرتبط را در یک دسته قرار می‌دهد. [JournalDao](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/JournalDao.kt) آخرین ۵۰ نسخه را برای هر نوشته نگه می‌دارد. [JournalDialog](androidApp/src/main/java/com/lifeos/app/JournalDialog.kt) پیش‌نمایش و بازیابی را انجام می‌دهد. بازگرداندن پیش‌نویس دورریخته‌شده شناسهٔ تازه می‌سازد. برای تغییر این رفتار [WorkspaceJournalTest](shared/core-data/src/jvmTest/kotlin/com/lifeos/core/data/WorkspaceJournalTest.kt) را بررسی کنید.

### ۸. عادت‌ها و پیگیری پیشرفت

[Habit](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/model/Habit.kt) روزهای برنامه را تعریف می‌کند. [HabitRepositoryImpl](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/repository/HabitRepositoryImpl.kt) ثبت روزانه را با شناسهٔ عادت و تاریخ نگه می‌دارد. [HabitProgress](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/habit/HabitProgress.kt) و [HabitStreak](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/habit/HabitStreak.kt) پیشرفت و تداوم را از سوابق محاسبه می‌کنند. [HabitList](shared/feature-tasks/src/commonMain/kotlin/com/lifeos/feature/tasks/HabitList.kt) مدل فهرست را می‌سازد و [HabitsHome](androidApp/src/main/java/com/lifeos/app/HabitsHome.kt) صفحهٔ فعال است. برای تقویم روزهای مجاز و ثبت تکراری [HabitScheduleTest](shared/core-data/src/jvmTest/kotlin/com/lifeos/core/data/HabitScheduleTest.kt) و [HabitStreakTest](shared/core-domain/src/commonTest/kotlin/com/lifeos/core/domain/habit/HabitStreakTest.kt) را ببینید.

### ۹. داده و مهاجرت

[AndroidStorage](shared/core-data/src/androidMain/kotlin/com/lifeos/core/data/AndroidStorage.kt) نقطهٔ اتصال مخزن‌هاست. [AppDatabase](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/AppDatabase.kt) در طرح ۷ دارای ۱۷ جدول است. [EncryptedDatabase](shared/core-data/src/androidMain/kotlin/com/lifeos/core/data/EncryptedDatabase.kt) فایل قبلی را از مسیر [Migrations](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/migration/Migrations.kt) باز می‌کند، تمام سطرها را منتقل و مقصد را دوباره باز می‌کند. شرط حذف فایل قدیمی، برابری داده‌های خوانده‌شده است. خطای کلید نباید به پاک‌سازی خودکار یا ادامهٔ کار در فایل بدون رمز منجر شود.

### ۱۰. پشتیبان‌گیری و بازیابی

[TransferDao](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/TransferDao.kt) کوئری‌های ثابت و [StorageSnapshot](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/StorageSnapshot.kt) تراکنش‌ها و اعتبارسنجی را نگه می‌دارند. [SecureArchive](shared/core-data/src/crypto/kotlin/com/lifeos/core/data/SecureArchive.kt) داده‌ها را با رمز مستقل کاربر داخل [BackupFile](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/backup/BackupFile.kt) قرار می‌دهد. [BackupDocuments](androidApp/src/main/java/com/lifeos/app/security/BackupDocuments.kt) فقط با فایل انتخابی کاربر کار می‌کند و پس از نوشتن، بایت‌ها را دوباره می‌خواند. [SecureArchiveTest](shared/core-data/src/jvmTest/kotlin/com/lifeos/core/data/SecureArchiveTest.kt) مسیر انتقال، خطای رمز، دست‌کاری و بازگشت تراکنش را می‌آزماید.

ابزارهای قبلی [BackupExporter](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/backup/BackupExporter.kt) و [BackupRestorer](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/backup/BackupRestorer.kt) همهٔ جدول‌ها را پوشش نمی‌دهند. برای دکمه‌های رابط از مسیر AndroidStorage استفاده کنید. هنگام افزودن جدول، هم‌زمان طرح Room، مهاجرت، خواندن و درج داده، بررسی خالی بودن، نسخهٔ قالب و آزمون انتقال را بازبینی کنید.

## ماژول‌های مستقل و مرز همکاری

| حوزه | ورودی و خروجی | وضعیت فعلی و آزمون |
|---|---|---|
| داشبورد | [DashboardState](shared/feature-dashboard/src/commonMain/kotlin/com/lifeos/feature/dashboard/DashboardState.kt) و [CardVisibility](shared/feature-dashboard/src/commonMain/kotlin/com/lifeos/feature/dashboard/CardVisibility.kt) دادهٔ کارت‌ها را برای نمایش انتخاب می‌کنند. [CardDestination](shared/feature-dashboard/src/commonMain/kotlin/com/lifeos/feature/dashboard/CardDestination.kt) مقصد را تعیین می‌کند. | خانه با DayOverview فعال است. قرارداد قدیمی کارت‌های مالی مسیر جداگانه دارد. [DashboardStateTest](shared/feature-dashboard/src/commonTest/kotlin/com/lifeos/feature/dashboard/DashboardStateTest.kt) |
| گاوصندوق | [VaultController](shared/feature-vault/src/commonMain/kotlin/com/lifeos/feature/vault/VaultController.kt) وضعیت دسترسی را مدیریت می‌کند. [VaultNoteRepositoryImpl](shared/feature-vault/src/commonMain/kotlin/com/lifeos/feature/vault/VaultNoteRepositoryImpl.kt) با [AndroidKeystoreVaultCipher](shared/feature-vault/src/androidMain/kotlin/com/lifeos/feature/vault/AndroidKeystoreVaultCipher.kt) و [RoomEncryptedVaultStore](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/repository/RoomEncryptedVaultStore.kt) کار می‌کند. | از خانه و بخش تاپیک‌ها با رمز یادداشت‌ها یا بیومتریک باز می‌شود. [VaultControllerTest](shared/feature-vault/src/commonTest/kotlin/com/lifeos/feature/vault/VaultControllerTest.kt) و [VaultCipherContractTest](shared/feature-vault/src/commonTest/kotlin/com/lifeos/feature/vault/VaultCipherContractTest.kt) |
| اعداد و پول | [PersianDigits](shared/core-common/src/commonMain/kotlin/com/lifeos/core/common/PersianDigits.kt) و [MoneyFormat](shared/core-common/src/commonMain/kotlin/com/lifeos/core/common/money/MoneyFormat.kt) نمایش را می‌سازند. واحد ذخیره در [Money](shared/core-common/src/commonMain/kotlin/com/lifeos/core/common/money/Money.kt) ریال صحیح است. نمایش پیامک به تومان است. | تبدیل را در مرز نمایش بررسی کنید. [MoneyFormatTest](shared/core-common/src/commonTest/kotlin/com/lifeos/core/common/money/MoneyFormatTest.kt) |
| حساب و بودجه | [AccountBalance](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/finance/AccountBalance.kt)، [BudgetUsage](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/finance/BudgetUsage.kt)، [DebtTotals](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/finance/DebtTotals.kt) و [SafeToSpend](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/finance/SafeToSpend.kt) از تراکنش‌ها و تعهدات، مانده و ظرفیت خرج می‌سازند. [FinanceHomeViewModel](shared/feature-finance/src/commonMain/kotlin/com/lifeos/feature/finance/FinanceHomeViewModel.kt) وضعیت صفحهٔ مالی را هماهنگ می‌کند. | رابط مالی مستقل است. منطق آن در این مرحله تغییر نکرده. [FinanceRulesRegressionTest](shared/core-domain/src/commonTest/kotlin/com/lifeos/core/domain/finance/FinanceRulesRegressionTest.kt) و [FinanceHomeViewModelTest](shared/feature-finance/src/commonTest/kotlin/com/lifeos/feature/finance/FinanceHomeViewModelTest.kt) |
| بانک و پیامک | [SmsText](shared/feature-sms/src/commonMain/kotlin/com/lifeos/feature/sms/SmsText.kt)، [SmsBankDetect](shared/feature-sms/src/commonMain/kotlin/com/lifeos/feature/sms/SmsBankDetect.kt)، [SmsAmount](shared/feature-sms/src/commonMain/kotlin/com/lifeos/feature/sms/SmsAmount.kt)، [SmsBalance](shared/feature-sms/src/commonMain/kotlin/com/lifeos/feature/sms/SmsBalance.kt) و [SmsDirection](shared/feature-sms/src/commonMain/kotlin/com/lifeos/feature/sms/SmsDirection.kt) متن را تحلیل می‌کنند. | مسئولیت منطق بانکی با همکار است. برنامه متن چسبانده‌شده را پیش‌نمایش می‌دهد. خواندن خودکار پیامک و ثبت خودکار تراکنش در این صفحه انجام نمی‌شود. [SmsPreviewTest](shared/feature-sms/src/commonTest/kotlin/com/lifeos/feature/sms/SmsPreviewTest.kt) |

## اجرای بررسی محلی

از ریشهٔ پروژه در ویندوز و با JDK 21 و Android SDK 36، دستور زیر را برای کامپایل رابط، بررسی کتابخانه‌ها و اجرای آزمون‌ها اجرا کنید. این دستور APK تحویلی نمی‌سازد.

```powershell
.\gradlew.bat :androidApp:processPreviewResources :androidApp:compilePreviewKotlin :androidApp:checkPreviewDuplicateClasses :androidApp:mergePreviewNativeLibs allTests
```

برای تغییر خاص در داده‌ها، آزمون‌های ماژول با دستور ` .\gradlew.bat :shared:core-data:jvmTest ` اجرا می‌شوند. نتیجهٔ این آزمون‌ها وضعیت سخت‌افزار گوشی را تعیین نمی‌کند.
