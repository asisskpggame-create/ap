import type {
  BankProfile,
  ExpenseItem,
  StructuredSmsAnalysisResult,
  SmsParseStatus,
  SmsMessageCategory,
  SmsTransactionKind,
  CurrencyUnit
} from '../types.ts';

export function toPersianDigits(val: string | number): string {
  if (val === null || val === undefined) return '';
  const str = String(val);
  const persianDigits = ['۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹'];
  return str.replace(/\d/g, (x) => persianDigits[parseInt(x, 10)]);
}

export function toEnglishDigits(str: string): string {
  if (!str) return '';
  return str
    .replace(/[۰-۹]/g, (d) => String(d.charCodeAt(0) - 1776))
    .replace(/[٠-٩]/g, (d) => String(d.charCodeAt(0) - 1632));
}

export function formatToman(amount: number): string {
  if (!amount && amount !== 0) return '۰ تومان';
  const formatted = new Intl.NumberFormat('en-US').format(Math.round(amount));
  return `${toPersianDigits(formatted)} تومان`;
}

export function formatRial(amount: number): string {
  if (!amount && amount !== 0) return '۰ ریال';
  const formatted = new Intl.NumberFormat('en-US').format(Math.round(amount));
  return `${toPersianDigits(formatted)} ریال`;
}

// Built-in default Iranian bank profiles
export const DEFAULT_BANK_PROFILES: BankProfile[] = [
  {
    id: 'mellat',
    bankName: 'بانک ملت',
    isCustom: false,
    status: 'ACTIVE',
    version: 1,
    senders: ['Mellat', 'BankMellat', '+9820002121', '20002121'],
    requireSenderMatch: false,
    templates: [],
    samples: [],
    updatedAt: new Date().toISOString()
  },
  {
    id: 'saman',
    bankName: 'بانک سامان',
    isCustom: false,
    status: 'ACTIVE',
    version: 1,
    senders: ['Saman', 'BankSaman', '+9820000', '20000'],
    requireSenderMatch: false,
    templates: [],
    samples: [],
    updatedAt: new Date().toISOString()
  },
  {
    id: 'melli',
    bankName: 'بانک ملی ایران',
    isCustom: false,
    status: 'ACTIVE',
    version: 1,
    senders: ['BAM', 'Bank Melli', '+9820004000', '20004000'],
    requireSenderMatch: false,
    templates: [],
    samples: [],
    updatedAt: new Date().toISOString()
  },
  {
    id: 'blubank',
    bankName: 'بلو بانک (Blu)',
    isCustom: false,
    status: 'ACTIVE',
    version: 1,
    senders: ['blubank', 'BluBank', 'Blu'],
    requireSenderMatch: false,
    templates: [],
    samples: [],
    updatedAt: new Date().toISOString()
  },
  {
    id: 'tejarat',
    bankName: 'بانک تجارت',
    isCustom: false,
    status: 'ACTIVE',
    version: 1,
    senders: ['Tejarat', 'BankTejarat'],
    requireSenderMatch: false,
    templates: [],
    samples: [],
    updatedAt: new Date().toISOString()
  },
  {
    id: 'pasargad',
    bankName: 'بانک پاسارگاد',
    isCustom: false,
    status: 'ACTIVE',
    version: 1,
    senders: ['BPI', 'Pasargad'],
    requireSenderMatch: false,
    templates: [],
    samples: [],
    updatedAt: new Date().toISOString()
  }
];

export function loadBankProfiles(): BankProfile[] {
  try {
    const saved = localStorage.getItem('life_os_bank_profiles');
    if (saved) {
      const parsed = JSON.parse(saved);
      if (Array.isArray(parsed) && parsed.length > 0) {
        return parsed;
      }
    }
  } catch (err) {
    console.warn('Error loading bank profiles from localStorage', err);
  }
  return DEFAULT_BANK_PROFILES;
}

export function saveBankProfiles(profiles: BankProfile[]): void {
  try {
    localStorage.setItem('life_os_bank_profiles', JSON.stringify(profiles));
  } catch (err) {
    console.error('Error saving bank profiles to localStorage', err);
  }
}

// Simple hash for fingerprinting
function hashString(str: string): string {
  let hash = 0;
  for (let i = 0; i < str.length; i++) {
    hash = (hash << 5) - hash + str.charCodeAt(i);
    hash |= 0;
  }
  return 'fp_' + Math.abs(hash).toString(36);
}

export interface ParseBankSmsOptions {
  customProfiles?: BankProfile[];
  existingExpenses?: ExpenseItem[];
}

