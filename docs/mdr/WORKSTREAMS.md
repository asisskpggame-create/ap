# Workstreams — تقسیم توسعه و قفل مسیرها
مرجع وضعیت زنده WORK_LEDGER.md در coord/mdr است. این ماتریس scope پیشنهادی است نه claim. قبل از هر کار main تازه، diff باز و مسیرهای واقعی بررسی شوند. A=app/src/main/java/com/example/personallifeos/؛ T=app/src/test/java/com/example/personallifeos/؛ مسیر جدید با **future** مشخص شده. هیچ wildcard مجوز عبور از Freeze یا تغییر قرارداد مشترک نیست.

## 1. مسیرهای واقعاً قابل موازی‌سازی فعلی
| Task | نقش پیشنهادی | Write فقط | Read/contract ثابت | شرط پذیرش |
|---|---|---|---|---|
| CAL-01 | AI-A / این گفتگو | A/ui/screens/CalendarScreen.kt؛ A/util/calendar/** (جدید)؛ T/calendar/** جدید | TaskItem، signature composable، PersianUtils read-only | تاریخ واقعی شمسی/میلادی، leap/year boundary، timezone و navigation؛ unit test، بدون تغییر مالی |
| TOP-01 | AI-B / همکار | A/ui/screens/TopicsScreen.kt و A/ui/screens/TopicManagementSheets.kt (UI-only)؛ تست اختصاصی جدید | Models, VM, callbacks, task persistence بدون تغییر | empty/loading، مدیریت UI topic، rotation، no callback/API change؛ تست task flow |
| ARCH-01 | AI سوم/AI-B به جای TOP | docs/architecture/** جدید: ADR فقط | کل کد read-only، PRODUCTION_ARCHITECTURE و MDR read-only | OpenAPI draft، threat model، ADR backend/sync، جدول تصمیم/ابهام، owner review |

CAL-01 و TOP-01 write path تقاطع ندارند؛ در snapshot هر دو از قراردادهای shared موجود استفاده می‌کنند و تا ثابت بمانند می‌توانند همزمان انجام شوند. TOP-01 با TASK-01 همزمان نیست (flow مشترک). ARCH-01 با هر دو مستقل است. اگر حتی یکی signature/DAO/model/Gradle/navigation را لازم دانست، stop و scope جدید/قفل جدا با Coordinator. «امن» یعنی scope محدود و بررسی معنایی، نه تضمین نبودن هر conflict. ابتدا دو lane واقعی؛ مالک task انتخاب کند و remote claim انجام شود. 
## 2. مراحل و وابستگی‌ها
| ID | وابستگی/قفل | کار و محدوده مجاز پس از claim | پذیرش و handoff |
|---|---|---|---|
| CI-01 | مالک + قفل Release | .github/workflows/** و policy مرتبط؛ PR tests را از release جدا کند؛ فقط tag/manual تاییدشده برای انتشار | اجرای PR بدون release، signing/permissions/release guard؛ owner approve |
| CORE-01 | completion/stop CAL, TOP؛ Coordinator + SHARED lock | A/ui/viewmodel/**، A/ui/PersonalLifeOsApp.kt، A/data/model/Models.kt، A/data/repository/**؛ contracts/usecases/features جدید؛ PersianUtils فقط با مجوز Finance | interface tests و behavior parity؛ Finance diff/integration بررسی؛ بدون تغییر مالی |
| DB-01 | CORE-01 + DB lock، مجوز مالک به shared migration | A/data/local/**، Gradle/schema exports/test migration؛ حذف destructive fallback پس از migration coverage | upgrade مسیرهای supported/schema v9 و داده synthetic، fallback کنترل‌شده؛ عدم حذف Finance؛ migration serial |
| TASK-01 | CORE-01، DB-01، TOP-01 merge/stop؛ DB lock اگر schema | A/ui/screens/TasksScreen.kt، A/ui/screens/TopicManagementSheets.kt در scope task، feature/tasks/** future + T/tasks/**؛ reminder/notification مشترک lock | CRUD/persistence، task-topic integrity، alarm/reminder tests؛ linkedDebtId و مالی untouched |
| GOAL-01 | CORE-01, DB-01؛ DB lock | کد feature/goals/** future، صفحه goal مرتبط و entity/dao/migration فقط در قفل | persistence after kill/reboot، upgrade، validation |
| HABIT-01 | CORE-01, DB-01؛ DB lock + heatmap lock | feature/habits/** future، habit log و heatmap واقعی؛ API shared با DASH/HEALTH هماهنگ | daily log، timezone، streak واقعی و تست consistency |
| HEALTH-01 | CORE-01, DB-01؛ DB lock + heatmap lock | feature/health/** future، صفحه سلامت و history محلی مجاز | روزهای واقعی و history؛ local-only، no telemetry sensitive |
| DASH-01 | GOAL/TASK/HABIT/HEALTH قراردادهای stable | A/ui/screens/DashboardScreen.kt، feature/dashboard/** future، shared heatmap فقط با lock | aggregate صحیح، no fake stats، تست rendering/throughput |
| SERVER-01 | ARCH-01 ADR تایید، قبل/همزمان DB/CORE در صورت استقلال | server/** future، server/tests/** و docs/architecture/server/**؛ هیچ root package/Android/release server تغییر نکند | local reproducible infra، OpenAPI/auth mocks، PostgreSQL migrations/integration، no public deploy |
| SEC-01 | ADR A02/A05 + DB/CORE؛ shared lock | feature/security/** future، secure local storage، vault/backup با scope دقیق، auth config؛ finance ممنوع | security tests، encrypt actual data، migration/restore/revoke، data consent/retention |
| AUTH-01 | SERVER-01 + SEC-01 requirements، contract approved | feature/auth/** future و server auth module مجاز با توافق server owner؛ Android shared files lock | token lifecycle/revoke/tenant isolation/offline policy |
| SYNC-01 | SERVER-01، AUTH-01، SEC-01، DB-01؛ approved A03; DB+shared lock | feature/sync/** future، outbox/DAO migrations locked، server/sync/** future؛ صرف دامنه‌های opt-in | idempotency, cursor, conflict, retention, metered/retry, crash/upgrade tests |
| BILL-01 | AUTH-01، SERVER-01، owner model/store، SEC requirements | feature/billing/** future و server/billing/** future؛ entitlement جدا از Finance | test purchase/revoke/verify، retry & webhook/receipt dedup؛ no Finance changes |
| AI-01 | AUTH-01/SEC-01، قرارداد entitlement/limits | feature/assistant/** future، server/ai/** future؛ UI/VM adapter under lock | timeout, quotas, consent, no raw sensitive data, no unauthorized writes |
| OPS-01 | SERVER-01, A05 | infra/** future، docs/ops/**؛ deploy only owner authorized | capacity measurement, backup restore, observability and alert runbook |
| PERF-01 | feature acceptance + server/sync | tests/perf/** future، reports/perf/**؛ اصلاح feature صرفاً task جدا/claim | baseline/profiling/2x peak, bottleneck evidence |
| RELEASE-01 | CI, SEC, AUTH/BILL as chosen, SYNC/OPS/PERF, critical feature gates | release policy, metadata/signing only under owner lock | تمام RELEASE_GATES، owner approval و staged rollout |

M4 توصیفی است: security prerequisites قبل از activation/cloud sync؛ server implementation می‌تواند مستقل باشد، ولی integration/permission/persistence سری است. بعد از CORE-01 و DB-01 می‌توان pure feature UI/domain changes و server module را موازی کرد؛ schema migration هر بار یک writer. Server paths پس از ADR دقیق و claim مشخص شوند؛ module isolation به تنهایی اجازه تغییر common server contracts/auth/dependencies نیست.
## 3. قفل‌های انحصاری
- SHARED: A/ui/viewmodel/MainViewModel.kt، A/ui/PersonalLifeOsApp.kt، A/MainActivity.kt، A/data/model/Models.kt، A/data/repository/LifeOsRepository.kt، A/util/PersianUtils.kt؛ signature state/navigation مشترک.
- DB: A/data/local/**، migrations، schema export، Room version و Gradle مرتبط. هر migration یک writer، merge قبل از شماره بعد، no destructive fallback.
- UI-COMMON: A/ui/theme/**، A/ui/components/AppDesignSystem.kt، AppSvgIcons.kt، HabitStreakHeatmap.kt؛ موضوع تغییر appearance/contract سراسری.
- BUILD/RELEASE: .github/workflows/**، app/build.gradle.kts، gradle/**، root Gradle config، Manifest، APK server و signing؛ owner approve.
- NOTIFY: A/notification/**، receiver/service/widget و permission changes؛ ممکن است Finance را متاثر کند، نیاز owner check.
- FINANCE = FROZEN: A/ui/screens/ExpensesScreen.kt؛ تمام BankSms*، BankVisualSelectorSheet.kt، A/sms/**، A/ui/components/SmsScanner.kt و RecurringExpenseModal.kt؛ BankSms tests؛ Expense/Debt/BankConfig/SmsProcessingHistory و بخش‌های مربوط در shared code. هر file/path دیگر با رفتار مالی نیز همان قفل است. فقط read در صورت نیاز؛ هیچ تغییر رفتار، schema مالی، مهاجرت یا نشر داده مالی بدون تصمیم جدید.
- قرارداد server: API schema/auth/dedup/tenant/storage/dependency config قفل مشترک؛ modules جدا فقط تا interface ثابت. 
## 4. Merge order & handoff
CAL/TOP مستقل؛ هر merge main به‌علت workflow کنونی release ممکن است، پس تا CI-01/مالک فعال شدن سیاست امن، PR نگه‌دار. سپس CORE و DB ترتیب مشخص، featureهای وابسته از main به‌روز؛ migration بعدی بعد از migration قبلی. ARCH/SERVER می‌توانند PR مستقل بسازند ولی API contract قبل از Android integration freeze و version شود. بعد از هر merge، Coordinator main SHA جدید و dependency readiness را در ledger ثبت می‌کند. shared locks تا merge/review یا explicit abandon آزاد نمی‌شوند. هیچ مسیر "آزاد" بدون claim/writer validation نیست.
