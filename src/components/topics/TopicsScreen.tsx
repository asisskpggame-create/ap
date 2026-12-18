import React, { useState, useEffect, useRef } from 'react';
import {
  Sparkles,
  Search,
  Plus,
  Pin,
  Star,
  CheckCircle2,
  AlertCircle,
  Clock,
  Bell,
  Calendar,
  Send,
  MoreVertical,
  Edit2,
  Trash2,
  Copy,
  ArrowRight,
  ArrowLeft,
  Filter,
  CheckSquare,
  FileText,
  MessageSquare,
  ChevronDown,
  ChevronUp,
  Inbox,
  LayoutDashboard,
  CalendarDays,
  Paperclip,
  FolderInput,
  Tag,
  Check,
  X,
  Volume2,
  Flame
} from 'lucide-react';
import {
  Topic,
  TopicEntry,
  TopicEntryType,
  EntryTaskPriority,
  EntryTaskStatus,
  HabitItem
} from '../../types';
import {
  loadTopics,
  saveTopics,
  loadTopicEntries,
  saveTopicEntries,
  triggerSystemNotification,
  requestNotificationPermission
} from '../../utils/topicStorage';
import { EditTopicModal } from './EditTopicModal';
import { TopicCalendarView } from './TopicCalendarView';
import { GlobalProductivityDashboard } from './GlobalProductivityDashboard';

interface TopicsScreenProps {
  onNavigateTab?: (tab: string) => void;
  habits?: HabitItem[];
  onToggleHabit?: (id: string) => void;
  onAddHabit?: (title: string) => void;
}

