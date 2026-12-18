/**
 * Dual Calendar Engine: Iran Solar (هجری شمسی) & Gregorian (میلادی)
 * Mathematically precise algorithm without external dependencies.
 */

export interface DualDate {
  // Persian / Iranian Solar Date
  jy: number; // Jalali Year (e.g. 1405)
  jm: number; // Jalali Month (1..12)
  jd: number; // Jalali Day (1..31)
  
  // Gregorian Date
  gy: number; // Gregorian Year (e.g. 2026)
  gm: number; // Gregorian Month (1..12)
  gd: number; // Gregorian Day (1..31)

  // Formatted Strings
  persianMonthName: string;
  persianWeekdayName: string;
  gregorianMonthName: string;
  gregorianWeekdayName: string;
  weekdayIndex: number; // 0 = شنبه (Saturday), ..., 6 = جمعه (Friday)
}

export const PERSIAN_MONTH_NAMES = [
  'فروردین', 'اردیبهشت', 'خرداد',
  'تیر', 'مرداد', 'شهریور',
  'مهر', 'آبان', 'آذر',
  'دی', 'بهمن', 'اسفند'
];

export const PERSIAN_MONTH_SEASONS = [
  'بهار', 'بهار', 'بهار',
  'تابستان', 'تابستان', 'تابستان',
  'پاییز', 'پاییز', 'پاییز',
  'زمستان', 'زمستان', 'زمستان'
];

export const GREGORIAN_MONTH_NAMES = [
  'January', 'February', 'March', 'April', 'May', 'June',
  'July', 'August', 'September', 'October', 'November', 'December'
];

export const PERSIAN_GREGORIAN_MONTH_EQUIVALENTS = [
  'March - April',
  'April - May',
  'May - June',
  'June - July',
  'July - August',
  'August - September',
  'September - October',
  'October - November',
  'November - December',
  'December - January',
  'January - February',
  'February - March'
];

export const PERSIAN_WEEKDAY_NAMES = [
  'شنبه', 'یکشنبه', 'دوشنبه', 'سه‌شنبه', 'چهارشنبه', 'پنج‌شنبه', 'جمعه'
];

export const GREGORIAN_WEEKDAY_NAMES = [
  'Saturday', 'Sunday', 'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday'
];

export const PERSIAN_DIGITS = ['۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹'];

export function toPersianDigits(n: number | string): string {
  return String(n).replace(/\d/g, (d) => PERSIAN_DIGITS[parseInt(d, 10)]);
}

// ----------------------------------------------------------------------------
// Core Mathematical Jalali <-> Gregorian Algorithms
// ----------------------------------------------------------------------------

function g2d(gy: number, gm: number, gd: number): number {
  let d = Math.floor(((gy + Math.floor((gm - 8) / 6) + 100100) * 1461) / 4)
      + Math.floor(((153 * ((gm + 9) % 12)) + 2) / 5)
      + gd - 34840408;
  d = d - Math.floor((Math.floor((gy + 100100 + Math.floor((gm - 8) / 6)) / 100) * 3) / 4) + 752;
  return d;
}

function d2g(d: number): { gy: number; gm: number; gd: number } {
  let j = 4 * d + 139361631;
  j = j + Math.floor((Math.floor((4 * d + 183187720) / 146097) * 3) / 4) * 4 - 3908;
  const i = Math.floor((j % 1461) / 4) * 5 + 308;
  const gd = Math.floor((i % 153) / 5) + 1;
  const gm = ((Math.floor(i / 153)) % 12) + 1;
  const gy = Math.floor(j / 1461) - 100100 + Math.floor((8 - gm) / 6);
  return { gy, gm, gd };
}

function jalCal(jy: number): { leap: number; gy: number; march: number } {
  const breaks = [-61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181, 1210,
    1635, 2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178];
  const bl = breaks.length;
  const gy = jy + 621;
  let leapJ = -14;
  let jp = breaks[0];
  let jump = 0;

  for (let i = 1; i < bl; i += 1) {
    const jm = breaks[i];
    jump = jm - jp;
    if (jy < jm) break;
    leapJ = leapJ + Math.floor(jump / 33) * 8 + Math.floor((jump % 33) / 4);
    jp = jm;
  }
  const n = jy - jp;
  leapJ = leapJ + Math.floor(n / 33) * 8 + Math.floor(((n % 33) + 3) / 4);
  if ((jump % 33) === 4 && jump - n === 4) {
    leapJ += 1;
  }
  const leapG = Math.floor(gy / 4) - Math.floor((Math.floor(gy / 100) + 1) * 3 / 4) - 150;
  const march = 20 + leapJ - leapG;
  let leap = ((n % 33) + 3) % 4 === 0 ? 1 : 0;
  if ((jump % 33) === 4 && jump - n === 4) leap = 0;
  return { leap, gy, march };
}

