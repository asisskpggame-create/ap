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

## 8. دستور شروع برای هر AI جدید (الزامی)
این سند را همراه MDR.md، AGENTS.md، WORKSTREAMS، WORK_LEDGER، PRODUCTION_ARCHITECTURE و RELEASE_GATES بخوان. سپس main و coord/mdr تازه، PRها، شاخه‌ها، CI و release واقعی را بررسی کن. وضعیت تاریخی بالا جایگزین بررسی زنده نیست. فهرست قابلیت‌ها را با مسیر سورس، مدل داده، UI، تست و وضعیت implemented/partial/missing/verified ثبت کن. هیچ قابلیت را صرف وجود صفحه یا mock کامل ندان. اولویت P0 مقدم است؛ کار مستقل فقط طبق dependency و claim مجاز. هر task باید owner، scope دقیق، base SHA، acceptance criteria، rollback و evidence داشته باشد. claim اتمیک و read-back قبل از کدنویسی؛ PR کوچک؛ بدون force push، merge، deploy یا تغییر Finance بدون مجوز. پایان هر مرحله ledger را با SHA، نتیجه تست، blocker و next action به‌روز کن. در تعارض اسناد، تصمیم صریح جدید مالک و سیاست canonical MDR ملاک است؛ ابهام را ثبت و قبل از تغییر مشترک حل کن.

## 9. چشم‌انداز و کاربران
محصول برای مدیریت زندگی فردی، دانشجو، کارمند، فریلنسر و خانواده در آینده؛ ابتدا کاربر فارسی‌زبان و استفاده شخصی. مسیر اصلی: ثبت سریع → مرتب‌سازی inbox → برنامه امروز → انجام/تعویق → مرور هفتگی → پیشرفت هدف. برنامه باید بدون حساب و اینترنت برای امکانات محلی کار کند. نه شبکه اجتماعی، نه ERP، نه جایگزین پزشک یا مشاور مالی. همکاری خانوادگی، چندکاربره و اشتراک‌گذاری فقط پس از طراحی مجوز و رضایت مستقل. مزیت: فارسی/شمسی واقعی، سادگی، مالکیت داده، اتصال ماژول‌ها. معیار رقبا: علاوه بر جدول بالا Google Calendar برای تداخل و recurrence، Microsoft To Do برای My Day، Loop Habit Tracker برای تاریخچه آفلاین، Bitwarden برای الگوی امنیت vault؛ این‌ها الهام طراحی هستند نه ادعای ممیزی نسخه جاری رقبا. قبل از هر redesign، سه جریان مشابه رقبا را با تاریخ و منبع مستند کن.

## 10. قرارداد محصول و پذیرش ماژول‌ها
| ماژول | نیاز عملیاتی | پذیرش حداقلی |
|---|---|---|
| Inbox/Tasks | CRUD، اولویت، موعد، مدت، زیرکار، تگ، تکرار، تکمیل/لغو/تعویق، undo | بدون duplicate، حفظ داده بعد از kill/reboot، جستجوی فارسی و فیلتر ترکیبی، recurrence بدون تولید مضاعف |
| Calendar | روز/هفته/ماه، شمسی/میلادی، all-day و زمان‌دار، امروز و ناوبری، تداخل | تست نوروز، اسفند کبیسه/غیرکبیسه، نیمه‌شب، timezone و DST؛ تاریخ نامعتبر رد شود |
| Topics/Goals | موضوع، آرشیو، هدف، milestone، پیوند وظیفه، پیشرفت | آرشیو حذف نیست؛ درصد از داده واقعی؛ رفتار حذف/انتقال و روابط مشخص |
| Habits | برنامه روزهای هفته، ثبت/اصلاح روز، streak و heatmap | تاریخچه پایدار؛ روزهای غیرموعد streak را خراب نکنند؛ تست timezone |
| Focus | timer، pause/resume، session history | زمان از ساعت monotonic در جلسه و بازیابی امن پس از توقف؛ بدون شمارش دوباره |
| Notes/Review | یادداشت، پیوند موضوع، جستجو، مرور هفتگی | متن قابل export؛ حذف و undo مشخص؛ گزارش از داده واقعی |
| Health/Mood | ثبت اختیاری، Health Connect در اندروید با مجوز | لغو مجوز بدون crash؛ عدم تشخیص پزشکی؛ داده حساس پیش‌فرض محلی |
| Finance/SMS/Vault | حفظ رفتار موجود | FROZEN برای Finance/SMS؛ تست رگرسیون مجاز بدون تغییر رفتار؛ vault فقط scope مصوب؛ هیچ داده حساس در log/AI/sync پیش‌فرض |
| Dashboard | امروز، عقب‌افتاده، هدف، عادت، اقدام سریع | empty/loading/error واقعی، بدون عدد ساختگی؛ هر شاخص به منبع داده قابل ردیابی |
| Settings/Backup | زبان، تقویم، تم، export/import، کنترل حریم خصوصی | backup نسخه‌دار، integrity check، preview restore، rollback/عدم overwrite در شکست |

