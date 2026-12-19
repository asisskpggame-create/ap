# WORK_LEDGER — دفتر زنده هماهنگی (Single Source of Truth)
**Canonical branch:** coord/mdr | **کد مقصد:** main | **نسخه اولیه:** 1.0.0 / 2026-12-18
این فایل زنده است و باید از remote خوانده و با commit کوچک به همین شاخه به‌روز شود. فایل در feature branch جایگزین این دفتر نیست.

## 1. وضعیت جاری
- Code baseline: main @ 06c1b5f21a078d6bd60d04458d128d9f9a1d7853.
- DOC-00: DOCUMENTED — تحلیل snapshot، معماری پیشنهادی، تقسیم مسیر و release gates تهیه شده‌اند. تغییر اجرایی صفر. ادغام و راه‌اندازی سیاست شاخه‌ها هنوز تایید نشده.
- Coordinator: **UNASSIGNED**؛ مالک پروژه باید یک نفر را معرفی کند (یک نویسنده برای هماهنگی قراردادهای مشترک). تا آن زمان laneهای خصوصی آزاد فقط با claim اتمیک و اجازه مالک، lane مشترک ممنوع.
- Finance = FROZEN؛ قفل مالک محصول، نه یک claim موقت.
- Work claims: هیچ claim اجرایی باز نیست؛ محتوای ذیل پیشنهاد تقسیم است، نه رزرو.
- PRهای باز در زمان snapshot: صفر طبق API (فعالیت بعدی را هر بار بررسی کنید).
- CI: آخرین run مشاهده‌شده success؛ تست در محیط بررسی حاضر اجرا نشده؛ هیچ ادعای device-ready ندارد.