function j2d(jy: number, jm: number, jd: number): number {
  const r = jalCal(jy);
  return g2d(r.gy, 3, r.march) + (jm - 1) * 31 - Math.floor(jm / 7) * (jm - 7) + jd - 1;
}

function d2j(d: number): { jy: number; jm: number; jd: number } {
  const { gy } = d2g(d);
  let jy = gy - 621;
  const r = jalCal(jy);
  const jdn1f = g2d(r.gy, 3, r.march);
  let k = d - jdn1f;
  if (k >= 0) {
    if (k <= 185) {
      const jm = 1 + Math.floor(k / 31);
      const jd = (k % 31) + 1;
      return { jy, jm, jd };
    } else {
      k -= 186;
    }
  } else {
    jy -= 1;
    k += 179;
    if (r.leap === 1) k += 1;
  }
  const jm = 7 + Math.floor(k / 30);
  const jd = (k % 30) + 1;
  return { jy, jm, jd };
}

export function gregorianToJalali(gy: number, gm: number, gd: number): { jy: number; jm: number; jd: number } {
  return d2j(g2d(gy, gm, gd));
}

export function jalaliToGregorian(jy: number, jm: number, jd: number): { gy: number; gm: number; gd: number } {
  return d2g(j2d(jy, jm, jd));
}

export function isJalaliLeapYear(jy: number): boolean {
  return jalCal(jy).leap === 1;
}

export function getJalaliMonthDays(jy: number, jm: number): number {
  if (jm <= 6) return 31;
  if (jm <= 11) return 30;
  return isJalaliLeapYear(jy) ? 30 : 29;
}

/**
 * Calculates weekday index:
 * In Iran, week starts on Saturday (شنبه):
 * 0 = Saturday, 1 = Sunday, ..., 6 = Friday
 */
export function getWeekdayIndex(gy: number, gm: number, gd: number): number {
  const d = new Date(gy, gm - 1, gd);
  const jsDay = d.getDay(); // 0 = Sunday, 1 = Monday, ..., 6 = Saturday
  // Map JS day to Persian (Saturday = 0)
  return (jsDay + 1) % 7;
}

/**
 * Returns full DualDate info for a given Persian date
 */
export function getDualDateFromJalali(jy: number, jm: number, jd: number): DualDate {
  const { gy, gm, gd } = jalaliToGregorian(jy, jm, jd);
  const weekdayIndex = getWeekdayIndex(gy, gm, gd);

  return {
    jy,
    jm,
    jd,
    gy,
    gm,
    gd,
    persianMonthName: PERSIAN_MONTH_NAMES[jm - 1],
    persianWeekdayName: PERSIAN_WEEKDAY_NAMES[weekdayIndex],
    gregorianMonthName: GREGORIAN_MONTH_NAMES[gm - 1],
    gregorianWeekdayName: GREGORIAN_WEEKDAY_NAMES[weekdayIndex],
    weekdayIndex
  };
}

/**
 * Returns full DualDate info for a given Gregorian date or Date object
 */
export function getDualDateFromGregorian(date: Date = new Date()): DualDate {
  const gy = date.getFullYear();
  const gm = date.getMonth() + 1;
  const gd = date.getDate();
  const { jy, jm, jd } = gregorianToJalali(gy, gm, gd);
  const weekdayIndex = getWeekdayIndex(gy, gm, gd);

  return {
    jy,
    jm,
    jd,
    gy,
    gm,
    gd,
    persianMonthName: PERSIAN_MONTH_NAMES[jm - 1],
    persianWeekdayName: PERSIAN_WEEKDAY_NAMES[weekdayIndex],
    gregorianMonthName: GREGORIAN_MONTH_NAMES[gm - 1],
    gregorianWeekdayName: GREGORIAN_WEEKDAY_NAMES[weekdayIndex],
    weekdayIndex
  };
}

/**
 * Formats an ISO string (YYYY-MM-DD or full timestamp) to Persian date e.g. "۱۴۰۵/۰۸/۰۷"
 */
export function formatIsoToPersianDate(isoString: string): string {
  if (!isoString) return '';
  try {
    const d = new Date(isoString);
    if (isNaN(d.getTime())) return isoString;
    const { jy, jm, jd } = gregorianToJalali(d.getFullYear(), d.getMonth() + 1, d.getDate());
    const mStr = jm.toString().padStart(2, '0');
    const dStr = jd.toString().padStart(2, '0');
    return toPersianDigits(`${jy}/${mStr}/${dStr}`);
  } catch {
    return isoString;
  }
}
