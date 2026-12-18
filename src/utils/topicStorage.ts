import { Topic, TopicEntry } from '../types';

const STORAGE_KEY_TOPICS = 'life_os_telegram_topics_v1';
const STORAGE_KEY_ENTRIES = 'life_os_telegram_entries_v1';

export const INITIAL_TOPICS: Topic[] = [
  {
    id: 'top-uni',
    name: 'دانشگاه (University)',
    icon: '🎓',
    color: '#0284c7',
    description: 'کلاس‌ها، پروژه‌های پایانی، مقالات پژوهشی و ارتباط با اساتید',
    isPinned: true,
    isFavorite: true,
    isArchived: false,
    order: 0,
    createdAt: '2026-10-20T08:00:00Z',
    updatedAt: '2026-10-28T09:30:00Z'
  },
  {
    id: 'top-exam',
    name: 'کنکور ارشد (Master\'s Entrance Exam)',
    icon: '📚',
    color: '#7c3aed',
    description: 'منابع آزمون، خلاصه درس‌ها، تست‌زنی هفتگی و شبیه‌سازی کنکور',
    isPinned: true,
    isFavorite: true,
    isArchived: false,
    order: 1,
    createdAt: '2026-10-21T09:00:00Z',
    updatedAt: '2026-10-28T10:15:00Z'
  },
  {
    id: 'top-methcode',
    name: 'Methcode YouTube',
    icon: '🎬',
    color: '#ef4444',
    description: 'سناریوی ویدیوها، ضبط آموزش‌های برنامه‌نویسی و ادیت قسمت‌های جدید',
    isPinned: true,
    isFavorite: true,
    isArchived: false,
    order: 2,
    createdAt: '2026-10-22T10:00:00Z',
    updatedAt: '2026-10-28T11:00:00Z'
  },
  {
    id: 'top-khmin',
    name: 'خانه‌مینیمال (Khaneminimal)',
    icon: '🏡',
    color: '#10b981',
    description: 'طراحی دکوراسیون، نظم‌دهی محیط زندگی، خرید وسایل ضروری و تمیزکاری',
    isPinned: false,
    isFavorite: true,
    isArchived: false,
    order: 3,
    createdAt: '2026-10-23T11:00:00Z',
    updatedAt: '2026-10-27T16:20:00Z'
  },
  {
    id: 'top-goals',
    name: 'اهداف شخصی (Personal Goals)',
    icon: '🎯',
    color: '#f59e0b',
    description: 'توسعه فردی، ورزش، یادگیری زبان انگلیسی و سلامت روان',
    isPinned: false,
    isFavorite: true,
    isArchived: false,
    order: 4,
    createdAt: '2026-10-24T12:00:00Z',
    updatedAt: '2026-10-28T08:00:00Z'
  },
  {
    id: 'top-ideas',
    name: 'ایده‌ها و مراجع (Ideas & References)',
    icon: '💡',
    color: '#ec4899',
    description: 'لینک‌های الهام‌بخش، جرقه‌های فکری و پروژه‌های آینده',
    isPinned: false,
    isFavorite: false,
    isArchived: false,
    order: 5,
    createdAt: '2026-10-25T14:00:00Z',
    updatedAt: '2026-10-27T19:40:00Z'
  },
  {
    id: 'top-daily',
    name: 'برنامه‌ریزی روزانه (Daily Planning)',
    icon: '📅',
    color: '#06b6d4',
    description: 'اولویت‌های اصلی امروز، چک‌لیست کارهای روزمره و ریویوی شبانه',
    isPinned: false,
    isFavorite: true,
    isArchived: false,
    order: 6,
    createdAt: '2026-10-26T07:00:00Z',
    updatedAt: '2026-10-28T12:00:00Z'
  }
];

