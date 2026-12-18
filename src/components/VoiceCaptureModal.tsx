import React, { useState } from 'react';
import { Mic, MicOff, X, Sparkles, Check, CheckCircle2, MessageSquare, Plus } from 'lucide-react';
import { BankProfile, ExpenseItem } from '../types';
import { parseBankSms, formatToman } from '../utils/persianUtils';

interface VoiceCaptureModalProps {
  isOpen: boolean;
  onClose: () => void;
  bankProfiles: BankProfile[];
  existingExpenses: ExpenseItem[];
  onAddExpense: (expense: Omit<ExpenseItem, 'id'>) => void;
  onAddQuickTask: (title: string) => void;
}

export const VoiceCaptureModal: React.FC<VoiceCaptureModalProps> = ({
  isOpen,
  onClose,
  bankProfiles,
  existingExpenses,
  onAddExpense,
  onAddQuickTask,
}) => {
  const [activeTab, setActiveTab] = useState<'voice' | 'sms' | 'task'>('voice');
  const [isListening, setIsListening] = useState(false);
  const [voiceText, setVoiceText] = useState('');
  const [smsText, setSmsText] = useState('');
  const [taskText, setTaskText] = useState('');
  const [smsResult, setSmsResult] = useState<any>(null);

  if (!isOpen) return null;

  const handleStartVoice = () => {
    setIsListening(true);
    // Simulate speech-to-text recognition after brief delay
    setTimeout(() => {
      setVoiceText('جلسه بررسی پروژه ساعت ۱۱ صبح برگزار شود');
      setIsListening(false);
    }, 2000);
  };

  const handleApplyVoice = () => {
    if (!voiceText.trim()) return;
    onAddQuickTask(voiceText.trim());
    setVoiceText('');
    onClose();
  };

  const handleAnalyzeSms = () => {
    if (!smsText.trim()) return;
    const parsed = parseBankSms(smsText, { customProfiles: bankProfiles, existingExpenses });
    if (parsed && parsed.amount > 0) {
      setSmsResult(parsed);
    } else {
      setSmsResult({ error: 'الگوی پیامک بانکی شناسایی نشد' });
    }
  };

  const handleApplySms = () => {
    if (!smsResult || smsResult.error) return;
    onAddExpense({
      title: smsResult.merchant || `${smsResult.bankName} - تراکنش`,
      amount: smsResult.amount,
      category: 'پیامک بانکی',
      type: smsResult.type,
      date: '۱۴۰۵/۰۸/۰۵',
      bankName: smsResult.bankName,
      trackingCode: smsResult.trackingCode,
      rawSms: smsText,
      isSmsParsed: true,
    });
    setSmsText('');
    setSmsResult(null);
    onClose();
  };

  const handleApplyTask = () => {
    if (!taskText.trim()) return;
    onAddQuickTask(taskText.trim());
    setTaskText('');
    onClose();
  };

  return (
    <div className="fixed inset-0 bg-black/75 backdrop-blur-md z-50 flex items-center justify-center p-4 font-['Vazirmatn',sans-serif]">
      <div className="glass-card rounded-3xl p-6 border border-slate-700 max-w-lg w-full bg-slate-900/95 shadow-2xl relative">
        <button
          onClick={onClose}
          className="absolute top-4 left-4 p-2 text-slate-400 hover:text-white rounded-xl hover:bg-slate-800 transition-all cursor-pointer"
        >
          <X className="w-5 h-5" />
        </button>

        <div className="flex items-center gap-3 mb-6">
          <div className="w-10 h-10 rounded-2xl bg-gradient-to-tr from-cyan-500 to-blue-600 flex items-center justify-center shadow-lg shadow-cyan-500/20">
            <Sparkles className="w-5 h-5 text-white" />
          </div>
          <div>
            <h2 className="text-base sm:text-lg font-bold text-slate-100">ثبت سریع هوشمند</h2>
            <p className="text-xs text-slate-400">صوتی، پیامک بانکی یا کار فوری</p>
          </div>
        </div>

        {/* Tab switch */}
        <div className="grid grid-cols-3 gap-1 bg-slate-800/80 p-1 rounded-xl mb-4 text-xs font-semibold">
          <button
            onClick={() => setActiveTab('voice')}
            className={`py-2 rounded-lg transition-all ${
              activeTab === 'voice' ? 'bg-cyan-500 text-white' : 'text-slate-400 hover:text-white'
            }`}
          >
            ضبط صوتی
          </button>
          <button
            onClick={() => setActiveTab('sms')}
            className={`py-2 rounded-lg transition-all ${
              activeTab === 'sms' ? 'bg-cyan-500 text-white' : 'text-slate-400 hover:text-white'
            }`}
          >
            پیامک بانک
          </button>
          <button
            onClick={() => setActiveTab('task')}
            className={`py-2 rounded-lg transition-all ${
              activeTab === 'task' ? 'bg-cyan-500 text-white' : 'text-slate-400 hover:text-white'
            }`}
          >
            کار سریع
          </button>
        </div>

        {/* Voice Section */}
        {activeTab === 'voice' && (
          <div className="text-center py-6 space-y-4">
            <div className="relative inline-block">
              <button
                onClick={handleStartVoice}
                disabled={isListening}
                className={`w-20 h-20 rounded-full flex items-center justify-center transition-all ${
                  isListening
                    ? 'bg-rose-500 animate-pulse text-white shadow-lg shadow-rose-500/40'
                    : 'bg-gradient-to-tr from-cyan-500 to-blue-600 text-white shadow-xl shadow-cyan-500/30 hover:scale-105'
                }`}
              >
                {isListening ? <Mic className="w-8 h-8" /> : <Mic className="w-8 h-8" />}
              </button>
            </div>
            <p className="text-xs text-slate-300">
              {isListening ? 'در حال گوش دادن به صدای شما...' : 'برای ضبط، روی میکروفون کلیک کنید'}
            </p>

            {voiceText && (
              <div className="p-3 bg-slate-800/80 rounded-xl border border-slate-700 text-right">
                <p className="text-xs text-slate-400 mb-1">متن تبدیل‌شده:</p>
                <p className="text-sm text-cyan-300 font-medium">{voiceText}</p>
                <button
                  onClick={handleApplyVoice}
                  className="mt-3 w-full py-2 bg-cyan-500 hover:bg-cyan-400 text-white text-xs font-bold rounded-xl transition-all"
                >
                  ثبت به عنوان کار جدید
                </button>
              </div>
            )}
          </div>
        )}

        {/* SMS Section */}
        {activeTab === 'sms' && (
          <div className="space-y-3">
            <textarea
              rows={3}
              value={smsText}
              onChange={(e) => setSmsText(e.target.value)}
              placeholder="متن پیامک بانک را اینجا قرار دهید..."
              className="w-full bg-slate-800 border border-slate-700 rounded-xl p-3 text-xs text-slate-200 focus:outline-none focus:border-cyan-500"
            />
            <button
              onClick={handleAnalyzeSms}
              className="w-full py-2 bg-blue-600 hover:bg-blue-500 text-white text-xs font-semibold rounded-xl"
            >
              تحلیل و استخراج اطلاعات
            </button>

            {smsResult && !smsResult.error && (
              <div className="p-3 bg-cyan-950/40 border border-cyan-500/30 rounded-xl text-xs space-y-1">
                <div className="flex justify-between font-bold">
                  <span className="text-cyan-300">{smsResult.bankName}</span>
                  <span className="text-rose-400">{formatToman(smsResult.amount)}</span>
                </div>
                {smsResult.merchant && <p className="text-slate-300">محل: {smsResult.merchant}</p>}
                <button
                  onClick={handleApplySms}
                  className="mt-2 w-full py-2 bg-emerald-600 hover:bg-emerald-500 text-white font-bold rounded-xl"
                >
                  تایید و ذخیره
                </button>
              </div>
            )}

            {smsResult?.error && (
              <p className="text-xs text-rose-400 bg-rose-500/10 p-2 rounded-xl">
                {smsResult.error}
              </p>
            )}
          </div>
        )}

        {/* Quick Task Section */}
        {activeTab === 'task' && (
          <div className="space-y-3">
            <input
              type="text"
              value={taskText}
              onChange={(e) => setTaskText(e.target.value)}
              placeholder="عنوان کاری که می‌خواهید انجام دهید..."
              className="w-full bg-slate-800 border border-slate-700 rounded-xl p-3 text-xs sm:text-sm text-slate-200 focus:outline-none focus:border-cyan-500"
            />
            <button
              onClick={handleApplyTask}
              className="w-full py-2.5 bg-cyan-500 hover:bg-cyan-400 text-white text-xs font-bold rounded-xl flex items-center justify-center gap-2"
            >
              <Plus className="w-4 h-4" />
              <span>افزودن کار</span>
            </button>
          </div>
        )}
      </div>
    </div>
  );
};