export function parseBankSms(
  rawText: string,
  options?: ParseBankSmsOptions
): {
  bankName: string;
  type: 'expense' | 'income';
  amount: number; // in Tomans
  merchant?: string;
  trackingCode?: string;
  balance?: number;
} | null {
  if (!rawText || typeof rawText !== 'string') return null;

  const engText = toEnglishDigits(rawText);
  const normalized = engText.replace(/[\u200B-\u200D\uFEFF]/g, '').trim();

  // Detect transaction type
  const isWithdrawal = /برداشت|خرید|کاهش|انتقال\s*از|بدهکار|پرداخت|کسر/.test(normalized);
  const isDeposit = /واریز|افزایش|انتقال\s*به|بستانکار|سود/.test(normalized);

  if (!isWithdrawal && !isDeposit) {
    return null;
  }

  // Detect bank
  let bankName = 'بانک';
  if (/ملت|mellat/i.test(normalized)) bankName = 'بانک ملت';
  else if (/سامان|saman/i.test(normalized)) bankName = 'بانک سامان';
  else if (/ملی|melli/i.test(normalized)) bankName = 'بانک ملی ایران';
  else if (/بلو|blu/i.test(normalized)) bankName = 'بلو بانک (Blu)';
  else if (/تجارت|tejarat/i.test(normalized)) bankName = 'بانک تجارت';
  else if (/پاسارگاد|pasargad/i.test(normalized)) bankName = 'بانک پاسارگاد';
  else if (/پارسیان|parsian/i.test(normalized)) bankName = 'بانک پارسیان';
  else if (/رسالت|resalat/i.test(normalized)) bankName = 'بانک قرض‌الحسنه رسالت';
  else if (/صادرات|saderat/i.test(normalized)) bankName = 'بانک صادرات';
  else if (/سپه|sepah/i.test(normalized)) bankName = 'بانک سپه';

  // Extract amount
  let amountInTomans = 0;
  const isRial = /ریال|rial/i.test(normalized);
  const isToman = /تومان|toman/i.test(normalized);

  // Match numbers with commas or spaces e.g. 1,250,000 or 1250000
  const amountMatch = normalized.match(/(?:مبلغ|مبلغ:\s*)?([0-9]{1,3}(?:[,\s][0-9]{3})+|[0-9]{4,12})/);
  if (amountMatch) {
    const rawNum = parseInt(amountMatch[1].replace(/[,\s]/g, ''), 10);
    if (!isNaN(rawNum) && rawNum > 0) {
      if (isToman) {
        amountInTomans = rawNum;
      } else if (isRial || rawNum >= 100000) {
        // Iranian bank SMS default to Rials if over 10,000 or marked as rial
        amountInTomans = Math.round(rawNum / 10);
      } else {
        amountInTomans = rawNum;
      }
    }
  }

  // Extract tracking code
  let trackingCode: string | undefined;
  const trackMatch = normalized.match(/(?:پیگیری|کد\s*پیگیری|شماره\s*پیگیری|ارجاع|مرجع)[:\s]+([0-9A-Za-z]+)/);
  if (trackMatch) {
    trackingCode = trackMatch[1];
  }

  // Extract merchant / destination
  let merchant: string | undefined;
  const merchantMatch = normalized.match(/(?:به|در|پذیرنده|فروشگاه)[:\s]+([^\n\r,.-]+)/);
  if (merchantMatch) {
    merchant = merchantMatch[1].trim();
  }

  return {
    bankName,
    type: isDeposit ? 'income' : 'expense',
    amount: amountInTomans,
    merchant,
    trackingCode,
  };
}

export function analyzeStructuredBankSms(
  rawText: string,
  options?: ParseBankSmsOptions
): StructuredSmsAnalysisResult {
  const parsed = parseBankSms(rawText, options);
  const fingerprint = hashString(rawText.trim());
  const isDuplicate = options?.existingExpenses?.some(
    (e) => e.messageFingerprint === fingerprint
  ) || false;

  if (!parsed || parsed.amount <= 0) {
    return {
      status: 'NOT_A_TRANSACTION',
      messageCategory: 'UNKNOWN',
      transactionKind: 'UNKNOWN',
      senderMatched: false,
      currency: 'UNKNOWN',
      merchant: '',
      reason: 'الگوی تراکنش بانکی شناسایی نشد.',
      messageFingerprint: fingerprint,
      isDuplicate,
      canAutoRegister: false,
      rawNormalized: rawText,
    };
  }

  return {
    status: isDuplicate ? 'NEEDS_REVIEW' : 'VALID_TRANSACTION',
    messageCategory: 'SUCCESSFUL_TRANSACTION',
    transactionKind: parsed.type === 'income' ? 'DEPOSIT' : 'WITHDRAWAL',
    financialType: parsed.type,
    bankName: parsed.bankName,
    senderMatched: true,
    amountOriginal: parsed.amount * 10,
    currency: 'RIAL',
    amountInTomans: parsed.amount,
    trackingCode: parsed.trackingCode,
    merchant: parsed.merchant || `${parsed.bankName} - تراکنش`,
    reason: isDuplicate ? 'پیامک تکراری است' : 'تراکنش با موفقیت تحلیل شد',
    messageFingerprint: fingerprint,
    isDuplicate,
    canAutoRegister: !isDuplicate && parsed.amount > 0,
    rawNormalized: rawText,
  };
}
