# Personal Life OS — Product Roadmap (Android first)
تاریخ: 2026-12-19 | تصمیم مالک: Android-first، PWA برای iPhone در مرحله بعد، Finance فعلاً FROZEN.
مرجع اجرایی [MDR](../../MDR.md)، [WORKSTREAMS](WORKSTREAMS.md)، [WORK_LEDGER](WORK_LEDGER.md)، [RELEASE_GATES](RELEASE_GATES.md). این سند برنامه محصول است؛ مجوز تغییر مسیر قفل‌شده یا ادعای تکمیل نیست. شماره نسخه‌ها پیشنهادی‌اند؛ ترتیب واقعی با dependency و gate تعیین می‌شود.

## محصول و معیار رقابت
هدف: برنامه فارسی RTL و local-first برای برنامه‌ریزی زندگی؛ ثبت سریع، تقویم و اقدام روزانه، پیوند کارها به اهداف و موضوعات، عادت‌ها و مرور پیشرفت واقعی. از الگوهای عمومی عملکرد الهام بگیریم، نه کپی رابط یا دارایی رقبا.
| مرجع رقابتی | درس محصول | تصمیم برای Life OS |
|---|---|---|
| Todoist / TickTick | ثبت سریع وظیفه، فیلتر، یادآوری و برنامه روزانه | inbox، today، موعد واقعی، تکرار، اولویت و جستجو |
| Structured | timeline روزانه | نمای روز ساده، تقویم شمسی/میلادی و زمان‌بندی |
| Notion / Obsidian | نظم موضوعی و اطلاعات مرتبط | topic → goal → task، notes/links؛ بدون پیچیدگی ویرایشگر همه‌منظوره |
| Habitify / Daylio | ثبت و بازخورد روزانه | habit log و history واقعی، streak و نمودار استخراج‌شده از داده |
| Amazing Marvin | تنظیم جریان بهره‌وری | focus و مرور هدفمند، گزینه‌های پیشرفته اختیاری |
این‌ها معیارهای طراحی کیفی‌اند، نه رتبه‌بندی یا benchmark اندازه‌گیری‌شده.

## اولویت‌ها و نسخه‌های پیشنهادی
| نسخه / اولویت | کار | شرط خروج |
|---|---|---|
| 1.8 / P0 | CI-01 کنترل انتشار، امضای سازگار، versionCode افزایشی، migration/restore verification، crash و داده واقعی، vault و backup قابل اعتماد، تست رگرسیون | G0/G1 مرتبط، APK upgrade روی device بدون حذف داده، هیچ critical باز |
| 1.9 / P1 | CAL-01، CORE-01/DB-01 prerequisite، TASK-01: inbox/today/calendar، recurring tasks، reminders، جستجو | نقشه تاریخ/زمان و CRUD واقعی، kill/reboot/permission tests |
| 2.0 / P1 | TOP-01 + GOAL-01: topics، اهداف پایدار و پیوند task/goal | persistence و integrity پس از upgrade/kill |
| 2.1 / P1 | UX: RTL، طراحی مستقل روشن/تاریک، دسترسی، navigation ساده، ثبت سریع | usability review روی گوشی کوچک/ضعیف؛ no fake dashboard |
| 2.2 / P2 | HABIT-01/HEALTH-01/DASH-01: logs روزانه واقعی، focus timer و review | timezone، consistency، privacy، no synthetic stats |
| 2.3 / P2 | AI-01: پیشنهاد برنامه قابل بازبینی، تایید قبل از تغییر، quota، opt-in | SEC/AUTH prerequisites، no raw sensitive data، budget/timeout و graceful fallback |
| 2.4 / P2 | ARCH/SERVER/AUTH/SYNC/BILL/OPS/PERF متناسب انتخاب مالک: API local-first، sync اختیاری، account، entitlement | G2–G4 متناسب قابلیت؛ امنیت و restore و load evidence، no unapproved deploy |
| 3.0 / P3 | PWA مستقل قابل افزودن به Home Screen در iPhone؛ sync و offline cache مجاز | iOS Safari/device tests، محدودیت قابلیت‌های native مشخص، Finance/SMS/Vault خارج از sync پیش‌فرض |
AI قبل از فعال‌سازی تجاری منوط به backend/auth/security لازم است، حتی اگر در طراحی محصول قبل از نسخه 2.4 باشد. طبق معماری canonical پیشنهاد اولیه backend modular monolith Node.js/TypeScript/Fastify + PostgreSQL است؛ ADR و benchmark قبل از تثبیت.

## P0 — اجرای جاری
- [x] ثبت اولویت Android-first و رودمپ در شاخه هماهنگی.
- [x] Hotfix قبلی در main: PR #2 و #3؛ baseline جاری f90ef866f0e18840337b113acf96f307abe49d09.
- [x] اصلاح guard انتشار در PR #4 (کامیت 8dbf1afae1af25bc57f3a8aec2ae1b144674a1b0): فقط workflow_dispatch دستی روی main با publish_release=true؛ پیش‌فرض false؛ PR و push بدون انتشار پس از merge. certificate pin و تست‌های لازم حفظ شده‌اند. بررسی static YAML موفق؛ CI جدید و merge هنوز pending.
- [ ] تایید تست PR #4 و review/merge مالک؛ branch protection و محدودیت دسترسی انتشار توسط مالک.
- [ ] امضای سازگار نسخه قبلی: دریافت امن کلید اصلی از مالک/محیط ساخت قبلی، verify SHA-256 certificate و package/versionCode، upgrade روی گوشی آزمایشی بدون حذف داده. هیچ secret در مخزن یا چت. انتشار تا برطرف‌شدن blocker ممنوع.
- [ ] تکمیل DB migration coverage برای نسخه‌های supported و synthetic upgrade/restore، بررسی vault و کامل بودن backup؛ نیاز claim و shared lock جداگانه طبق MDR.
- [ ] ثبت test matrix، release notes و checkpoint قبل از انتشار.

## KPI و release discipline
هدف پیشنهادی، نه نتیجه اندازه‌گیری: crash-free sessions >=99.5% در پایلوت با رضایت telemetry و عدم ارسال داده حساس؛ صفر data-loss و critical open؛ cold start p95 زیر 2.5s روی دستگاه مرجع تعریف‌شده؛ ثبت task در <=3 تعامل؛ پوشش مسیرهای critical با تست. سنجش retention هفتگی/موفقیت یادآوری و رضایت کاربران پایلوت با داده opt-in. هیچ metric ساختگی یا وعده ظرفیت.
هیچ تغییر Finance، SMS بانکی، یا schema/رفتار مالی بدون مجوز جداگانه. هر PR یک task، claim اتمیک، CI و handoff. عرضه عمومی فقط پس از gate و تصمیم مالک.
