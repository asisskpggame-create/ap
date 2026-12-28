# فهرست کد و آزمون‌های Life OS

[راهنمای موتور‌ها](ENGINES.md) · [ممیزی امنیت و سناریوهای آزمون](SECURITY-REVIEW.md) · [تعریف ماژول‌ها](settings.gradle.kts)

این فهرست از پوشه‌های سورس ساخته شده است. هر پیوند فایل اصلی همان نسخه را باز می‌کند. مسیرها نسبی‌اند تا پس از جابه‌جایی پوشه هم کار کنند. برای اشتراک با همکار، پوشهٔ کامل پروژه را کنار این فایل نگه دارید.

| بخش | تعداد فایل Kotlin |
|---|---:|
| [shared/core-common](#core-common) | 20 |
| [shared/core-data](#core-data) | 89 |
| [shared/core-domain](#core-domain) | 63 |
| [shared/feature-dashboard](#feature-dashboard) | 17 |
| [shared/feature-finance](#feature-finance) | 30 |
| [shared/feature-sms](#feature-sms) | 17 |
| [shared/feature-tasks](#feature-tasks) | 28 |
| [shared/feature-vault](#feature-vault) | 23 |
| [androidApp](#androidApp) | 42 |

**main و androidMain** شامل کد مخصوص اندروید هستند. **commonMain** منطق مشترک را دارد. **crypto** کد رمزنگاری مشترک JVM و اندروید است. **commonTest و jvmTest** فایل‌های آزمون و ابزارهای کمکی آن‌ها هستند. فایل‌های تولیدی Gradle و KSP در این شمارش نیامده‌اند.

## core-common

[تنظیمات ماژول](shared/core-common/build.gradle.kts)

### commonMain · core/common

[PersianDigits.kt](shared/core-common/src/commonMain/kotlin/com/lifeos/core/common/PersianDigits.kt)

### commonMain · core/common/calendar

[AnnualOccasions.kt](shared/core-common/src/commonMain/kotlin/com/lifeos/core/common/calendar/AnnualOccasions.kt) · [CalendarDateEngine.kt](shared/core-common/src/commonMain/kotlin/com/lifeos/core/common/calendar/CalendarDateEngine.kt) · [IranCalendar.kt](shared/core-common/src/commonMain/kotlin/com/lifeos/core/common/calendar/IranCalendar.kt) · [JalaliDate.kt](shared/core-common/src/commonMain/kotlin/com/lifeos/core/common/calendar/JalaliDate.kt) · [LunarOccasions.kt](shared/core-common/src/commonMain/kotlin/com/lifeos/core/common/calendar/LunarOccasions.kt) · [SolarOccasions.kt](shared/core-common/src/commonMain/kotlin/com/lifeos/core/common/calendar/SolarOccasions.kt)

### commonMain · core/common/money

[Money.kt](shared/core-common/src/commonMain/kotlin/com/lifeos/core/common/money/Money.kt) · [MoneyFormat.kt](shared/core-common/src/commonMain/kotlin/com/lifeos/core/common/money/MoneyFormat.kt) · [MoneyParsing.kt](shared/core-common/src/commonMain/kotlin/com/lifeos/core/common/money/MoneyParsing.kt) · [MoneyUnit.kt](shared/core-common/src/commonMain/kotlin/com/lifeos/core/common/money/MoneyUnit.kt)

### commonMain · core/common/result

[AppResult.kt](shared/core-common/src/commonMain/kotlin/com/lifeos/core/common/result/AppResult.kt)

### commonTest · core/common

[PersianDigitsTest.kt](shared/core-common/src/commonTest/kotlin/com/lifeos/core/common/PersianDigitsTest.kt)

### commonTest · core/common/calendar

[CalendarDateEngineTest.kt](shared/core-common/src/commonTest/kotlin/com/lifeos/core/common/calendar/CalendarDateEngineTest.kt) · [IranCalendarTest.kt](shared/core-common/src/commonTest/kotlin/com/lifeos/core/common/calendar/IranCalendarTest.kt) · [TodayBoundaryTest.kt](shared/core-common/src/commonTest/kotlin/com/lifeos/core/common/calendar/TodayBoundaryTest.kt)

### commonTest · core/common/money

[MoneyFormatTest.kt](shared/core-common/src/commonTest/kotlin/com/lifeos/core/common/money/MoneyFormatTest.kt) · [MoneyParsingTest.kt](shared/core-common/src/commonTest/kotlin/com/lifeos/core/common/money/MoneyParsingTest.kt) · [MoneyTest.kt](shared/core-common/src/commonTest/kotlin/com/lifeos/core/common/money/MoneyTest.kt)

### commonTest · core/common/result

[AppResultTest.kt](shared/core-common/src/commonTest/kotlin/com/lifeos/core/common/result/AppResultTest.kt)

## core-data

[تنظیمات ماژول](shared/core-data/build.gradle.kts)

### androidMain · core/data

[AndroidStorage.kt](shared/core-data/src/androidMain/kotlin/com/lifeos/core/data/AndroidStorage.kt) · [DeviceKeys.kt](shared/core-data/src/androidMain/kotlin/com/lifeos/core/data/DeviceKeys.kt) · [EncryptedDatabase.kt](shared/core-data/src/androidMain/kotlin/com/lifeos/core/data/EncryptedDatabase.kt)

### commonMain · core/data

[AppDatabase.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/AppDatabase.kt) · [BlockDto.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/BlockDto.kt) · [BoardStore.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/BoardStore.kt) · [CalendarStore.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/CalendarStore.kt) · [JournalDao.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/JournalDao.kt) · [StorageSnapshot.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/StorageSnapshot.kt) · [TransferDao.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/TransferDao.kt) · [WorkspaceExtras.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/WorkspaceExtras.kt) · [WorkspaceJournal.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/WorkspaceJournal.kt)

### commonMain · core/data/backup

[BackupDtos.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/backup/BackupDtos.kt) · [BackupExporter.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/backup/BackupExporter.kt) · [BackupFile.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/backup/BackupFile.kt) · [BackupMapping.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/backup/BackupMapping.kt) · [BackupRestorer.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/backup/BackupRestorer.kt) · [BackupSerializer.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/backup/BackupSerializer.kt) · [BackupSnapshot.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/backup/BackupSnapshot.kt)

### commonMain · core/data/dao

[AccountDao.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/dao/AccountDao.kt) · [BudgetDao.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/dao/BudgetDao.kt) · [DebtDao.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/dao/DebtDao.kt) · [HabitDao.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/dao/HabitDao.kt) · [ReminderDao.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/dao/ReminderDao.kt) · [TaskDao.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/dao/TaskDao.kt) · [TopicDao.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/dao/TopicDao.kt) · [TransactionDao.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/dao/TransactionDao.kt) · [VaultNoteDao.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/dao/VaultNoteDao.kt)

### commonMain · core/data/entity

[AccountEntity.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/entity/AccountEntity.kt) · [BudgetEntity.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/entity/BudgetEntity.kt) · [DebtEntity.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/entity/DebtEntity.kt) · [HabitEntity.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/entity/HabitEntity.kt) · [ReminderEntity.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/entity/ReminderEntity.kt) · [TaskEntity.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/entity/TaskEntity.kt) · [TopicEntity.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/entity/TopicEntity.kt) · [TransactionEntity.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/entity/TransactionEntity.kt) · [VaultNoteEntity.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/entity/VaultNoteEntity.kt)

### commonMain · core/data/migration

[Migrations.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/migration/Migrations.kt)

### commonMain · core/data/repository

[AccountRepositoryImpl.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/repository/AccountRepositoryImpl.kt) · [BudgetRepositoryImpl.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/repository/BudgetRepositoryImpl.kt) · [DebtRepositoryImpl.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/repository/DebtRepositoryImpl.kt) · [HabitRepositoryImpl.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/repository/HabitRepositoryImpl.kt) · [ReminderRepositoryImpl.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/repository/ReminderRepositoryImpl.kt) · [RoomEncryptedVaultStore.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/repository/RoomEncryptedVaultStore.kt) · [StorageCall.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/repository/StorageCall.kt) · [TaskRepositoryImpl.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/repository/TaskRepositoryImpl.kt) · [TopicRepositoryImpl.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/repository/TopicRepositoryImpl.kt) · [TransactionRepositoryImpl.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/repository/TransactionRepositoryImpl.kt) · [TransactionRunner.kt](shared/core-data/src/commonMain/kotlin/com/lifeos/core/data/repository/TransactionRunner.kt)

### commonTest · core/data/backup

[BackupFileTest.kt](shared/core-data/src/commonTest/kotlin/com/lifeos/core/data/backup/BackupFileTest.kt) · [BackupRestorerTest.kt](shared/core-data/src/commonTest/kotlin/com/lifeos/core/data/backup/BackupRestorerTest.kt) · [BackupSerializerTest.kt](shared/core-data/src/commonTest/kotlin/com/lifeos/core/data/backup/BackupSerializerTest.kt)

### commonTest · core/data/entity

[AccountMapperTest.kt](shared/core-data/src/commonTest/kotlin/com/lifeos/core/data/entity/AccountMapperTest.kt) · [BudgetMapperTest.kt](shared/core-data/src/commonTest/kotlin/com/lifeos/core/data/entity/BudgetMapperTest.kt) · [DebtMapperTest.kt](shared/core-data/src/commonTest/kotlin/com/lifeos/core/data/entity/DebtMapperTest.kt) · [HabitMapperTest.kt](shared/core-data/src/commonTest/kotlin/com/lifeos/core/data/entity/HabitMapperTest.kt) · [ReminderMapperTest.kt](shared/core-data/src/commonTest/kotlin/com/lifeos/core/data/entity/ReminderMapperTest.kt) · [TaskMapperTest.kt](shared/core-data/src/commonTest/kotlin/com/lifeos/core/data/entity/TaskMapperTest.kt) · [TopicMapperTest.kt](shared/core-data/src/commonTest/kotlin/com/lifeos/core/data/entity/TopicMapperTest.kt) · [TransactionMapperTest.kt](shared/core-data/src/commonTest/kotlin/com/lifeos/core/data/entity/TransactionMapperTest.kt)

### commonTest · core/data/repository

[AccountRepositoryImplTest.kt](shared/core-data/src/commonTest/kotlin/com/lifeos/core/data/repository/AccountRepositoryImplTest.kt) · [BudgetRepositoryImplTest.kt](shared/core-data/src/commonTest/kotlin/com/lifeos/core/data/repository/BudgetRepositoryImplTest.kt) · [DebtRepositoryImplTest.kt](shared/core-data/src/commonTest/kotlin/com/lifeos/core/data/repository/DebtRepositoryImplTest.kt) · [FakeDaos.kt](shared/core-data/src/commonTest/kotlin/com/lifeos/core/data/repository/FakeDaos.kt) · [FakeDebtBudgetDaos.kt](shared/core-data/src/commonTest/kotlin/com/lifeos/core/data/repository/FakeDebtBudgetDaos.kt) · [FakeHabitReminderDaos.kt](shared/core-data/src/commonTest/kotlin/com/lifeos/core/data/repository/FakeHabitReminderDaos.kt) · [FakeTaskTopicDaos.kt](shared/core-data/src/commonTest/kotlin/com/lifeos/core/data/repository/FakeTaskTopicDaos.kt) · [HabitRepositoryImplTest.kt](shared/core-data/src/commonTest/kotlin/com/lifeos/core/data/repository/HabitRepositoryImplTest.kt) · [ReminderRepositoryImplTest.kt](shared/core-data/src/commonTest/kotlin/com/lifeos/core/data/repository/ReminderRepositoryImplTest.kt) · [RoomEncryptedVaultStoreTest.kt](shared/core-data/src/commonTest/kotlin/com/lifeos/core/data/repository/RoomEncryptedVaultStoreTest.kt) · [TaskRepositoryImplTest.kt](shared/core-data/src/commonTest/kotlin/com/lifeos/core/data/repository/TaskRepositoryImplTest.kt) · [TopicRepositoryImplTest.kt](shared/core-data/src/commonTest/kotlin/com/lifeos/core/data/repository/TopicRepositoryImplTest.kt) · [TransactionRepositoryImplTest.kt](shared/core-data/src/commonTest/kotlin/com/lifeos/core/data/repository/TransactionRepositoryImplTest.kt)

### crypto · core/data

[LoginRecord.kt](shared/core-data/src/crypto/kotlin/com/lifeos/core/data/LoginRecord.kt) · [PasswordKeys.kt](shared/core-data/src/crypto/kotlin/com/lifeos/core/data/PasswordKeys.kt) · [SecureArchive.kt](shared/core-data/src/crypto/kotlin/com/lifeos/core/data/SecureArchive.kt)

### jvmTest · core/data

[AppDatabaseSmokeTest.kt](shared/core-data/src/jvmTest/kotlin/com/lifeos/core/data/AppDatabaseSmokeTest.kt) · [CalendarStoreTest.kt](shared/core-data/src/jvmTest/kotlin/com/lifeos/core/data/CalendarStoreTest.kt) · [HabitScheduleTest.kt](shared/core-data/src/jvmTest/kotlin/com/lifeos/core/data/HabitScheduleTest.kt) · [IdempotencyDbTest.kt](shared/core-data/src/jvmTest/kotlin/com/lifeos/core/data/IdempotencyDbTest.kt) · [LoginRecordTest.kt](shared/core-data/src/jvmTest/kotlin/com/lifeos/core/data/LoginRecordTest.kt) · [RoomTaskStorageTest.kt](shared/core-data/src/jvmTest/kotlin/com/lifeos/core/data/RoomTaskStorageTest.kt) · [SecureArchiveTest.kt](shared/core-data/src/jvmTest/kotlin/com/lifeos/core/data/SecureArchiveTest.kt) · [TestDatabase.kt](shared/core-data/src/jvmTest/kotlin/com/lifeos/core/data/TestDatabase.kt) · [VaultMigrationSqlTest.kt](shared/core-data/src/jvmTest/kotlin/com/lifeos/core/data/VaultMigrationSqlTest.kt) · [VaultNoteDaoTest.kt](shared/core-data/src/jvmTest/kotlin/com/lifeos/core/data/VaultNoteDaoTest.kt) · [WorkspaceExtrasTest.kt](shared/core-data/src/jvmTest/kotlin/com/lifeos/core/data/WorkspaceExtrasTest.kt) · [WorkspaceJournalTest.kt](shared/core-data/src/jvmTest/kotlin/com/lifeos/core/data/WorkspaceJournalTest.kt) · [WorkspaceStorageTest.kt](shared/core-data/src/jvmTest/kotlin/com/lifeos/core/data/WorkspaceStorageTest.kt)

## core-domain

[تنظیمات ماژول](shared/core-domain/build.gradle.kts)

### commonMain · core/domain/finance

[AccountBalance.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/finance/AccountBalance.kt) · [BudgetUsage.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/finance/BudgetUsage.kt) · [CurrentMonth.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/finance/CurrentMonth.kt) · [DateRange.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/finance/DateRange.kt) · [DebtTotals.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/finance/DebtTotals.kt) · [JalaliMonthRange.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/finance/JalaliMonthRange.kt) · [SafeToSpend.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/finance/SafeToSpend.kt) · [Totals.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/finance/Totals.kt)

### commonMain · core/domain/habit

[HabitProgress.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/habit/HabitProgress.kt) · [HabitStreak.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/habit/HabitStreak.kt)

### commonMain · core/domain/model

[Account.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/model/Account.kt) · [Budget.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/model/Budget.kt) · [Debt.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/model/Debt.kt) · [Habit.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/model/Habit.kt) · [IdempotencyKeys.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/model/IdempotencyKeys.kt) · [Ids.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/model/Ids.kt) · [Reminder.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/model/Reminder.kt) · [Task.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/model/Task.kt) · [Topic.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/model/Topic.kt) · [Transaction.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/model/Transaction.kt) · [VaultNote.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/model/VaultNote.kt)

### commonMain · core/domain/planner

[CalendarEvent.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/planner/CalendarEvent.kt) · [EventAlarms.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/planner/EventAlarms.kt)

### commonMain · core/domain/reminder

[ReminderScheduler.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/reminder/ReminderScheduler.kt) · [ReminderSnooze.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/reminder/ReminderSnooze.kt) · [ReminderTrigger.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/reminder/ReminderTrigger.kt) · [RescheduleReminders.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/reminder/RescheduleReminders.kt) · [SnoozeReminder.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/reminder/SnoozeReminder.kt)

### commonMain · core/domain/repository

[AccountRepository.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/repository/AccountRepository.kt) · [BudgetRepository.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/repository/BudgetRepository.kt) · [DebtRepository.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/repository/DebtRepository.kt) · [EncryptedVaultStore.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/repository/EncryptedVaultStore.kt) · [HabitRepository.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/repository/HabitRepository.kt) · [ReminderRepository.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/repository/ReminderRepository.kt) · [TaskRepository.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/repository/TaskRepository.kt) · [TopicRepository.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/repository/TopicRepository.kt) · [TransactionRepository.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/repository/TransactionRepository.kt) · [VaultNoteRepository.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/repository/VaultNoteRepository.kt)

### commonMain · core/domain/task

[TaskCompletion.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/task/TaskCompletion.kt)

### commonMain · core/domain/topic

[TopicDashboardStats.kt](shared/core-domain/src/commonMain/kotlin/com/lifeos/core/domain/topic/TopicDashboardStats.kt)

### commonTest · core/domain/finance

[AccountBalanceTest.kt](shared/core-domain/src/commonTest/kotlin/com/lifeos/core/domain/finance/AccountBalanceTest.kt) · [BudgetUsageTest.kt](shared/core-domain/src/commonTest/kotlin/com/lifeos/core/domain/finance/BudgetUsageTest.kt) · [CurrentMonthTest.kt](shared/core-domain/src/commonTest/kotlin/com/lifeos/core/domain/finance/CurrentMonthTest.kt) · [DateRangeTest.kt](shared/core-domain/src/commonTest/kotlin/com/lifeos/core/domain/finance/DateRangeTest.kt) · [DebtTotalsTest.kt](shared/core-domain/src/commonTest/kotlin/com/lifeos/core/domain/finance/DebtTotalsTest.kt) · [FinanceRulesRegressionTest.kt](shared/core-domain/src/commonTest/kotlin/com/lifeos/core/domain/finance/FinanceRulesRegressionTest.kt) · [JalaliMonthRangeTest.kt](shared/core-domain/src/commonTest/kotlin/com/lifeos/core/domain/finance/JalaliMonthRangeTest.kt) · [SafeToSpendTest.kt](shared/core-domain/src/commonTest/kotlin/com/lifeos/core/domain/finance/SafeToSpendTest.kt) · [TotalsTest.kt](shared/core-domain/src/commonTest/kotlin/com/lifeos/core/domain/finance/TotalsTest.kt)

### commonTest · core/domain/habit

[HabitStreakTest.kt](shared/core-domain/src/commonTest/kotlin/com/lifeos/core/domain/habit/HabitStreakTest.kt)

### commonTest · core/domain/model

[AccountBudgetDebtTest.kt](shared/core-domain/src/commonTest/kotlin/com/lifeos/core/domain/model/AccountBudgetDebtTest.kt) · [IdempotencyKeysTest.kt](shared/core-domain/src/commonTest/kotlin/com/lifeos/core/domain/model/IdempotencyKeysTest.kt) · [TransactionTest.kt](shared/core-domain/src/commonTest/kotlin/com/lifeos/core/domain/model/TransactionTest.kt) · [VaultNoteTest.kt](shared/core-domain/src/commonTest/kotlin/com/lifeos/core/domain/model/VaultNoteTest.kt) · [WorkModelsTest.kt](shared/core-domain/src/commonTest/kotlin/com/lifeos/core/domain/model/WorkModelsTest.kt)

### commonTest · core/domain/planner

[CalendarEventTest.kt](shared/core-domain/src/commonTest/kotlin/com/lifeos/core/domain/planner/CalendarEventTest.kt)

### commonTest · core/domain/reminder

[ReminderSnoozeTest.kt](shared/core-domain/src/commonTest/kotlin/com/lifeos/core/domain/reminder/ReminderSnoozeTest.kt) · [ReminderTriggerTest.kt](shared/core-domain/src/commonTest/kotlin/com/lifeos/core/domain/reminder/ReminderTriggerTest.kt) · [RescheduleRemindersTest.kt](shared/core-domain/src/commonTest/kotlin/com/lifeos/core/domain/reminder/RescheduleRemindersTest.kt) · [SnoozeReminderTest.kt](shared/core-domain/src/commonTest/kotlin/com/lifeos/core/domain/reminder/SnoozeReminderTest.kt)

### commonTest · core/domain/task

[TaskCompletionTest.kt](shared/core-domain/src/commonTest/kotlin/com/lifeos/core/domain/task/TaskCompletionTest.kt) · [TaskDebtLinkTest.kt](shared/core-domain/src/commonTest/kotlin/com/lifeos/core/domain/task/TaskDebtLinkTest.kt)

### commonTest · core/domain/topic

[TopicDashboardStatsTest.kt](shared/core-domain/src/commonTest/kotlin/com/lifeos/core/domain/topic/TopicDashboardStatsTest.kt)

## feature-dashboard

[تنظیمات ماژول](shared/feature-dashboard/build.gradle.kts)

### commonMain · feature/dashboard

[DayOverview.kt](shared/feature-dashboard/src/commonMain/kotlin/com/lifeos/feature/dashboard/DayOverview.kt) · [PersonalQueue.kt](shared/feature-dashboard/src/commonMain/kotlin/com/lifeos/feature/dashboard/PersonalQueue.kt) · [CardDestination.kt](shared/feature-dashboard/src/commonMain/kotlin/com/lifeos/feature/dashboard/CardDestination.kt) · [CardVisibility.kt](shared/feature-dashboard/src/commonMain/kotlin/com/lifeos/feature/dashboard/CardVisibility.kt) · [DashboardState.kt](shared/feature-dashboard/src/commonMain/kotlin/com/lifeos/feature/dashboard/DashboardState.kt) · [DebtCard.kt](shared/feature-dashboard/src/commonMain/kotlin/com/lifeos/feature/dashboard/DebtCard.kt) · [FinanceCard.kt](shared/feature-dashboard/src/commonMain/kotlin/com/lifeos/feature/dashboard/FinanceCard.kt) · [HabitsCard.kt](shared/feature-dashboard/src/commonMain/kotlin/com/lifeos/feature/dashboard/HabitsCard.kt) · [TasksTodayCard.kt](shared/feature-dashboard/src/commonMain/kotlin/com/lifeos/feature/dashboard/TasksTodayCard.kt)

### commonTest · feature/dashboard

[DayOverviewTest.kt](shared/feature-dashboard/src/commonTest/kotlin/com/lifeos/feature/dashboard/DayOverviewTest.kt) · [CardDestinationTest.kt](shared/feature-dashboard/src/commonTest/kotlin/com/lifeos/feature/dashboard/CardDestinationTest.kt) · [CardVisibilityTest.kt](shared/feature-dashboard/src/commonTest/kotlin/com/lifeos/feature/dashboard/CardVisibilityTest.kt) · [DashboardStateTest.kt](shared/feature-dashboard/src/commonTest/kotlin/com/lifeos/feature/dashboard/DashboardStateTest.kt) · [DebtCardTest.kt](shared/feature-dashboard/src/commonTest/kotlin/com/lifeos/feature/dashboard/DebtCardTest.kt) · [FinanceCardTest.kt](shared/feature-dashboard/src/commonTest/kotlin/com/lifeos/feature/dashboard/FinanceCardTest.kt) · [HabitsCardTest.kt](shared/feature-dashboard/src/commonTest/kotlin/com/lifeos/feature/dashboard/HabitsCardTest.kt) · [TasksTodayCardTest.kt](shared/feature-dashboard/src/commonTest/kotlin/com/lifeos/feature/dashboard/TasksTodayCardTest.kt)

## feature-finance

[تنظیمات ماژول](shared/feature-finance/build.gradle.kts)

### androidMain · feature/finance/ui

[AccountsBalanceCard.kt](shared/feature-finance/src/androidMain/kotlin/com/lifeos/feature/finance/ui/AccountsBalanceCard.kt) · [BudgetReportScreen.kt](shared/feature-finance/src/androidMain/kotlin/com/lifeos/feature/finance/ui/BudgetReportScreen.kt) · [DebtListScreen.kt](shared/feature-finance/src/androidMain/kotlin/com/lifeos/feature/finance/ui/DebtListScreen.kt) · [FinanceFormat.kt](shared/feature-finance/src/androidMain/kotlin/com/lifeos/feature/finance/ui/FinanceFormat.kt) · [FinanceForms.kt](shared/feature-finance/src/androidMain/kotlin/com/lifeos/feature/finance/ui/FinanceForms.kt) · [FinanceHomeScreen.kt](shared/feature-finance/src/androidMain/kotlin/com/lifeos/feature/finance/ui/FinanceHomeScreen.kt) · [FormParts.kt](shared/feature-finance/src/androidMain/kotlin/com/lifeos/feature/finance/ui/FormParts.kt) · [MonthIncomeExpenseCard.kt](shared/feature-finance/src/androidMain/kotlin/com/lifeos/feature/finance/ui/MonthIncomeExpenseCard.kt) · [SafeToSpendCard.kt](shared/feature-finance/src/androidMain/kotlin/com/lifeos/feature/finance/ui/SafeToSpendCard.kt) · [TransactionFilterBar.kt](shared/feature-finance/src/androidMain/kotlin/com/lifeos/feature/finance/ui/TransactionFilterBar.kt) · [TransactionListScreen.kt](shared/feature-finance/src/androidMain/kotlin/com/lifeos/feature/finance/ui/TransactionListScreen.kt)

### commonMain · feature/finance

[AddTransactionState.kt](shared/feature-finance/src/commonMain/kotlin/com/lifeos/feature/finance/AddTransactionState.kt) · [BudgetForm.kt](shared/feature-finance/src/commonMain/kotlin/com/lifeos/feature/finance/BudgetForm.kt) · [DebtForm.kt](shared/feature-finance/src/commonMain/kotlin/com/lifeos/feature/finance/DebtForm.kt) · [EditTransaction.kt](shared/feature-finance/src/commonMain/kotlin/com/lifeos/feature/finance/EditTransaction.kt) · [FinanceHomeState.kt](shared/feature-finance/src/commonMain/kotlin/com/lifeos/feature/finance/FinanceHomeState.kt) · [FinanceHomeStateBuilder.kt](shared/feature-finance/src/commonMain/kotlin/com/lifeos/feature/finance/FinanceHomeStateBuilder.kt) · [FinanceHomeViewModel.kt](shared/feature-finance/src/commonMain/kotlin/com/lifeos/feature/finance/FinanceHomeViewModel.kt) · [MonthlyReport.kt](shared/feature-finance/src/commonMain/kotlin/com/lifeos/feature/finance/MonthlyReport.kt) · [RecordDebtPayment.kt](shared/feature-finance/src/commonMain/kotlin/com/lifeos/feature/finance/RecordDebtPayment.kt) · [SafeToSpendFormula.kt](shared/feature-finance/src/commonMain/kotlin/com/lifeos/feature/finance/SafeToSpendFormula.kt) · [TransactionFilter.kt](shared/feature-finance/src/commonMain/kotlin/com/lifeos/feature/finance/TransactionFilter.kt)

### commonTest · feature/finance

[AddTransactionStateTest.kt](shared/feature-finance/src/commonTest/kotlin/com/lifeos/feature/finance/AddTransactionStateTest.kt) · [EditTransactionTest.kt](shared/feature-finance/src/commonTest/kotlin/com/lifeos/feature/finance/EditTransactionTest.kt) · [FakeFinanceRepositories.kt](shared/feature-finance/src/commonTest/kotlin/com/lifeos/feature/finance/FakeFinanceRepositories.kt) · [FinanceFormsTest.kt](shared/feature-finance/src/commonTest/kotlin/com/lifeos/feature/finance/FinanceFormsTest.kt) · [FinanceHomeViewModelTest.kt](shared/feature-finance/src/commonTest/kotlin/com/lifeos/feature/finance/FinanceHomeViewModelTest.kt) · [RecordDebtPaymentTest.kt](shared/feature-finance/src/commonTest/kotlin/com/lifeos/feature/finance/RecordDebtPaymentTest.kt) · [SafeToSpendFormulaTest.kt](shared/feature-finance/src/commonTest/kotlin/com/lifeos/feature/finance/SafeToSpendFormulaTest.kt) · [TransactionFilterTest.kt](shared/feature-finance/src/commonTest/kotlin/com/lifeos/feature/finance/TransactionFilterTest.kt)

## feature-sms

[تنظیمات ماژول](shared/feature-sms/build.gradle.kts)

### commonMain · feature/sms

[SmsAmount.kt](shared/feature-sms/src/commonMain/kotlin/com/lifeos/feature/sms/SmsAmount.kt) · [SmsBalance.kt](shared/feature-sms/src/commonMain/kotlin/com/lifeos/feature/sms/SmsBalance.kt) · [SmsBankDetect.kt](shared/feature-sms/src/commonMain/kotlin/com/lifeos/feature/sms/SmsBankDetect.kt) · [SmsCard.kt](shared/feature-sms/src/commonMain/kotlin/com/lifeos/feature/sms/SmsCard.kt) · [SmsDirection.kt](shared/feature-sms/src/commonMain/kotlin/com/lifeos/feature/sms/SmsDirection.kt) · [SmsModels.kt](shared/feature-sms/src/commonMain/kotlin/com/lifeos/feature/sms/SmsModels.kt) · [SmsPreview.kt](shared/feature-sms/src/commonMain/kotlin/com/lifeos/feature/sms/SmsPreview.kt) · [SmsRejectRules.kt](shared/feature-sms/src/commonMain/kotlin/com/lifeos/feature/sms/SmsRejectRules.kt) · [SmsText.kt](shared/feature-sms/src/commonMain/kotlin/com/lifeos/feature/sms/SmsText.kt)

### commonTest · feature/sms

[SmsAmountTest.kt](shared/feature-sms/src/commonTest/kotlin/com/lifeos/feature/sms/SmsAmountTest.kt) · [SmsBalanceTest.kt](shared/feature-sms/src/commonTest/kotlin/com/lifeos/feature/sms/SmsBalanceTest.kt) · [SmsBankDetectTest.kt](shared/feature-sms/src/commonTest/kotlin/com/lifeos/feature/sms/SmsBankDetectTest.kt) · [SmsCardTest.kt](shared/feature-sms/src/commonTest/kotlin/com/lifeos/feature/sms/SmsCardTest.kt) · [SmsDirectionTest.kt](shared/feature-sms/src/commonTest/kotlin/com/lifeos/feature/sms/SmsDirectionTest.kt) · [SmsModelsTest.kt](shared/feature-sms/src/commonTest/kotlin/com/lifeos/feature/sms/SmsModelsTest.kt) · [SmsPreviewTest.kt](shared/feature-sms/src/commonTest/kotlin/com/lifeos/feature/sms/SmsPreviewTest.kt) · [SmsRejectTest.kt](shared/feature-sms/src/commonTest/kotlin/com/lifeos/feature/sms/SmsRejectTest.kt)

## feature-tasks

[تنظیمات ماژول](shared/feature-tasks/build.gradle.kts)

### androidMain · feature/tasks/ui

[HabitListScreen.kt](shared/feature-tasks/src/androidMain/kotlin/com/lifeos/feature/tasks/ui/HabitListScreen.kt) · [TaskFormScreen.kt](shared/feature-tasks/src/androidMain/kotlin/com/lifeos/feature/tasks/ui/TaskFormScreen.kt) · [TaskListScreen.kt](shared/feature-tasks/src/androidMain/kotlin/com/lifeos/feature/tasks/ui/TaskListScreen.kt) · [TopicPageScreen.kt](shared/feature-tasks/src/androidMain/kotlin/com/lifeos/feature/tasks/ui/TopicPageScreen.kt)

### commonMain · feature/tasks

[Board.kt](shared/feature-tasks/src/commonMain/kotlin/com/lifeos/feature/tasks/Board.kt) · [CalendarTimeline.kt](shared/feature-tasks/src/commonMain/kotlin/com/lifeos/feature/tasks/CalendarTimeline.kt) · [EventForm.kt](shared/feature-tasks/src/commonMain/kotlin/com/lifeos/feature/tasks/EventForm.kt) · [GregorianPlanner.kt](shared/feature-tasks/src/commonMain/kotlin/com/lifeos/feature/tasks/GregorianPlanner.kt) · [HabitList.kt](shared/feature-tasks/src/commonMain/kotlin/com/lifeos/feature/tasks/HabitList.kt) · [IranPlanner.kt](shared/feature-tasks/src/commonMain/kotlin/com/lifeos/feature/tasks/IranPlanner.kt) · [TaskForm.kt](shared/feature-tasks/src/commonMain/kotlin/com/lifeos/feature/tasks/TaskForm.kt) · [TaskFormPickers.kt](shared/feature-tasks/src/commonMain/kotlin/com/lifeos/feature/tasks/TaskFormPickers.kt) · [TaskList.kt](shared/feature-tasks/src/commonMain/kotlin/com/lifeos/feature/tasks/TaskList.kt) · [TopicNotes.kt](shared/feature-tasks/src/commonMain/kotlin/com/lifeos/feature/tasks/TopicNotes.kt) · [TopicPage.kt](shared/feature-tasks/src/commonMain/kotlin/com/lifeos/feature/tasks/TopicPage.kt) · [TopicTemplates.kt](shared/feature-tasks/src/commonMain/kotlin/com/lifeos/feature/tasks/TopicTemplates.kt) · [TopicTree.kt](shared/feature-tasks/src/commonMain/kotlin/com/lifeos/feature/tasks/TopicTree.kt)

### commonTest · feature/tasks

[CalendarTimelineTest.kt](shared/feature-tasks/src/commonTest/kotlin/com/lifeos/feature/tasks/CalendarTimelineTest.kt) · [EventFormTest.kt](shared/feature-tasks/src/commonTest/kotlin/com/lifeos/feature/tasks/EventFormTest.kt) · [GregorianPlannerTest.kt](shared/feature-tasks/src/commonTest/kotlin/com/lifeos/feature/tasks/GregorianPlannerTest.kt) · [HabitListTest.kt](shared/feature-tasks/src/commonTest/kotlin/com/lifeos/feature/tasks/HabitListTest.kt) · [IranPlannerTest.kt](shared/feature-tasks/src/commonTest/kotlin/com/lifeos/feature/tasks/IranPlannerTest.kt) · [PlanningTest.kt](shared/feature-tasks/src/commonTest/kotlin/com/lifeos/feature/tasks/PlanningTest.kt) · [TaskFormPickersTest.kt](shared/feature-tasks/src/commonTest/kotlin/com/lifeos/feature/tasks/TaskFormPickersTest.kt) · [TaskFormTest.kt](shared/feature-tasks/src/commonTest/kotlin/com/lifeos/feature/tasks/TaskFormTest.kt) · [TaskListTest.kt](shared/feature-tasks/src/commonTest/kotlin/com/lifeos/feature/tasks/TaskListTest.kt) · [TopicPageTest.kt](shared/feature-tasks/src/commonTest/kotlin/com/lifeos/feature/tasks/TopicPageTest.kt) · [WorkspaceTest.kt](shared/feature-tasks/src/commonTest/kotlin/com/lifeos/feature/tasks/WorkspaceTest.kt)

## feature-vault

[تنظیمات ماژول](shared/feature-vault/build.gradle.kts)

### androidMain · feature/vault

[AndroidKeystoreVaultCipher.kt](shared/feature-vault/src/androidMain/kotlin/com/lifeos/feature/vault/AndroidKeystoreVaultCipher.kt) · [KeyguardDeviceAuthenticator.kt](shared/feature-vault/src/androidMain/kotlin/com/lifeos/feature/vault/KeyguardDeviceAuthenticator.kt)

### androidMain · feature/vault/ui

[SecureWindow.kt](shared/feature-vault/src/androidMain/kotlin/com/lifeos/feature/vault/ui/SecureWindow.kt) · [VaultAutoLock.kt](shared/feature-vault/src/androidMain/kotlin/com/lifeos/feature/vault/ui/VaultAutoLock.kt) · [VaultListScreen.kt](shared/feature-vault/src/androidMain/kotlin/com/lifeos/feature/vault/ui/VaultListScreen.kt) · [VaultLockedScreen.kt](shared/feature-vault/src/androidMain/kotlin/com/lifeos/feature/vault/ui/VaultLockedScreen.kt) · [VaultNoteFormScreen.kt](shared/feature-vault/src/androidMain/kotlin/com/lifeos/feature/vault/ui/VaultNoteFormScreen.kt)

### commonMain · feature/vault

[CredentialDeviceAuthenticator.kt](shared/feature-vault/src/commonMain/kotlin/com/lifeos/feature/vault/CredentialDeviceAuthenticator.kt) · [DeviceAuth.kt](shared/feature-vault/src/commonMain/kotlin/com/lifeos/feature/vault/DeviceAuth.kt) · [VaultCipher.kt](shared/feature-vault/src/commonMain/kotlin/com/lifeos/feature/vault/VaultCipher.kt) · [VaultController.kt](shared/feature-vault/src/commonMain/kotlin/com/lifeos/feature/vault/VaultController.kt) · [VaultLock.kt](shared/feature-vault/src/commonMain/kotlin/com/lifeos/feature/vault/VaultLock.kt) · [VaultNoteForm.kt](shared/feature-vault/src/commonMain/kotlin/com/lifeos/feature/vault/VaultNoteForm.kt) · [VaultNoteRepositoryImpl.kt](shared/feature-vault/src/commonMain/kotlin/com/lifeos/feature/vault/VaultNoteRepositoryImpl.kt) · [VaultUiState.kt](shared/feature-vault/src/commonMain/kotlin/com/lifeos/feature/vault/VaultUiState.kt)

### commonTest · feature/vault

[CredentialDeviceAuthenticatorTest.kt](shared/feature-vault/src/commonTest/kotlin/com/lifeos/feature/vault/CredentialDeviceAuthenticatorTest.kt) · [UnlockVaultTest.kt](shared/feature-vault/src/commonTest/kotlin/com/lifeos/feature/vault/UnlockVaultTest.kt) · [VaultCipherContractTest.kt](shared/feature-vault/src/commonTest/kotlin/com/lifeos/feature/vault/VaultCipherContractTest.kt) · [VaultControllerTest.kt](shared/feature-vault/src/commonTest/kotlin/com/lifeos/feature/vault/VaultControllerTest.kt) · [VaultLockTest.kt](shared/feature-vault/src/commonTest/kotlin/com/lifeos/feature/vault/VaultLockTest.kt) · [VaultNoteFormTest.kt](shared/feature-vault/src/commonTest/kotlin/com/lifeos/feature/vault/VaultNoteFormTest.kt) · [VaultNoteRepositoryImplTest.kt](shared/feature-vault/src/commonTest/kotlin/com/lifeos/feature/vault/VaultNoteRepositoryImplTest.kt) · [VaultUiStateTest.kt](shared/feature-vault/src/commonTest/kotlin/com/lifeos/feature/vault/VaultUiStateTest.kt)

## androidApp

[تنظیمات ماژول](androidApp/build.gradle.kts)

### main · app

[LifeTheme.kt](androidApp/src/main/java/com/lifeos/app/LifeTheme.kt) · [Glass.kt](androidApp/src/main/java/com/lifeos/app/Glass.kt) · [LiquidArt.kt](androidApp/src/main/java/com/lifeos/app/LiquidArt.kt) · [DashboardHome.kt](androidApp/src/main/java/com/lifeos/app/DashboardHome.kt) · [DashboardPanels.kt](androidApp/src/main/java/com/lifeos/app/DashboardPanels.kt) · [DashboardSearch.kt](androidApp/src/main/java/com/lifeos/app/DashboardSearch.kt) · [WorkspaceNavigation.kt](androidApp/src/main/java/com/lifeos/app/WorkspaceNavigation.kt) · [PersonalReminders.kt](androidApp/src/main/java/com/lifeos/app/PersonalReminders.kt) · [VaultHome.kt](androidApp/src/main/java/com/lifeos/app/VaultHome.kt) · [BlockField.kt](androidApp/src/main/java/com/lifeos/app/BlockField.kt) · [CalendarDetails.kt](androidApp/src/main/java/com/lifeos/app/CalendarDetails.kt) · [CalendarHome.kt](androidApp/src/main/java/com/lifeos/app/CalendarHome.kt) · [CalendarSearch.kt](androidApp/src/main/java/com/lifeos/app/CalendarSearch.kt) · [CalendarViews.kt](androidApp/src/main/java/com/lifeos/app/CalendarViews.kt) · [DaySchedule.kt](androidApp/src/main/java/com/lifeos/app/DaySchedule.kt) · [EventDialogs.kt](androidApp/src/main/java/com/lifeos/app/EventDialogs.kt) · [EventEditor.kt](androidApp/src/main/java/com/lifeos/app/EventEditor.kt) · [HabitTracker.kt](androidApp/src/main/java/com/lifeos/app/HabitTracker.kt) · [HabitsHome.kt](androidApp/src/main/java/com/lifeos/app/HabitsHome.kt) · [JournalDialog.kt](androidApp/src/main/java/com/lifeos/app/JournalDialog.kt) · [Kanban.kt](androidApp/src/main/java/com/lifeos/app/Kanban.kt) · [MainActivity.kt](androidApp/src/main/java/com/lifeos/app/MainActivity.kt) · [NotificationAccess.kt](androidApp/src/main/java/com/lifeos/app/NotificationAccess.kt) · [SmsPreview.kt](androidApp/src/main/java/com/lifeos/app/SmsPreview.kt) · [TasksHome.kt](androidApp/src/main/java/com/lifeos/app/TasksHome.kt) · [TasksModel.kt](androidApp/src/main/java/com/lifeos/app/TasksModel.kt) · [TopicAutosave.kt](androidApp/src/main/java/com/lifeos/app/TopicAutosave.kt) · [TopicBrowser.kt](androidApp/src/main/java/com/lifeos/app/TopicBrowser.kt) · [TopicMedia.kt](androidApp/src/main/java/com/lifeos/app/TopicMedia.kt) · [TopicEditor.kt](androidApp/src/main/java/com/lifeos/app/TopicEditor.kt) · [TopicThread.kt](androidApp/src/main/java/com/lifeos/app/TopicThread.kt) · [TopicsHome.kt](androidApp/src/main/java/com/lifeos/app/TopicsHome.kt) · [WorkspaceDrag.kt](androidApp/src/main/java/com/lifeos/app/WorkspaceDrag.kt)

### main · app/reminder

[AlarmManagerReminderScheduler.kt](androidApp/src/main/java/com/lifeos/app/reminder/AlarmManagerReminderScheduler.kt) · [DayNotice.kt](androidApp/src/main/java/com/lifeos/app/reminder/DayNotice.kt) · [EventCalendar.kt](androidApp/src/main/java/com/lifeos/app/reminder/EventCalendar.kt) · [EventNotifications.kt](androidApp/src/main/java/com/lifeos/app/reminder/EventNotifications.kt) · [ReminderReceiver.kt](androidApp/src/main/java/com/lifeos/app/reminder/ReminderReceiver.kt)

### main · app/security

[BackupDocuments.kt](androidApp/src/main/java/com/lifeos/app/security/BackupDocuments.kt) · [Credentials.kt](androidApp/src/main/java/com/lifeos/app/security/Credentials.kt) · [SecurityModel.kt](androidApp/src/main/java/com/lifeos/app/security/SecurityModel.kt) · [SecurityScreens.kt](androidApp/src/main/java/com/lifeos/app/security/SecurityScreens.kt)