export const TopicsScreen: React.FC<TopicsScreenProps> = ({
  onNavigateTab,
  habits: initialHabits,
  onToggleHabit: propToggleHabit,
  onAddHabit: propAddHabit
}) => {
  // State
  const [topics, setTopics] = useState<Topic[]>(() => loadTopics());
  const [entries, setEntries] = useState<TopicEntry[]>(() => loadTopicEntries());
  const [selectedTopicId, setSelectedTopicId] = useState<string>('top-methcode');
  const [activeRightTab, setActiveRightTab] = useState<'feed' | 'dashboard' | 'calendar' | 'habits'>('feed');

  // Fallback habits state
  const [localHabits, setLocalHabits] = useState<HabitItem[]>(() => {
    if (initialHabits && initialHabits.length > 0) return initialHabits;
    return [
      { id: 'h1', title: 'مطالعه ۳۰ دقیقه روزانه', streak: 7, completedToday: true, category: 'study' },
      { id: 'h2', title: 'ورزش و پیاده‌روی صبحگاهی', streak: 12, completedToday: false, category: 'health' },
      { id: 'h3', title: 'مرور زبان انگلیسی با Anki', streak: 5, completedToday: false, category: 'study' },
      { id: 'h4', title: 'نوشتن گزارش روزانه در تاپیک', streak: 19, completedToday: true, category: 'work' },
    ];
  });

  const habits = initialHabits || localHabits;
  const [newHabitTitle, setNewHabitTitle] = useState('');

  const handleToggleHabitItem = (id: string) => {
    if (propToggleHabit) {
      propToggleHabit(id);
    } else {
      setLocalHabits((prev) =>
        prev.map((h) =>
          h.id === id
            ? { ...h, completedToday: !h.completedToday, streak: !h.completedToday ? h.streak + 1 : Math.max(0, h.streak - 1) }
            : h
        )
      );
    }
  };

  const handleCreateHabitItem = (e: React.FormEvent) => {
    e.preventDefault();
    if (!newHabitTitle.trim()) return;
    if (propAddHabit) {
      propAddHabit(newHabitTitle.trim());
    } else {
      const newH: HabitItem = {
        id: 'h-' + Date.now(),
        title: newHabitTitle.trim(),
        streak: 1,
        completedToday: false,
        category: 'personal'
      };
      setLocalHabits((prev) => [newH, ...prev]);
    }
    setNewHabitTitle('');
  };

  // Filters & Search
  const [topicSearchQuery, setTopicSearchQuery] = useState('');
  const [topicListFilter, setTopicListFilter] = useState<'all' | 'favorites' | 'pinned' | 'archived'>('all');
  const [entrySearchQuery, setEntrySearchQuery] = useState('');
  const [entryTypeFilter, setEntryTypeFilter] = useState<'all' | TopicEntryType>('all');

  // Modals & Panels
  const [editingTopic, setEditingTopic] = useState<Topic | null>(null);
  const [isTopicModalOpen, setIsTopicModalOpen] = useState(false);
  const [mobileActiveView, setMobileActiveView] = useState<'list' | 'feed' | 'details'>('feed');
  const [replyingToEntry, setReplyingToEntry] = useState<TopicEntry | null>(null);

  // Composer Form State
  const [composerType, setComposerType] = useState<TopicEntryType>('message');
  const [composerText, setComposerText] = useState('');
  const [composerTitle, setComposerTitle] = useState('');
  const [composerPriority, setComposerPriority] = useState<EntryTaskPriority>('medium');
  const [composerDeadline, setComposerDeadline] = useState('');
  const [composerEventStart, setComposerEventStart] = useState('');
  const [composerEventEnd, setComposerEventEnd] = useState('');
  const [composerReminderTime, setComposerReminderTime] = useState('');
  const [composerSubtasks, setComposerSubtasks] = useState<string[]>([]);
  const [subtaskInput, setSubtaskInput] = useState('');

  // Editing existing entry
  const [editingEntryId, setEditingEntryId] = useState<string | null>(null);

  const feedBottomRef = useRef<HTMLDivElement>(null);

  // Auto-sync storage
  useEffect(() => {
    saveTopics(topics);
  }, [topics]);

  useEffect(() => {
    saveTopicEntries(entries);
  }, [entries]);

  // Request browser notification permission once
  useEffect(() => {
    requestNotificationPermission();
  }, []);

  // Periodic Reminder / Deadline Checker (every 30 seconds)
  useEffect(() => {
    const checkAlarms = () => {
      const now = new Date();
      const currentIsoMinute = now.toISOString().slice(0, 16);

      for (const entry of entries) {
        if (entry.isArchived) continue;

        // Check reminder
        if (entry.reminderTime && !entry.isDismissed) {
          const remIso = entry.reminderTime.slice(0, 16);
          if (remIso === currentIsoMinute) {
            triggerSystemNotification(
              `⏰ یادآور: ${entry.title || entry.content}`,
              `زمان مقرر شده برای یادآور فرا رسیده است.`
            );
            // Mark as notified in memory
            setEntries((prev) =>
              prev.map((e) => (e.id === entry.id ? { ...e, isDismissed: true } : e))
            );
          }
        }

        // Check deadline for undone tasks
        if (entry.type === 'task' && entry.deadline && entry.taskStatus !== 'done') {
          const dlIso = entry.deadline.slice(0, 16);
          if (dlIso === currentIsoMinute) {
            triggerSystemNotification(
              `🚨 ددلاین تسک: ${entry.title}`,
              `مهلت انجام تسک فرا رسید!`
            );
          }
        }
      }
    };

    const interval = setInterval(checkAlarms, 30000);
    return () => clearInterval(interval);
  }, [entries]);

  // Selected Topic
  const selectedTopic = topics.find((t) => t.id === selectedTopicId) || {
    id: 'inbox',
    name: 'صندوق ورودی (Inbox)',
    icon: '📥',
    color: '#6366f1',
    description: 'یادداشت‌ها و کارهای بدون دسته‌بندی برای تعیین تکلیف بعدی',
    isPinned: false,
    isFavorite: false,
    isArchived: false,
    order: -1,
    createdAt: '',
    updatedAt: ''
  };

  // Filtered Topics for Left List
  const filteredTopics = topics.filter((top) => {
    if (topicListFilter === 'archived') return top.isArchived;
    if (top.isArchived) return false;

    if (topicListFilter === 'favorites' && !top.isFavorite) return false;
    if (topicListFilter === 'pinned' && !top.isPinned) return false;

    if (topicSearchQuery.trim()) {
      const q = topicSearchQuery.toLowerCase();
      return (
        top.name.toLowerCase().includes(q) ||
        (top.description && top.description.toLowerCase().includes(q))
      );
    }
    return true;
  });

  // Sort: Pinned first, then order or recent
  filteredTopics.sort((a, b) => {
    if (a.isPinned && !b.isPinned) return -1;
    if (!a.isPinned && b.isPinned) return 1;
    return a.order - b.order;
  });

  // Filtered Entries for Selected Topic
  const currentTopicEntries = entries.filter((e) => {
    if (e.topicId !== selectedTopicId) return false;
    if (e.isArchived) return false;

    if (entryTypeFilter !== 'all' && e.type !== entryTypeFilter) {
      return false;
    }

    if (entrySearchQuery.trim()) {
      const q = entrySearchQuery.toLowerCase();
      const matchTitle = e.title && e.title.toLowerCase().includes(q);
      const matchContent = e.content.toLowerCase().includes(q);
      const matchTags = e.tags && e.tags.some((t) => t.toLowerCase().includes(q));
      if (!matchTitle && !matchContent && !matchTags) return false;
    }

    return true;
  });

  // Sort chronological for feed
  currentTopicEntries.sort((a, b) => a.createdAt.localeCompare(b.createdAt));

  // Count active tasks for topic
  const getActiveTasksCount = (topicId: string) => {
    return entries.filter(
      (e) => e.topicId === topicId && e.type === 'task' && e.taskStatus !== 'done' && !e.isArchived
    ).length;
  };

  // Topic CRUD
  const handleSaveTopic = (topicData: Partial<Topic>) => {
    if (editingTopic) {
      setTopics((prev) =>
        prev.map((t) =>
          t.id === editingTopic.id
            ? { ...t, ...topicData, updatedAt: new Date().toISOString() }
            : t
        )
      );
    } else {
      const newTopic: Topic = {
        id: 'top-' + Date.now(),
        name: topicData.name || 'موضوع جدید',
        icon: topicData.icon || '📌',
        color: topicData.color || '#06b6d4',
        description: topicData.description || '',
        isPinned: !!topicData.isPinned,
        isFavorite: !!topicData.isFavorite,
        isArchived: false,
        order: topics.length,
        createdAt: new Date().toISOString(),
        updatedAt: new Date().toISOString()
      };
      setTopics((prev) => [newTopic, ...prev]);
      setSelectedTopicId(newTopic.id);
    }
    setEditingTopic(null);
  };

  const handleDeleteTopic = (id: string) => {
    setTopics((prev) => prev.filter((t) => t.id !== id));
    setEntries((prev) => prev.filter((e) => e.topicId !== id));
    if (selectedTopicId === id) {
      setSelectedTopicId('inbox');
    }
  };

  const handleTogglePinTopic = (id: string, e: React.MouseEvent) => {
    e.stopPropagation();
    setTopics((prev) =>
      prev.map((t) => (t.id === id ? { ...t, isPinned: !t.isPinned } : t))
    );
  };

  const handleToggleFavoriteTopic = (id: string, e: React.MouseEvent) => {
    e.stopPropagation();
    setTopics((prev) =>
      prev.map((t) => (t.id === id ? { ...t, isFavorite: !t.isFavorite } : t))
    );
  };

  // Entry CRUD & Actions
  const handleSendMessage = (e: React.FormEvent) => {
    e.preventDefault();
    if (!composerText.trim() && !composerTitle.trim()) return;

    if (editingEntryId) {
      // Update existing entry
      setEntries((prev) =>
        prev.map((entry) => {
          if (entry.id === editingEntryId) {
            return {
              ...entry,
              title: composerTitle.trim() || undefined,
              content: composerText.trim(),
              taskPriority: composerType === 'task' ? composerPriority : undefined,
              deadline: composerType === 'task' && composerDeadline ? composerDeadline : undefined,
              eventStartTime: composerType === 'event' && composerEventStart ? composerEventStart : undefined,
              eventEndTime: composerType === 'event' && composerEventEnd ? composerEventEnd : undefined,
              reminderTime: composerType === 'reminder' && composerReminderTime ? composerReminderTime : undefined,
              updatedAt: new Date().toISOString()
            };
          }
          return entry;
        })
      );
      setEditingEntryId(null);
    } else {
      // Create new entry
      const subtasks = composerSubtasks.map((st, i) => ({
        id: `st-${Date.now()}-${i}`,
        title: st,
        completed: false
      }));

      const newEntry: TopicEntry = {
        id: 'ent-' + Date.now(),
        topicId: selectedTopicId,
        type: composerType,
        title: composerTitle.trim() || (composerType !== 'message' ? composerText.slice(0, 40) : undefined),
        content: composerText.trim(),
        createdAt: new Date().toISOString(),
        updatedAt: new Date().toISOString(),
        parentId: replyingToEntry ? replyingToEntry.id : null,
        isPinned: false,
        isArchived: false,
        taskStatus: composerType === 'task' ? 'todo' : undefined,
        taskPriority: composerType === 'task' ? composerPriority : undefined,
        deadline: composerType === 'task' && composerDeadline ? composerDeadline : null,
        subtasks: composerType === 'task' ? subtasks : undefined,
        eventStartTime: composerType === 'event' && composerEventStart ? composerEventStart : null,
        eventEndTime: composerType === 'event' && composerEventEnd ? composerEventEnd : null,
        reminderTime: composerType === 'reminder' && composerReminderTime ? composerReminderTime : null,
        isDismissed: false
      };

      setEntries((prev) => [...prev, newEntry]);

      // Update Topic updatedAt
      setTopics((prev) =>
        prev.map((t) => (t.id === selectedTopicId ? { ...t, updatedAt: new Date().toISOString() } : t))
      );
    }

    // Reset composer
    setComposerText('');
    setComposerTitle('');
    setComposerDeadline('');
    setComposerEventStart('');
    setComposerEventEnd('');
    setComposerReminderTime('');
    setComposerSubtasks([]);
    setReplyingToEntry(null);

    // Scroll to bottom
    setTimeout(() => {
      feedBottomRef.current?.scrollIntoView({ behavior: 'smooth' });
    }, 100);
  };

  const handleToggleTaskStatus = (entryId: string) => {
    setEntries((prev) =>
      prev.map((e) => {
        if (e.id === entryId) {
          const newStatus: EntryTaskStatus = e.taskStatus === 'done' ? 'todo' : 'done';
          return {
            ...e,
            taskStatus: newStatus,
            updatedAt: new Date().toISOString()
          };
        }
        return e;
      })
    );
  };

  const handleToggleSubtask = (entryId: string, subtaskId: string) => {
    setEntries((prev) =>
      prev.map((e) => {
        if (e.id === entryId && e.subtasks) {
          const updatedSubs = e.subtasks.map((st) =>
            st.id === subtaskId ? { ...st, completed: !st.completed } : st
          );
          return { ...e, subtasks: updatedSubs, updatedAt: new Date().toISOString() };
        }
        return e;
      })
    );
  };

  const handleDeleteEntry = (entryId: string) => {
    setEntries((prev) => prev.filter((e) => e.id !== entryId));
  };

  const handleTogglePinEntry = (entryId: string) => {
    setEntries((prev) =>
      prev.map((e) => (e.id === entryId ? { ...e, isPinned: !e.isPinned } : e))
    );
  };

  const handleConvertMessageToTask = (entry: TopicEntry) => {
    setEntries((prev) =>
      prev.map((e) => {
        if (e.id === entry.id) {
          return {
            ...e,
            type: 'task',
            title: e.content.slice(0, 50),
            taskStatus: 'todo',
            taskPriority: 'medium',
            updatedAt: new Date().toISOString()
          };
        }
        return e;
      })
    );
  };

  const handleMoveEntryToTopic = (entryId: string, targetTopicId: string) => {
    setEntries((prev) =>
      prev.map((e) => (e.id === entryId ? { ...e, topicId: targetTopicId, updatedAt: new Date().toISOString() } : e))
    );
  };

  const handleQuickCaptureFromDashboard = (content: string, type: 'message' | 'task' | 'note', targetTopicId = 'inbox') => {
    const newEntry: TopicEntry = {
      id: 'ent-' + Date.now(),
      topicId: targetTopicId,
      type,
      title: type !== 'message' ? content.slice(0, 45) : undefined,
      content,
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString(),
      taskStatus: type === 'task' ? 'todo' : undefined,
      taskPriority: type === 'task' ? 'medium' : undefined
    };
    setEntries((prev) => [newEntry, ...prev]);
  };

  // Helper for Persian Date Divider in Feed
  const formatPersianDivider = (isoDate: string) => {
    try {
      const d = new Date(isoDate);
      return d.toLocaleDateString('fa-IR', {
        weekday: 'long',
        month: 'long',
        day: 'numeric'
      });
    } catch {
      return isoDate.split('T')[0];
    }
  };

  const formatPersianTime = (isoDate: string) => {
    try {
      const d = new Date(isoDate);
      const h = d.getHours().toString().padStart(2, '0');
      const m = d.getMinutes().toString().padStart(2, '0');
      const digits = ['۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹'];
      return `${h}:${m}`.replace(/\d/g, (x) => digits[parseInt(x, 10)]);
    } catch {
      return '';
    }
  };

  return (
    <div className="h-full flex flex-col font-['Vazirmatn',sans-serif] text-slate-100 select-text">
      
      {/* Top Planner Navigation & View Switcher */}
      <div className="px-4 py-2.5 bg-slate-900/90 border-b border-slate-800 flex items-center justify-between gap-3 shrink-0">
        <div className="flex items-center gap-2.5">
          <span className="w-8 h-8 rounded-xl bg-gradient-to-tr from-cyan-500 to-blue-600 flex items-center justify-center text-white shadow-md shadow-cyan-500/20 text-sm font-bold">
            #
          </span>
          <div>
            <div className="flex items-center gap-1.5">
              <h2 className="font-extrabold text-sm sm:text-base text-white">
                برنامه‌ریز موضوعی (Telegram Topics)
              </h2>
              <span className="text-[10px] px-1.5 py-0.2 rounded bg-cyan-500/20 text-cyan-300 font-mono border border-cyan-500/30">
                Workspace
              </span>
            </div>
            <p className="text-[11px] text-slate-400">
              مدیریت موضوعی کارها، پروژه‌ها، رویدادها و یادداشت‌های شخصی
            </p>
          </div>
        </div>

        {/* View Switcher Tabs (Topic Feed vs Global Dashboard vs Habits vs Global Calendar) */}
        <div className="flex items-center gap-1 bg-slate-950 p-1 rounded-xl border border-slate-800 text-xs overflow-x-auto scrollbar-none shrink-0">
          <button
            onClick={() => setActiveRightTab('feed')}
            className={`flex items-center gap-1.5 px-3 py-1.5 rounded-lg font-bold transition cursor-pointer ${
              activeRightTab === 'feed'
                ? 'bg-cyan-500 text-slate-950 shadow-md'
                : 'text-slate-400 hover:text-white'
            }`}
          >
            <MessageSquare className="w-3.5 h-3.5" />
            <span className="hidden sm:inline">فید گفتگو و تسک‌ها</span>
          </button>

          <button
            onClick={() => setActiveRightTab('dashboard')}
            className={`flex items-center gap-1.5 px-3 py-1.5 rounded-lg font-bold transition cursor-pointer ${
              activeRightTab === 'dashboard'
                ? 'bg-cyan-500 text-slate-950 shadow-md'
                : 'text-slate-400 hover:text-white'
            }`}
          >
            <LayoutDashboard className="w-3.5 h-3.5" />
            <span className="hidden sm:inline">داشبورد و تسک‌ها</span>
          </button>

          <button
            onClick={() => setActiveRightTab('habits')}
            className={`flex items-center gap-1.5 px-3 py-1.5 rounded-lg font-bold transition cursor-pointer ${
              activeRightTab === 'habits'
                ? 'bg-cyan-500 text-slate-950 shadow-md'
                : 'text-slate-400 hover:text-white'
            }`}
          >
            <Flame className="w-3.5 h-3.5 text-amber-400" />
            <span className="hidden sm:inline">عادت‌ها و استریک</span>
          </button>

          <button
            onClick={() => setActiveRightTab('calendar')}
            className={`flex items-center gap-1.5 px-3 py-1.5 rounded-lg font-bold transition cursor-pointer ${
              activeRightTab === 'calendar'
                ? 'bg-cyan-500 text-slate-950 shadow-md'
                : 'text-slate-400 hover:text-white'
            }`}
          >
            <CalendarDays className="w-3.5 h-3.5" />
            <span className="hidden sm:inline">تقویم و ددلاین‌ها</span>
          </button>
        </div>
      </div>

      {/* Main 3-Column Work Area */}
      <div className="flex-1 flex overflow-hidden">
        
        {/* ========================================================================= */}
        {/* COLUMN 1: TOPICS LIST SIDEBAR (Telegram Group Topics style) */}
        {/* ========================================================================= */}
        <aside
          className={`w-full sm:w-80 md:w-88 bg-slate-900/95 border-l border-slate-800 flex flex-col shrink-0 ${
            mobileActiveView !== 'list' && 'hidden sm:flex'
          }`}
        >
          {/* Search & New Topic Button */}
          <div className="p-3 border-b border-slate-800 space-y-2">
            <div className="flex items-center justify-between gap-2">
              <span className="font-extrabold text-xs text-slate-300">موضوعات و پروژه‌ها</span>
              <button
                onClick={() => {
                  setEditingTopic(null);
                  setIsTopicModalOpen(true);
                }}
                className="flex items-center gap-1 px-2.5 py-1 rounded-xl bg-cyan-500 hover:bg-cyan-400 text-slate-950 text-xs font-bold transition shadow-md shadow-cyan-500/20 cursor-pointer"
              >
                <Plus className="w-3.5 h-3.5" />
                <span>موضوع جدید</span>
              </button>
            </div>

            {/* Search Input */}
            <div className="relative">
              <Search className="w-3.5 h-3.5 text-slate-500 absolute right-3 top-2.5" />
              <input
                type="text"
                value={topicSearchQuery}
                onChange={(e) => setTopicSearchQuery(e.target.value)}
                placeholder="جستجو در موضوعات..."
                className="w-full pr-8 pl-3 py-1.5 rounded-xl bg-slate-950 border border-slate-800 text-xs text-slate-200 placeholder:text-slate-500 focus:outline-none focus:border-cyan-400"
              />
            </div>

            {/* Quick Filter Tabs */}
            <div className="flex items-center gap-1 text-[11px] overflow-x-auto scrollbar-none pt-0.5">
              {[
                { id: 'all', label: 'همه' },
                { id: 'favorites', label: 'برگزیده‌ها' },
                { id: 'pinned', label: 'پین‌شده' },
                { id: 'archived', label: 'آرشیو' }
              ].map((f) => (
                <button
                  key={f.id}
                  onClick={() => setTopicListFilter(f.id as any)}
                  className={`px-2 py-0.5 rounded-lg whitespace-nowrap transition cursor-pointer ${
                    topicListFilter === f.id
                      ? 'bg-cyan-500/20 text-cyan-300 font-bold border border-cyan-500/30'
                      : 'text-slate-400 hover:text-white'
                  }`}
                >
                  {f.label}
                </button>
              ))}
            </div>
          </div>

          {/* Topics Scroll List */}
          <div className="flex-1 overflow-y-auto p-2 space-y-1.5 scrollbar-thin">
            
            {/* Special Unified Inbox Item */}
            <div
              onClick={() => {
                setSelectedTopicId('inbox');
                setMobileActiveView('feed');
              }}
              className={`p-2.5 rounded-2xl flex items-center justify-between gap-2.5 transition cursor-pointer border ${
                selectedTopicId === 'inbox'
                  ? 'bg-gradient-to-r from-indigo-500/25 to-blue-600/20 border-indigo-500/50 text-white shadow-md'
                  : 'bg-slate-950/40 border-slate-800/80 hover:bg-slate-800/60 text-slate-300'
              }`}
            >
              <div className="flex items-center gap-2.5 min-w-0">
                <span className="w-8 h-8 rounded-xl bg-indigo-500/20 text-indigo-400 border border-indigo-500/30 flex items-center justify-center shrink-0 text-base">
                  📥
                </span>
                <div className="min-w-0">
                  <h4 className="font-bold text-xs sm:text-sm text-white truncate">
                    صندوق ورودی (Inbox)
                  </h4>
                  <p className="text-[10px] text-slate-400 truncate">
                    کارهای سریع و بدون دسته‌بندی
                  </p>
                </div>
              </div>
              <span className="text-[10px] font-mono px-2 py-0.5 rounded-full bg-indigo-500/20 text-indigo-300 font-bold">
                {entries.filter((e) => e.topicId === 'inbox' && !e.isArchived).length}
              </span>
            </div>

            {/* Custom Topics List */}
            {filteredTopics.map((top) => {
              const activeTasks = getActiveTasksCount(top.id);
              const isSelected = selectedTopicId === top.id;
              const lastEntry = entries
                .filter((e) => e.topicId === top.id && !e.isArchived)
                .sort((a, b) => b.createdAt.localeCompare(a.createdAt))[0];

              return (
                <div
                  key={top.id}
                  onClick={() => {
                    setSelectedTopicId(top.id);
                    setMobileActiveView('feed');
                  }}
                  className={`group relative p-2.5 rounded-2xl flex items-center justify-between gap-2.5 transition cursor-pointer border ${
                    isSelected
                      ? 'bg-gradient-to-r from-cyan-500/20 to-blue-600/20 border-cyan-500/40 text-white shadow-md shadow-cyan-500/10'
                      : 'bg-slate-950/40 border-slate-800/80 hover:bg-slate-800/50 text-slate-300'
                  }`}
                >
                  <div className="flex items-center gap-2.5 min-w-0">
                    <span
                      className="w-9 h-9 rounded-xl flex items-center justify-center text-lg shrink-0 shadow-sm"
                      style={{
                        backgroundColor: `${top.color}25`,
                        border: `1px solid ${top.color}50`
                      }}
                    >
                      {top.icon}
                    </span>

                    <div className="min-w-0 flex-1">
                      <div className="flex items-center gap-1.5">
                        <h4 className="font-bold text-xs sm:text-sm text-slate-100 truncate">
                          {top.name}
                        </h4>
                        {top.isPinned && (
                          <Pin className="w-3 h-3 text-cyan-400 shrink-0" />
                        )}
                        {top.isFavorite && (
                          <Star className="w-3 h-3 text-amber-400 fill-amber-400/30 shrink-0" />
                        )}
                      </div>
                      <p className="text-[10px] text-slate-400 truncate mt-0.5">
                        {lastEntry ? (lastEntry.title || lastEntry.content) : (top.description || 'بدون ورودی')}
                      </p>
                    </div>
                  </div>

                  {/* Badges & Actions */}
                  <div className="flex items-center gap-1.5 shrink-0">
                    {activeTasks > 0 && (
                      <span className="text-[10px] font-mono px-2 py-0.5 rounded-full bg-cyan-500/20 text-cyan-300 font-bold border border-cyan-500/30">
                        {activeTasks}
                      </span>
                    )}

                    {/* Quick Edit icon on hover */}
                    <button
                      type="button"
                      onClick={(e) => {
                        e.stopPropagation();
                        setEditingTopic(top);
                        setIsTopicModalOpen(true);
                      }}
                      className="opacity-0 group-hover:opacity-100 p-1 rounded-lg hover:bg-slate-700 text-slate-400 hover:text-white transition cursor-pointer"
                    >
                      <Edit2 className="w-3.5 h-3.5" />
                    </button>
                  </div>
                </div>
              );
            })}
          </div>
        </aside>

        {/* ========================================================================= */}
        {/* COLUMN 2 & 3: MAIN VIEW (FEED OR GLOBAL DASHBOARD OR CALENDAR) */}
        {/* ========================================================================= */}
        <div className="flex-1 flex flex-col bg-slate-950 overflow-hidden">
          
          {/* Conditional View: Dashboard vs Calendar vs Topic Feed */}
          {activeRightTab === 'dashboard' ? (
            <div className="flex-1 overflow-y-auto p-4 sm:p-6 scrollbar-thin">
              <GlobalProductivityDashboard
                topics={topics}
                entries={entries}
                onSelectTopic={(topId) => {
                  setSelectedTopicId(topId);
                  setActiveRightTab('feed');
                  setMobileActiveView('feed');
                }}
                onToggleTask={handleToggleTaskStatus}
                onQuickCapture={handleQuickCaptureFromDashboard}
              />
            </div>
          ) : activeRightTab === 'habits' ? (
            <div className="flex-1 overflow-y-auto p-4 sm:p-6 scrollbar-thin space-y-6">
              
              {/* Habits Hero Card */}
              <div className="p-5 sm:p-6 rounded-3xl bg-gradient-to-r from-slate-900 via-rose-950/30 to-slate-900 border border-rose-500/30 shadow-2xl space-y-3">
                <div className="flex items-center justify-between">
                  <div className="flex items-center gap-2.5">
                    <div className="p-2 rounded-2xl bg-rose-500/20 text-rose-400 border border-rose-500/30">
                      <Flame className="w-5 h-5 animate-pulse" />
                    </div>
                    <div>
                      <h3 className="text-base sm:text-lg font-black text-white">
                        پیگیری مستمر زنجیره عادت‌ها (Habit Streaks)
                      </h3>
                      <p className="text-xs text-slate-400">
                        تثبیت عادت‌های روزانه و حفظ استریک پیوسته
                      </p>
                    </div>
                  </div>
                  <span className="text-xs font-mono font-bold px-3 py-1 rounded-full bg-rose-500/20 text-rose-300 border border-rose-500/30">
                    {habits.filter((h) => h.completedToday).length} از {habits.length} انجام شده
                  </span>
                </div>

                {/* Progress bar */}
                <div className="w-full h-2 rounded-full bg-slate-950 overflow-hidden">
                  <div
                    className="h-full bg-gradient-to-r from-amber-500 to-rose-500 rounded-full transition-all duration-500"
                    style={{
                      width: `${habits.length > 0 ? (habits.filter((h) => h.completedToday).length / habits.length) * 100 : 0}%`
                    }}
                  />
                </div>
              </div>

              {/* Add New Habit Form */}
              <form onSubmit={handleCreateHabitItem} className="flex gap-2">
                <input
                  type="text"
                  value={newHabitTitle}
                  onChange={(e) => setNewHabitTitle(e.target.value)}
                  placeholder="عنوان عادت جدید را بنویسید (مثلاً: پیاده‌روی صبحگاهی، نوشیدن ۲ لیتر آب...)"
                  className="flex-1 px-4 py-2.5 rounded-2xl bg-slate-900 border border-slate-800 text-xs text-slate-100 placeholder:text-slate-500 focus:outline-none focus:border-rose-400"
                />
                <button
                  type="submit"
                  disabled={!newHabitTitle.trim()}
                  className="px-5 py-2.5 rounded-2xl bg-rose-500 hover:bg-rose-400 disabled:opacity-40 text-slate-950 font-bold text-xs transition cursor-pointer flex items-center gap-1.5"
                >
                  <Plus className="w-4 h-4" />
                  <span>ثبت عادت</span>
                </button>
              </form>

              {/* Habits List */}
              <div className="space-y-3">
                {habits.map((h) => (
                  <div
                    key={h.id}
                    className={`p-4 rounded-2xl border transition-all flex items-center justify-between gap-4 ${
                      h.completedToday
                        ? 'bg-rose-950/20 border-rose-500/40 shadow-md shadow-rose-950/20'
                        : 'bg-slate-900/80 border-slate-800 hover:border-slate-700'
                    }`}
                  >
                    <div className="flex items-center gap-3">
                      <button
                        type="button"
                        onClick={() => handleToggleHabitItem(h.id)}
                        className={`w-6 h-6 rounded-xl border flex items-center justify-center transition cursor-pointer ${
                          h.completedToday
                            ? 'bg-rose-500 border-rose-400 text-slate-950 font-bold'
                            : 'border-slate-600 hover:border-rose-400'
                        }`}
                      >
                        {h.completedToday && <Check className="w-4 h-4 stroke-[3]" />}
                      </button>

                      <div>
                        <h4 className={`text-xs sm:text-sm font-bold ${h.completedToday ? 'line-through text-slate-400' : 'text-white'}`}>
                          {h.title}
                        </h4>
                        <span className="text-[10px] text-slate-400">
                          {h.category === 'study' ? 'مطالعه و آموزش' : h.category === 'health' ? 'سلامت و تندرستی' : h.category === 'work' ? 'کاری و شغلی' : 'توسعه فردی'}
                        </span>
                      </div>
                    </div>

                    <div className="flex items-center gap-2">
                      <div className="flex items-center gap-1 px-3 py-1 rounded-xl bg-slate-950/80 border border-slate-800 text-rose-300 font-mono text-xs font-bold">
                        <Flame className="w-3.5 h-3.5 text-rose-400 fill-rose-400/40" />
                        <span>{h.streak} روز</span>
                      </div>
                    </div>
                  </div>
                ))}
              </div>

            </div>
          ) : activeRightTab === 'calendar' ? (
            <div className="flex-1 overflow-y-auto p-4 sm:p-6 scrollbar-thin">
              <TopicCalendarView
                topics={topics}
                entries={entries}
                onSelectTopic={(topId) => {
                  setSelectedTopicId(topId);
                  setActiveRightTab('feed');
                  setMobileActiveView('feed');
                }}
                onToggleTask={handleToggleTaskStatus}
              />
            </div>
          ) : (
            /* ========================================================================= */
            /* TELEGRAM TOPIC FEED VIEW (Selected Topic Stream + Composer) */
            /* ========================================================================= */
            <div className="flex-1 flex flex-col h-full overflow-hidden">
              
              {/* Topic Feed Header */}
              <div className="px-4 py-3 bg-slate-900/95 border-b border-slate-800 flex items-center justify-between gap-3 shrink-0">
                <div className="flex items-center gap-3 min-w-0">
                  {/* Mobile Back Button to list */}
                  <button
                    onClick={() => setMobileActiveView('list')}
                    className="sm:hidden p-1.5 rounded-lg bg-slate-800 text-slate-300"
                  >
                    <ArrowRight className="w-4 h-4" />
                  </button>

                  <span
                    className="w-10 h-10 rounded-2xl flex items-center justify-center text-xl shrink-0 shadow-md"
                    style={{
                      backgroundColor: `${selectedTopic.color}25`,
                      border: `1px solid ${selectedTopic.color}60`
                    }}
                  >
                    {selectedTopic.icon}
                  </span>

                  <div className="min-w-0">
                    <div className="flex items-center gap-2">
                      <h3 className="font-extrabold text-sm sm:text-base text-white truncate">
                        {selectedTopic.name}
                      </h3>
                      {selectedTopic.isPinned && (
                        <Pin className="w-3 h-3 text-cyan-400 shrink-0" />
                      )}
                    </div>
                    <p className="text-[11px] text-slate-400 truncate">
                      {selectedTopic.description || 'فضای کاری متمرکز برای گفتگو، وظایف و یادداشت‌ها'}
                    </p>
                  </div>
                </div>

                {/* Filter & Topic Actions */}
                <div className="flex items-center gap-1.5">
                  {/* Type Filter Dropdown */}
                  <select
                    value={entryTypeFilter}
                    onChange={(e) => setEntryTypeFilter(e.target.value as any)}
                    className="bg-slate-800 border border-slate-700 text-slate-200 text-xs rounded-xl px-2.5 py-1 focus:outline-none focus:border-cyan-400 cursor-pointer hidden sm:block"
                  >
                    <option value="all">همه ورودی‌ها</option>
                    <option value="task">✅ فقط تسک‌ها</option>
                    <option value="note">📝 فقط یادداشت‌ها</option>
                    <option value="event">📅 فقط رویدادها</option>
                    <option value="reminder">⏰ فقط یادآورها</option>
                    <option value="message">💬 فقط پیام‌ها</option>
                  </select>

                  {/* Edit Topic Button */}
                  {selectedTopic.id !== 'inbox' && (
                    <button
                      onClick={() => {
                        setEditingTopic(selectedTopic as Topic);
                        setIsTopicModalOpen(true);
                      }}
                      className="p-1.5 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-300 transition cursor-pointer"
                      title="تنظیمات این موضوع"
                    >
                      <Edit2 className="w-4 h-4" />
                    </button>
                  )}
                </div>
              </div>

              {/* Feed Chronological Stream Container */}
              <div className="flex-1 overflow-y-auto p-4 space-y-4 scrollbar-thin">
                {currentTopicEntries.length === 0 ? (
                  <div className="p-12 text-center rounded-3xl bg-slate-900/40 border border-slate-800 my-auto text-slate-400 text-xs space-y-2">
                    <span className="text-3xl block">💬</span>
                    <h4 className="font-bold text-slate-200 text-sm">این موضوع هنوز ورودی ندارد</h4>
                    <p className="max-w-sm mx-auto text-slate-400">
                      از نوار پایین می‌توانید پیام، تسک، یادداشت یا رویداد تقویم به این فضا اضافه فرمایید.
                    </p>
                  </div>
                ) : (
                  currentTopicEntries.map((entry, idx) => {
                    const isTask = entry.type === 'task';
                    const isNote = entry.type === 'note';
                    const isEvent = entry.type === 'event';
                    const isReminder = entry.type === 'reminder';
                    const isMessage = entry.type === 'message';
                    const isDone = entry.taskStatus === 'done';

                    // Reply parent preview
                    const parentEntry = entry.parentId ? entries.find((e) => e.id === entry.parentId) : null;

                    return (
                      <div
                        key={entry.id}
                        className={`group relative rounded-2xl p-4 transition-all border ${
                          entry.isPinned
                            ? 'bg-slate-900/95 border-cyan-500/40 shadow-lg shadow-cyan-500/10'
                            : 'bg-slate-900/80 border-slate-800 hover:border-slate-700'
                        }`}
                      >
                        {/* Parent Reply Quote Preview */}
                        {parentEntry && (
                          <div className="mb-2.5 p-2 rounded-xl bg-slate-950/70 border-r-2 border-cyan-400 text-[11px] text-slate-400 flex items-center justify-between">
                            <span className="truncate">
                              پاسخ به: {parentEntry.title || parentEntry.content}
                            </span>
                          </div>
                        )}

                        <div className="flex items-start justify-between gap-3">
                          
                          {/* Main Content Area */}
                          <div className="flex-1 min-w-0 space-y-2">
                            
                            {/* Header: Type Badge & Title */}
                            <div className="flex items-center gap-2 flex-wrap">
                              {/* Type Badges */}
                              {isTask && (
                                <span className="inline-flex items-center gap-1 text-[10px] px-2 py-0.5 rounded-full bg-cyan-500/20 text-cyan-300 font-bold border border-cyan-500/30">
                                  <CheckSquare className="w-3 h-3" />
                                  <span>تسک</span>
                                </span>
                              )}
                              {isNote && (
                                <span className="inline-flex items-center gap-1 text-[10px] px-2 py-0.5 rounded-full bg-purple-500/20 text-purple-300 font-bold border border-purple-500/30">
                                  <FileText className="w-3 h-3" />
                                  <span>یادداشت</span>
                                </span>
                              )}
                              {isEvent && (
                                <span className="inline-flex items-center gap-1 text-[10px] px-2 py-0.5 rounded-full bg-blue-500/20 text-blue-300 font-bold border border-blue-500/30">
                                  <Calendar className="w-3 h-3" />
                                  <span>رویداد زمان‌بندی‌شده</span>
                                </span>
                              )}
                              {isReminder && (
                                <span className="inline-flex items-center gap-1 text-[10px] px-2 py-0.5 rounded-full bg-amber-500/20 text-amber-300 font-bold border border-amber-500/30">
                                  <Bell className="w-3 h-3" />
                                  <span>یادآور</span>
                                </span>
                              )}
                              {isMessage && (
                                <span className="inline-flex items-center gap-1 text-[10px] px-2 py-0.5 rounded-full bg-slate-800 text-slate-400">
                                  <MessageSquare className="w-3 h-3" />
                                  <span>پیام</span>
                                </span>
                              )}

                              {/* Priority badge if task */}
                              {isTask && entry.taskPriority && (
                                <span
                                  className={`text-[10px] px-2 py-0.5 rounded-full font-bold ${
                                    entry.taskPriority === 'urgent'
                                      ? 'bg-rose-500/20 text-rose-300 border border-rose-500/30'
                                      : entry.taskPriority === 'high'
                                        ? 'bg-amber-500/20 text-amber-300 border border-amber-500/30'
                                        : 'bg-cyan-500/20 text-cyan-300 border border-cyan-500/30'
                                  }`}
                                >
                                  {entry.taskPriority === 'urgent'
                                    ? 'فوری'
                                    : entry.taskPriority === 'high'
                                      ? 'بالا'
                                      : 'متوسط'}
                                </span>
                              )}

                              {/* Title */}
                              {entry.title && (
                                <h4
                                  className={`font-bold text-sm text-white ${
                                    isDone ? 'line-through text-slate-400' : ''
                                  }`}
                                >
                                  {entry.title}
                                </h4>
                              )}

                              {entry.isPinned && (
                                <Pin className="w-3 h-3 text-cyan-400" />
                              )}
                            </div>

                            {/* Task Interactive Checkbox if Task */}
                            {isTask && (
                              <div className="flex items-center gap-2 pt-1">
                                <button
                                  type="button"
                                  onClick={() => handleToggleTaskStatus(entry.id)}
                                  className="flex items-center gap-2 text-xs font-semibold cursor-pointer text-slate-300 hover:text-white"
                                >
                                  <div
                                    className={`w-5 h-5 rounded-lg border flex items-center justify-center transition ${
                                      isDone
                                        ? 'bg-emerald-500 border-emerald-400 text-slate-950'
                                        : 'border-slate-600 hover:border-cyan-400'
                                    }`}
                                  >
                                    {isDone && <Check className="w-3.5 h-3.5 stroke-[3]" />}
                                  </div>
                                  <span className={isDone ? 'line-through text-slate-400' : ''}>
                                    {isDone ? 'انجام شد' : 'علامت‌گذاری به عنوان انجام‌شده'}
                                  </span>
                                </button>
                              </div>
                            )}

                            {/* Content Body */}
                            <p
                              className={`text-xs sm:text-sm text-slate-200 leading-relaxed whitespace-pre-wrap ${
                                isDone ? 'text-slate-400' : ''
                              }`}
                            >
                              {entry.content}
                            </p>

                            {/* Subtasks Checklist if any */}
                            {entry.subtasks && entry.subtasks.length > 0 && (
                              <div className="pt-2 space-y-1.5 border-t border-slate-800">
                                <span className="text-[11px] text-slate-400 block font-semibold">
                                  چک‌لیست زیرکارها:
                                </span>
                                {entry.subtasks.map((st) => (
                                  <label
                                    key={st.id}
                                    className="flex items-center gap-2 text-xs text-slate-300 cursor-pointer hover:text-white"
                                  >
                                    <input
                                      type="checkbox"
                                      checked={st.completed}
                                      onChange={() => handleToggleSubtask(entry.id, st.id)}
                                      className="w-3.5 h-3.5 rounded accent-cyan-500"
                                    />
                                    <span className={st.completed ? 'line-through text-slate-500' : ''}>
                                      {st.title}
                                    </span>
                                  </label>
                                ))}
                              </div>
                            )}

                            {/* Meta & Time Details */}
                            <div className="flex flex-wrap items-center gap-3 pt-1 text-[11px] text-slate-400">
                              {/* Deadline */}
                              {entry.deadline && (
                                <span className="flex items-center gap-1 font-mono text-rose-300">
                                  <AlertCircle className="w-3 h-3 text-rose-400" />
                                  <span>ددلاین: {new Date(entry.deadline).toLocaleString('fa-IR')}</span>
                                </span>
                              )}

                              {/* Event Time */}
                              {entry.eventStartTime && (
                                <span className="flex items-center gap-1 font-mono text-blue-300">
                                  <Clock className="w-3 h-3 text-blue-400" />
                                  <span>زمان: {new Date(entry.eventStartTime).toLocaleString('fa-IR')}</span>
                                </span>
                              )}

                              {/* Reminder Time */}
                              {entry.reminderTime && (
                                <span className="flex items-center gap-1 font-mono text-amber-300">
                                  <Bell className="w-3 h-3 text-amber-400" />
                                  <span>یادآور: {new Date(entry.reminderTime).toLocaleString('fa-IR')}</span>
                                </span>
                              )}

                              <span className="text-slate-500 font-mono">
                                {formatPersianTime(entry.createdAt)}
                              </span>
                            </div>

                          </div>

                          {/* Right Action Menu */}
                          <div className="flex items-center gap-1 shrink-0">
                            {/* Convert Message to Task button */}
                            {isMessage && (
                              <button
                                type="button"
                                onClick={() => handleConvertMessageToTask(entry)}
                                className="px-2 py-1 rounded-lg bg-cyan-500/15 hover:bg-cyan-500/25 text-cyan-300 text-[10px] font-bold border border-cyan-500/30 cursor-pointer"
                                title="تبدیل به تسک"
                              >
                                تبدیل به تسک
                              </button>
                            )}

                            {/* Reply Button */}
                            <button
                              type="button"
                              onClick={() => setReplyingToEntry(entry)}
                              className="p-1 rounded-lg hover:bg-slate-800 text-slate-500 hover:text-slate-300 cursor-pointer"
                              title="پاسخ به این ورودی"
                            >
                              <MessageSquare className="w-3.5 h-3.5" />
                            </button>

                            {/* Pin Entry Button */}
                            <button
                              type="button"
                              onClick={() => handleTogglePinEntry(entry.id)}
                              className={`p-1 rounded-lg hover:bg-slate-800 transition cursor-pointer ${
                                entry.isPinned ? 'text-cyan-400' : 'text-slate-500 hover:text-slate-300'
                              }`}
                              title={entry.isPinned ? 'حذف پین' : 'پین کردن در بالا'}
                            >
                              <Pin className="w-3.5 h-3.5" />
                            </button>

                            {/* Delete Button */}
                            <button
                              type="button"
                              onClick={() => handleDeleteEntry(entry.id)}
                              className="p-1 rounded-lg hover:bg-rose-500/10 text-slate-500 hover:text-rose-400 cursor-pointer"
                              title="حذف"
                            >
                              <Trash2 className="w-3.5 h-3.5" />
                            </button>
                          </div>

                        </div>
                      </div>
                    );
                  })
                )}
                <div ref={feedBottomRef} />
              </div>

              {/* ========================================================================= */}
              {/* TELEGRAM STYLE COMPOSER AT BOTTOM */}
              {/* ========================================================================= */}
              <div className="p-3 bg-slate-900 border-t border-slate-800 space-y-2 shrink-0 pb-16 sm:pb-3">
                
                {/* Reply Banner if active */}
                {replyingToEntry && (
                  <div className="flex items-center justify-between p-2 rounded-xl bg-slate-950 border border-slate-800 text-xs text-slate-300">
                    <span className="truncate">
                      پاسخ به: {replyingToEntry.title || replyingToEntry.content}
                    </span>
                    <button
                      type="button"
                      onClick={() => setReplyingToEntry(null)}
                      className="text-slate-500 hover:text-white"
                    >
                      <X className="w-4 h-4" />
                    </button>
                  </div>
                )}

                {/* Entry Type Selector Pills */}
                <div className="flex items-center gap-1.5 overflow-x-auto scrollbar-none text-xs">
                  {[
                    { id: 'message' as TopicEntryType, label: '💬 پیام سریع', icon: MessageSquare },
                    { id: 'task' as TopicEntryType, label: '✅ تسک جدید', icon: CheckSquare },
                    { id: 'note' as TopicEntryType, label: '📝 یادداشت', icon: FileText },
                    { id: 'event' as TopicEntryType, label: '📅 رویداد تقویم', icon: Calendar },
                    { id: 'reminder' as TopicEntryType, label: '⏰ یادآور', icon: Bell }
                  ].map((t) => (
                    <button
                      key={t.id}
                      type="button"
                      onClick={() => setComposerType(t.id)}
                      className={`px-3 py-1 rounded-xl font-bold whitespace-nowrap transition cursor-pointer flex items-center gap-1.5 ${
                        composerType === t.id
                          ? 'bg-cyan-500 text-slate-950 shadow-md font-bold'
                          : 'bg-slate-950 text-slate-400 hover:text-white border border-slate-800'
                      }`}
                    >
                      <span>{t.label}</span>
                    </button>
                  ))}
                </div>

                {/* Additional Inputs depending on Type */}
                {(composerType === 'task' || composerType === 'note' || composerType === 'event' || composerType === 'reminder') && (
                  <div className="grid grid-cols-1 sm:grid-cols-2 gap-2 text-xs pt-1">
                    <input
                      type="text"
                      value={composerTitle}
                      onChange={(e) => setComposerTitle(e.target.value)}
                      placeholder={
                        composerType === 'task'
                          ? 'عنوان تسک...'
                          : composerType === 'event'
                            ? 'عنوان رویداد...'
                            : composerType === 'reminder'
                              ? 'عنوان یادآور...'
                              : 'عنوان یادداشت...'
                      }
                      className="px-3 py-1.5 rounded-xl bg-slate-950 border border-slate-800 text-slate-100 placeholder:text-slate-500 focus:outline-none focus:border-cyan-400"
                    />

                    {/* Task Priority Selector */}
                    {composerType === 'task' && (
                      <div className="flex items-center gap-2">
                        <select
                          value={composerPriority}
                          onChange={(e) => setComposerPriority(e.target.value as EntryTaskPriority)}
                          className="bg-slate-950 border border-slate-800 text-slate-200 rounded-xl px-2.5 py-1.5 focus:outline-none focus:border-cyan-400 text-xs flex-1"
                        >
                          <option value="low">اولویت: پایین (Low)</option>
                          <option value="medium">اولویت: متوسط (Medium)</option>
                          <option value="high">اولویت: بالا (High)</option>
                          <option value="urgent">اولویت: فوری (Urgent)</option>
                        </select>

                        <input
                          type="datetime-local"
                          value={composerDeadline}
                          onChange={(e) => setComposerDeadline(e.target.value)}
                          title="مهلت انجام (Deadline)"
                          className="bg-slate-950 border border-slate-800 text-slate-200 rounded-xl px-2.5 py-1.5 text-xs focus:outline-none focus:border-cyan-400"
                        />
                      </div>
                    )}

                    {/* Event Start/End Picker */}
                    {composerType === 'event' && (
                      <div className="flex items-center gap-1.5">
                        <input
                          type="datetime-local"
                          value={composerEventStart}
                          onChange={(e) => setComposerEventStart(e.target.value)}
                          title="زمان شروع رویداد"
                          className="bg-slate-950 border border-slate-800 text-slate-200 rounded-xl px-2 py-1.5 text-xs focus:outline-none focus:border-cyan-400 flex-1"
                        />
                      </div>
                    )}

                    {/* Reminder Alert Picker */}
                    {composerType === 'reminder' && (
                      <input
                        type="datetime-local"
                        value={composerReminderTime}
                        onChange={(e) => setComposerReminderTime(e.target.value)}
                        title="زمان هشدار یادآور"
                        className="bg-slate-950 border border-slate-800 text-slate-200 rounded-xl px-2.5 py-1.5 text-xs focus:outline-none focus:border-cyan-400"
                      />
                    )}
                  </div>
                )}

                {/* Main Textarea Input with Send Button */}
                <form onSubmit={handleSendMessage} className="relative flex items-center">
                  <textarea
                    rows={composerType === 'note' ? 3 : 2}
                    value={composerText}
                    onChange={(e) => setComposerText(e.target.value)}
                    onKeyDown={(e) => {
                      if (e.key === 'Enter' && !e.shiftKey) {
                        e.preventDefault();
                        handleSendMessage(e);
                      }
                    }}
                    placeholder={
                      composerType === 'task'
                        ? 'توضیحات تکمیلی تسک...'
                        : composerType === 'note'
                          ? 'متن کامل یادداشت یا چک‌لیست...'
                          : `پیامی به موضوع «${selectedTopic.name}» بفرستید...`
                    }
                    className="w-full pl-24 pr-4 py-2.5 rounded-2xl bg-slate-950 border border-slate-800 text-slate-100 placeholder:text-slate-500 text-xs sm:text-sm focus:outline-none focus:border-cyan-400 transition"
                  />

                  <div className="absolute left-2 flex items-center gap-1.5">
                    <button
                      type="submit"
                      disabled={!composerText.trim() && !composerTitle.trim()}
                      className="px-4 py-2 rounded-xl bg-gradient-to-r from-cyan-500 to-blue-600 hover:from-cyan-400 hover:to-blue-500 disabled:opacity-40 text-slate-950 font-bold text-xs transition shadow-md shadow-cyan-500/20 cursor-pointer flex items-center gap-1"
                    >
                      <span>ثبت</span>
                      <Send className="w-3.5 h-3.5 transform rotate-180" />
                    </button>
                  </div>
                </form>

              </div>
            </div>
          )}

        </div>

      </div>

      {/* Edit / Create Topic Modal */}
      <EditTopicModal
        isOpen={isTopicModalOpen}
        topic={editingTopic}
        onClose={() => {
          setIsTopicModalOpen(false);
          setEditingTopic(null);
        }}
        onSave={handleSaveTopic}
        onDelete={handleDeleteTopic}
      />

    </div>
  );
};
