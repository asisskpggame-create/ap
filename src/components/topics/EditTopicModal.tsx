import React, { useState, useEffect } from 'react';
import { X, Sparkles, Pin, Star, Check } from 'lucide-react';
import { Topic } from '../../types';

interface EditTopicModalProps {
  isOpen: boolean;
  topic?: Topic | null;
  onClose: () => void;
  onSave: (topicData: Partial<Topic>) => void;
  onDelete?: (id: string) => void;
}

const EMOJI_OPTIONS = [
  '🎓', '📚', '🎬', '🏡', '🎯', '💡', '📅', '💻', '🚀', '💼',
  '☕', '🎨', '🎧', '✈️', '💪', '💰', '🔬', '🧘', '⚡', '📝'
];

const COLOR_OPTIONS = [
  '#0284c7', // Sky blue
  '#7c3aed', // Purple
  '#ef4444', // Red
  '#10b981', // Emerald
  '#f59e0b', // Amber
  '#ec4899', // Pink
  '#06b6d4', // Cyan
  '#6366f1', // Indigo
  '#14b8a6', // Teal
  '#f97316'  // Orange
];

export const EditTopicModal: React.FC<EditTopicModalProps> = ({
  isOpen,
  topic,
  onClose,
  onSave,
  onDelete
}) => {
  const [name, setName] = useState('');
  const [icon, setIcon] = useState('📌');
  const [color, setColor] = useState('#06b6d4');
  const [description, setDescription] = useState('');
  const [isPinned, setIsPinned] = useState(false);
  const [isFavorite, setIsFavorite] = useState(false);

  useEffect(() => {
    if (topic) {
      setName(topic.name);
      setIcon(topic.icon);
      setColor(topic.color);
      setDescription(topic.description || '');
      setIsPinned(topic.isPinned);
      setIsFavorite(topic.isFavorite);
    } else {
      setName('');
      setIcon('🎯');
      setColor('#06b6d4');
      setDescription('');
      setIsPinned(false);
      setIsFavorite(false);
    }
  }, [topic, isOpen]);

  if (!isOpen) return null;

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!name.trim()) return;

    onSave({
      name: name.trim(),
      icon,
      color,
      description: description.trim(),
      isPinned,
      isFavorite
    });
    onClose();
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/80 backdrop-blur-md animate-fadeIn font-['Vazirmatn',sans-serif]">
      <div className="relative w-full max-w-md rounded-3xl bg-slate-900 border border-cyan-500/30 p-6 shadow-2xl text-slate-100">
        
        {/* Header */}
        <div className="flex items-center justify-between pb-4 border-b border-slate-800">
          <div className="flex items-center gap-3">
            <span
              className="w-10 h-10 rounded-2xl flex items-center justify-center text-xl shadow-md"
              style={{ backgroundColor: `${color}25`, border: `1px solid ${color}60` }}
            >
              {icon}
            </span>
            <div>
              <h3 className="font-bold text-base text-white">
                {topic ? 'ویرایش موضوع / Workspace' : 'ایجاد موضوع جدید (New Topic)'}
              </h3>
              <p className="text-xs text-slate-400">
                فضای کاری مستقل با فید، تسک‌ها و یادداشت‌های اختصاصی
              </p>
            </div>
          </div>
          <button
            onClick={onClose}
            className="p-1.5 rounded-xl hover:bg-slate-800 text-slate-400 hover:text-white transition cursor-pointer"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Form */}
        <form onSubmit={handleSubmit} className="mt-5 space-y-4 text-xs">
          
          {/* Topic Name */}
          <div>
            <label className="block text-slate-300 font-bold mb-1.5">
              نام موضوع یا پروژه:
            </label>
            <input
              type="text"
              required
              value={name}
              onChange={(e) => setName(e.target.value)}
              placeholder="مثلاً: دانشگاه، کنکور ارشد، Methcode YouTube..."
              className="w-full px-3.5 py-2.5 rounded-xl bg-slate-950 border border-slate-700 text-slate-100 placeholder:text-slate-500 focus:outline-none focus:border-cyan-400 text-xs sm:text-sm font-medium"
            />
          </div>

          {/* Icon / Emoji Picker */}
          <div>
            <label className="block text-slate-300 font-bold mb-1.5">
              آیکون یا ایموجی موضوع:
            </label>
            <div className="flex flex-wrap gap-2 max-h-24 overflow-y-auto p-2 rounded-xl bg-slate-950 border border-slate-800 scrollbar-none">
              {EMOJI_OPTIONS.map((em) => (
                <button
                  key={em}
                  type="button"
                  onClick={() => setIcon(em)}
                  className={`w-8 h-8 rounded-lg flex items-center justify-center text-base transition cursor-pointer ${
                    icon === em ? 'bg-cyan-500/30 border border-cyan-400 scale-110' : 'hover:bg-slate-800'
                  }`}
                >
                  {em}
                </button>
              ))}
            </div>
          </div>

          {/* Color Picker */}
          <div>
            <label className="block text-slate-300 font-bold mb-1.5">
              رنگ شناسه موضوع:
            </label>
            <div className="flex items-center gap-2">
              {COLOR_OPTIONS.map((c) => (
                <button
                  key={c}
                  type="button"
                  onClick={() => setColor(c)}
                  className="w-7 h-7 rounded-full flex items-center justify-center transition cursor-pointer hover:scale-110"
                  style={{ backgroundColor: c }}
                >
                  {color === c && <Check className="w-4 h-4 text-white stroke-[3]" />}
                </button>
              ))}
            </div>
          </div>

          {/* Description */}
          <div>
            <label className="block text-slate-300 font-bold mb-1.5">
              توضیحات یا اهداف این موضوع (اختیاری):
            </label>
            <textarea
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              rows={2}
              placeholder="خلاصه‌ای از اهداف، محدوده یا دسته‌بندی این موضوع..."
              className="w-full px-3 py-2 rounded-xl bg-slate-950 border border-slate-700 text-slate-100 placeholder:text-slate-500 focus:outline-none focus:border-cyan-400 text-xs"
            />
          </div>

          {/* Pin & Favorite Toggles */}
          <div className="flex items-center gap-4 pt-1">
            <label className="flex items-center gap-2 cursor-pointer text-slate-300">
              <input
                type="checkbox"
                checked={isPinned}
                onChange={(e) => setIsPinned(e.target.checked)}
                className="w-4 h-4 rounded accent-cyan-500"
              />
              <Pin className="w-3.5 h-3.5 text-cyan-400" />
              <span>پین کردن در بالای لیست موضوعات</span>
            </label>

            <label className="flex items-center gap-2 cursor-pointer text-slate-300">
              <input
                type="checkbox"
                checked={isFavorite}
                onChange={(e) => setIsFavorite(e.target.checked)}
                className="w-4 h-4 rounded accent-amber-500"
              />
              <Star className="w-3.5 h-3.5 text-amber-400" />
              <span>افزودن به برگزیده‌ها</span>
            </label>
          </div>

          {/* Footer Actions */}
          <div className="flex items-center justify-between pt-4 border-t border-slate-800">
            {topic && onDelete ? (
              <button
                type="button"
                onClick={() => {
                  if (window.confirm(`آیا از حذف موضوع «${topic.name}» و کلیه یادداشت‌های آن اطمینان دارید؟`)) {
                    onDelete(topic.id);
                    onClose();
                  }
                }}
                className="px-3 py-1.5 rounded-xl text-xs text-rose-400 hover:bg-rose-500/10 transition cursor-pointer"
              >
                حذف موضوع
              </button>
            ) : <div />}

            <div className="flex items-center gap-2">
              <button
                type="button"
                onClick={onClose}
                className="px-4 py-2 rounded-xl text-slate-400 hover:text-white transition cursor-pointer"
              >
                انصراف
              </button>
              <button
                type="submit"
                className="px-5 py-2 rounded-xl bg-gradient-to-r from-cyan-500 to-blue-600 hover:from-cyan-400 hover:to-blue-500 text-slate-950 font-bold transition shadow-lg shadow-cyan-500/25 cursor-pointer"
              >
                {topic ? 'ذخیره تغییرات' : 'ایجاد موضوع'}
              </button>
            </div>
          </div>

        </form>

      </div>
    </div>
  );
};