| Task | وضعیت | مالک پیشنهادی | write scope مجاز (خلاصه) | base SHA | branch / PR | last update / lease |
|---|---|---|---|---|---|---|
| DOC-00 | DOCUMENTED | ChatGPT / requester | MDR.md, AGENTS.md, docs/mdr/** | 06c1b5f | coord/mdr / در انتظار review مالک | 2026-12-18 |
| CAL-01 | FREE | AI-A (این گفت‌وگو) | CalendarScreen.kt، util/calendar/** جدید، تست اختصاصی | fresh main | none | none |
| TOP-01 | FREE | AI-B (همکار) | TopicsScreen.kt, TopicManagementSheets.kt؛ UI-only | fresh main | none | none |
| ARCH-01 | FREE | AI-B یا backend collaborator | docs/architecture/** جدید، فقط طرح contract | fresh main | none | none |
| CI-01 | PR_READY | AI-A / CI-01-20261219-ai-a | .github/workflows/android-apk.yml | f90ef866f0e18840337b113acf96f307abe49d09 | feat/ci-01-p0-release-gate / [PR #4](https://github.com/asisskpggame-create/ap/pull/4) | 2026-12-19; review within 24h |
| FINANCE | FROZEN | Owner | هیچ | - | - | تا تصمیم جدید مالک |
| CORE-01, DB-01, TASK-01, GOAL-01, HABIT-01, HEALTH-01, DASH-01, SERVER-01, AUTH-01, SYNC-01, BILL-01, SEC-01, AI-01, OPS-01, PERF-01, RELEASE-01 | PLANNED | طبق WORKSTREAMS | طبق WORKSTREAMS | fresh main | none | پیش‌نیازها بررسی شوند |

## 2. تعریف وضعیت
FREE = امکان claim بعد از بررسی؛ CLAIMED = ثبت موفق مالک و lease روی remote؛ IN_PROGRESS = branch موجود؛ BLOCKED = مانع + تصمیم لازم؛ PR_READY = PR و evidence لینک شدند؛ MERGED = merge واقعی با SHA؛ VERIFIED = تست‌های لازم با شواهد؛ ABANDONED = مالک صریحاً آزاد کرده؛ FROZEN = مالک ممنوع کرده؛ DOCUMENTED = سند، نه اجرای feature. PLANNED = نیاز به بررسی پیش‌نیاز. کارهای PLANNED با claim بدون dependency gate آزاد نمی‌شوند.

## 3. الگوریتم claim — ضروری برای جلوگیری از race
همزمانی صرفاً با دو گفتگو حل نمی‌شود. نوشتن این فایل روی یک branch مشترک با compare-and-swap، رزرو یکتا ایجاد می‌کند:
1. fetch main و coord/mdr از remote. SHA فعلی هردو، PRهای باز/شاخه‌های فعال و ledger را بخوان. از task ID و glob + قرارداد shared + dependency استفاده کن؛ اگر دو scope هم‌پوشانی دارند، توقف.
2. خط Task را از FREE یا PLANNED واجد شرط به CLAIMED تغییر بده: نام یکتای developer/AI-session، زمان UTC، base SHA کامل، branch پیشنهادی، write paths دقیق، read dependencies، قفل shared (در صورت تأیید)، lease سررسید پیشنهادی 24 ساعت و link کار. فقط ledger را در commit claim تغییر بده.
3. commit را دقیقا parent=head مشاهده‌شده بساز و **فقط fast-forward** به coord/mdr بفرست. Git CLI: git fetch origin coord/mdr main؛ سپس checkout شاخه کاری ledger از origin/coord/mdr، edit، commit و git push origin HEAD:coord/mdr (نه force). اگر GitHub API استفاده می‌کنی، expected_sha = head مشاهده‌شده و force=false. server-side non-fast-forward/lease rejection یعنی رزرو ناموفق. حتی اگر محتوا متنی merge شود، اتوماتیک merge نکن: reread و دوباره conflict/dependency check انجام بده و claim جدید بساز.
4. پس از push، فایل را از remote بخوان و مالک/claim_id خود را تأیید کن. تا این مرحله هیچ edit اجرایی شروع نشود.
5. feature branch را از main SHA ثبت‌شده بساز، مثلا feat/cal-01-ai-a. هر تغییر scope ابتدا claim را با CAS به‌روز کند. هر PR فقط یک Task؛ PR body شامل task/base/claim_id/paths/tests.
6. heartbeat هنگام شروع، پایان جلسه و قبل از طولانی‌شدن بیش از 24h. زمان انقضا **آزادسازی خودکار نیست**: Coordinator باید PR و صاحب قبلی را بررسی کند، از توقف writer مطمئن شود و سپس claim_id جدید ثبت کند. مالک قبل از push/merge، claim فعّال خود را مجدداً بررسی کند؛ claim ازدست‌رفته → stop. اگر API ابزار CAS ندارد، Coordinator تنها نویسنده ledger/claim باشد و تا تأیید او edit نکن.
7. قبل PR، git fetch origin main؛ بررسی diff واقعی و semantic dependencies با PRهای باز؛ اگر history تغییر کرده، در feature branch merge/rebase امن مطابق سیاست تیم، بدون force-push بدون اجازه؛ conflict را با Coordinator حل کن. بعد از PR، status PR_READY با شواهد و لینک؛ Coordinator یک merge در هر زمان برای shared/contract، سپس status MERGED و SHA و رفع lock، revalidate remaining claims.
8. تغییر گزارش وضعیت، release و decision نیز با همان CAS و commit کوچک؛ اگر نتیجه write مبهم است، read-back قبل از تکرار. هیچ رمز، توکن یا داده مشتری داخل ledger.

### نمونه claim (فقط قالب، claim حقیقی نیست)
~~~yaml
task_id: CAL-01
claim_id: CAL-01-<unique-id>
owner: ai-a/<session-alias>
status: CLAIMED
base_main_sha: <actual full sha>
coord_head_at_claim: <actual full sha>
feature_branch: feat/cal-01-ai-a
write_paths:
  - app/src/main/java/com/example/personallifeos/ui/screens/CalendarScreen.kt
  - app/src/main/java/com/example/personallifeos/util/calendar/**
  - app/src/test/java/com/example/personallifeos/calendar/**
read_contracts: [TaskItem, CalendarScreen composable signature]
shared_lock: NONE
claimed_at_utc: <timestamp>
lease_review_due_utc: <timestamp>
dependencies: []
pr: null
test_evidence: []
blockers: []
~~~

## 4. Handoff پس از هر update
ثبت کنید: Task/claim id؛ owner؛ main base/feature SHA/PR/merge SHA؛ تغییرات فایل‌ها (exact paths) و contract/schema/API تغییرکرده؛ چه چیزهایی دست‌نخورده، مخصوصاً Finance؛ تست واقعی با command, CI link, تعداد PASS/FAIL/SKIPPED، device/OS و محدودیت‌ها؛ کار unfinished و ریسک؛ ترتیب و پیش‌نیاز بعدی؛ handoff agent و تصمیم owner؛ وضعیت جدید و released locks. برای PR_READY قفل تا merge/explicit abandon محفوظ است.
برای rollback از PR/commit revert کنترل‌شده و migration forward-fix استفاده شود؛ هیچ force push یا reset دیتابیس کاربران.
 
## 5. تاریخچه تصمیم
| تاریخ | ID | تصمیم/دلیل | وضعیت |
|---|---|---|---|
| 2026-12-18 | D-001 | Finance و SMS بانکی فعلاً تغییر نکند | الزامی؛ مالک |
| 2026-12-18 | D-002 | Local-first + selective delta sync؛ سرور modular monolith پیشنهادی | Proposal، نیاز ADR و benchmark |
| 2026-12-18 | D-003 | coord/mdr برای claim اتمیک؛ no direct main (انتشار خودکار فعلی) | مرجع این هماهنگی؛ تغییر policy نیاز مالک |
| 2026-12-18 | D-004 | CAL-01 و TOP-01 محدود، نوشتن shared ممنوع؛ ARCH-01 موازی | پیشنهاد تقسیم؛ بدون claim فعال |

### CI-01-20261219-ai-a
Owner requested P0 implementation and roadmap registration. Exclusive BUILD/RELEASE claim limited to .github/workflows/android-apk.yml; read-only Gradle, release metadata and existing certificate expectation; no finance, DB, shared application code, signing secrets, or release deployment. Base f90ef866f0e18840337b113acf96f307abe49d09; coord parent 79bfb19218232b7c0946fee2e384094d46e9a090. Open PR #1 is docs-only. No concurrent workflow claim observed. Owner retains merge/release approval; Coordinator remains unassigned. P0 signing continuity remains blocked until matching original key is provided securely. Lease review within 24 hours; no automatic freeing.

### CI-01 handoff — 2026-12-19
PR #4 / 8dbf1afae1af25bc57f3a8aec2ae1b144674a1b0, workflow-only release guard. Local Python PyYAML parse and 8 static assertions passed; new CI/device results pending. No runtime application, schema, Finance, or secrets modified. No merge or release; owner review required. Signing compatibility blocker remains. BUILD/RELEASE claim held through review. Product roadmap: [PRODUCT_ROADMAP.md](PRODUCT_ROADMAP.md). Next: wait for PR #4 checks, owner approval, matching signing key via secure GitHub secrets, then separate migration/backup work with Coordinator locks.
