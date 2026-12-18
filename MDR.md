# Personal Life OS — Master Development Roadmap (MDR)
## مرجع مشترک تجاری‌سازی و همکاری چند توسعه‌دهنده / AI

**نسخه سند:** 1.0.0 | **تاریخ:** 2026-12-18
**خط مبنای بررسی:** main @ 06c1b5f21a078d6bd60d04458d128d9f9a1d7853 (اپ 1.7.0R)
**نوع این تغییر:** مستندات و برنامه مصوب‌نشده برای پیاده‌سازی؛ هیچ کد اجرایی تغییر نکرده است.
**مالک نهایی تصمیم محصول/انتشار:** مالک مخزن؛ Coordinator یک نفر از طرف او با نام مشخص در دفتر کار.
**تصمیم فعلی مالک:** بخش Finance و عملیات مالی/پیامک بانکی قفل است. این سند مجوز تغییر آن نیست.

این سند نقطه شروع هر توسعه‌دهنده و هر هوش مصنوعی است. مستندهای قبلی APP_ROADMAP_FA.md و FEATURE_INVENTORY.md و ROADMAP_PROGRESS.md تاریخی‌اند و ادعاهای آن‌ها به تنهایی دلیل پیاده‌سازی یا تست امروز نیستند. مرجع وضعیت واقعی، کد commit مبنا و شواهد جدید است؛ پس از هر merge، دفتر کار به‌روز شود.

## 0. قبل از شروع هر کار
1. تازه‌ترین وضعیت main و شاخه هماهنگی **coord/mdr** را بخوان؛ حتی اگر این فایل در main موجود نبود، نسخه روی coord/mdr مرجع عملیاتی است.
2. AGENTS.md، این MDR.md، [BASELINE](docs/mdr/BASELINE.md)، [WORKSTREAMS](docs/mdr/WORKSTREAMS.md)، [WORK_LEDGER](docs/mdr/WORK_LEDGER.md) و سند مرتبط با کار را بخوان.
3. شاخه و PRهای باز و مسیرهای تغییرکرده را بررسی کن؛ از روی نام فایل تنها نتیجه نگیر.
4. شناسه Task را از WORKSTREAMS انتخاب کن. مالک، scope مجاز، فایل‌های مشترک، dependencies، base SHA و branch را با پروتکل رزرو اتمیک در WORK_LEDGER ثبت کن.
5. تا وقتی وضعیت CLAIMED برای خودت تأیید نشده **کدنویسی نکن**. وضعیت FREE صرفاً نامزد است؛ نه رزرو و نه مجوز تغییر مشترک.
6. کار را در شاخه اختصاصی از main تازه شروع کن، PR کوچک بساز، تست و diff را بررسی کن. مستندات و handoff را در دفتر کار ثبت کن. هیچ force-push، انتشار خودکار یا merge بدون تأیید مالک.
7. اگر مسیر یا قرارداد مشترک تغییر می‌کند، متوقف شو؛ Coordinator رزرو انحصاری و ترتیب merge را مشخص می‌کند.

## 1. سندها و مسئولیت
| فایل | نقش |
|---|---|
| [AGENTS.md](AGENTS.md) | قواعد لازم برای هر عامل و توسعه‌دهنده |
| [docs/mdr/BASELINE.md](docs/mdr/BASELINE.md) | عکس وضعیت کد، منابع و ریسک‌های واقعی |
| [docs/mdr/PRODUCTION_ARCHITECTURE.md](docs/mdr/PRODUCTION_ARCHITECTURE.md) | معماری گوشی/سرور، کش، sync، امنیت، ظرفیت و هزینه |
| [docs/mdr/WORKSTREAMS.md](docs/mdr/WORKSTREAMS.md) | بسته‌های کاری، مرز write، ترتیب پیش‌نیاز و تست |
| [docs/mdr/WORK_LEDGER.md](docs/mdr/WORK_LEDGER.md) | تنها دفتر زنده claim، وضعیت، تصمیم‌ها و handoff |
| [docs/mdr/RELEASE_GATES.md](docs/mdr/RELEASE_GATES.md) | معیار پذیرش، CI، انتشار، SLO و آزمون بار |

**مرجع زنده:** https://github.com/asisskpggame-create/ap/tree/coord/mdr
دفتر زنده روی coord/mdr است؛ اگر MDR در main هم ادغام شد، آن نسخه snapshot است. کارهای اجرایی از main منشعب می‌شوند، نه از coord/mdr. Coordinator از ادغام کل سابقه شاخه هماهنگی در شاخه feature اجتناب کند؛ لینک ledger کافی است.