## 11. معماری آماده آینده، بدون بازنویسی زودهنگام
Android: Kotlin/Compose، ViewModel و state یک‌طرفه، repository/domain مستقل از UI، Room و migration صریح، WorkManager برای کار قابل تعویق و API مناسب یادآوری دقیق با مجوز. وابستگی‌ها به سمت domain؛ منطق تاریخ، recurrence و validation با unit test مستقل. جداسازی تدریجی با ADR و تست؛ نه big-bang rewrite. شناسه پایدار، timestamps UTC برای instant، local date برای all-day، timezone IANA برای برنامه زمانی؛ مدل تاریخ شمسی صرفاً نمایش نیست و باید قرارداد recurrence مشخص باشد. API آینده با OpenAPI نسخه‌دار و fixture مشترک بین Kotlin و TypeScript؛ نیاز به اجرای مستقیم Kotlin در وب نیست. backend پیشنهادی Fastify/TypeScript + PostgreSQL modular monolith مطابق سند معماری؛ انتخاب نهایی بعد از ADR. قرارداد sync: outbox پایدار، idempotency key، cursor/delta، revision، tombstone، retry/backoff، conflict policy per entity، حذف حساب و export. عدم استفاده از last-write-wins کور برای داده حساس؛ حل تعارض قابل مشاهده. ابتدا single-user local، سپس sync opt-in. مهاجرت داده محلی به حساب باید preview و رضایت داشته باشد و بدون اینترنت کارهای اصلی متوقف نشوند.

## 12. iPhone / PWA / Desktop — تعهد مسیر آینده
هدف: کاربر آیفون از لینک HTTPS در Safari وارد شود و با Share → Add to Home Screen برنامه را نصب کند؛ بدون انتشار App Store یا عضویت پولی توسعه‌دهنده اپل برای این مسیر. هزینه احتمالی دامنه، هاست، سرور و سرویس اعلان جداست. PWA مستقل responsive با TypeScript/React پیشنهادی، manifest (name/icons/start_url/scope/display standalone)، service worker نسخه‌دار، IndexedDB برای داده مجاز، cache shell، offline queue و recovery. iOS storage ممکن است پاک شود؛ backup/sync اختیاری و هشدار روشن، نه وعده دوام برابر Room. Web Push روی نسخه‌های پشتیبانی‌شده iOS برای Home Screen با permission و محدودیت سیستم؛ یادآوری آفلاین دقیق، اجرای دائمی پس‌زمینه، خواندن SMS بانکی، Health Connect و دسترسی native کامل معادل اندروید نیستند. قابلیت غیرقابل‌دسترسی را پنهان یا با مسیر دستی مشخص جایگزین کن. Vault/Finance/SMS به‌صورت پیش‌فرض خارج از sync و PWA؛ انتقال بعدی فقط تصمیم مالک و threat model. وب دسکتاپ همان PWA responsive؛ native iOS یا desktop wrapper فقط با ADR تجاری آینده.
Gate: Android P0 پایدار، قرارداد domain/API و auth/sync/security تاییدشده، HTTPS، تست Safari واقعی روی حداقل دو نسخه iOS پشتیبانی‌شده و گوشی واقعی، نصب/حذف/آپدیت، airplane mode، offline edits و reconnect، conflict بین Android/iPhone، storage eviction، logout، permission denied، RTL، keyboard/safe area و accessibility. تست Chrome/Firefox/Edge دسکتاپ و Android. هیچ ادعای parity یا انتشار تا evidence. اکنون فقط طراحی قرارداد و جلوگیری از coupling؛ ساخت PWA بعد از تایید مالک.

## 13. طراحی و دسترسی
Material 3 به‌عنوان پایه Android؛ design tokens مشترک رنگ/فاصله/تایپوگرافی/حالت‌ها برای وب آینده، نه الزام یکسان بودن پیکسل‌ها. ناوبری پیشنهادی امروز، برنامه، افزودن، مالی موجود، بیشتر؛ تست کاربری قبل از تثبیت. ثبت سریع حداکثر سه تعامل، progressive disclosure، RTL واقعی با متن ترکیبی فارسی/لاتین، اعداد و تاریخ محلی، اندازه متن سیستم، TalkBack، contrast WCAG AA هدف، touch target 48dp Android، صفحه کوچک و landscape. تمام صفحه‌ها loading/empty/error/offline/permission states؛ هیچ دکمه نمایشی بدون عملکرد. رشته‌ها resource-based برای زبان انگلیسی آینده. تغییرات UI مالی ممنوع مگر مجوز مالک.

