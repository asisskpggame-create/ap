# Production Architecture — طرح پیشنهادی برای تجاری‌سازی
نسخه 1.0 / 2026-12-18. این سند قرارداد پیشنهادی برای بحث و ADR است، نه پیاده‌سازی فعلی. مدل کسب‌وکار، کشور، بودجه، DAU واقعی و provider هنوز باز هستند. Finance قفل است.

## 1. تقسیم مسئولیت و معماری
- Compose و Feature ViewModel → use cases/repository → Room/Flow. خواندن UI از Room حتی در قطع اینترنت، منطق تقویم/وظیفه/عادت روی گوشی؛ شبکه نباید پیش‌نیاز نمایش داده باشد. State UI و کارهای قابل بازیابی جدا؛ هیچ HTTP روی main thread؛ query های محدود و indexed و pagination.
- Backend modular monolith پیشنهادی: Node.js LTS/TypeScript + Fastify (یا Kotlin/Ktor با ADR)، PostgreSQL برای داده پایدار، stateless HTTPS API، worker مستقل برای jobها. reverse proxy/TLS، connection pooling محدود، health/readiness، blue-green/canary بعد از رشد. Redis تنها به‌عنوان بهینه‌سازی پس از مشاهده مسئله، نه پیش‌نیاز یا منبع حقیقت. از microservice زودهنگام و Kubernetes برای MVP اجتناب.
- در گوشی، Room داده معتبر قابل‌نمایش، outbox صف پایدار تغییرات باشد. سرور برای دامنه‌های opt-in منبع نسخه مشترک چند دستگاه است. فرآیند boot: بازکردن UI با داده محلی، auth/session در background، pull محدود، sync مستمر. ثبت outbox و write دامنه در یک transaction. No full cache upload.
- احراز هویت توکن کوتاه‌عمر، refresh امن، tenant از هویت تاییدشده (نه userId ورودی). entitlement تجاری server-verified. Payment/BILL-01 با دفتر Finance اپ متفاوت است؛ هیچ تغییر مالی داخلی بدون مجوز. برای Play، purchase token را server-side verify و ثبت revoke/renew idempotent کنید؛ مدل فروش نیاز به تصمیم مالک دارد.
- remote AI تنها برای feature مشخص با رضایت کاربر، context حداقلی و redacted، صف جدا، quota برحسب user/token/cost، timeout و cancel؛ خروجی پیشنهادی، اقدام مخرب/نوشتن فقط پس از اعتبارسنجی/تایید. AI worker حق دسترسی خودسر به database ندارد.

## 2. سیاست داده و حریم خصوصی
| نوع | دستگاه | سرور/کش |
|---|---|---|
| Task, Topic, Goal, Habit مجاز | Room با شناسه پایدار | فقط sync opt-in، مالک tenant |
| تنظیمات UI/تلِمتری | local؛ telemetry opt-in و redacted | صرفاً تنظیمات مجاز؛ metrics بدون متن |
| Finance، SMS خام، OTP و Bank config | محلی؛ وضعیت موجود دست‌نخورده | ممنوع، مگر تصمیم جداگانه مالک و بازبینی امنیت |
| Vault، health history، voice | محلی به‌صورت پیش‌فرض | ممنوع تا ADR/رضایت/رمزنگاری و بررسی سیاست |
| حق اشتراک و حساب | token/entitlement محدود، secure storage | authoritative auth/billing؛ بدون داده مالی داخلی |
| APK و public assets | cache با نسخه/هش | CDN/public؛ از API کاربر جدا |

داده شخصی متفاوت از cache disposable است. حذف cache هرگز Room/outbox یا فایل واقعی کاربران را حذف نکند. token/کلید با Android Keystore و crypto بررسی‌شده؛ plaintext vault فعلی blocker تجاری (ممکن است لازم شود feature تا رفع disabled شود، با تأیید مالک). از فلگ isEncrypted به تنهایی ادعای encryption نکنید. DB encryption راهکار threat model و migration دارد؛ کلید در Git، log یا backup plaintext ممنوع. Export/delete account و retention صریح، reset/revoke روی چند دستگاه و redaction؛ قبل از فروش بازبینی حریم خصوصی و شرایط store در بازار مقصد. داده تست فقط synthetic.

