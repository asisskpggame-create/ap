import React from 'react';
import { 
  HeartPulse, 
  Droplets, 
  Moon, 
  Activity, 
  Flame, 
  Plus, 
  Minus, 
  Smile, 
  TrendingUp, 
  Clock 
} from 'lucide-react';
import { HealthLog } from '../types';
import { toPersianDigits } from '../utils/dualCalendarUtils';

interface HealthScreenProps {
  healthLog: HealthLog;
  onUpdateHealth: (log: Partial<HealthLog>) => void;
}

export const HealthScreen: React.FC<HealthScreenProps> = ({
  healthLog,
  onUpdateHealth,
}) => {
  const handleWaterChange = (delta: number) => {
    const newVal = Math.max(0, (healthLog.waterGlasses || 0) + delta);
    onUpdateHealth({ waterGlasses: newVal });
  };

  const handleSleepChange = (delta: number) => {
    const newVal = Math.max(0, Math.min(16, (healthLog.sleepHours || 0) + delta));
    onUpdateHealth({ sleepHours: newVal });
  };

  const handleExerciseChange = (delta: number) => {
    const newVal = Math.max(0, (healthLog.exerciseMinutes || 0) + delta);
    const calories = Math.round(newVal * 8.5);
    onUpdateHealth({ exerciseMinutes: newVal, caloriesBurned: calories });
  };

  const waterPercentage = Math.min(100, Math.round(((healthLog.waterGlasses || 0) / 8) * 100));

  return (
    <div className="space-y-6 font-['Vazirmatn',sans-serif]">
      {/* Header */}
      <div>
        <h1 className="text-xl sm:text-2xl font-bold text-slate-100 flex items-center gap-2">
          <HeartPulse className="w-6 h-6 text-rose-400" />
          <span>پایش سلامت روزانه و سبک زندگی</span>
        </h1>
        <p className="text-xs sm:text-sm text-slate-400">پیگیری نوشیدن آب، ساعات خواب شبانه و فعالیت بدنی</p>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        {/* Water Intake Card */}
        <div className="glass-card rounded-2xl p-6 border border-cyan-500/20 relative overflow-hidden flex flex-col justify-between">
          <div className="relative z-10">
            <div className="flex items-center justify-between mb-4">
              <div className="flex items-center gap-2">
                <div className="w-9 h-9 rounded-xl bg-cyan-500/10 text-cyan-400 flex items-center justify-center">
                  <Droplets className="w-5 h-5" />
                </div>
                <div>
                  <h3 className="font-bold text-slate-100 text-sm">نوشیدن آب</h3>
                  <p className="text-[11px] text-cyan-400">هدف روزانه: ۸ لیوان</p>
                </div>
              </div>
              <span className="text-xs font-mono font-bold text-cyan-300">
                {toPersianDigits(waterPercentage)}%
              </span>
            </div>

            <div className="text-center my-6">
              <p className="text-4xl font-extrabold text-cyan-400 font-mono">
                {toPersianDigits(healthLog.waterGlasses || 0)}
              </p>
              <p className="text-xs text-slate-400 mt-1">لیوان آب مصرف شده امروز</p>
            </div>
          </div>

          <div className="relative z-10 flex items-center justify-center gap-4 pt-4 border-t border-slate-800">
            <button
              onClick={() => handleWaterChange(-1)}
              className="w-10 h-10 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-300 flex items-center justify-center font-bold text-lg transition-all"
            >
              <Minus className="w-4 h-4" />
            </button>
            <button
              onClick={() => handleWaterChange(1)}
              className="px-5 py-2.5 rounded-xl bg-gradient-to-r from-cyan-500 to-blue-600 text-white font-medium text-xs flex items-center gap-2 shadow-lg shadow-cyan-500/20 hover:from-cyan-400 hover:to-blue-500 transition-all"
            >
              <Plus className="w-4 h-4" />
              <span>یک لیوان نوشیدم</span>
            </button>
          </div>
        </div>

        {/* Sleep Tracking Card */}
        <div className="glass-card rounded-2xl p-6 border border-indigo-500/20 relative overflow-hidden flex flex-col justify-between">
          <div className="relative z-10">
            <div className="flex items-center justify-between mb-4">
              <div className="flex items-center gap-2">
                <div className="w-9 h-9 rounded-xl bg-indigo-500/10 text-indigo-400 flex items-center justify-center">
                  <Moon className="w-5 h-5" />
                </div>
                <div>
                  <h3 className="font-bold text-slate-100 text-sm">خواب و استراحت</h3>
                  <p className="text-[11px] text-indigo-400">کیفیت: {
                    healthLog.sleepQuality === 'excellent' ? 'عالی' :
                    healthLog.sleepQuality === 'good' ? 'خوب' :
                    healthLog.sleepQuality === 'fair' ? 'متوسط' : 'ناکافی'
                  }</p>
                </div>
              </div>
            </div>

            <div className="text-center my-6">
              <p className="text-4xl font-extrabold text-indigo-400 font-mono">
                {toPersianDigits(healthLog.sleepHours || 0)}
              </p>
              <p className="text-xs text-slate-400 mt-1">ساعت خواب ثبت شده</p>
            </div>
          </div>

          <div className="relative z-10 flex items-center justify-center gap-3 pt-4 border-t border-slate-800">
            <button
              onClick={() => handleSleepChange(-0.5)}
              className="w-10 h-10 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-300 flex items-center justify-center font-bold transition-all"
            >
              <Minus className="w-4 h-4" />
            </button>
            <span className="text-xs text-slate-400 font-mono">گام ۰.۵ ساعت</span>
            <button
              onClick={() => handleSleepChange(0.5)}
              className="w-10 h-10 rounded-xl bg-indigo-600 hover:bg-indigo-500 text-white flex items-center justify-center font-bold transition-all shadow-lg shadow-indigo-600/20"
            >
              <Plus className="w-4 h-4" />
            </button>
          </div>
        </div>

        {/* Exercise Card */}
        <div className="glass-card rounded-2xl p-6 border border-emerald-500/20 relative overflow-hidden flex flex-col justify-between">
          <div className="relative z-10">
            <div className="flex items-center justify-between mb-4">
              <div className="flex items-center gap-2">
                <div className="w-9 h-9 rounded-xl bg-emerald-500/10 text-emerald-400 flex items-center justify-center">
                  <Activity className="w-5 h-5" />
                </div>
                <div>
                  <h3 className="font-bold text-slate-100 text-sm">فعالیت و ورزش</h3>
                  <p className="text-[11px] text-emerald-400">{healthLog.exerciseType || 'هوازی'}</p>
                </div>
              </div>
              <div className="flex items-center gap-1 text-amber-400 text-xs">
                <Flame className="w-4 h-4 fill-amber-400" />
                <span className="font-mono font-bold">{toPersianDigits(healthLog.caloriesBurned || 0)} کالری</span>
              </div>
            </div>

            <div className="text-center my-6">
              <p className="text-4xl font-extrabold text-emerald-400 font-mono">
                {toPersianDigits(healthLog.exerciseMinutes || 0)}
              </p>
              <p className="text-xs text-slate-400 mt-1">دقیقه ورزش امروز</p>
            </div>
          </div>

          <div className="relative z-10 flex items-center justify-center gap-3 pt-4 border-t border-slate-800">
            <button
              onClick={() => handleExerciseChange(-15)}
              className="w-10 h-10 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-300 flex items-center justify-center font-bold transition-all"
            >
              -۱۵
            </button>
            <button
              onClick={() => handleExerciseChange(15)}
              className="px-5 py-2.5 rounded-xl bg-gradient-to-r from-emerald-500 to-teal-600 text-white font-medium text-xs flex items-center gap-2 shadow-lg shadow-emerald-500/20 hover:from-emerald-400 hover:to-teal-500 transition-all"
            >
              <Plus className="w-4 h-4" />
              <span>+۱۵ دقیقه ورزش</span>
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};
