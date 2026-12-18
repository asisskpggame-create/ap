import { test } from 'node:test';
import assert from 'node:assert';
import { parseBankSms, toPersianDigits, toEnglishDigits, formatToman } from '../persianUtils.ts';

test('toPersianDigits converts English digits to Persian digits', () => {
  assert.strictEqual(toPersianDigits('12345'), '۱۲۳۴۵');
  assert.strictEqual(toPersianDigits(1405), '۱۴۰۵');
});

test('toEnglishDigits converts Persian digits to English digits', () => {
  assert.strictEqual(toEnglishDigits('۱۲۳۴۵'), '12345');
});

test('formatToman formats currency properly with Persian digits', () => {
  assert.strictEqual(formatToman(1000000), '۱,۰۰۰,۰۰۰ تومان');
});

test('parseBankSms parses Mellat withdrawal SMS in Rials to Tomans', () => {
  const sms = 'بانک ملت - برداشت مبلغ ۱,۲۵۰,۰۰۰ ریال از حساب ... در تاریخ ۱۴۰۵/۰۸/۰۵ به پذیرنده فروشگاه رفاه، پیگیری: 987654';
  const result = parseBankSms(sms);
  assert.ok(result);
  assert.strictEqual(result.bankName, 'بانک ملت');
  assert.strictEqual(result.type, 'expense');
  assert.strictEqual(result.amount, 125000);
  assert.strictEqual(result.trackingCode, '987654');
});

test('parseBankSms parses Saman deposit SMS', () => {
  const sms = 'بانک سامان: واریز مبلغ ۵,۰۰۰,۰۰۰ ریال به حساب ... پیگیری: 456789';
  const result = parseBankSms(sms);
  assert.ok(result);
  assert.strictEqual(result.bankName, 'بانک سامان');
  assert.strictEqual(result.type, 'income');
  assert.strictEqual(result.amount, 500000);
});

test('parseBankSms returns null for non-transaction SMS', () => {
  const sms = 'کد تایید ورود شما به سامانه: 981245';
  const result = parseBankSms(sms);
  assert.strictEqual(result, null);
});
