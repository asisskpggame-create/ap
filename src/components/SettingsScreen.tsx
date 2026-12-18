import React from 'react';
import { 
  Settings as SettingsIcon, 
  Download, 
  RotateCcw, 
  ShieldCheck, 
  Smartphone, 
  Globe, 
  Sparkles,
  Info
} from 'lucide-react';

interface SettingsScreenProps {
  onExportData: () => void;
  onResetData: () => void;
}

export const SettingsScreen: React.FC<SettingsScreenProps> = ({
  onExportData,
  onResetData,
}) => {
  return (
    <div className="space-y-6 max-w-4xl font-['Vazirmatn',sans-serif]">
      {/* Header */}
      <div>
        <h1 className="text-xl sm:text-2xl font-bold text-slate-100 flex items-center gap-2">
          <SettingsIcon className="w-6 h-6 text-cyan-400" />
          <span>تنظیمات و مدیریت داده‌ها</span>
        </h1>
        <p className="text-xs sm:text-sm text-slate-400">مدیریت فایل پشتیبان، حریم خصوصی و مشخصات سیستم عامل</p>
      </div>

      {/* Backup & Data Section */}
      <div className="glass-card rounded-2xl p-6 border border-slate-800 space-y-4">
        <h2 className="text-base font-bold text-slate-200 flex items-center gap-2">
          <ShieldCheck className="w-5 h-5 text-emerald-400" />
          <span>حریم خصوصی و داده‌های محلی</span>
        </h2>
        <p className="text-xs text-slate-400 leading-relaxed">
          تمام داده‌های شما اعم از موضوعات (Topics)، وظایف، عادات، پیامک‌های بانکی تحلیل‌شده و شاخص‌های سلامت به صورت کاملاً محلی در مرورگر شما رمزنگاری و نگهداری می‌شوند و هیچ اطلاعات خصوصی به سرورهای بیرونی فرستاده نمی‌شود.
        </p>

        <div className="pt-2 flex flex-col sm:flex-row items-stretch sm:items-center gap-3">
          <a
            href="/Personal-Life-OS-v1.5.0R-Source.zip"
            download="Personal-Life-OS-v1.5.0R-Source.zip"
            className="px-5 py-3 rounded-xl bg-gradient-to-r from-emerald-500 to-teal-600 hover:from-emerald-400 hover:to-teal-500 text-white font-medium text-xs sm:text-sm flex items-center justify-center gap-2 shadow-lg shadow-emerald-500/20 transition-all cursor-pointer text-center no-underline"
          >
            <Download className="w-4 h-4" />
            <span>دانلود سورس‌کد کامل پروژه (فایل ZIP نسخه ۱.۵.۰R)</span>
          </a>

          <button
            onClick={onExportData}
            className="px-5 py-3 rounded-xl bg-gradient-to-r from-cyan-500 to-blue-600 hover:from-cyan-400 hover:to-blue-500 text-white font-medium text-xs sm:text-sm flex items-center justify-center gap-2 shadow-lg shadow-cyan-500/20 transition-all cursor-pointer"
          >
            <Download className="w-4 h-4" />
            <span>پشتیبان داده‌ها (JSON Backup)</span>
          </button>

          <button
            onClick={() => {
              if (window.confirm('آیا از ریست کامل داده‌ها و بازگشت به تنظیمات کارخانه اطمینان دارید؟')) {
                onResetData();
              }
            }}
            className="px-5 py-3 rounded-xl bg-slate-800 hover:bg-rose-950/40 text-slate-300 hover:text-rose-400 border border-slate-700 hover:border-rose-500/30 text-xs sm:text-sm flex items-center justify-center gap-2 transition-all cursor-pointer"
          >
            <RotateCcw className="w-4 h-4" />
            <span>بازنشانی به داده‌های اولیه</span>
          </button>
        </div>
      </div>

      {/* App Information Card */}
      <div className="glass-card rounded-2xl p-6 border border-slate-800 space-y-4">
        <h2 className="text-base font-bold text-slate-200 flex items-center gap-2">
          <Info className="w-5 h-5 text-cyan-400" />
          <span>مشخصات فنی و انتشار</span>
        </h2>

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 text-xs">
          <div className="p-3.5 rounded-xl bg-slate-900/60 border border-slate-800">
            <span className="text-slate-400 block mb-1">نسخه پایدار منتشر شده:</span>
            <span className="font-mono text-cyan-300 font-bold text-sm">v1.5.0R (Production Release)</span>
          </div>

          <div className="p-3.5 rounded-xl bg-slate-900/60 border border-slate-800">
            <span className="text-slate-400 block mb-1">ساختار موضوعات:</span>
            <span className="text-slate-200 font-semibold">فضاهای کاری تلگرام‌محور (Topic Workspaces)</span>
          </div>

          <div className="p-3.5 rounded-xl bg-slate-900/60 border border-slate-800">
            <span className="text-slate-400 block mb-1">تقویم فعال:</span>
            <span className="text-slate-200 font-semibold">تقویم دوگانه (خورشیدی ایران به همراه میلادی)</span>
          </div>

          <div className="p-3.5 rounded-xl bg-slate-900/60 border border-slate-800">
            <span className="text-slate-400 block mb-1">پشتیبانی دستگاه:</span>
            <span className="text-slate-200 font-semibold">واکنش‌گرا (موبایل، تبلت، شبیه‌ساز مجازی، دسکتاپ)</span>
          </div>
        </div>
      </div>
    </div>
  );
};
