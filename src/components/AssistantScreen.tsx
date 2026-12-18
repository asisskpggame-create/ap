import React, { useState } from 'react';
import { Bot, Send, Sparkles, User, Lightbulb, CheckCircle2 } from 'lucide-react';
import { ChatMessage } from '../types';

interface AssistantScreenProps {
  messages: ChatMessage[];
  onSendMessage: (userText: string, aiText: string) => void;
}

export const AssistantScreen: React.FC<AssistantScreenProps> = ({
  messages,
  onSendMessage,
}) => {
  const [input, setInput] = useState('');
  const [isTyping, setIsTyping] = useState(false);

  const quickPrompts = [
    'برای امروز چطور برنامه‌ریزی کنم تا بازدهی بالاتری داشته باشم؟',
    'چگونه هزینه‌های روزمره را بهتر مدیریت کنم؟',
    'پیشنهاد ۳ عادت کلیدی برای افزایش تمرکز کاری',
    'یک چک‌لیست برای مرور اهداف هفتگی به من بده'
  ];

  const handleSend = (textToSend?: string) => {
    const text = textToSend || input;
    if (!text.trim() || isTyping) return;

    setInput('');
    setIsTyping(true);

    setTimeout(() => {
      let response = 'من درخواست شما را بررسی کردم. ';
      if (text.includes('برنامه‌ریزی') || text.includes('امروز')) {
        response = 'برنامه‌ریزی پیشنهادی بر اساس متد اولویت‌بندی:\n۱. قورباغه را قورت بده: مهم‌ترین کار امروزت رو صبح اول وقت انجام بده.\n۲. بازه‌های تمرکز عمیق ۴۵ دقیقه‌ای با استراحت ۱۰ دقیقه‌ای تنظیم کن.\n۳. بعدازظهر رو به کارهای اداری و پاسخ به پیام‌ها اختصاص بده.\n۴. در پایان روز پیشرفت عادات و هزینه‌هات رو در Personal Life OS تیک بزن!';
      } else if (text.includes('هزینه') || text.includes('مالی')) {
        response = 'برای بهینه‌سازی مالی:\n۱. پیامک‌های بانکی‌ات رو با اسکنر هوشمند ثبت کن تا هیچ خرج پنهانی از قلم نیفته.\n۲. قانون ۵۰/۳۰/۲۰ رو اعمال کن: ۵۰٪ نیازهای ضروری، ۳۰٪ خواسته‌ها، ۲۰٪ پس‌انداز و سرمایه‌گذاری.\n۳. اشتراک‌ها یا مخارج خرد تکراری هفتگی رو بازبینی کن.';
      } else if (text.includes('عادت') || text.includes('تمرکز')) {
        response = '۳ عادت کلیدی پیشنهادی:\n۱. آغاز روز بدون موبایل در ۳۰ دقیقه اول صبح.\n۲. نوشیدن یک لیوان آب و ۵ دقیقه تحرک بدنی پیش از شروع کار.\n۳. تکنیک تک‌تکلیفی (Monotasking): در هر لحظه فقط یک تاپیک یا کار را باز نگه دارید.';
      } else {
        response = `در خصوص «${text}»:\nسیستم عامل هوشمند شما تمام وظایف، موضوعات کاری و گزارش‌های شما را یکپارچه نگه می‌دارد. می‌توانید در بخش Topics این مورد را به عنوان یک وظیفه یا یادداشت ثبت کنید تا همیشه در دسترستان باشد.`;
      }

      onSendMessage(text, response);
      setIsTyping(false);
    }, 600);
  };

  return (
    <div className="flex flex-col h-[calc(100vh-140px)] max-h-[850px] glass-card rounded-2xl border border-slate-800 font-['Vazirmatn',sans-serif] overflow-hidden">
      {/* Assistant Header */}
      <div className="p-4 bg-slate-900/90 border-b border-slate-800 flex items-center justify-between">
        <div className="flex items-center gap-3">
          <div className="w-10 h-10 rounded-2xl bg-gradient-to-tr from-cyan-500 to-blue-600 flex items-center justify-center shadow-lg shadow-cyan-500/20">
            <Bot className="w-5 h-5 text-white" />
          </div>
          <div>
            <div className="flex items-center gap-2">
              <h2 className="font-bold text-slate-100 text-sm sm:text-base">دستیار هوشمند جمینای (Gemini AI)</h2>
              <span className="px-1.5 py-0.2 rounded bg-cyan-500/20 text-cyan-300 text-[10px] font-mono border border-cyan-500/30">آنلاین</span>
            </div>
            <p className="text-xs text-slate-400">راهنمای خصوصی برنامه‌ریزی، تمرکز و بهره‌وری شخصی</p>
          </div>
        </div>
      </div>

      {/* Quick Suggestions */}
      <div className="p-3 bg-slate-900/40 border-b border-slate-800/60 overflow-x-auto flex items-center gap-2">
        <Sparkles className="w-4 h-4 text-cyan-400 shrink-0" />
        {quickPrompts.map((prompt, idx) => (
          <button
            key={idx}
            onClick={() => handleSend(prompt)}
            className="whitespace-nowrap px-3 py-1.5 rounded-xl bg-slate-800/80 hover:bg-slate-700/80 text-slate-300 text-xs border border-slate-700 transition-all flex items-center gap-1.5 cursor-pointer"
          >
            <Lightbulb className="w-3 h-3 text-amber-400" />
            <span>{prompt}</span>
          </button>
        ))}
      </div>

      {/* Chat Messages */}
      <div className="flex-1 p-4 overflow-y-auto space-y-4">
        {messages.map((msg) => {
          const isUser = msg.sender === 'user';
          return (
            <div
              key={msg.id}
              className={`flex items-start gap-3 ${isUser ? 'flex-row-reverse' : 'flex-row'}`}
            >
              <div
                className={`w-8 h-8 rounded-xl flex items-center justify-center shrink-0 ${
                  isUser
                    ? 'bg-cyan-600 text-white'
                    : 'bg-gradient-to-tr from-blue-600 to-indigo-600 text-white'
                }`}
              >
                {isUser ? <User className="w-4 h-4" /> : <Bot className="w-4 h-4" />}
              </div>
              <div
                className={`max-w-[85%] sm:max-w-[75%] rounded-2xl p-4 text-xs sm:text-sm leading-relaxed ${
                  isUser
                    ? 'bg-cyan-600/90 text-white rounded-tr-none'
                    : 'glass-card bg-slate-900/90 text-slate-200 border border-slate-800 rounded-tl-none whitespace-pre-line'
                }`}
              >
                <p>{msg.text}</p>
                <span className="block text-[10px] mt-2 opacity-60 text-left font-mono">
                  {msg.timestamp}
                </span>
              </div>
            </div>
          );
        })}

        {isTyping && (
          <div className="flex items-center gap-3">
            <div className="w-8 h-8 rounded-xl bg-gradient-to-tr from-blue-600 to-indigo-600 text-white flex items-center justify-center">
              <Bot className="w-4 h-4" />
            </div>
            <div className="glass-card bg-slate-900/90 p-4 rounded-2xl rounded-tl-none border border-slate-800 flex items-center gap-1.5">
              <span className="w-2 h-2 rounded-full bg-cyan-400 animate-bounce" style={{ animationDelay: '0ms' }} />
              <span className="w-2 h-2 rounded-full bg-cyan-400 animate-bounce" style={{ animationDelay: '150ms' }} />
              <span className="w-2 h-2 rounded-full bg-cyan-400 animate-bounce" style={{ animationDelay: '300ms' }} />
            </div>
          </div>
        )}
      </div>

      {/* Input Form */}
      <div className="p-3 bg-slate-900/90 border-t border-slate-800">
        <form
          onSubmit={(e) => {
            e.preventDefault();
            handleSend();
          }}
          className="flex items-center gap-2"
        >
          <input
            type="text"
            value={input}
            onChange={(e) => setInput(e.target.value)}
            placeholder="پیام یا پرسش خود را تایپ کنید..."
            className="flex-1 bg-slate-800/90 border border-slate-700 rounded-xl px-4 py-2.5 text-xs sm:text-sm text-slate-100 placeholder-slate-500 focus:outline-none focus:border-cyan-500"
          />
          <button
            type="submit"
            disabled={!input.trim() || isTyping}
            className="p-2.5 rounded-xl bg-gradient-to-r from-cyan-500 to-blue-600 hover:from-cyan-400 hover:to-blue-500 disabled:opacity-40 text-white transition-all shadow-lg shadow-cyan-500/20 cursor-pointer"
          >
            <Send className="w-4 h-4" />
          </button>
        </form>
      </div>
    </div>
  );
};
