# Release Gates — معیارهای الزام‌آور پیش از فروش و انتشار عمومی
وضعیت فعلی: طرح معیار، هیچ تست جدیدی اجرا نشده است. صدور مجوز انتشار فقط توسط مالک. مسیرهای مالی قفل‌اند؛ تست رگرسیون مصنوعی و read-only مجاز با هماهنگی، اصلاح ممنوع.

## G0 — کنترل توسعه
- [ ] مالک Coordinator، policy branch و merge را مشخص کند؛ main protected (required PR/review/status, no force push, no bypass غیرضروری)، coord/mdr دارای writer کنترل‌شده و fast-forward CAS؛ سیاست GitHub نیاز تنظیم انسانی دارد، این سند آن را اعمال نمی‌کند.
- [ ] CI-01 PR validation جدا (lint/unit/assemble/test synthetic) و بدون publish؛ release فقط signed tag/workflow_dispatch مالک، least privilege workflow token؛ workflow موجود روی push main/master release می‌سازد. تا اصلاح، PRها draft/held؛ حتی merge مستندات ممکن است release بسازد.
- [ ] هر PR با scope claim، diff review، tests، dependency/lock scan، evidence، no secrets، no Finance changes؛ ثبت ledger بعد از merge.
- [ ] release artifact reproducible، stable signing key تحت کنترل مالک و پشتیبان محافظت‌شده، versionCode monotonic، compatibility نسخه فعلی و کانال توزیع، store policy. Debug signing یا انتشار APK غیرمجاز ممنوع.

## G1 — پایداری گوشی و داده
- [ ] Unit tests تاریخ، timezone، year boundary، state/business logic، input limits. Instrumentation Compose/navigation، rotation/process death، low-memory، low-storage، reboot و permission denied. Device matrix حداقل API26، نسخه میانی، API35+ واقعی و گوشی ضعیف.
- [ ] Room migration از همه نسخه‌های supported به newest، snapshot schema version 9 و migration chain، DBهای synthetic با counts و integrity قبل/بعد؛ عدم حذف user data؛ destructive fallback حذف/محدود فقط پس از ایجاد coverage؛ backup/restore test و forward migration. Finance داده/رفتار تغییر نکند؛ regression verified، در صورت نیاز به تغییر stop.
- [ ] Goals persistence، habit logs واقعی، health history، تقویم واقعی، backup کامل و حفاظت vault؛ ویژگی آماده‌نیست را با owner approval hide/restrict نه ادعای تکمیل. No placeholder/synthetic stats in paid production. Battery/ANR/startup profiling، UI آفلاین بدون شبکه.

## G2 — API/Sync
- [ ] API contract schema version و validation؛ tenant auth tests با دو کاربر و request tampering، authorization برای هر entity؛ rate limits، payload limit (including decompression)، timeout، log redaction و no-store sensitive.
- [ ] atomic local entity/outbox؛ kill app/server قبل/بعد commit و ACK؛ duplicate UUID/replay same hash no double mutation، different hash reject؛ 2 دستگاه همزمان، clock skew، stale baseVersion، delete vs update، cursor/tombstone expiry، cursor reset snapshot+delta، pending preserved، N/N-1 protocol، pagination stable; all synthetic.
- [ ] Airplane mode، Wi-Fi/mobile switch، metered، poor network، 401 refresh race، 403/422، 413 split، 429 Retry-After، 5xx، FCM missed، retry jitter، logout/account switch؛ outbox durable after reboot؛ هیچ cross-user cache، no full DB dump. Conflict قابل مشاهده و reversible.
- [ ] بررسی ممنوعیت انتقال داده Finance/SMS/OTP/vault/health/voice در allowlist و telemetry؛ privacy consent، export/delete و access revocation تست شده.

## G3 — امنیت و فروش
- [ ] Threat model (device theft، malicious client، tenant leakage، supply chain، abuse، backup/log leak). Secrets در secret manager نه Git؛ rotating tokens، Keystore و crypto reviewed، actual vault encryption at rest و migration، export/restore، retention. SAST/dependency/license review؛ policy OWASP MASVS مناسب. Critical/High findings unresolved = NO-GO.
- [ ] Purchase/entitlement server verification، renewal/revoke/refund/expired/offline policy، idempotent callbacks، sandbox tests، billing != Finance؛ بدون تایید مالک مدل فروش و store، پرداخت فعال نشود.
- [ ] توضیح حریم خصوصی واقعی در بازار هدف، user consent و data minimization؛ فرآیند حذف/پشتیبانی حساب؛ privacy و store review. عدم ادعای رمزنگاری/AI/sync تا اثبات.

## G4 — ظرفیت و عملیات
- [ ] load profiles مطابق PRODUCTION_ARCHITECTURE: 10k/100k/1M DAU فرضی (peak 14/139/1389 RPS)، target pilot منتخب مالک و 2× پیک آن، realistic read/write ratio, payload، DB size، 30min spikes، ≥8h soak، failure injection DB/queue/worker/Redis/provider، login/retry storm. گزارش throughput/p95/p99/error/saturation/cost; هیچ ظرفیت تضمینی قبل از اندازه‌گیری.
- [ ] هدف موقت pilot: p95<=500ms/p99<=1500ms non-AI، 5xx<=1%، 429 جدا، online pending p95<60s after foreground enqueue؛ alert DB pool wait/backlog oldest age, errors, disk utilization, slow query، 429، cost/DAU. Compare baseline; اصلاح bottleneck با claim جدا.
- [ ] Backup encrypted/off-site، PITR در صورت نیاز، restore روی isolated environment و اندازه‌گیری RPO/RTO (هدف پیشنهادی <=15min/4h)، incident runbook، rollback plan، secrets rotation و data deletion. Log retention/redaction. Pilot single server outage plan؛ برای commercial SLA تصمیم زیرساخت و تست failover.
- [ ] AI isolated quotas/cost budget/count, no PII prompts، graceful degradation. CDN public assets only. Server/DB/worker resource monitoring و capacity expansion triggers.
## G5 — Go/No-go
- [ ] G0–G4 متناسب قابلیت فروخته‌شده با evidence link؛ exception فقط برای غیرcritical با owner record، هیچ bypass امنیت/حذف داده/tenant isolation/signing.
- [ ] Canary پله‌ای (internal سپس 1–5%/25%/100% یا کانال معادل)، health checks، pause/rollback flags، sync API N/N-1. اپ قدیمی ممکن است DB جدید را نتواند بخواند؛ no downgrade destructive، forward-fix مهاجرت و rollback backend compatible. No unapproved public deploy.
- [ ] PR/merge SHA، artifact SHA/signature، CI URL، tests env/results، migration/restore outcomes، load report/assumptions، blockers، owner name/date، next task و incident contact در ledger. وضعیت RELEASED فقط با مشاهده release واقعی، نه ساخت artifact.
مرجع branch protection: https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/managing-protected-branches/about-protected-branches
