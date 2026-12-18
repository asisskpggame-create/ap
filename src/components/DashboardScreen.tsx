import React from 'react';
import { 
  Sparkles, 
  CheckCircle2, 
  Wallet, 
  HeartPulse, 
  TrendingUp, 
  Mic, 
  Plus,
  ArrowUpRight,
  Flame,
  Calendar,
  Hash,
  Edit2
} from 'lucide-react';
import { TaskItem, HabitItem, ExpenseItem, HealthLog } from '../types';
import { formatToman } from '../utils/persianUtils';
import { toPersianDigits } from '../utils/dualCalendarUtils';

interface DashboardScreenProps {
  userName: string;
  onEditUserName: () => void;
  tasks: TaskItem[];
  habits: HabitItem[];
  expenses: ExpenseItem[];
  healthLog: HealthLog;
  onOpenVoiceModal: () => void;
  onNavigate: (tab: any) => void;
  onToggleTask: (id: string) => void;
  onToggleHabit: (id: string) => void;
}

export const DashboardScreen: React.FC<DashboardScreenProps> = ({
  userName,
  onEditUserName,
  tasks,
  habits,
  expenses,
  healthLog,
  onOpenVoiceModal,
  onNavigate,
  onToggleTask,
  onToggleHabit
}) => {
  const pendingTasks = tasks.filter(t => !t.completed);
  const totalExpenses = expenses.reduce((acc, curr) => acc + curr.amount, 0);

  return (
    <div className="space-y-6 animate-fadeIn font-['Vazirmatn',sans-serif]">
      {/* Top Greeting & Quick Actions Banner */}
      <div className="glass-card rounded-3xl p-6 relative overflow-hidden bg-gradient-to-l from-slate-900 via-slate-900/90 to-cyan-950/40 border border-cyan-500/20">
        <div className="absolute top-0 left-0 w-64 h-64 bg-cyan-500/10 rounded-full blur-3xl pointer-events-none" />
        <div className="relative z-10 flex flex-col md:flex-row items-start md:items-center justify-between gap-6">
          <div className="space-y-2">
            <div className="inline-flex items-center space-x-2 space-x-reverse px-3 py-1 rounded-full bg-cyan-500/10 border border-cyan-500/20 text-cyan-400 text-xs font-medium">
              <Sparkles className="w-3.5 h-3.5 animate-spin" />
              <span>دستیار هوشمند زندگی فعال است</span>
              <span className="font-mono bg-cyan-500/20 text-cyan-200 px-1.5 py-0.5 rounded text-[10px] border border-cyan-500/30">v1.5.0R</span>
            </div>
            
            <div className="flex items-center gap-2 flex-wrap">
              <h2 className="text-2xl md:text-3xl font-extrabold text-slate-100 tracking-tight">
                روز بخیر، {userName || 'کاربر گرامی'}
              </h2>
              <button
                onClick={onEditUserName}
                className="p-1.5 rounded-xl hover:bg-slate-800 text-slate-400 hover:text-cyan-300 transition cursor-pointer"
                title="تغییر نام کاربر"
              >
                <Edit2 className="w-4 h-4" />
              </button>
            </div>

            <div className="text-sm md:text-base font-black text-cyan-400 tracking-wide">
              برنده‌ها تنهان
            </div>

            <p className="text-xs text-slate-400 max-w-xl">
              امروز چهارشنبه ۵ آبان ۱۴۰۵ — تمام حساب‌ها، وظایف و اهداف شما منظم و هماهنگ هستند.
            </p>
          </div>

          <div className="flex flex-wrap items-center gap-3">
            <button
              onClick={() => onNavigate('topics')}
              className="flex items-center space-x-2 space-x-reverse px-4 py-3 rounded-2xl bg-gradient-to-r from-blue-600 to-indigo-600 text-white font-medium text-sm shadow-lg shadow-indigo-500/25 hover:shadow-indigo-500/40 hover:scale-[1.02] transition cursor-pointer"
            >
              <Hash className="w-4 h-4" />
              <span>موضوعات و کارها (Topics)</span>
            </button>
            <button
              onClick={() => onNavigate('calendar')}
              className="flex items-center space-x-2 space-x-reverse px-4 py-3 rounded-2xl bg-slate-800/80 border border-slate-700/60 text-slate-200 text-sm font-medium hover:bg-slate-800 hover:border-cyan-500/40 transition cursor-pointer"
            >
              <Calendar className="w-4 h-4 text-cyan-400" />
              <span>تقویم دوحالته</span>
            </button>
            <button
              onClick={onOpenVoiceModal}
              className="flex items-center space-x-2 space-x-reverse px-4 py-3 rounded-2xl bg-gradient-to-r from-cyan-500 to-blue-600 text-white font-medium text-sm shadow-lg shadow-cyan-500/25 hover:shadow-cyan-500/40 hover:scale-[1.02] transition cursor-pointer"
            >
              <Mic className="w-4 h-4" />
              <span>ضبط ویس / اسکن پیامک</span>
            </button>
          </div>
        </div>
      </div>

      {/* Metrics Grid */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        {/* Card 1: Tasks & Topics */}
        <div 
          onClick={() => onNavigate('topics')}
          className="glass-card glass-card-hover rounded-2xl p-5 cursor-pointer"
        >
          <div className="flex items-center justify-between">
            <span className="text-xs text-slate-400 font-medium">وظایف باقیمانده</span>
            <div className="w-8 h-8 rounded-xl bg-cyan-500/10 text-cyan-400 flex items-center justify-center">
              <CheckCircle2 className="w-4 h-4" />
            </div>
          </div>
          <div className="mt-4">
            <div className="text-2xl font-bold text-slate-100">{toPersianDigits(pendingTasks.length)} از {toPersianDigits(tasks.length)}</div>
            <p className="text-xs text-cyan-400 mt-1 flex items-center">
              <span>مشاهده کارگاه‌ها و تسک‌ها</span>
              <ArrowUpRight className="w-3 h-3 mr-1" />
            </p>
          </div>
        </div>

        {/* Card 2: Expenses */}
        <div 
          onClick={() => onNavigate('expenses')}
          className="glass-card glass-card-hover rounded-2xl p-5 cursor-pointer"
        >
          <div className="flex items-center justify-between">
            <span className="text-xs text-slate-400 font-medium">مجموع هزینه‌های ماه</span>
            <div className="w-8 h-8 rounded-xl bg-amber-500/10 text-amber-400 flex items-center justify-center">
              <Wallet className="w-4 h-4" />
            </div>
          </div>
          <div className="mt-4">
            <div className="text-xl font-bold text-slate-100">{formatToman(totalExpenses)}</div>
            <p className="text-xs text-amber-400 mt-1 flex items-center">
              <span>اسکن هوشمند پیامک بانکی</span>
              <ArrowUpRight className="w-3 h-3 mr-1" />
            </p>
          </div>
        </div>

        {/* Card 3: Habits */}
        <div 
          onClick={() => onNavigate('topics')}
          className="glass-card glass-card-hover rounded-2xl p-5 cursor-pointer"
        >
          <div className="flex items-center justify-between">
            <span className="text-xs text-slate-400 font-medium">زنجیره عادت‌ها</span>
            <div className="w-8 h-8 rounded-xl bg-rose-500/10 text-rose-400 flex items-center justify-center">
              <Flame className="w-4 h-4" />
            </div>
          </div>
          <div className="mt-4">
            <div className="text-2xl font-bold text-slate-100">🔥 ۷ روز</div>
            <p className="text-xs text-rose-400 mt-1">عادت‌های فعال در بخش موضوعات</p>
          </div>
        </div>

        {/* Card 4: Health */}
        <div 
          onClick={() => onNavigate('health')}
          className="glass-card glass-card-hover rounded-2xl p-5 cursor-pointer"
        >
          <div className="flex items-center justify-between">
            <span className="text-xs text-slate-400 font-medium">وضعیت خواب و سلامت</span>
            <div className="w-8 h-8 rounded-xl bg-emerald-500/10 text-emerald-400 flex items-center justify-center">
              <HeartPulse className="w-4 h-4" />
            </div>
          </div>
          <div className="mt-4">
            <div className="text-2xl font-bold text-slate-100">{toPersianDigits(healthLog.sleepHours)} ساعت</div>
            <p className="text-xs text-emerald-400 mt-1">کیفیت خواب: {healthLog.sleepQuality}</p>
          </div>
        </div>
      </div>

      {/* Two Column Section: Tasks & Habits vs Quick Calendar */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Tasks Quick View */}
        <div className="glass-card rounded-2xl p-6 lg:col-span-2 space-y-4">
          <div className="flex items-center justify-between">
            <div className="flex items-center space-x-2 space-x-reverse">
              <CheckCircle2 className="w-5 h-5 text-cyan-400" />
              <h3 className="font-bold text-slate-100 text-base">وظایف مهم امروز</h3>
            </div>
            <button 
              onClick={() => onNavigate('topics')}
              className="text-xs text-cyan-400 hover:underline cursor-pointer"
            >
              مشاهده در برنامه‌ریز موضوعی
            </button>
          </div>

          <div className="space-y-3">
            {tasks.slice(0, 4).map(task => (
              <div 
                key={task.id} 
                className={`p-3.5 rounded-xl border transition flex items-center justify-between ${
                  task.completed ? 'bg-slate-900/30 border-slate-800/60 opacity-60' : 'bg-slate-900/70 border-slate-800'
                }`}
              >
                <div className="flex items-center space-x-3 space-x-reverse">
                  <input 
                    type="checkbox"
                    checked={task.completed}
                    onChange={() => onToggleTask(task.id)}
                    className="w-5 h-5 rounded border-slate-700 text-cyan-500 focus:ring-cyan-500 bg-slate-900 cursor-pointer"
                  />
                  <div>
                    <h4 className={`text-sm font-medium ${task.completed ? 'line-through text-slate-500' : 'text-slate-200'}`}>
                      {task.title}
                    </h4>
                    <span className="text-[10px] text-slate-400">{task.category} • سررسید: {task.dueDate}</span>
                  </div>
                </div>
                <span className={`text-[10px] px-2.5 py-1 rounded-full font-medium ${
                  task.priority === 'urgent' ? 'bg-rose-500/20 text-rose-400' :
                  task.priority === 'high' ? 'bg-amber-500/20 text-amber-400' : 'bg-slate-800 text-slate-300'
                }`}>
                  {task.priority === 'urgent' ? 'فوری' : task.priority === 'high' ? 'بالا' : 'متوسط'}
                </span>
              </div>
            ))}
          </div>
        </div>

        {/* Quick Dual-Calendar Card */}
        <div className="space-y-6">
          <div 
            onClick={() => onNavigate('calendar')}
            className="glass-card rounded-2xl p-6 space-y-4 cursor-pointer hover:border-cyan-500/40 transition"
          >
            <div className="flex items-center justify-between text-cyan-400">
              <div className="flex items-center space-x-2 space-x-reverse">
                <Calendar className="w-5 h-5" />
                <h3 className="font-bold text-slate-100 text-base">تقویم هوشمند (ایران و میلادی)</h3>
              </div>
              <ArrowUpRight className="w-4 h-4 text-cyan-400" />
            </div>
            
            <div className="bg-slate-900/80 rounded-xl p-4 border border-slate-800 text-center space-y-2">
              <div className="flex items-center justify-between text-xs text-slate-300 font-bold">
                <span>آبان ۱۴۰۵ (شمسی)</span>
                <span className="text-[10px] text-slate-500 font-mono">October / November 2026</span>
              </div>
              <div className="grid grid-cols-7 gap-1.5 pt-2">
                {['ش', 'ی', 'د', 'س', 'چ', 'پ', 'ج'].map((d, i) => (
                  <span key={i} className={`text-[10px] font-bold ${i === 6 ? 'text-rose-400' : 'text-slate-500'}`}>{d}</span>
                ))}
                {Array.from({ length: 14 }).map((_, i) => (
                  <div 
                    key={i} 
                    className={`h-7 rounded-lg text-[10px] flex flex-col items-center justify-center font-bold ${
                      i === 4 ? 'bg-cyan-500 text-slate-950 font-bold shadow-md shadow-cyan-500/30' :
                      i % 3 === 0 ? 'bg-cyan-500/20 text-cyan-300 border border-cyan-500/30' : 'bg-slate-800/60 text-slate-400'
                    }`}
                  >
                    <span>{toPersianDigits(i + 1)}</span>
                  </div>
                ))}
              </div>
              <p className="text-[11px] text-cyan-400 pt-2 hover:underline">
                مشاهده تقویم کامل ماه، سال و ددلاین‌ها ←
              </p>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};
