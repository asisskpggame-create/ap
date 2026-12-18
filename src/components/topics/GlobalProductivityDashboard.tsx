import React, { useState } from 'react';
import {
  Sparkles,
  CheckCircle2,
  AlertCircle,
  Clock,
  Send,
  Plus,
  Inbox,
  ArrowUpRight,
  Flame,
  CheckSquare,
  Calendar,
  Layers,
  ChevronRight
} from 'lucide-react';
import { Topic, TopicEntry, EntryTaskPriority } from '../../types';

interface GlobalProductivityDashboardProps {
  topics: Topic[];
  entries: TopicEntry[];
  onSelectTopic: (topicId: string) => void;
  onToggleTask: (entryId: string) => void;
  onQuickCapture: (content: string, type: 'message' | 'task' | 'note', targetTopicId?: string) => void;
}

export const GlobalProductivityDashboard: React.FC<GlobalProductivityDashboardProps> = ({
  topics,
  entries,
  onSelectTopic,
  onToggleTask,
  onQuickCapture
}) => {
  const [quickText, setQuickText] = useState('');
  const [quickType, setQuickType] = useState<'task' | 'message' | 'note'>('task');
  const [targetTopic, setTargetTopic] = useState<string>('inbox');

  const topicMap = new Map<string, Topic>(topics.map((t) => [t.id, t]));

  // Tasks statistics
  const allTasks = entries.filter((e) => e.type === 'task' && !e.isArchived);
  const doneTasks = allTasks.filter((t) => t.taskStatus === 'done');
  const pendingTasks = allTasks.filter((t) => t.taskStatus !== 'done');
  
  // Overdue tasks
  const nowTime = new Date().getTime();
  const overdueTasks = pendingTasks.filter((t) => {
    if (!t.deadline) return false;
    return new Date(t.deadline).getTime() < nowTime;
  });

  // Upcoming deadlines (next 7 days)
  const upcomingDeadlines = pendingTasks.filter((t) => {
    if (!t.deadline) return false;
    const dlTime = new Date(t.deadline).getTime();
    return dlTime >= nowTime && dlTime <= nowTime + 7 * 86400000;
  });

  // Inbox entries count
  const inboxEntries = entries.filter((e) => e.topicId === 'inbox' && !e.isArchived);

  // Recently updated topics
  const recentTopics = [...topics]
    .filter((t) => !t.isArchived)
    .sort((a, b) => b.updatedAt.localeCompare(a.updatedAt))
    .slice(0, 5);

  const handleQuickSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!quickText.trim()) return;
    onQuickCapture(quickText.trim(), quickType, targetTopic);
    setQuickText('');
  };

  return (
    <div className="space-y-6 font-['Vazirmatn',sans-serif] text-slate-100">
      
      {/* Quick Capture Hero Bar */}
      <div className="p-5 sm:p-6 rounded-3xl bg-gradient-to-r from-slate-900 via-indigo-950/40 to-slate-900 border border-cyan-500/30 shadow-2xl relative overflow-hidden">
        <div className="absolute top-0 right-0 w-64 h-64 bg-cyan-500/10 rounded-full blur-3xl pointer-events-none" />
        
        <div className="relative z-10 space-y-3">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-2">
              <span className="p-1.5 rounded-xl bg-cyan-500/20 text-cyan-300 border border-cyan-500/30">
                <Sparkles className="w-4 h-4 animate-spin" style={{ animationDuration: '6s' }} />
              </span>
              <h2 className="font-extrabold text-base sm:text-lg text-white">
                ثبت سریع ایده، تسک یا یادداشت (Quick Capture)
              </h2>
            </div>
            <span className="text-[11px] text-slate-400 font-medium">
              ذخیره در صندوق ورودی یا موضوع دلخواه
            </span>
          </div>

          <form onSubmit={handleQuickSubmit} className="space-y-2.5">
            <div className="relative flex items-center">
              <input
                type="text"
                value={quickText}
                onChange={(e) => setQuickText(e.target.value)}
                placeholder="چه چیزی در ذهن دارید؟ سریع یادداشت کنید..."
                className="w-full pl-28 pr-4 py-3 rounded-2xl bg-slate-950/90 border border-slate-700 text-slate-100 placeholder:text-slate-500 text-xs sm:text-sm focus:outline-none focus:border-cyan-400 transition"
              />
              <button
                type="submit"
                disabled={!quickText.trim()}
                className="absolute left-2 px-4 py-1.5 rounded-xl bg-cyan-500 hover:bg-cyan-400 disabled:opacity-40 text-slate-950 font-bold text-xs transition cursor-pointer flex items-center gap-1.5"
              >
                <span>ثبت</span>
                <Send className="w-3.5 h-3.5 transform rotate-180" />
              </button>
            </div>

            <div className="flex flex-wrap items-center justify-between gap-2 text-xs">
              {/* Type Select */}
              <div className="flex items-center gap-1 bg-slate-950/60 p-1 rounded-xl border border-slate-800">
                <button
                  type="button"
                  onClick={() => setQuickType('task')}
                  className={`px-2.5 py-1 rounded-lg transition cursor-pointer ${
                    quickType === 'task' ? 'bg-cyan-500/30 text-cyan-300 font-bold border border-cyan-500/40' : 'text-slate-400'
                  }`}
                >
                  ✅ تسک
                </button>
                <button
                  type="button"
                  onClick={() => setQuickType('note')}
                  className={`px-2.5 py-1 rounded-lg transition cursor-pointer ${
                    quickType === 'note' ? 'bg-cyan-500/30 text-cyan-300 font-bold border border-cyan-500/40' : 'text-slate-400'
                  }`}
                >
                  📝 یادداشت
                </button>
                <button
                  type="button"
                  onClick={() => setQuickType('message')}
                  className={`px-2.5 py-1 rounded-lg transition cursor-pointer ${
                    quickType === 'message' ? 'bg-cyan-500/30 text-cyan-300 font-bold border border-cyan-500/40' : 'text-slate-400'
                  }`}
                >
                  💬 پیام / فکر
                </button>
              </div>

              {/* Target Topic Select */}
              <div className="flex items-center gap-1.5 text-slate-400">
                <span>مقصد:</span>
                <select
                  value={targetTopic}
                  onChange={(e) => setTargetTopic(e.target.value)}
                  className="bg-slate-900 border border-slate-700 rounded-xl px-2.5 py-1 text-slate-200 text-xs focus:outline-none focus:border-cyan-400 cursor-pointer"
                >
                  <option value="inbox">📥 صندوق ورودی (Inbox)</option>
                  {topics.filter(t => !t.isArchived).map(t => (
                    <option key={t.id} value={t.id}>
                      {t.icon} {t.name}
                    </option>
                  ))}
                </select>
              </div>
            </div>
          </form>
        </div>
      </div>

      {/* Overview Stat Badges */}
      <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
        <div className="p-4 rounded-2xl bg-slate-900 border border-slate-800 space-y-1">
          <span className="text-slate-400 text-xs">کل تسک‌های فعال</span>
          <div className="flex items-center justify-between">
            <span className="text-xl font-bold font-mono text-cyan-400">{pendingTasks.length}</span>
            <CheckSquare className="w-4 h-4 text-cyan-500/50" />
          </div>
        </div>

        <div className="p-4 rounded-2xl bg-slate-900 border border-slate-800 space-y-1">
          <span className="text-slate-400 text-xs">مهلت‌های گذشته (Overdue)</span>
          <div className="flex items-center justify-between">
            <span className="text-xl font-bold font-mono text-rose-400">{overdueTasks.length}</span>
            <AlertCircle className="w-4 h-4 text-rose-500/50" />
          </div>
        </div>

        <div className="p-4 rounded-2xl bg-slate-900 border border-slate-800 space-y-1">
          <span className="text-slate-400 text-xs">ددلاین‌های ۷ روز آینده</span>
          <div className="flex items-center justify-between">
            <span className="text-xl font-bold font-mono text-amber-400">{upcomingDeadlines.length}</span>
            <Clock className="w-4 h-4 text-amber-500/50" />
          </div>
        </div>

        <div className="p-4 rounded-2xl bg-slate-900 border border-slate-800 space-y-1">
          <span className="text-slate-400 text-xs">صندوق ورودی (Inbox)</span>
          <div className="flex items-center justify-between">
            <span className="text-xl font-bold font-mono text-indigo-400">{inboxEntries.length}</span>
            <Inbox className="w-4 h-4 text-indigo-500/50" />
          </div>
        </div>
      </div>

      {/* Two Column Layout: Overdue & Upcoming vs Topic Progress */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-5">
        
        {/* Left Column: Overdue and Urgent Deadlines */}
        <div className="p-5 rounded-3xl bg-slate-900 border border-slate-800 space-y-3">
          <div className="flex items-center justify-between">
            <h3 className="font-bold text-sm text-white flex items-center gap-2">
              <AlertCircle className="w-4 h-4 text-rose-400" />
              <span>کارهای نیازمند توجه فوری و ددلاین‌ها</span>
            </h3>
            <span className="text-xs text-slate-500">
              {overdueTasks.length + upcomingDeadlines.length} مورد
            </span>
          </div>

          <div className="space-y-2">
            {[...overdueTasks, ...upcomingDeadlines].slice(0, 5).map((task) => {
              const topic = topicMap.get(task.topicId);
              const isOver = task.deadline && new Date(task.deadline).getTime() < nowTime;

              return (
                <div
                  key={task.id}
                  className={`p-3 rounded-2xl border transition flex items-center justify-between gap-3 ${
                    isOver
                      ? 'bg-rose-950/20 border-rose-500/30'
                      : 'bg-slate-950/60 border-slate-800 hover:border-cyan-500/30'
                  }`}
                >
                  <div className="flex items-center gap-2.5 min-w-0">
                    <button
                      type="button"
                      onClick={() => onToggleTask(task.id)}
                      className="w-4 h-4 rounded border border-slate-500 hover:border-cyan-400 shrink-0 cursor-pointer"
                    />
                    <div className="min-w-0">
                      <h4 className="text-xs sm:text-sm font-bold text-white truncate">
                        {task.title || task.content}
                      </h4>
                      <div className="flex items-center gap-2 text-[10px] text-slate-400 mt-0.5">
                        {topic && (
                          <span className="text-cyan-400 font-semibold">{topic.name}</span>
                        )}
                        {task.deadline && (
                          <span className={isOver ? 'text-rose-400 font-bold' : 'text-slate-400'}>
                            {isOver ? 'مهلت گذشته: ' : 'موعد: '}
                            {new Date(task.deadline).toLocaleDateString('fa-IR')}
                          </span>
                        )}
                      </div>
                    </div>
                  </div>

                  {topic && (
                    <button
                      type="button"
                      onClick={() => onSelectTopic(topic.id)}
                      className="p-1 rounded-lg hover:bg-slate-800 text-slate-400 hover:text-cyan-300 transition cursor-pointer"
                    >
                      <ArrowUpRight className="w-4 h-4" />
                    </button>
                  )}
                </div>
              );
            })}
          </div>
        </div>

        {/* Right Column: Topics Progress Bars */}
        <div className="p-5 rounded-3xl bg-slate-900 border border-slate-800 space-y-3">
          <div className="flex items-center justify-between">
            <h3 className="font-bold text-sm text-white flex items-center gap-2">
              <Layers className="w-4 h-4 text-cyan-400" />
              <span>پیشرفت پروژه‌ها و موضوعات فعال</span>
            </h3>
            <span className="text-xs text-slate-500">
              {recentTopics.length} موضوع فعال
            </span>
          </div>

          <div className="space-y-3">
            {recentTopics.map((top) => {
              const topTasks = entries.filter((e) => e.topicId === top.id && e.type === 'task' && !e.isArchived);
              const topDone = topTasks.filter((t) => t.taskStatus === 'done');
              const percent = topTasks.length > 0 ? Math.round((topDone.length / topTasks.length) * 100) : 0;

              return (
                <div
                  key={top.id}
                  onClick={() => onSelectTopic(top.id)}
                  className="p-3 rounded-2xl bg-slate-950/60 border border-slate-800 hover:border-cyan-500/40 transition cursor-pointer space-y-2"
                >
                  <div className="flex items-center justify-between">
                    <div className="flex items-center gap-2">
                      <span className="text-base">{top.icon}</span>
                      <span className="text-xs sm:text-sm font-bold text-white">{top.name}</span>
                    </div>
                    <span className="text-xs font-mono font-bold text-cyan-400">
                      {topTasks.length > 0 ? `${percent}٪` : 'بدون تسک'}
                    </span>
                  </div>

                  {topTasks.length > 0 && (
                    <div className="space-y-1">
                      <div className="w-full h-1.5 rounded-full bg-slate-800 overflow-hidden">
                        <div
                          className="h-full rounded-full transition-all duration-500"
                          style={{
                            width: `${percent}%`,
                            backgroundColor: top.color || '#06b6d4'
                          }}
                        />
                      </div>
                      <div className="flex justify-between text-[10px] text-slate-500 font-mono">
                        <span>{topDone.length} انجام‌شده</span>
                        <span>{topTasks.length - topDone.length} باقی‌مانده</span>
                      </div>
                    </div>
                  )}
                </div>
              );
            })}
          </div>
        </div>

      </div>

    </div>
  );
};
