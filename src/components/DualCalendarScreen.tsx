import React, { useState } from 'react';
import {
  Calendar as CalendarIcon,
  ChevronRight,
  ChevronLeft,
  Clock,
  AlertCircle,
  Bell,
  CheckCircle2,
  CalendarDays,
  Sparkles,
  ArrowRight,
  Layers,
  Check,
  Plus
} from 'lucide-react';
import {
  DualDate,
  PERSIAN_MONTH_NAMES,
  PERSIAN_MONTH_SEASONS,
  PERSIAN_GREGORIAN_MONTH_EQUIVALENTS,
  PERSIAN_WEEKDAY_NAMES,
  getDualDateFromJalali,
  getDualDateFromGregorian,
  getJalaliMonthDays,
  toPersianDigits,
  jalaliToGregorian,
  gregorianToJalali
} from '../utils/dualCalendarUtils';
import { Topic, TopicEntry } from '../types';

interface DualCalendarScreenProps {
  topics?: Topic[];
  entries?: TopicEntry[];
  onSelectTopic?: (topicId: string) => void;
  onToggleTask?: (entryId: string) => void;
  onAddNewEventForDate?: (isoDate: string) => void;
}

export const DualCalendarScreen: React.FC<DualCalendarScreenProps> = ({
  topics = [],
  entries = [],
  onSelectTopic,
  onToggleTask,
  onAddNewEventForDate
}) => {
  // Current time: October 28, 2026 (7 Aban 1405)
  const todayDual = getDualDateFromGregorian(new Date());

  // Navigation State
  const [currentYear, setCurrentYear] = useState<number>(todayDual.jy);
  const [currentMonth, setCurrentMonth] = useState<number>(todayDual.jm); // 1..12
  const [selectedDay, setSelectedDay] = useState<number>(todayDual.jd);
  
  // View mode: 'month' (کل ماه) vs 'year' (کل سال - ۱۲ ماه)
  const [viewMode, setViewMode] = useState<'month' | 'year'>('month');

  // Primary calendar mode: 'persian' (Iran Solar default with corner Gregorian) vs 'gregorian' (Gregorian default with corner Persian)
  const [primaryMode, setPrimaryMode] = useState<'persian' | 'gregorian'>('persian');

  // Days in current Jalali month
  const totalDays = getJalaliMonthDays(currentYear, currentMonth);

  // First day of this Persian month (weekday index 0=Saturday, ..., 6=Friday)
  const firstDayDual = getDualDateFromJalali(currentYear, currentMonth, 1);
  const startWeekday = firstDayDual.weekdayIndex; // 0..6

  // Topic map for fast lookup
  const topicMap = new Map<string, Topic>(topics.map((t) => [t.id, t]));

  // Month Navigation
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

  const handleJumpToToday = () => {
    setCurrentYear(todayDual.jy);
    setCurrentMonth(todayDual.jm);
    setSelectedDay(todayDual.jd);
    setViewMode('month');
  };

  // Build days for month view
  const monthCells: {
    dayNumber: number;
    dual: DualDate;
    isCurrentMonth: boolean;
    isToday: boolean;
    isSelected: boolean;
    isFriday: boolean;
    isoDateString: string;
  }[] = [];

  // Empty leading cells
  for (let i = 0; i < startWeekday; i++) {
    // Previous month filler
    const prevM = currentMonth === 1 ? 12 : currentMonth - 1;
    const prevY = currentMonth === 1 ? currentYear - 1 : currentYear;
    const prevMonthTotal = getJalaliMonthDays(prevY, prevM);
    const dayNum = prevMonthTotal - (startWeekday - 1 - i);
    const dual = getDualDateFromJalali(prevY, prevM, dayNum);
    const isoDate = `${dual.gy}-${dual.gm.toString().padStart(2, '0')}-${dual.gd.toString().padStart(2, '0')}`;
    monthCells.push({
      dayNumber: dayNum,
      dual,
      isCurrentMonth: false,
      isToday: false,
      isSelected: false,
      isFriday: i === 6,
      isoDateString: isoDate
    });
  }

  // Current month cells
  for (let d = 1; d <= totalDays; d++) {
    const dual = getDualDateFromJalali(currentYear, currentMonth, d);
    const isToday = currentYear === todayDual.jy && currentMonth === todayDual.jm && d === todayDual.jd;
    const isSelected = d === selectedDay && viewMode === 'month';
    const isFriday = dual.weekdayIndex === 6;
    const isoDate = `${dual.gy}-${dual.gm.toString().padStart(2, '0')}-${dual.gd.toString().padStart(2, '0')}`;

    monthCells.push({
      dayNumber: d,
      dual,
      isCurrentMonth: true,
      isToday,
      isSelected,
      isFriday,
      isoDateString: isoDate
    });
  }

  // Filter entries for selected day
  const selectedDual = getDualDateFromJalali(currentYear, currentMonth, selectedDay);
  const selectedIsoPrefix = `${selectedDual.gy}-${selectedDual.gm.toString().padStart(2, '0')}-${selectedDual.gd.toString().padStart(2, '0')}`;

  const selectedDayEntries = entries.filter((e) => {
    if (e.isArchived) return false;
    const targetDate = e.eventStartTime || e.deadline || e.reminderTime || '';
    return targetDate.startsWith(selectedIsoPrefix);
  });

  // Helper to check if a day cell has entries
  const getEntriesForDate = (isoDate: string) => {
    return entries.filter((e) => {
      if (e.isArchived) return false;
      const d = e.eventStartTime || e.deadline || e.reminderTime || '';
      return d.startsWith(isoDate);
    });
  };

  return (
    <div className="space-y-5 animate-fadeIn font-['Vazirmatn',sans-serif] text-slate-100 max-w-6xl mx-auto">
      
      {/* Top Header Card */}
      <div className="p-4 sm:p-6 rounded-3xl bg-slate-900/90 border border-slate-800 shadow-xl flex flex-col md:flex-row items-start md:items-center justify-between gap-4">
        
        {/* Title & Info */}
        <div className="flex items-center gap-3">
          <div className="w-12 h-12 rounded-2xl bg-gradient-to-tr from-cyan-500 to-blue-600 flex items-center justify-center text-white shadow-lg shadow-cyan-500/25">
            <CalendarIcon className="w-6 h-6" />
          </div>
          <div>
            <div className="flex items-center gap-2">
              <h2 className="text-xl sm:text-2xl font-black text-white">
                تقویم هوشمند (ایران و میلادی)
              </h2>
              <span className="text-xs px-2 py-0.5 rounded-full bg-cyan-500/15 text-cyan-300 border border-cyan-500/30 font-bold">
                دوحالته
              </span>
            </div>
            <p className="text-xs text-slate-400 mt-0.5">
              نمایش همزمان تاریخ خورشیدی ایران و میلادی همراه با رویدادها، ددلاین‌ها و یادآورها
            </p>
          </div>
        </div>

        {/* Action Controls: View Switcher (Month vs Year) & Today Button */}
        <div className="flex flex-wrap items-center gap-2 text-xs">
          {/* Mode Switcher: Iran Solar vs Gregorian */}
          <div className="flex items-center bg-slate-950 p-1 rounded-xl border border-slate-800">
            <button
              onClick={() => setPrimaryMode('persian')}
              className={`px-3 py-1.5 rounded-lg font-bold transition cursor-pointer ${
                primaryMode === 'persian'
                  ? 'bg-cyan-500 text-slate-950 shadow-md'
                  : 'text-slate-400 hover:text-white'
              }`}
            >
              تقویم ایران (پیش‌فرض)
            </button>
            <button
              onClick={() => setPrimaryMode('gregorian')}
              className={`px-3 py-1.5 rounded-lg font-bold transition cursor-pointer ${
                primaryMode === 'gregorian'
                  ? 'bg-cyan-500 text-slate-950 shadow-md'
                  : 'text-slate-400 hover:text-white'
              }`}
            >
              تقویم میلادی
            </button>
          </div>

          {/* View Mode: Month vs Year */}
          <div className="flex items-center bg-slate-950 p-1 rounded-xl border border-slate-800">
            <button
              onClick={() => setViewMode('month')}
              className={`px-3 py-1.5 rounded-lg font-bold transition cursor-pointer ${
                viewMode === 'month'
                  ? 'bg-cyan-500 text-slate-950 shadow-md'
                  : 'text-slate-400 hover:text-white'
              }`}
            >
              کل ماه
            </button>
            <button
              onClick={() => setViewMode('year')}
              className={`px-3 py-1.5 rounded-lg font-bold transition cursor-pointer ${
                viewMode === 'year'
                  ? 'bg-cyan-500 text-slate-950 shadow-md'
                  : 'text-slate-400 hover:text-white'
              }`}
            >
              کل سال (۱۲ ماه)
            </button>
          </div>

          {/* Jump to Today */}
          <button
            onClick={handleJumpToToday}
            className="px-3.5 py-1.5 rounded-xl bg-slate-800 hover:bg-slate-700 text-cyan-300 font-bold border border-slate-700 transition cursor-pointer"
          >
            برو به امروز
          </button>
        </div>

      </div>

      {/* ========================================================================= */}
      {/* VIEW MODE 1: FULL MONTH VIEW (کل ماه) */}
      {/* ========================================================================= */}
      {viewMode === 'month' && (
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-5">
          
          {/* Main Month Grid (2 Columns on large screens) */}
          <div className="lg:col-span-2 p-4 sm:p-6 rounded-3xl bg-slate-900/90 border border-slate-800 shadow-xl space-y-4">
            
            {/* Month & Year Navigation Bar */}
            <div className="flex items-center justify-between pb-3 border-b border-slate-800">
              
              <div className="flex items-center gap-2">
                <button
                  onClick={handleNextMonth}
                  className="p-2 rounded-xl bg-slate-950 hover:bg-slate-800 text-slate-300 hover:text-white border border-slate-800 transition cursor-pointer"
                  title="ماه بعد"
                >
                  <ChevronRight className="w-5 h-5" />
                </button>
                <button
                  onClick={handlePrevMonth}
                  className="p-2 rounded-xl bg-slate-950 hover:bg-slate-800 text-slate-300 hover:text-white border border-slate-800 transition cursor-pointer"
                  title="ماه قبل"
                >
                  <ChevronLeft className="w-5 h-5" />
                </button>
              </div>

              {/* Month & Year Title with Gregorian Equivalent */}
              <div className="text-center">
                <h3 className="text-lg sm:text-xl font-extrabold text-white flex items-center justify-center gap-2">
                  <span>{PERSIAN_MONTH_NAMES[currentMonth - 1]}</span>
                  <span className="font-mono text-cyan-400">{toPersianDigits(currentYear)}</span>
                  <span className="text-xs text-slate-400 font-normal">
                    ({PERSIAN_MONTH_SEASONS[currentMonth - 1]})
                  </span>
                </h3>
                <p className="text-xs text-slate-400 mt-0.5 font-mono">
                  {PERSIAN_GREGORIAN_MONTH_EQUIVALENTS[currentMonth - 1]} {firstDayDual.gy}
                </p>
              </div>

              {/* Year Selector */}
              <div className="flex items-center gap-1.5 text-xs text-slate-400">
                <button
                  onClick={() => setCurrentYear((y) => y - 1)}
                  className="px-2 py-1 rounded-lg bg-slate-950 hover:bg-slate-800 border border-slate-800 cursor-pointer"
                >
                  سال قبل
                </button>
                <button
                  onClick={() => setCurrentYear((y) => y + 1)}
                  className="px-2 py-1 rounded-lg bg-slate-950 hover:bg-slate-800 border border-slate-800 cursor-pointer"
                >
                  سال بعد
                </button>
              </div>

            </div>

            {/* Weekdays Header */}
            <div className="grid grid-cols-7 gap-1 text-center text-xs font-bold text-slate-400 pb-1">
              {PERSIAN_WEEKDAY_NAMES.map((w, idx) => (
                <div
                  key={w}
                  className={`py-1.5 rounded-lg ${
                    idx === 6 ? 'text-rose-400 bg-rose-500/10' : 'bg-slate-950/40'
                  }`}
                >
                  <span>{w}</span>
                </div>
              ))}
            </div>

            {/* Days Matrix */}
            <div className="grid grid-cols-7 gap-1.5 sm:gap-2">
              {monthCells.map((cell, idx) => {
                const cellEntries = getEntriesForDate(cell.isoDateString);
                const hasEvents = cellEntries.some((e) => e.type === 'event');
                const hasDeadlines = cellEntries.some((e) => e.type === 'task' && e.deadline);
                const hasReminders = cellEntries.some((e) => e.type === 'reminder');
                const hasTasks = cellEntries.some((e) => e.type === 'task' && !e.deadline);

                // Prominent vs Corner numbers based on primaryMode
                const primaryNumber = primaryMode === 'persian' ? toPersianDigits(cell.dual.jd) : cell.dual.gd;
                const cornerNumber = primaryMode === 'persian' ? cell.dual.gd : toPersianDigits(cell.dual.jd);

                return (
                  <div
                    key={idx}
                    onClick={() => {
                      if (cell.isCurrentMonth) {
                        setSelectedDay(cell.dayNumber);
                      } else {
                        // Clicked previous or next month filler
                        setCurrentMonth(cell.dual.jm);
                        setCurrentYear(cell.dual.jy);
                        setSelectedDay(cell.dual.jd);
                      }
                    }}
                    className={`relative p-2 sm:p-2.5 rounded-2xl min-h-[64px] sm:min-h-[76px] flex flex-col justify-between transition-all cursor-pointer border ${
                      cell.isSelected
                        ? 'bg-cyan-500/20 border-cyan-400 shadow-lg shadow-cyan-500/20 ring-1 ring-cyan-400'
                        : cell.isToday
                          ? 'bg-slate-800/90 border-cyan-500/60 font-bold'
                          : cell.isCurrentMonth
                            ? cell.isFriday
                              ? 'bg-slate-950/70 border-rose-900/30 hover:border-slate-700'
                              : 'bg-slate-950/50 border-slate-850 hover:border-slate-700 hover:bg-slate-800/40'
                            : 'bg-slate-950/20 border-transparent opacity-35'
                    }`}
                  >
                    {/* Corner Gregorian/Persian Number */}
                    <div className="flex items-center justify-between text-[10px] text-slate-500 font-mono">
                      <span className={cell.isFriday ? 'text-rose-400/80' : ''}>
                        {cornerNumber}
                      </span>
                      {cell.isToday && (
                        <span className="w-1.5 h-1.5 rounded-full bg-cyan-400 animate-pulse" />
                      )}
                    </div>

                    {/* Primary Number */}
                    <div className="text-center my-0.5">
                      <span
                        className={`text-sm sm:text-base font-extrabold ${
                          cell.isSelected
                            ? 'text-cyan-300'
                            : cell.isToday
                              ? 'text-white'
                              : cell.isFriday
                                ? 'text-rose-300'
                                : 'text-slate-200'
                        }`}
                      >
                        {primaryNumber}
                      </span>
                    </div>

                    {/* Entry Dot Indicators */}
                    <div className="flex items-center justify-center gap-1 min-h-[6px]">
                      {hasEvents && <span className="w-1.5 h-1.5 rounded-full bg-blue-400 shadow-sm" title="رویداد" />}
                      {hasDeadlines && <span className="w-1.5 h-1.5 rounded-full bg-rose-400 shadow-sm" title="ددلاین" />}
                      {hasReminders && <span className="w-1.5 h-1.5 rounded-full bg-amber-400 shadow-sm" title="یادآور" />}
                      {hasTasks && <span className="w-1.5 h-1.5 rounded-full bg-cyan-400 shadow-sm" title="تسک" />}
                    </div>

                  </div>
                );
              })}
            </div>

            {/* Calendar Legend */}
            <div className="pt-3 border-t border-slate-800 flex flex-wrap items-center justify-between gap-2 text-[11px] text-slate-400">
              <div className="flex items-center gap-3">
                <span className="flex items-center gap-1.5">
                  <span className="w-2 h-2 rounded-full bg-blue-400" />
                  <span>رویداد زمان‌دار</span>
                </span>
                <span className="flex items-center gap-1.5">
                  <span className="w-2 h-2 rounded-full bg-rose-400" />
                  <span>ددلاین و مهلت</span>
                </span>
                <span className="flex items-center gap-1.5">
                  <span className="w-2 h-2 rounded-full bg-amber-400" />
                  <span>یادآور</span>
                </span>
                <span className="flex items-center gap-1.5">
                  <span className="w-2 h-2 rounded-full bg-cyan-400" />
                  <span>تسک‌های روز</span>
                </span>
              </div>
              <span className="text-[10px] text-slate-500 font-mono">
                امروز: {todayDual.persianWeekdayName} {toPersianDigits(todayDual.jd)} {todayDual.persianMonthName} {toPersianDigits(todayDual.jy)}
              </span>
            </div>

          </div>

          {/* Day Details Drawer / Column (1 Column) */}
          <div className="p-4 sm:p-6 rounded-3xl bg-slate-900/90 border border-slate-800 shadow-xl flex flex-col justify-between space-y-4">
            
            <div className="space-y-4">
              {/* Selected Day Header */}
              <div className="pb-3 border-b border-slate-800 space-y-1">
                <span className="text-[11px] text-cyan-400 font-bold uppercase tracking-wider">
                  برنامه و دستور کار روز انتخاب‌شده
                </span>
                <h3 className="text-lg font-black text-white flex items-center gap-2">
                  <span>{selectedDual.persianWeekdayName}</span>
                  <span className="text-cyan-400">{toPersianDigits(selectedDual.jd)}</span>
                  <span>{selectedDual.persianMonthName}</span>
                  <span>{toPersianDigits(selectedDual.jy)}</span>
                </h3>
                <p className="text-xs text-slate-400 font-mono">
                  {selectedDual.gregorianWeekdayName}, {selectedDual.gregorianMonthName} {selectedDual.gd}, {selectedDual.gy}
                </p>
              </div>

              {/* Items List */}
              <div className="space-y-2.5 max-h-[380px] overflow-y-auto scrollbar-thin">
                {selectedDayEntries.length === 0 ? (
                  <div className="p-8 text-center rounded-2xl bg-slate-950/60 border border-slate-850 text-slate-400 text-xs space-y-2">
                    <CalendarDays className="w-8 h-8 text-slate-600 mx-auto" />
                    <p className="font-bold text-slate-300">هیچ رویداد یا ددلاینی برای این روز ثبت نشده</p>
                    <p className="text-[11px] text-slate-500">
                      می‌توانید با دکمه زیر یک تسک یا رویداد جدید به این تاریخ اختصاص دهید.
                    </p>
                  </div>
                ) : (
                  selectedDayEntries.map((item) => {
                    const topic = topicMap.get(item.topicId);
                    const isDone = item.taskStatus === 'done';

                    return (
                      <div
                        key={item.id}
                        className={`p-3 rounded-2xl border transition-all ${
                          isDone
                            ? 'bg-slate-950/30 border-slate-800/60 opacity-60'
                            : 'bg-slate-950/70 border-slate-800 hover:border-cyan-500/30'
                        }`}
                      >
                        <div className="flex items-start justify-between gap-2">
                          <div className="flex items-start gap-2 min-w-0">
                            {item.type === 'task' ? (
                              <button
                                type="button"
                                onClick={() => onToggleTask && onToggleTask(item.id)}
                                className="mt-0.5 text-cyan-400 cursor-pointer shrink-0"
                              >
                                {isDone ? (
                                  <CheckCircle2 className="w-4 h-4 text-emerald-400 fill-emerald-500/20" />
                                ) : (
                                  <div className="w-4 h-4 rounded border border-slate-500 hover:border-cyan-400" />
                                )}
                              </button>
                            ) : item.type === 'event' ? (
                              <Clock className="w-4 h-4 text-blue-400 shrink-0 mt-0.5" />
                            ) : (
                              <Bell className="w-4 h-4 text-amber-400 shrink-0 mt-0.5" />
                            )}

                            <div className="min-w-0 flex-1">
                              <h5 className={`text-xs font-bold text-white truncate ${isDone ? 'line-through text-slate-400' : ''}`}>
                                {item.title || item.content}
                              </h5>
                              <div className="flex items-center gap-2 text-[10px] text-slate-400 mt-1">
                                {topic && (
                                  <span className="text-cyan-400 font-semibold">{topic.name}</span>
                                )}
                                {item.eventStartTime && (
                                  <span className="font-mono text-blue-300">
                                    ساعت {item.eventStartTime.slice(11, 16)}
                                  </span>
                                )}
                                {item.deadline && (
                                  <span className="font-mono text-rose-300">
                                    موعد: {item.deadline.slice(11, 16)}
                                  </span>
                                )}
                              </div>
                            </div>
                          </div>
                        </div>
                      </div>
                    );
                  })
                )}
              </div>
            </div>

            {/* Quick Add Button for Selected Date */}
            <button
              onClick={() => {
                if (onAddNewEventForDate) {
                  onAddNewEventForDate(selectedIsoPrefix);
                } else if (onSelectTopic) {
                  onSelectTopic('top-daily');
                }
              }}
              className="w-full py-2.5 rounded-2xl bg-cyan-500 hover:bg-cyan-400 text-slate-950 font-bold text-xs flex items-center justify-center gap-2 transition shadow-lg shadow-cyan-500/20 cursor-pointer"
            >
              <Plus className="w-4 h-4" />
              <span>افزودن رویداد / تسک برای این تاریخ</span>
            </button>

          </div>

        </div>
      )}

      {/* ========================================================================= */}
      {/* VIEW MODE 2: FULL YEAR VIEW (کل سال - ۱۲ ماه) */}
      {/* ========================================================================= */}
      {viewMode === 'year' && (
        <div className="p-5 sm:p-6 rounded-3xl bg-slate-900/90 border border-slate-800 shadow-xl space-y-6">
          
          {/* Year Header & Controls */}
          <div className="flex items-center justify-between pb-4 border-b border-slate-800">
            <div>
              <h3 className="text-xl sm:text-2xl font-black text-white flex items-center gap-2">
                <span>تقویم سال</span>
                <span className="font-mono text-cyan-400">{toPersianDigits(currentYear)}</span>
                <span className="text-sm font-normal text-slate-400">هجری شمسی</span>
              </h3>
              <p className="text-xs text-slate-400 mt-0.5">
                مشاهده ۱۲ ماه سال با امکان کلیک روی هر ماه جهت ورود به نمای روزانه
              </p>
            </div>

            <div className="flex items-center gap-2">
              <button
                onClick={() => setCurrentYear((y) => y - 1)}
                className="px-3 py-1.5 rounded-xl bg-slate-950 hover:bg-slate-800 text-slate-300 border border-slate-800 text-xs font-bold cursor-pointer"
              >
                سال قبل ({toPersianDigits(currentYear - 1)})
              </button>
              <button
                onClick={() => setCurrentYear((y) => y + 1)}
                className="px-3 py-1.5 rounded-xl bg-slate-950 hover:bg-slate-800 text-slate-300 border border-slate-800 text-xs font-bold cursor-pointer"
              >
                سال بعد ({toPersianDigits(currentYear + 1)})
              </button>
            </div>
          </div>

          {/* 12 Months Responsive Grid (4 columns desktop, 3 tablet, 1-2 mobile) */}
          <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-4">
            {PERSIAN_MONTH_NAMES.map((mName, mIdx) => {
              const monthNum = mIdx + 1;
              const daysInM = getJalaliMonthDays(currentYear, monthNum);
              const firstDayM = getDualDateFromJalali(currentYear, monthNum, 1);
              const startW = firstDayM.weekdayIndex;
              const isCurrentSelected = currentMonth === monthNum;
              const isTodayMonth = currentYear === todayDual.jy && monthNum === todayDual.jm;

              return (
                <div
                  key={mName}
                  onClick={() => {
                    setCurrentMonth(monthNum);
                    setViewMode('month');
                  }}
                  className={`p-3.5 rounded-2xl border transition-all cursor-pointer space-y-2.5 ${
                    isTodayMonth
                      ? 'bg-slate-950/80 border-cyan-500/60 shadow-lg shadow-cyan-500/10'
                      : isCurrentSelected
                        ? 'bg-slate-950/80 border-cyan-500/40'
                        : 'bg-slate-950/40 border-slate-850 hover:border-slate-700 hover:bg-slate-800/40'
                  }`}
                >
                  <div className="flex items-center justify-between pb-1.5 border-b border-slate-850">
                    <div className="flex items-center gap-1.5">
                      <span className="font-extrabold text-sm text-white">{mName}</span>
                      {isTodayMonth && (
                        <span className="text-[9px] px-1.5 py-0.2 rounded bg-cyan-500/20 text-cyan-300 font-bold border border-cyan-500/30">
                          ماه جاری
                        </span>
                      )}
                    </div>
                    <span className="text-[10px] text-slate-400 font-mono">
                      {daysInM} روز
                    </span>
                  </div>

                  {/* Mini Weekday Headers */}
                  <div className="grid grid-cols-7 gap-0.5 text-center text-[9px] text-slate-500 font-bold">
                    {['ش', 'ی', 'د', 'س', 'چ', 'پ', 'ج'].map((w, i) => (
                      <span key={i} className={i === 6 ? 'text-rose-400/80' : ''}>
                        {w}
                      </span>
                    ))}
                  </div>

                  {/* Mini Days Grid */}
                  <div className="grid grid-cols-7 gap-0.5 text-center text-[10px]">
                    {Array.from({ length: startW }).map((_, i) => (
                      <span key={`empty-${i}`} className="p-0.5 opacity-0">.</span>
                    ))}
                    {Array.from({ length: daysInM }).map((_, i) => {
                      const dNum = i + 1;
                      const isToday = isTodayMonth && dNum === todayDual.jd;
                      return (
                        <span
                          key={dNum}
                          className={`p-0.5 rounded font-mono ${
                            isToday
                              ? 'bg-cyan-500 text-slate-950 font-bold'
                              : 'text-slate-300 hover:text-cyan-300'
                          }`}
                        >
                          {toPersianDigits(dNum)}
                        </span>
                      );
                    })}
                  </div>

                  <div className="text-[10px] text-slate-400 text-center font-mono pt-1 border-t border-slate-850">
                    {PERSIAN_GREGORIAN_MONTH_EQUIVALENTS[mIdx]}
                  </div>

                </div>
              );
            })}
          </div>

        </div>
      )}

    </div>
  );
};