## 3. Cache policy
| لایه | محتوا | راهبرد پیشنهادی |
|---|---|---|
| Android RAM L1 | derived UI و تصویر | LRU bounded، شروع 16–32 MiB مشروط به device heap؛ trim memory، clear on logout، هیچ PII طولانی‌مدت |
| Room disk | source/local entities و outbox | durable؛ transaction، index، paging؛ TTL برای داده واقعی ندارد |
| HTTP client | public metadata/static و catalog غیرحساس | ETag/If-None-Match، 304، TTL 5–15 دقیقه metadata؛ assets fingerprint immutable، 24 ساعت manifest |
| API/Redis L2 (اختیاری) | reference config عمومی و projection غیرحساس | cache-aside، 30–120s + 10–20% jitter، LRU/حد حافظه |
| CDN | public assets/download | فایل هش‌دار immutable، manifest کوتاه TTL؛ private API bypass |

- پاسخ حساس و auth/sync: Cache-Control: private, no-store؛ cache عمومی shared ممنوع. Auth قبل از cache lookup. در صورت cache خصوصی مجاز در آینده key از tenant/user/resource/schema_version/permission_version ساخته شود، invalidation پس از commit، revoke و logout؛ هیچ cross-tenant reuse.
- cache stampede: singleflight per key، jitter expiry، سقف concurrent regenerate، negative cache مختصر فقط برای public 404، circuit breaker؛ stale-while-revalidate فقط برای داده غیرحساس/غیراعتباری. هیچ cached entitlement منقضی به‌عنوان اجازه نوشتن سرور معتبر نیست.
- cache hit/miss، eviction، memory، اندازه response، serialized time و stale age را اندازه بگیرید. ابتدا حذف N+1، index و query optimization؛ Redis فقط اگر p95/cost اندازه‌گیری‌شده بهبود نیاز داشته باشد.
- push به معنی ارسال mutation/delta است، نه ارسال پوشه cache یا کل جدول. response فقط تغییرات از cursor؛ فشرده‌سازی gzip در حجم مناسب (مثلاً >4KiB، benchmark)، محدودیت حجم بعد از decompress.

## 4. Sync protocol و state machine
قرارداد پیشنهادی versioned /v1:
| Endpoint | ورودی / خروجی | ملاحظات |
|---|---|---|
| POST /v1/sync/push | clientId + operations[]؛ ACK/CONFLICT/REJECT per op | schema validation، max 50 ops یا 128 KiB uncompressed |
| GET /v1/sync/pull?cursor=... | changes، nextCursor، hasMore | 200 رکورد یا 256KiB؛ cursor opaque scoped tenant |
| GET /v1/sync/bootstrap | paginated consistent snapshot + watermark | cursor خراب/منقضی یا account جدید؛ outbox حفظ |
| POST /v1/auth/refresh | session refresh | یک refresh هم‌زمان per account |

operation نمونه: operationId UUID، entityId UUID، entityType allowlist، op upsert/delete، baseVersion، payload محدود (نه Finance)، clientSchemaVersion. پس از اولین ارسال payload/operationId immutable؛ تغییر جدید op جدید با dependency؛ ترتیب per entity حفظ. DB محلی outbox pending→in-flight→ACK/removal؛ conflict/blocked/rejected جدا با UI، شمار attempts، nextAttemptAt؛ تا ACK پایدار داده حذف نشود. crash وسط ارسال باعث resend همان ID بعد از بازیابی stale in-flight، نه double mutation.