export const INITIAL_ENTRIES: TopicEntry[] = [
  // Methcode YouTube entries
  {
    id: 'ent-m1',
    topicId: 'top-methcode',
    type: 'task',
    title: 'ضبط و تدوین ویدیوی آموزشی تایپ‌اسکریپت و ری‌اکت',
    content: 'ضبط بخش سوم آموزش معماری ماژولار و پیاده‌سازی تم شیشه‌ای در ری‌اکت ۱۹',
    taskStatus: 'in_progress',
    taskPriority: 'urgent',
    deadline: '2026-10-30T18:00:00',
    startDate: '2026-10-28T09:00:00',
    subtasks: [
      { id: 'st-1', title: 'نوشتن کد پروژه و اسکریپت دمو', completed: true },
      { id: 'st-2', title: 'ضبط ویدیو با OBS در استودیو', completed: true },
      { id: 'st-3', title: 'تدوین و صداگذاری نهایی', completed: false },
      { id: 'st-4', title: 'طراحی کاور یوتیوب با تامبنیل جذاب', completed: false }
    ],
    tags: ['YouTube', 'React', 'VideoProduction'],
    createdAt: '2026-10-28T08:30:00Z',
    updatedAt: '2026-10-28T10:00:00Z',
    isPinned: true
  },
  {
    id: 'ent-m2',
    topicId: 'top-methcode',
    type: 'note',
    title: 'ایده‌های موضوعات بعدی کانال برای ماه آبان',
    content: `۱. بررسی ویژگی‌های جدید React 19 و Server Components
۲. نحوه پیاده‌سازی Telegram Topics در وب‌اپلیکیشن
۳. ساخت سیستم مدیریت پیامک‌های بانکی با ری‌اکت و ریجکس
۴. مقایسه Vite و Next.js برای ابزارهای شخصی بهره‌وری`,
    tags: ['ContentIdeas', 'YouTube'],
    createdAt: '2026-10-27T14:15:00Z',
    updatedAt: '2026-10-27T14:15:00Z'
  },
  {
    id: 'ent-m3',
    topicId: 'top-methcode',
    type: 'event',
    title: 'جلسه هماهنگی اسپانسر ویدیوی جدید',
    content: 'بررسی بنر و متون معرفی در دقایق آغازین ویدیو',
    eventStartTime: '2026-10-29T16:30:00',
    eventEndTime: '2026-10-29T17:15:00',
    eventLocation: 'Google Meet',
    tags: ['Sponsorship'],
    createdAt: '2026-10-28T11:20:00Z',
    updatedAt: '2026-10-28T11:20:00Z'
  },
  {
    id: 'ent-m4',
    topicId: 'top-methcode',
    type: 'message',
    content: 'کاور ویدیوی قبلی ۳۴ درصد کلیک بیشتری گرفت! باید از همین پالت رنگی سایان و بنفش نئونی استفاده کنیم.',
    createdAt: '2026-10-28T11:45:00Z',
    updatedAt: '2026-10-28T11:45:00Z'
  },

  // University entries
  {
    id: 'ent-u1',
    topicId: 'top-uni',
    type: 'task',
    title: 'تحویل پیش‌نویس فصل دوم پایان‌نامه',
    content: 'نگارش بخش ادبیات موضوع و تحلیل سیستم‌های مدیریت بلادرنگ',
    taskStatus: 'todo',
    taskPriority: 'high',
    deadline: '2026-11-05T23:59:00',
    subtasks: [
      { id: 'stu-1', title: 'گردآوری ۱۰ مقاله معتبر IEEE', completed: true },
      { id: 'stu-2', title: 'ترجمه و نگارش بخش مقایسه الگوریتم‌ها', completed: false },
      { id: 'stu-3', title: 'ویرایش ساختار نگارشی در لاتک/ورد', completed: false }
    ],
    tags: ['Thesis', 'Uni'],
    createdAt: '2026-10-26T10:00:00Z',
    updatedAt: '2026-10-27T08:00:00Z',
    isPinned: true
  },
  {
    id: 'ent-u2',
    topicId: 'top-uni',
    type: 'event',
    title: 'جلسه راهنمایی حضوری با استاد مشاور',
    content: 'اتاق ۴۰۲ دانشکده مهندسی کامپیوتر',
    eventStartTime: '2026-10-31T10:00:00',
    eventEndTime: '2026-10-31T11:30:00',
    eventLocation: 'اتاق ۴۰۲ دانشکده',
    createdAt: '2026-10-27T12:00:00Z',
    updatedAt: '2026-10-27T12:00:00Z'
  },
  {
    id: 'ent-u3',
    topicId: 'top-uni',
    type: 'reminder',
    title: 'تأییدیه شهریه و کارت دانشجویی در سامانه آموزشیار',
    content: 'مهلت نهایی واریز قبل از بسته‌شدن پرتال',
    reminderTime: '2026-10-29T09:00:00',
    reminderRepeat: 'none',
    isDismissed: false,
    createdAt: '2026-10-28T09:00:00Z',
    updatedAt: '2026-10-28T09:00:00Z'
  },

  // Master's Exam entries
  {
    id: 'ent-e1',
    topicId: 'top-exam',
    type: 'task',
    title: 'مطالعه و حل تست‌های ساختمان داده و الگوریتم',
    content: 'مرور مبحث درخت‌های AVL و گراف‌های پویا همراه با ۵۰ تست سراسری سال‌های ۹۸ تا ۱۴۰۳',
    taskStatus: 'in_progress',
    taskPriority: 'urgent',
    deadline: '2026-10-29T21:00:00',
    subtasks: [
      { id: 'ste-1', title: 'مطالعه جزوه خلاصه الگوریتم', completed: true },
      { id: 'ste-2', title: 'حل تست‌های زوج مجموعه پوران پژوهش', completed: false }
    ],
    tags: ['Algorithms', 'ExamPrep'],
    createdAt: '2026-10-28T07:30:00Z',
    updatedAt: '2026-10-28T07:30:00Z'
  },
  {
    id: 'ent-e2',
    topicId: 'top-exam',
    type: 'reminder',
    title: 'آزمون شبیه‌ساز آنلاین جامع ارشد',
    content: 'جمعه صبح ساعت ۸ — آزمون جامع اول موسسه',
    reminderTime: '2026-11-01T07:30:00',
    reminderRepeat: 'weekly',
    isDismissed: false,
    createdAt: '2026-10-27T18:00:00Z',
    updatedAt: '2026-10-27T18:00:00Z'
  },

  // Khaneminimal entries
  {
    id: 'ent-k1',
    topicId: 'top-khmin',
    type: 'note',
    title: 'راهنمای چیدمان مینیمال میز کار و نورپردازی اتاق',
    content: `• حذف کامل کابل‌های روی میز با داکت مخفی زیر شاسی
• استفاده از نور گرم ۳۰۰۰ کلوین در بک‌گراند مانیتور (Light Bar)
• قرار دادن گیاه زامیفولیا روی شلف سمت راست
• نگه داشتن حداکثر دو وسیله روی سطح اصلی میز: موس‌پد و کیبورد مکانیکی`,
    tags: ['Minimalism', 'Setup'],
    createdAt: '2026-10-25T16:00:00Z',
    updatedAt: '2026-10-25T16:00:00Z'
  },
  {
    id: 'ent-k2',
    topicId: 'top-khmin',
    type: 'task',
    title: 'خرید استند لپ‌تاپ آلومینیومی و نظم‌دهنده کابل',
    content: 'سفارش از دیجی‌کالا یا بازار کامپیوتر',
    taskStatus: 'done',
    taskPriority: 'medium',
    deadline: '2026-10-27T15:00:00',
    createdAt: '2026-10-26T12:00:00Z',
    updatedAt: '2026-10-27T14:30:00Z'
  },

  // Daily Planning entries
  {
    id: 'ent-d1',
    topicId: 'top-daily',
    type: 'task',
    title: 'ورزش و پیاده‌روی صبحگاهی ۴۵ دقیقه',
    content: 'دویدن در پارک نزدیک خانه + ۵ دقیقه کشش',
    taskStatus: 'done',
    taskPriority: 'high',
    deadline: '2026-10-28T09:00:00',
    createdAt: '2026-10-28T06:30:00Z',
    updatedAt: '2026-10-28T08:15:00Z'
  },
  {
    id: 'ent-d2',
    topicId: 'top-daily',
    type: 'message',
    content: 'امروز انرژی ذهنی عالیه. تمام کارهای سنگین کدنویسی را قبل از ساعت ۲ ظهر به اتمام می‌رسانم.',
    createdAt: '2026-10-28T08:20:00Z',
    updatedAt: '2026-10-28T08:20:00Z'
  },

  // Inbox entries (Uncategorized)
  {
    id: 'ent-in1',
    topicId: 'inbox',
    type: 'message',
    content: 'بررسی دوره جدید سیستم‌های توزیع‌شده مارتین کلپمن در یوتیوب',
    createdAt: '2026-10-28T07:10:00Z',
    updatedAt: '2026-10-28T07:10:00Z'
  },
  {
    id: 'ent-in2',
    topicId: 'inbox',
    type: 'task',
    title: 'تمدید اشتراک سالانه اینترنت فیبر نوری',
    content: 'بررسی بسته‌های نامحدود جشنواره پاییزی',
    taskStatus: 'todo',
    taskPriority: 'medium',
    deadline: '2026-10-31T20:00:00',
    createdAt: '2026-10-28T07:15:00Z',
    updatedAt: '2026-10-28T07:15:00Z'
  }
];

