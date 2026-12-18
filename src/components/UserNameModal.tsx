import React, { useState, useEffect } from 'react';
import { Sparkles, User, ArrowLeft, X } from 'lucide-react';

interface UserNameModalProps {
  isOpen: boolean;
  currentName: string;
  onClose: () => void;
  onSaveName: (name: string) => void;
  isFirstTime?: boolean;
}

export const UserNameModal: React.FC<UserNameModalProps> = ({
  isOpen,
  currentName,
  onClose,
  onSaveName,
  isFirstTime = false
}) => {
  const [name, setName] = useState(currentName || '');

  useEffect(() => {
    setName(currentName || '');
  }, [currentName, isOpen]);

  if (!isOpen) return null;

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!name.trim()) return;
    onSaveName(name.trim());
    onClose();
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/80 backdrop-blur-md animate-fadeIn font-['Vazirmatn',sans-serif]">
      <div className="relative w-full max-w-md rounded-3xl bg-slate-900 border border-cyan-500/30 p-6 shadow-2xl text-slate-100">
        
        {/* Close button only if not first time forced onboarding */}
        {!isFirstTime && (
          <button
            onClick={onClose}
            className="absolute top-4 left-4 p-1.5 rounded-xl hover:bg-slate-800 text-slate-400 hover:text-white transition cursor-pointer"
          >
            <X className="w-5 h-5" />
          </button>
        )}

        {/* Modal Header */}
        <div className="text-center space-y-3 pt-2">
          <div className="w-14 h-14 rounded-2xl bg-gradient-to-tr from-cyan-500 to-blue-600 mx-auto flex items-center justify-center text-white shadow-xl shadow-cyan-500/25">
            <User className="w-7 h-7" />
          </div>
          <div>
            <h3 className="text-xl font-black text-white">
              {isFirstTime ? 'به Personal Life OS خوش آمدید' : 'ویرایش نام شما'}
            </h3>
            <p className="text-xs text-slate-400 mt-1 max-w-xs mx-auto">
              {isFirstTime
                ? 'برای شخصی‌سازی داشبورد و سلام روزانه، لطفاً نام خود را وارد فرمایید:'
                : 'نام خود را جهت نمایش در داشبورد و گزارش‌ها تغییر دهید:'}
            </p>
          </div>
        </div>

        {/* Form */}
        <form onSubmit={handleSubmit} className="mt-6 space-y-4">
          <div>
            <input
              type="text"
              autoFocus
              required
              value={name}
              onChange={(e) => setName(e.target.value)}
              placeholder="مثلاً: علی، مریم، مهدی..."
              className="w-full px-4 py-3 rounded-2xl bg-slate-950 border border-slate-700 text-slate-100 placeholder:text-slate-500 text-center text-sm font-bold focus:outline-none focus:border-cyan-400 transition"
            />
          </div>

          <div className="pt-2">
            <button
              type="submit"
              disabled={!name.trim()}
              className="w-full py-3 rounded-2xl bg-gradient-to-r from-cyan-500 to-blue-600 hover:from-cyan-400 hover:to-blue-500 disabled:opacity-40 text-slate-950 font-black text-sm transition shadow-lg shadow-cyan-500/25 cursor-pointer flex items-center justify-center gap-2"
            >
              <span>{isFirstTime ? 'ورود و شروع برنامه' : 'ذخیره نام'}</span>
              <ArrowLeft className="w-4 h-4" />
            </button>
          </div>

          <div className="text-center text-[11px] text-cyan-400 font-medium">
            برنده‌ها تنهان
          </div>
        </form>

      </div>
    </div>
  );
};
