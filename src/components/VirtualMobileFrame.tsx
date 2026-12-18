import React, { useState, useEffect } from 'react';
import {
  Smartphone,
  Maximize2,
  Minimize2,
  RotateCw,
  Download,
  Wifi,
  Signal,
  Battery,
  Bell,
  Sparkles,
  LayoutDashboard,
  CheckSquare,
  Wallet,
  HeartPulse,
  ShieldCheck,
  Bot,
  Settings as SettingsIcon,
  ChevronRight,
  ExternalLink,
  MessageSquare,
  Hash,
  Calendar
} from 'lucide-react';
import { TabType } from '../types';

interface VirtualMobileFrameProps {
  children: React.ReactNode;
  currentTab: TabType;
  onSelectTab: (tab: TabType) => void;
  onSimulateBankSms?: (text: string) => void;
}

export type DeviceModel = 'galaxy-s24' | 'iphone-16' | 'pixel-9';

export const VirtualMobileFrame: React.FC<VirtualMobileFrameProps> = ({
  children,
  currentTab,
  onSelectTab,
  onSimulateBankSms
}) => {
  const [isVirtualMobileMode, setIsVirtualMobileMode] = useState<boolean>(true);
  const [deviceModel, setDeviceModel] = useState<DeviceModel>('galaxy-s24');
  const [scale, setScale] = useState<number>(100);
  const [currentTime, setCurrentTime] = useState<string>('');
  const [notification, setNotification] = useState<{ title: string; body: string } | null>(null);

  // Live Persian Clock for Status Bar
  useEffect(() => {
    const updateTime = () => {
      const now = new Date();
      const h = now.getHours().toString().padStart(2, '0');
      const m = now.getMinutes().toString().padStart(2, '0');
      const persianDigits = ['۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹'];
      const timeStr = `${h}:${m}`.replace(/\d/g, (d) => persianDigits[parseInt(d, 10)]);
      setCurrentTime(timeStr);
    };
    updateTime();
    const interval = setInterval(updateTime, 10000);
    return () => clearInterval(interval);
  }, []);

  const triggerTestSms = (bank: string, amount: string, merchant: string) => {
    const text = `${bank}\nبرداشت: ${amount} تومان\nبابت: ${merchant}\nمانده: ۲,۳۵۰,۰۰۰ تومان`;
    setNotification({
      title: `📩 پیامک جدید از ${bank}`,
      body: `برداشت ${amount} تومان - ${merchant}`
    });
    if (onSimulateBankSms) {
      onSimulateBankSms(text);
    }
    setTimeout(() => {
      setNotification(null);
    }, 5500);
  };

  const navItems: { id: TabType; label: string; icon: React.ReactNode }[] = [
    { id: 'dashboard', label: 'داشبورد', icon: <LayoutDashboard className="w-5 h-5" /> },
    { id: 'topics', label: 'موضوعات و کارها', icon: <Hash className="w-5 h-5" /> },
    { id: 'expenses', label: 'مالی', icon: <Wallet className="w-5 h-5" /> },
    { id: 'health', label: 'سلامت', icon: <HeartPulse className="w-5 h-5" /> },
  ];

  if (!isVirtualMobileMode) {
    return (
      <div className="relative">
        {/* Banner to switch back to Virtual Mobile */}
        <div className="sticky top-0 z-50 bg-gradient-to-r from-slate-900 via-indigo-950 to-slate-900 border-b border-indigo-500/30 px-4 py-2 flex items-center justify-between text-xs shadow-lg">
          <div className="flex items-center gap-2 text-indigo-300">
            <Smartphone className="w-4 h-4 text-cyan-400 animate-pulse" />
            <span className="font-bold">حالت نمایش تمام‌صفحه دسکتاپ فعال است.</span>
          </div>
          <button
            onClick={() => setIsVirtualMobileMode(true)}
            className="flex items-center gap-1.5 px-3 py-1 rounded-xl bg-cyan-500 hover:bg-cyan-400 text-slate-950 font-bold transition cursor-pointer"
          >
            <Smartphone className="w-3.5 h-3.5" />
            <span>بازگشت به گوشی مجازی (Mobile Emulator)</span>
          </button>
        </div>
        {children}
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-[#070b12] text-slate-100 flex flex-col items-center justify-start p-2 sm:p-4 md:p-6 overflow-x-hidden selection:bg-cyan-500 selection:text-white font-['Vazirmatn',sans-serif]">
      
      {/* Top Simulator Control Bar */}
      <header className="w-full max-w-4xl mb-4 p-3 rounded-2xl bg-slate-900/90 border border-cyan-500/30 backdrop-blur-xl shadow-xl flex flex-wrap items-center justify-between gap-3 text-xs">
        
        {/* Device Switcher */}
        <div className="flex items-center gap-2">
          <div className="p-1.5 rounded-lg bg-cyan-500/20 text-cyan-400 border border-cyan-500/30">
            <Smartphone className="w-4 h-4" />
          </div>
          <span className="font-bold text-slate-200 hidden sm:inline">گوشی مجازی:</span>
          <select
            value={deviceModel}
            onChange={(e) => setDeviceModel(e.target.value as DeviceModel)}
            className="bg-slate-800 border border-slate-700 rounded-xl px-2.5 py-1 text-slate-200 font-medium focus:outline-none focus:border-cyan-400 cursor-pointer"
          >
            <option value="galaxy-s24">Samsung Galaxy S24 Ultra (One UI 6)</option>
            <option value="iphone-16">Apple iPhone 16 Pro Max</option>
            <option value="pixel-9">Google Pixel 9 Pro (Stock Android)</option>
          </select>
        </div>

        {/* Action Tools */}
        <div className="flex items-center gap-2">
          {/* Simulate Bank SMS Button */}
          <div className="relative group">
            <button
              type="button"
              className="flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-emerald-500/15 hover:bg-emerald-500/25 border border-emerald-500/30 text-emerald-300 font-bold transition cursor-pointer"
            >
              <MessageSquare className="w-3.5 h-3.5" />
              <span>شبیه‌سازی پیامک بانک</span>
            </button>
            <div className="absolute left-0 mt-1 hidden group-hover:flex flex-col w-48 p-1.5 bg-slate-900 border border-emerald-500/30 rounded-xl shadow-2xl z-50 space-y-1">
              <button
                type="button"
                onClick={() => triggerTestSms('بلوبانک', '۱۲۰,۰۰۰', 'کافه لاته و صبحانه')}
                className="w-full text-right px-2.5 py-1.5 rounded-lg text-[11px] text-slate-300 hover:bg-slate-800 hover:text-emerald-300"
              >
                🔵 پیامک بلوبانک (۱۲۰ هزار)
              </button>
              <button
                type="button"
                onClick={() => triggerTestSms('بانک ملت', '۴۸۰,۰۰۰', 'خرید افق کوروش')}
                className="w-full text-right px-2.5 py-1.5 rounded-lg text-[11px] text-slate-300 hover:bg-slate-800 hover:text-emerald-300"
              >
                🔴 پیامک بانک ملت (۴۸۰ هزار)
              </button>
              <button
                type="button"
                onClick={() => triggerTestSms('بانک صادرات', '۲۵۰,۰۰۰', 'اسنپ و حمل‌ونقل')}
                className="w-full text-right px-2.5 py-1.5 rounded-lg text-[11px] text-slate-300 hover:bg-slate-800 hover:text-emerald-300"
              >
                🔵 پیامک صادرات (۲۵۰ هزار)
              </button>
            </div>
          </div>

          {/* Calendar View Button */}
          <button
            type="button"
            onClick={() => onSelectTab('calendar')}
            className={`flex items-center gap-1.5 px-3 py-1.5 rounded-xl border transition cursor-pointer ${
              currentTab === 'calendar'
                ? 'bg-cyan-500 text-slate-950 font-bold border-cyan-400'
                : 'bg-cyan-500/15 hover:bg-cyan-500/25 border-cyan-500/30 text-cyan-300 font-bold'
            }`}
            title="تقویم هوشمند (ایران و میلادی)"
          >
            <Calendar className="w-3.5 h-3.5" />
            <span>تقویم دوحالته</span>
          </button>

          {/* Download Native APK Link */}
          <a
            href="https://github.com/asisskpggame-create/ap/releases"
            target="_blank"
            rel="noopener noreferrer"
            className="flex items-center gap-1.5 px-3 py-1.5 rounded-xl bg-indigo-500/15 hover:bg-indigo-500/25 border border-indigo-500/30 text-indigo-300 font-bold transition"
            title="دانلود فایل نصبی نیتیو APK"
          >
            <Download className="w-3.5 h-3.5" />
            <span className="hidden md:inline">دانلود APK نیتیو</span>
          </a>

          {/* Desktop Fullscreen Switcher */}
          <button
            onClick={() => setIsVirtualMobileMode(false)}
            className="flex items-center gap-1 px-2.5 py-1.5 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-300 transition cursor-pointer"
            title="مشاهده تمام‌صفحه وب"
          >
            <Maximize2 className="w-3.5 h-3.5" />
            <span className="hidden sm:inline">حالت وب</span>
          </button>
        </div>

      </header>

      {/* Virtual Mobile Chassis */}
      <div className="relative my-auto flex flex-col items-center">
        
        {/* Device Outer Body / Frame */}
        <div
          className={`relative rounded-[50px] p-3.5 bg-gradient-to-b from-[#2e3748] via-[#1a2230] to-[#0f141e] shadow-[0_25px_70px_rgba(0,0,0,0.85)] border-[3px] border-[#4b5563]/60 transition-all duration-300`}
          style={{
            width: deviceModel === 'galaxy-s24' ? '418px' : '400px',
            maxWidth: '96vw',
            boxShadow: '0 0 60px rgba(6, 182, 212, 0.15), 0 25px 50px rgba(0, 0, 0, 0.9)'
          }}
        >
          {/* Side Hardware Buttons */}
          <div className="absolute -left-[5px] top-28 w-[3px] h-12 bg-slate-600 rounded-l-sm" />
          <div className="absolute -left-[5px] top-44 w-[3px] h-12 bg-slate-600 rounded-l-sm" />
          <div className="absolute -right-[5px] top-36 w-[3px] h-16 bg-slate-600 rounded-r-sm" />

          {/* Inner Screen Bezel */}
          <div className="relative rounded-[38px] overflow-hidden bg-[#090d16] border border-white/10 flex flex-col h-[820px] max-h-[85vh]">
            
            {/* Status Bar */}
            <div className="w-full h-9 bg-slate-950/80 backdrop-blur-md px-5 flex items-center justify-between text-[11px] font-mono text-slate-300 select-none z-40 shrink-0 border-b border-white/5">
              
              {/* Right (RTL: Clock) */}
              <div className="flex items-center gap-1.5 font-bold text-slate-100">
                <span>{currentTime || '۱۲:۳۰'}</span>
              </div>

              {/* Center (Punch hole camera / Dynamic Island) */}
              <div className="flex items-center justify-center">
                {deviceModel === 'iphone-16' ? (
                  <div className="w-24 h-5 rounded-full bg-black border border-slate-800 flex items-center justify-between px-2">
                    <div className="w-2.5 h-2.5 rounded-full bg-slate-900 border border-slate-700" />
                    <div className="w-2 h-2 rounded-full bg-emerald-500/80 animate-pulse" />
                  </div>
                ) : (
                  <div className="w-3.5 h-3.5 rounded-full bg-black border border-slate-800 flex items-center justify-center">
                    <div className="w-1.5 h-1.5 rounded-full bg-slate-900" />
                  </div>
                )}
              </div>

              {/* Left (Signals & Battery) */}
              <div className="flex items-center gap-2 text-slate-300">
                <span className="text-[10px] font-sans font-bold text-cyan-400">5G</span>
                <Signal className="w-3.5 h-3.5" />
                <Wifi className="w-3.5 h-3.5" />
                <div className="flex items-center gap-0.5">
                  <span className="text-[10px]">۹۴٪</span>
                  <Battery className="w-4 h-4 text-emerald-400 fill-emerald-400/30" />
                </div>
              </div>

            </div>

            {/* Notification Dropdown Banner */}
            {notification && (
              <div className="absolute top-10 left-3 right-3 z-50 p-3 rounded-2xl bg-slate-900/95 border border-emerald-500/50 shadow-2xl backdrop-blur-xl animate-bounce">
                <div className="flex items-start gap-2.5">
                  <div className="p-2 rounded-xl bg-emerald-500/20 text-emerald-400">
                    <Bell className="w-4 h-4 animate-spin" />
                  </div>
                  <div className="flex-1">
                    <h5 className="text-xs font-bold text-white">{notification.title}</h5>
                    <p className="text-[11px] text-slate-300 mt-0.5">{notification.body}</p>
                  </div>
                </div>
              </div>
            )}

            {/* In-Phone App Viewport Scroll Container */}
            <div className="flex-1 overflow-y-auto overflow-x-hidden scrollbar-none pb-14 bg-slate-950">
              {children}
            </div>

            {/* Android / iOS Mobile Bottom Navigation Bar */}
            <div className="absolute bottom-0 left-0 right-0 h-14 bg-slate-900/95 backdrop-blur-xl border-t border-slate-800/80 px-2 flex items-center justify-around z-40">
              {navItems.map((item) => {
                const isActive = currentTab === item.id;
                return (
                  <button
                    key={item.id}
                    onClick={() => onSelectTab(item.id)}
                    className={`flex flex-col items-center justify-center gap-1 py-1 px-2 rounded-xl transition cursor-pointer ${
                      isActive ? 'text-cyan-400 font-bold' : 'text-slate-400 hover:text-slate-200'
                    }`}
                  >
                    <span className={isActive ? 'text-cyan-400 scale-110 transition-transform' : 'text-slate-400'}>
                      {item.icon}
                    </span>
                    <span className="text-[10px] tracking-tight">{item.label}</span>
                  </button>
                );
              })}
            </div>

            {/* Bottom Gesture Indicator Pill */}
            <div className="absolute bottom-1 left-1/2 transform -translate-x-1/2 w-28 h-1 bg-slate-500/40 rounded-full pointer-events-none z-50" />

          </div>
        </div>

        {/* Device Label under frame */}
        <div className="mt-3 text-center text-xs text-slate-400 flex items-center gap-2">
          <span className="w-2 h-2 rounded-full bg-emerald-400 animate-pulse" />
          <span>
            {deviceModel === 'galaxy-s24'
              ? 'سامسونگ گلکسی S24 Ultra — رابط کاربری One UI'
              : deviceModel === 'iphone-16'
                ? 'اپل آیفون ۱۶ پرو مکس — Dynamic Island'
                : 'گوگل پیکسل ۹ پرو — اندروید خالص'}
          </span>
          <span className="text-slate-600">|</span>
          <span className="font-mono text-cyan-400">Personal Life OS v1.5.0R</span>
        </div>

      </div>

    </div>
  );
};