export function loadTopics(): Topic[] {
  try {
    const raw = localStorage.getItem(STORAGE_KEY_TOPICS);
    if (raw) {
      const parsed = JSON.parse(raw);
      if (Array.isArray(parsed) && parsed.length > 0) {
        return parsed;
      }
    }
  } catch (err) {
    console.warn('Error loading topics from storage:', err);
  }
  saveTopics(INITIAL_TOPICS);
  return INITIAL_TOPICS;
}

export function saveTopics(topics: Topic[]): void {
  try {
    localStorage.setItem(STORAGE_KEY_TOPICS, JSON.stringify(topics));
  } catch (err) {
    console.error('Failed to save topics to storage:', err);
  }
}

export function loadTopicEntries(): TopicEntry[] {
  try {
    const raw = localStorage.getItem(STORAGE_KEY_ENTRIES);
    if (raw) {
      const parsed = JSON.parse(raw);
      if (Array.isArray(parsed) && parsed.length > 0) {
        return parsed;
      }
    }
  } catch (err) {
    console.warn('Error loading entries from storage:', err);
  }
  saveTopicEntries(INITIAL_ENTRIES);
  return INITIAL_ENTRIES;
}

export function saveTopicEntries(entries: TopicEntry[]): void {
  try {
    localStorage.setItem(STORAGE_KEY_ENTRIES, JSON.stringify(entries));
  } catch (err) {
    console.error('Failed to save entries to storage:', err);
  }
}