سرور در transaction واحد: auth/ownership + validation، unique(tenant_id, operation_id) dedup با request hash، بررسی baseVersion فعلی، mutation و افزایش version، change log، ذخیره پاسخ idempotency. تکرار ID با payload ثابت همان نتیجه commit‌شده؛ hash متفاوت 409. tenant sequence commit-ordered با تخصیص سری در scope tenant/قفل کوتاه و بررسی rollback؛ counter global hot spot یا صرف timestamp/cursor بر اساس زمان گوشی ممنوع. در صورت نیاز به throughput بسیار بالا CDC/partition با ADR. پاسخ ACK فقط پس از commit durable. At-least-once delivery و exactly-once effect در محدوده retention تعریف شده؛ dedup حداقل هم‌اندازه window retry/offline؛ client پس از expiration operation ناشناخته را خودکار replay نکند و reconcile کند.

- sync یک inflight per account/device و batch محدود؛ WorkManager unique name per account، constraint NETWORK_CONNECTED، کار حجیم روی unmetered/charging با اجازه؛ foreground debounce 2–5s، periodic best-effort 30–60m + flex/jitter، نه timer دقیق، نه هر ثانیه polling. بعد از user action/foreground/FCM hint، coalesce enqueue. بعد از logout cancel account jobs و جداسازی داده/cache با سیاست محصول؛ هیچ send از account قبلی.
- FCM فقط invalidation hint بدون عنوان، متن یا داده حساس؛ push miss قابل تحمل با periodic/foreground reconcile. Push ثبت و pull cursor ممکن است جدا باشند؛ watermark فقط پس از اعمال batch در transaction ذخیره.
- 408/429/5xx/network: Retry-After را محترم بشمار، exponential full jitter، سقف delay پیشنهادی 15min، 24h بدون موفقیت UI هشدار + کاهش فرکانس (discard ممنوع). 401 یک refresh سپس reauth؛ 403/422/400 permanent → blocked با علت؛ 413 batch split؛ 409 conflict → base/version دریافت و merge فقط فیلدهای مستقل با قرارداد مشخص یا انتخاب کاربر. No blind last-write-wins/delete overwrite. Clock skew تست.
- tombstone اولیه 90 روز، max supported offline پیشنهادی 60 روز؛ expiration با cursor reset، snapshot undo نکند، pending outbox reconcile حفظ شود. snapshot consistent watermark + pages سپس pull delta جدیدتر؛ concurrent writes تست. نسخه compatibility: additive changes، version negotiation، نسخه N/N-1 و حداقل supported قبل از rollout؛ پاسخ unknown field امن.
- account quota، max outstanding operations/size و coalescing قبل از اولین send (فقط safe unsent edits)، محدودیت text و request body، rate limit per tenant/device/IP و global؛ no drop user data on queue full. نمایش وضعیت sync (آخرین موفق، تعداد pending، conflict و retry). 