## 2. تصویر مقصد (پیشنهاد، نه وضعیت فعلی)

~~~mermaid
flowchart TD
    UI[Compose UI] --> VM[Feature ViewModel]
    VM --> UC[Use cases / repositories]
    UC --> ROOM[(Room on device)]
    UC --> OUT[(Persistent outbox)]
    OUT --> WM[WorkManager + bounded sync]
    WM -->|Delta push / pull over TLS| API[Stateless API]
    API --> AUTH[Auth / entitlement]
    API --> PG[(PostgreSQL / durable truth)]
    API -. optional cache .-> REDIS[(Redis when justified)]
    PG --> JOB[Durable background jobs]
    JOB --> FCM[FCM invalidation only]
    JOB --> AI[AI provider / constrained tools]
    FCM -. wake hint .-> WM
~~~

گوشی: نمایش، محاسبات دامنه، تقویم، انجام وظایف، عادت و داده‌های آفلاین مجاز؛ UI از Room/Flow می‌خواند.
سرور: احراز هویت، حق اشتراک، همگام‌سازی اختیاری دیتاهای مجاز، پردازش سنگین و AI با محدودیت، پشتیبان کنترل‌شده. سرور منبع وضعیت مشترک چند دستگاه است؛ Room منبع نمایش روی دستگاه. هیچ درخواست پیش‌نیاز دائمی برای صرف بازکردن UI نیست.
اصل: **ارسال Delta/Mutation، نه ارسال کل cache یا کل دیتابیس.**
Finance، SMS خام، OTP، یادداشت محرمانه و تاریخچه سلامت/صدا به‌صورت پیش‌فرض به سرور ارسال نمی‌شوند. هر مسیر مالی یا داده حساس نیاز به ADR و تأیید جداگانه مالک دارد.

## 3. مسیر اجرای مرحله‌ای
| مرحله | خروجی | قید |
|---|---|---|
| M0 | baseline، مالکیت، ثبت کار و CI ایمن | ابتدا |
| M1 | CAL-01 تاریخ واقعی؛ TOP-01 UI تاپیک؛ ARCH-01 طراحی سرور | موازی با scope محدود |
| M2 | CORE-01 جداسازی ViewModel/contract؛ DB-01 مهاجرت و حفاظت داده | انحصاری/ترتیبی |
| M3 | TASK-01، GOAL-01، HABIT-01، HEALTH-01، DASH-01 | بعد از قرارداد مشترک؛ هر مهاجرت سری |
| M4 | SERVER-01، SYNC-01، AUTH-01، BILL-01 و SEC-01 | backend جدا، اتصال نهایی به ترتیب |
| M5 | AI-01، OPS-01، PERF-01، RELEASE-01 | تست/پایلوت، سپس انتشار تجاری |

تاخیر در یک lane نباید کل پروژه را متوقف کند، مگر dependency یا قفل مشترک داشته باشد. M1 فاز توسعه واقعی نیست تا مالک Task را انتخاب و رزرو کند.
Financial lane = FROZEN. هر تغییر در مسیرهای مشترک منوط به بررسی رگرسیون مالی بدون تغییر رفتار، و تأیید مالک است.

## 4. تعریف Done
- شواهد کد و تست در PR؛ build و تست مورد نیاز موفق یا blocker صریح؛ هیچ عدد، قابلیت یا تست ساختگی.
- نصب/upgrade روی دستگاه واقعی برای تغییر حساس قبل از release؛ تست آفلاین، چند دستگاه و خطاهای شبکه در Sync.
- عدم حذف داده، عدم تغییر Finance، عدم نشر secret/PII، diff محدود به scope.
- Release notes، PR URL، SHA، تغییر contract و اقدام بعدی در ledger. وضعیت MERGED فقط پس از مشاهده merge واقعی؛ VERIFIED فقط با شواهد تست.
- هدف تجاری «امنیت و قابلیت اعتماد» است نه تعداد feature.

## 5. تصمیم‌هایی که هنوز باید مالک محصول بگیرد
مدل درآمد (خرید/اشتراک)، store/بازار هدف و کشورهای کاربران، سطح sync و privacy/رضایت کاربران، بودجه سرور، SLO نهایی و RPO/RTO، provider/region قابل دسترسی و سیاست قطع اشتراک. در نبود این موارد فقط فرضیه طراحی و benchmark تعیین شده، نه تعهد ظرفیت یا خرید سرور.

این مخزن public است. رمز، توکن، اطلاعات مشتری، SMS، dump دیتابیس، آدرس خصوصی سرور و داده‌های واقعی تست نباید در Markdown، Issue، PR یا Git قرار گیرند.