// Pleasant Chime sound synthesizer for real browser notifications
export function playChimeSound() {
  try {
    const AudioContextClass = window.AudioContext || (window as any).webkitAudioContext;
    if (!AudioContextClass) return;
    const ctx = new AudioContextClass();

    const notes = [523.25, 659.25, 783.99, 1046.5]; // C5, E5, G5, C6
    notes.forEach((freq, idx) => {
      const osc = ctx.createOscillator();
      const gain = ctx.createGain();

      osc.type = 'sine';
      osc.frequency.setValueAtTime(freq, ctx.currentTime + idx * 0.1);

      gain.gain.setValueAtTime(0, ctx.currentTime + idx * 0.1);
      gain.gain.linearRampToValueAtTime(0.2, ctx.currentTime + idx * 0.1 + 0.03);
      gain.gain.exponentialRampToValueAtTime(0.001, ctx.currentTime + idx * 0.1 + 0.5);

      osc.connect(gain);
      gain.connect(ctx.destination);

      osc.start(ctx.currentTime + idx * 0.1);
      osc.stop(ctx.currentTime + idx * 0.1 + 0.55);
    });
  } catch {
    // Audio synthesis not allowed before user interaction
  }
}

// Real Notification Request & Trigger
export async function requestNotificationPermission(): Promise<boolean> {
  if (!('Notification' in window)) return false;
  if (Notification.permission === 'granted') return true;
  if (Notification.permission !== 'denied') {
    const res = await Notification.requestPermission();
    return res === 'granted';
  }
  return false;
}

export function triggerSystemNotification(title: string, body: string, icon = '🔔') {
  playChimeSound();
  if ('Notification' in window && Notification.permission === 'granted') {
    try {
      new Notification(title, {
        body,
        icon: '/favicon.svg',
        badge: '/favicon.svg'
      });
    } catch {
      // Fallback
    }
  }
}