## 14. امنیت، داده و AI
Threat model: دستگاه گم‌شده، backup لو رفته، token theft، tenant isolation، malicious import، prompt injection، dependency compromise. Keystore برای کلید Android، TLS برای شبکه، least privilege، رمزنگاری داده حساس متناسب مدل تهدید، redaction logs، secret فقط در secret manager، rotation/revocation، rate limit و audit بدون محتوای شخصی. export/delete و consent شفاف، telemetry opt-in و retention محدود؛ بررسی قوانین بازار هدف پیش از عرضه. backup رمزنگاری‌شده نسخه‌دار با checksum و تست بازیابی؛ عدم destructive migration. AI ابتدا پیشنهاد قابل ویرایش، خلاصه و استخراج تاریخ/وظیفه؛ اجرای تغییر فقط با تایید کاربر، preview diff، undo، validation server/domain، ابزار allowlist، محدودیت هزینه/زمان، عدم ارسال vault/SMS/finance/health بدون مجوز مستقل، بدون secret در prompt. خطای AI نباید CRUD اصلی را مختل کند. مدل و provider قابل تعویض؛ ارزیابی فارسی با مجموعه تست synthetic و معیار hallucination/action accuracy؛ مدل محلی گزینه آینده نه تعهد سخت‌افزاری.

## 15. تست و انتشار
P0: بررسی fresh main و PR #4، unit و instrumentation، امضای قبلی و versionCode، upgrade از نسخه‌های پشتیبانی‌شده با داده مصنوعی، backup/restore، vault lock/unlock و خطای کلید، finance regression بدون تغییر، crash/ANR، low storage، process death و reboot. Test matrix با دستگاه ضعیف/متوسط، min SDK واقعی از Gradle و آخرین Android پشتیبانی‌شده؛ emulator جای تست گوشی واقعی را کامل نمی‌گیرد. CI: lint/static analysis، unit، debug build، device tests، dependency/security review؛ release فقط دستی با مجوز مالک، artifact hash و certificate verify، release notes و rollback plan. rollback اپ با migration سازگار/forward fix؛ downgrade مخرب ممنوع. اگر کلید قبلی پیدا نشد، گزینه migration/export و نصب جداگانه را به مالک ارائه کن؛ بدون حذف برنامه یا تعویض کلید خودسرانه. Definition of Done: معیار پذیرش، تست مثبت/منفی، review diff، CI سبز، docs/ledger، عدم تغییر خارج scope، و شواهد واقعی. وضعیت PR_READY با VERIFIED یکی نیست.

## 16. تجاری‌سازی و عملیات
ابتدا نسخه شخصی/پایلوت رایگان؛ قیمت، پلن، بازار و پرداخت تصمیم مالک بعد از اعتبارسنجی. پیشنهاد: core محلی رایگان، sync/AI پیشرفته اختیاری پولی؛ export/delete و دسترسی به داده شخصی پشت paywall نرود. پیش از پرداخت: entitlement سمت سرور، quota، billing idempotency، refund/cancel، privacy/terms و قوانین کانال توزیع. عدم ذخیره کارت بانکی. محیط dev/staging/prod جدا، monitoring با داده حداقلی، alert، backup restore drill، incident runbook، ظرفیت و هزینه با benchmark؛ هیچ SLA یا درآمد تضمینی. RPO/RTO پس از تعیین نیاز و آزمون ثبت شود.

## 17. ترتیب اجرای قابل واگذاری
P0-A CI-01 (PR #4، وضعیت زنده بررسی شود) → P0-B signing/release owner gate؛ P0-C DB/backup/vault test coverage با shared lock؛ P0-D performance/security smoke و test matrix؛ سپس P0 acceptance. CAL-01 خصوصی می‌تواند فقط با claim و بدون تداخل جلو برود؛ TASK-01/CORE-01/DB-01 با قرارداد مشترک تاییدشده. TOP-01 مستقل UI-only؛ GOAL-01 بعد از integrity contract. UX design audit می‌تواند read-only موازی باشد؛ تغییر navigation/shared tokens با coordinator. HABIT/HEALTH/DASH بعد از data contract؛ AI prototype synthetic قبل از backend مجاز، production بعد از AUTH/SEC. ARCH-01 طراحی read-only آینده؛ SERVER/AUTH/SYNC قبل از PWA sync. هر مرحله به issue/task کوچک با معیار پذیرش تبدیل شود؛ زمان و ظرفیت بعد از audit تخمین زده شود. هیچ مرحله به دلیل شماره نسخه به‌تنهایی مجاز نیست.
## 18. نگهداری سند
این سند زنده است. تاریخ، owner decision، ADR، تغییر اولویت و لینک evidence ثبت شود. وضعیت اجرایی canonical در WORK_LEDGER است؛ رودمپ جایگزین آن نیست. هر AI قبل از ادامه وضعیت زنده را بررسی کند. موارد باز: کلید امضا، coordinator، inventory کامل سورس، supported SDK/device matrix، سیاست retention و sync، انتخاب بازار/قیمت، ADR backend/web. این موارد مانع ادعای بی‌نقص بودن یا آمادگی تجاری‌اند، نه مانع طراحی مرحله‌ای.
