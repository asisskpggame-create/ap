# WORK_LEDGER Handoff Bundle (`main @ f261b9a`)

این فایل آماده انتقال به شاخه هماهنگی `coord/mdr` است (چون این محیط دسترسی write/push به GitHub ندارد، هیچ تغییر مستقیمی روی `coord/mdr` یا `main` ارسال نشده است).

## وضعیت خط مبنا (تأییدشده از remote)
- **`main` فعلی:** `9e3c1f85c132f20af9ff18b0a9602f27b8d07ba8` — **CI `verify` شکست خورده** (ورود فایل‌های قدیمی `com/example/*` و تغییر `gradle`/`res`).
- **آخرین پایه سالم قبل از `9e3c1f8`:** `f261b9a07a71f8ec1e20648b6ebd04e0db7531b5` (`verify` موفق؛ `device-tests` روی `VaultMigrationDeviceTest` شکست خورده؛ لاگ کامل به دلیل عدم احراز هویت `HTTP 403` در دسترس نبود).
- **`coord/mdr`:** `79bfb19218232b7c0946fee2e384094d46e9a090` (PR #1 draft)
- **`FINANCE`:** `FROZEN` — در هیچ‌یک از پچ‌ها تغییر نکرده است.

## خلاصه ۳ شاخه مستقل تولیدشده (بدون تداخل و بدون تغییر Finance)

| Task | وضعیت پیشنهادی در دفتر | شاخه | فایل پچ | فایل‌های تغییرکرده |
|---|---|---|---|---|
| `ARCH-01` | `PR_READY` (پس از ثبت claim) | `feat/arch-01` | `docs/mdr-handoff/01-feat-arch-01.patch` | `docs/architecture/ADR-001-backend-sync-data-taxonomy.md`, `docs/architecture/openapi-v1.yaml`, `docs/architecture/threat-model.md` |
| `CAL-01` | `PR_READY` (پس از ثبت claim و اجرای CI اندروید) | `feat/cal-01` | `docs/mdr-handoff/02-feat-cal-01.patch` | `app/src/main/java/com/example/personallifeos/util/calendar/CalendarDateEngine.kt`, `app/src/main/java/com/example/personallifeos/ui/screens/CalendarScreen.kt`, `app/src/test/java/com/example/personallifeos/calendar/CalendarDateEngineTest.kt` |
| `TOP-01` | `PR_READY` (پس از ثبت claim و اجرای CI اندروید) | `feat/top-01` | `docs/mdr-handoff/03-feat-top-01.patch` | `app/src/main/java/com/example/personallifeos/ui/screens/TopicsScreen.kt`, `app/src/test/java/com/example/personallifeos/topics/TopicsFilterTest.kt` |

## بلوک‌های آماده Claim / Handoff برای `docs/mdr/WORK_LEDGER.md`

```yaml
- task_id: ARCH-01
  claim_id: ARCH-01-20261218
  owner: ai-session/gemini-helium
  status: PR_READY
  base_main_sha: f261b9a07a71f8ec1e20648b6ebd04e0db7531b5
  coord_head_at_claim: 79bfb19218232b7c0946fee2e384094d46e9a090
  feature_branch: feat/arch-01
  write_paths:
    - docs/architecture/**
  shared_lock: NONE
  finance_touched: false
  dependencies: []
  test_evidence:
    - "OpenAPI YAML syntax validation via Python (to be run on CI)"
    - "Static review against main@f261b9a (Room v10, VaultCrypto, LocalPreferences)"

- task_id: CAL-01
  claim_id: CAL-01-20261218
  owner: ai-session/gemini-helium
  status: PR_READY
  base_main_sha: f261b9a07a71f8ec1e20648b6ebd04e0db7531b5
  coord_head_at_claim: 79bfb19218232b7c0946fee2e384094d46e9a090
  feature_branch: feat/cal-01
  write_paths:
    - app/src/main/java/com/example/personallifeos/util/calendar/CalendarDateEngine.kt
    - app/src/main/java/com/example/personallifeos/ui/screens/CalendarScreen.kt
    - app/src/test/java/com/example/personallifeos/calendar/CalendarDateEngineTest.kt
  read_contracts: [TaskItem, JalaliDate, PersianUtils.JALALI_MONTH_NAMES, PersianUtils.formatPersianNumber, CalendarScreen signature]
  shared_lock: NONE
  finance_touched: false
  dependencies: []
  limitations:
    - "JDK 21 / Gradle not installed in AI Studio container; ./gradlew testDebugUnitTest must run on GitHub Actions CI before merge."

- task_id: TOP-01
  claim_id: TOP-01-20261218
  owner: ai-session/gemini-helium
  status: PR_READY
  base_main_sha: f261b9a07a71f8ec1e20648b6ebd04e0db7531b5
  coord_head_at_claim: 79bfb19218232b7c0946fee2e384094d46e9a090
  feature_branch: feat/top-01
  write_paths:
    - app/src/main/java/com/example/personallifeos/ui/screens/TopicsScreen.kt
    - app/src/test/java/com/example/personallifeos/topics/TopicsFilterTest.kt
  read_contracts: [TopicItem, TaskItem, TopicDashboardStats.compute, TopicsScreen signature]
  shared_lock: NONE
  finance_touched: false
  dependencies: []
  limitations:
    - "JDK 21 / Gradle not installed in AI Studio container; ./gradlew testDebugUnitTest must run on GitHub Actions CI before merge."
```

## دستورات اعمال و ارسال توسط مالک (روی سیستم محلی دارای دسترسی GitHub)

```bash
git fetch origin main coord/mdr

# 1. ARCH-01
git checkout -b feat/arch-01 f261b9a07a71f8ec1e20648b6ebd04e0db7531b5
git am /path/to/docs/mdr-handoff/01-feat-arch-01.patch
git push -u origin feat/arch-01

# 2. CAL-01
git checkout -b feat/cal-01 f261b9a07a71f8ec1e20648b6ebd04e0db7531b5
git am /path/to/docs/mdr-handoff/02-feat-cal-01.patch
git push -u origin feat/cal-01

# 3. TOP-01
git checkout -b feat/top-01 f261b9a07a71f8ec1e20648b6ebd04e0db7531b5
git am /path/to/docs/mdr-handoff/03-feat-top-01.patch
git push -u origin feat/top-01
```

پس از ارسال، برای هر شاخه یک PR جداگانه به سمت `main` باز کنید و منتظر اجرای CI اندروید (`testDebugUnitTest` و `assembleDebug`) بمانید. هیچ merge بدون تأیید مالک و پاس‌شدن CI انجام نشود.
