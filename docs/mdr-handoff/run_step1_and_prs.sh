#!/usr/bin/env bash
set -euo pipefail

# اسکریپت امن برای اجرای قدم اول و ساخت شاخه‌های PR (بدون force-push و بدون تغییر مستقیم روی main)
# این اسکریپت را روی سیستمی اجرا کنید که به مخزن asisskpggame-create/ap دسترسی push دارد.

PATCH_DIR="${1:-$(cd "$(dirname "$0")" && pwd)}"
BASE_CLEAN_SHA="f261b9a07a71f8ec1e20648b6ebd04e0db7531b5"
BAD_COMMIT="9e3c1f85c132f20af9ff18b0a9602f27b8d07ba8"

echo "1) دریافت آخرین وضعیت origin/main و origin/coord/mdr..."
git fetch origin main coord/mdr

echo "2) ساخت شاخه اصلاحی برای برگرداندن امن کامیت 9e3c1f8 (برای باز کردن PR به main)..."
git checkout -B fix/revert-legacy-9e3c1f8 origin/main
git revert --no-edit "$BAD_COMMIT"
echo "-> برای ارسال: git push -u origin fix/revert-legacy-9e3c1f8"

echo "3) ساخت شاخه ARCH-01 (مستندات معماری و OpenAPI — بدون تداخل با بخش مالی)..."
git checkout -B feat/arch-01 "$BASE_CLEAN_SHA"
git am "$PATCH_DIR/01-feat-arch-01.patch"
echo "-> برای ارسال: git push -u origin feat/arch-01"

echo "4) ساخت شاخه CAL-01 (تقویم و تست واحد — بدون تداخل با بخش مالی)..."
git checkout -B feat/cal-01 "$BASE_CLEAN_SHA"
git am "$PATCH_DIR/02-feat-cal-01.patch"
echo "-> برای ارسال: git push -u origin feat/cal-01"

echo "5) ساخت شاخه TOP-01 (رابط کاربری تاپیک‌ها و تست فیلتر — بدون تداخل با بخش مالی)..."
git checkout -B feat/top-01 "$BASE_CLEAN_SHA"
git am "$PATCH_DIR/03-feat-top-01.patch"
echo "-> برای ارسال: git push -u origin feat/top-01"

echo ""
echo "نکته مهم برای پچ پیشنهادی 04-fix-vault-migration-pragma.patch:"
echo "چون AppDatabase.kt قفل دیتابیس (DB lock) دارد، فقط پس از تأیید Coordinator اجرا شود:"
echo "  git checkout -B fix/vault-migration-pragma $BASE_CLEAN_SHA"
echo "  git am \"$PATCH_DIR/04-fix-vault-migration-pragma.patch\""
echo "  git push -u origin fix/vault-migration-pragma"
echo ""
echo "تمام شاخه‌ها به‌صورت محلی آماده شدند. هیچ تغییری روی main یا بخش Finance اعمال نشده است."