## 5. جلوگیری از گلوگاه
- API stateless با deadline و max concurrency، queue bounded؛ ارزان‌ترین rejection قبل از query سنگین؛ rate limit و Retry-After. DB pooling محدود (مجموع pool همه replica متناسب با DB max connections)، query timeout، pagination keyset، index tenant_id/entity_id/version/seq، EXPLAIN روی حجم واقعی synthetic. Bulk writes محدود و transaction کوتاه؛ per-tenant lock نه global lock؛ connection و queue pressure رصد شوند.
- وظایف طولانی: ابری job persisted، priority/interactivity budget، worker separate و backpressure، timeout و dead-letter redacted؛ replay idempotent. AI و فایل/دانلود مسیر جدا تا sync کاربران قفل نشود.
- مقیاس افقی API پشت load balancer وقتی CPU/latency/queue نشان دهد. DB ابتدا vertical/index/connection pool، سپس replicas برای read-only مجاز با consistency constraint؛ sharding فقط benchmark و ADR. Replica lag برای sync authoritative خطر دارد؛ pull/push نیاز به consistency مشخص دارند. Redis موقت و قابل rebuild. بدون Redis هم core باید کار کند.
- observability RED (rate/error/duration) + saturation: p50/95/99، req/s per route، 429، CPU/mem/disk I/O، DB locks/pool wait/slow query، queue backlog/oldest age، sync lag، failed batch/conflict/dedup rate، cache hit، bytes/user/dau، AI token/cost. correlation id غیرشخصی؛ no payload/token/notes in logs.
## 6. تخمین اولیه حجم و خرید سرور
فرض اولیه و نه ترافیک واقعی: هر DAU روزانه 6 چرخه sync (هر چرخه 2 درخواست)، peak = 10× میانگین، 12 KB متوسط پاسخ، 20 mutation روزانه/user. egress تنها response sync، ده‌دهی؛ AI، login، download، retries، asset و push جداگانه.
| DAU | HTTP sync/day | متوسط RPS | پیک فرضی RPS | egress/day | mutations/day |
|---:|---:|---:|---:|---:|---:|
| 10,000 | 120,000 | 1.39 | 14 | 1.44 GB | 200,000 |
| 100,000 | 1,200,000 | 13.89 | 139 | 14.4 GB | 2,000,000 |
| 1,000,000 | 12,000,000 | 138.89 | 1,389 | 144 GB | 20,000,000 |

Pilot پیشنهادی: VPS 4 vCPU / 8GB RAM یا معادل، SSD/NVMe، حداقل هزینه، dataset مصنوعی و benchmark؛ ظرفیت تضمین‌شده نیست. API و DB روی یک سرور فقط pilot/داخلی (single point of failure). قبل از فروش عمومی: DB پایدار جدا/managed یا HA متناسب SLA، backup مستقل encrypted + PITR، restore test، TLS، auth/rate limits، uptime. قیمت و region با درخواست مالک و کاربران واقعی؛ انتخاب provider الان نهایی نیست. load test با 2× peak هدف + spikes/overnight soak + retry storm و failure injection، sizing از CPU/p95/pool و storage growth. برآورد هزینه ماهانه = compute + DB/storage/PITR + egress + logs + messaging + AI token + backup + ops; هزینه/DAU و هزینه/کاربر پرداخت‌کننده رصد شود.

SLO موقت برای pilot: API غیر AI p95<=500ms/p99<=1500ms در بار هدف، 5xx <=1% (429 جدا)، sync online pending p95<60s بعد از foreground enqueue؛ backlog و retry storm alert؛ availability هدف 99.9% پس از انتخاب SLA؛ PITR RPO<=15min/RTO<=4h فقط پس از restore test (اگر نداریم، RPO واقعی را اعلام و release gate باز نکنیم). thresholds provisional، نه ضمانت.
## 7. مراجع اولیه و تصمیم‌های باز
- Android offline-first: https://developer.android.com/topic/architecture/data-layer/offline-first
- WorkManager constraints/retry: https://developer.android.com/develop/background-work/background-tasks/persistent/getting-started/define-work
- FCM: https://firebase.google.com/docs/cloud-messaging
- OWASP MASVS storage: https://mas.owasp.org/MASVS/05-MASVS-STORAGE/
- Android Keystore: https://developer.android.com/privacy-and-security/keystore
- RFC 9111 HTTP cache: https://www.rfc-editor.org/rfc/rfc9111.html
- Play Billing integration: https://developer.android.com/google/play/billing/integrate
- اگر Firebase به‌عنوان گزینه بررسی شود scaling/limit را benchmark کنید: https://firebase.google.com/docs/firestore/best-practices

ADR قبل اجرا: A01 backend/region/ownership؛ A02 data taxonomy & consent؛ A03 sync/conflict/retention؛ A04 auth/billing/distribution؛ A05 SLO/backup/security؛ A06 feature version/schema migration. هر ADR مستقل در docs/architecture/؛ decision در WORK_LEDGER.
