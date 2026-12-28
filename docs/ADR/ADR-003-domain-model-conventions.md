# ADR-003 — قراردادهای مدل دامنه (`core-domain`)

**وضعیت:** پذیرفته‌شده (P1-1)

## تصمیم‌ها
1. **تاریخ:** دامنه فقط `kotlinx.datetime.LocalDate` (میلادی، civil) می‌شناسد؛ جلالی فقط برای نمایش/گزارش (`JalaliDate`). لحظه‌ها `Long` (epoch millis، UTC). هیچ تاریخ `String` و هیچ مقدار پیش‌فرضی که «امروز» را بخواند وجود ندارد (دامنه ساعت ندارد).
2. **شناسه‌ها:** `@JvmInline value class` تایپ‌شده (`AccountId`, `DebtId`, …)؛ دامنه شناسه تولید نمی‌کند.
3. **حالت مشتق ذخیره نمی‌شود:** موجودی حساب، `paid/remaining/isSettled` بدهی، درصد پیشرفت تاپیک، `streak/completedToday` عادت، `isSnoozed/isCompleted` یادآور همگی مشتق‌اند. (قدیمی: `paidAmount`+`isSettled`، `completed`+`status`، `streak` ذخیره‌شده؛ نمونه‌ی ناسازگاری.)
4. **تراکنش = `sealed interface`** با `Expense | Income | Transfer`؛ مبلغ همیشه مثبت و جهت از نوع می‌آید؛ انتقال دو حساب متفاوت دارد و از نوع هزینه/درآمد جداست.
5. **ورودی نامعتبر پرتاب می‌شود (`require`)** در سازنده؛ لایه‌ی ورودی (UI/SMS/Repository) مسئول تبدیل به `Result`/`NEEDS_REVIEW` است (P1-5).
6. **متن فارسی UI در دامنه نیست** (`titleFa` قدیمی حذف شد؛ برچسب‌ها در resource).
7. **پول فقط `Money`** (ریال)؛ قدیمی «تومان» بود.

## نگاشت از مدل‌های قدیمی (حذف/تغییر)
| قدیمی | جدید |
|---|---|
| `ExpenseItem(amount تومان, type)` + `accountName: String` | `Expense/Income/Transfer` + `AccountId` + `Money` ریال |
| `DebtItem.paidAmount, isSettled` | `Debt.payments` ⇒ `paid/remaining/isSettled` مشتق |
| `TaskItem.completed + status`، فیلدهای reminder، `activityLog`، `createdAt` | `Task.status` تنها منبع؛ یادآور جدا؛ حذف log/createdAt |
| `ReminderItem(entityType, entityId, sensitiveAmountToman)` | `Reminder(target: ReminderTarget)`؛ مبلغ حذف (حریم خصوصی) |
| `HabitItem.streak, completedToday` | `Habit` + `HabitCheckIn` |
| `TopicItem.isActive+isArchived, reminderEnabled, topicNote` | `Topic.isArchived` فقط |
| `CategoryBudget` | `Budget` |
| `GoalItem`, `HealthLog`, `VaultNote`, `AiActionDraft`, `ChatMessage`, `RecurringExpenseItem`, `QuickPreset` | خارج از فهرست P1-1؛ در فاز خودشان |

## باز (پیش از schema v1 در P1-3 تصمیم شود)
- دسته‌بندی: `String` (مثل قدیمی) یا موجودیت `Category`؟
- ذخیره‌ی کاندیداهای پیامک `NEEDS_REVIEW` (P2-4) و ترتیب تراکنش‌های هم‌روز (timestamp ثبت).
