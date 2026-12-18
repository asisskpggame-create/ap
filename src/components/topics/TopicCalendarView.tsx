import React, { useState } from 'react';
import {
  Calendar as CalendarIcon,
  Clock,
  AlertCircle,
  Bell,
  ChevronRight,
  ChevronLeft,
  CheckCircle2,
  CalendarDays,
  Layers
} from 'lucide-react';
import { Topic, TopicEntry } from '../../types';
import {
  PERSIAN_MONTH_NAMES,
  PERSIAN_WEEKDAY_NAMES,
  PERSIAN_GREGORIAN_MONTH_EQUIVALENTS,
  getDualDateFromJalali,
  getDualDateFromGregorian,
  getJalaliMonthDays,
  toPersianDigits
} from '../../utils/dualCalendarUtils';

interface TopicCalendarViewProps {
  topics: Topic[];
  entries: TopicEntry[];
  onSelectTopic: (topicId: string) => void;
  onToggleTask?: (entryId: string) => void;
}

type CalendarMode = 'agenda' | 'month' | 'year';

export const TopicCalendarView: React.FC<TopicCalendarViewProps> = ({
  topics,
  entries,
  onSelectTopic,
  onToggleTask
}) => {
  const todayDual = getDualDateFromGregorian(new Date());

  const [mode, setMode] = useState<CalendarMode>('month');
  const [currentYear, setCurrentYear] = useState<number>(todayDual.jy);
  const [currentMonth, setCurrentMonth] = useState<number>(todayDual.jm);
  const [selectedDay, setSelectedDay] = useState<number>(todayDual.jd);

  const topicMap = new Map<string, Topic>(topics.map((t) => [t.id, t]));

  // Filter entries that have a date
  const datedEntries = entries.filter(
    (e) => !e.isArchived && (e.deadline || e.eventStartTime || e.reminderTime)
  );

  const sortedDatedEntries = [...datedEntries].sort((a, b) => {
    const timeA = a.eventStartTime || a.deadline || a.reminderTime || '';
    const timeB = b.eventStartTime || b.deadline || b.reminderTime || '';
    return timeA.localeCompare(timeB);
  });

  const totalDays = getJalaliMonthDays(currentYear, currentMonth);
  const firstDayDual = getDualDateFromJalali(currentYear, currentMonth, 1);
  const startWeekday = firstDayDual.weekdayIndex;

  const handlePrevMonth = () => {
    if (currentMonth === 1) {
      setCurrentMonth(12);
      setCurrentYear((y) => y - 1);
    } else {
      setCurrentMonth((m) => m - 1);
    }
  };

  const handleNextMonth = () => {
    if (currentMonth === 12) {
      setCurrentMonth(1);
      setCurrentYear((y) => y + 1);
    } else {
      setCurrentMonth((m) => m + 1);
    }
  };

  // Group entries by ISO date prefix (YYYY-MM-DD)
  const groupedByDate: Record<string, TopicEntry[]> = {};
  for (const entry of sortedDatedEntries) {
    const primaryDate = (entry.eventStartTime || entry.deadline || entry.reminderTime || '').split('T')[0];
    if (primaryDate) {
      if (!groupedByDate[primaryDate]) {
        groupedByDate[primaryDate] = [];
      }
      groupedByDate[primaryDate].push(entry);
    }
  }

  const sortedDates = Object.keys(groupedByDate).sort();

  return (
    <div className="space-y-4 font-['Vazirmatn',sans-serif] text-slate-100">
      
      {/* Calendar Controls & Modes */}
      <div className="p-3.5 rounded-2xl bg-slate-900 border border-slate-800 flex flex-wrap items-center justify-between gap-3 shadow-lg">
        <div className="flex items-center gap-2.5">
          <div className="p-2 rounded-xl bg-cyan-500/20 text-cyan-400">
            <CalendarIcon className="w-4 h-4" />
          </div>
          <div>
            <h3 className="font-bold text-sm text-white">تقویم هوشمند موضوعات (ایران و میلادی)</h3>
            <p className="text-[11px] text-slate-400">
              تقویم خورشیدی ایران همراه با تاریخ گوشه‌ای میلادی و تفکیک مهلت‌ها
            </p>
          </div>
        </div>

        {/* View Mode Switcher */}
        <div className="flex items-center gap-1 bg-slate-950 p-1 rounded-xl border border-slate-800 text-xs">
          <button
            onClick={() => setMode('month')}
            className={`px-3 py-1 rounded-lg font-bold transition cursor-pointer ${
              mode === 'month' ? 'bg-cyan-500 text-slate-950 shadow-md' : 'text-slate-400 hover:text-white'
            }`}
          >
            کل ماه
          </button>
          <button
            onClick={() => setMode('year')}
            className={`px-3 py-1 rounded-lg font-bold transition cursor-pointer ${
              mode === 'year' ? 'bg-cyan-500 text-slate-950 shadow-md' : 'text-slate-400 hover:text-white'
            }`}
          >
            کل سال (۱۲ ماه)
          </button>
          <button
            onClick={() => setMode('agenda')}
            className={`px-3 py-1 rounded-lg font-bold transition cursor-pointer ${
              mode === 'agenda' ? 'bg-cyan-500 text-slate-950 shadow-md' : 'text-slate-400 hover:text-white'
            }`}
          >
            دستور کار (Agenda)
          </button>
        </div>
      </div>

      {/* MONTH VIEW */}
      {mode === 'month' && (
        <div className="p-4 sm:p-5 rounded-2xl bg-slate-900 border border-slate-800 space-y-3">
          
          {/* Header Month / Year Navigation */}
          <div className="flex items-center justify-between pb-3 border-b border-slate-800">
            <div className="flex items-center gap-1.5">
              <button
                onClick={handleNextMonth}
                className="p-1.5 rounded-lg bg-slate-950 hover:bg-slate-800 text-slate-300 border border-slate-800 cursor-pointer"
              >
                <ChevronRight className="w-4 h-4" />
              </button>
              <button
                onClick={handlePrevMonth}
                className="p-1.5 rounded-lg bg-slate-950 hover:bg-slate-800 text-slate-300 border border-slate-800 cursor-pointer"
              >
                <ChevronLeft className="w-4 h-4" />
              </button>
            </div>

            <div className="text-center">
              <span className="font-extrabold text-base text-white">
                {PERSIAN_MONTH_NAMES[currentMonth - 1]} {toPersianDigits(currentYear)}
              </span>
              <span className="text-[11px] text-slate-400 block font-mono">
                {PERSIAN_GREGORIAN_MONTH_EQUIVALENTS[currentMonth - 1]}
              </span>
            </div>

            <button
              onClick={() => {
                setCurrentYear(todayDual.jy);
                setCurrentMonth(todayDual.jm);
                setSelectedDay(todayDual.jd);
              }}
              className="text-xs px-2.5 py-1 rounded-lg bg-slate-800 hover:bg-slate-700 text-cyan-300 font-bold border border-slate-700 cursor-pointer"
            >
              امروز
            </button>
          </div>

          {/* Weekday Labels */}
          <div className="grid grid-cols-7 gap-1 text-center text-xs font-bold text-slate-400">
            {PERSIAN_WEEKDAY_NAMES.map((w, idx) => (
              <span key={w} className={`py-1 rounded ${idx === 6 ? 'text-rose-400 bg-rose-500/10' : ''}`}>
                {w}
              </span>
            ))}
          </div>

          {/* Month Days Grid */}
          <div className="grid grid-cols-7 gap-1.5">
            {Array.from({ length: startWeekday }).map((_, i) => (
              <div key={`empty-${i}`} className="p-2 min-h-[52px] rounded-xl bg-slate-950/20 opacity-20" />
            ))}

            {Array.from({ length: totalDays }).map((_, i) => {
              const dNum = i + 1;
              const dual = getDualDateFromJalali(currentYear, currentMonth, dNum);
              const isoPrefix = `${dual.gy}-${dual.gm.toString().padStart(2, '0')}-${dual.gd.toString().padStart(2, '0')}`;
              const dayItems = groupedByDate[isoPrefix] || [];
              const isToday = currentYear === todayDual.jy && currentMonth === todayDual.jm && dNum === todayDual.jd;
              const isSelected = dNum === selectedDay;
              const isFriday = dual.weekdayIndex === 6;

              return (
                <div
                  key={dNum}
                  onClick={() => setSelectedDay(dNum)}
                  className={`p-1.5 sm:p-2 rounded-xl min-h-[58px] flex flex-col justify-between transition cursor-pointer border ${
                    isSelected
                      ? 'bg-cyan-500/20 border-cyan-400 ring-1 ring-cyan-400'
                      : isToday
                        ? 'bg-slate-800/90 border-cyan-500/60 font-bold'
                        : isFriday
                          ? 'bg-slate-950/70 border-rose-900/30 hover:border-slate-700'
                          : 'bg-slate-950/50 border-slate-850 hover:border-slate-700'
                  }`}
                >
                  <div className="flex items-center justify-between text-[10px] text-slate-500 font-mono">
                    <span className={isFriday ? 'text-rose-400/80' : ''}>{dual.gd}</span>
                    {isToday && <span className="w-1.5 h-1.5 rounded-full bg-cyan-400 animate-pulse" />}
                  </div>

                  <div className="text-center font-extrabold text-sm text-slate-200">
                    {toPersianDigits(dNum)}
                  </div>

                  <div className="flex items-center justify-center gap-0.5 min-h-[4px]">
                    {dayItems.length > 0 && (
                      <span className="w-1.5 h-1.5 rounded-full bg-cyan-400" />
                    )}
                  </div>
                </div>
              );
            })}
          </div>

        </div>
      )}

      {/* YEAR VIEW */}
      {mode === 'year' && (
        <div className="p-4 sm:p-5 rounded-2xl bg-slate-900 border border-slate-800 space-y-4">
          <div className="flex items-center justify-between pb-2 border-b border-slate-800">
            <span className="font-bold text-sm text-white">سال {toPersianDigits(currentYear)} هجری شمسی</span>
            <div className="flex items-center gap-2">
              <button
                onClick={() => setCurrentYear((y) => y - 1)}
                className="px-2 py-1 rounded-lg bg-slate-950 border border-slate-800 text-xs"
              >
                سال قبل
              </button>
              <button
                onClick={() => setCurrentYear((y) => y + 1)}
                className="px-2 py-1 rounded-lg bg-slate-950 border border-slate-800 text-xs"
              >
                سال بعد
              </button>
            </div>
          </div>

          <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 gap-3">
            {PERSIAN_MONTH_NAMES.map((mName, mIdx) => {
              const mNum = mIdx + 1;
              const isTodayMonth = currentYear === todayDual.jy && mNum === todayDual.jm;
              return (
                <div
                  key={mName}
                  onClick={() => {
                    setCurrentMonth(mNum);
                    setMode('month');
                  }}
                  className={`p-3 rounded-xl border transition cursor-pointer text-center space-y-1 ${
                    isTodayMonth
                      ? 'bg-cyan-500/20 border-cyan-400'
                      : 'bg-slate-950/50 border-slate-800 hover:border-slate-700'
                  }`}
                >
                  <span className="font-bold text-xs text-white block">{mName}</span>
                  <span className="text-[10px] text-slate-500 font-mono block">
                    {PERSIAN_GREGORIAN_MONTH_EQUIVALENTS[mIdx]}
                  </span>
                </div>
              );
            })}
          </div>
        </div>
      )}

      {/* AGENDA VIEW */}
      {mode === 'agenda' && (
        <div className="space-y-3">
          {sortedDates.length === 0 ? (
            <div className="p-8 text-center rounded-2xl bg-slate-900/50 border border-slate-800 text-slate-400 text-xs">
              هیچ رویدادی ثبت نشده است.
            </div>
          ) : (
            sortedDates.map((dateKey) => {
              const dayEntries = groupedByDate[dateKey] || [];
              return (
                <div key={dateKey} className="space-y-1.5">
                  <div className="text-xs font-bold text-cyan-300 px-1 font-mono">
                    {dateKey}
                  </div>
                  {dayEntries.map((e) => (
                    <div
                      key={e.id}
                      className="p-3 rounded-xl bg-slate-900 border border-slate-800 flex items-center justify-between text-xs"
                    >
                      <div className="flex items-center gap-2">
                        {e.type === 'task' ? (
                          <button
                            onClick={() => onToggleTask && onToggleTask(e.id)}
                            className="text-cyan-400"
                          >
                            {e.taskStatus === 'done' ? (
                              <CheckCircle2 className="w-4 h-4 text-emerald-400" />
                            ) : (
                              <div className="w-3.5 h-3.5 rounded border border-slate-500" />
                            )}
                          </button>
                        ) : (
                          <Clock className="w-3.5 h-3.5 text-blue-400" />
                        )}
                        <span className={e.taskStatus === 'done' ? 'line-through text-slate-500' : 'text-slate-200'}>
                          {e.title || e.content}
                        </span>
                      </div>
                      <span className="text-[10px] text-slate-500 font-mono">
                        {(e.eventStartTime || e.deadline || e.reminderTime || '').slice(11, 16)}
                      </span>
                    </div>
                  ))}
                </div>
              );
            })
          )}
        </div>
      )}

    </div>
  );
};
