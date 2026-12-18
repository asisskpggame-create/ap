import React, { useState } from 'react';
import { 
  Wallet, 
  TrendingDown, 
  TrendingUp, 
  Plus, 
  Trash2, 
  FileText, 
  Building2, 
  Sparkles,
  ArrowDownLeft,
  ArrowUpRight,
  Filter,
  CheckCircle2
} from 'lucide-react';
import { ExpenseItem, BankProfile } from '../types';
import { formatToman, parseBankSms } from '../utils/persianUtils';
import { toPersianDigits } from '../utils/dualCalendarUtils';

interface ExpensesScreenProps {
  expenses: ExpenseItem[];
  onAddExpense: (expense: Omit<ExpenseItem, 'id'>) => void;
  onDeleteExpense: (id: string) => void;
  bankProfiles: BankProfile[];
  onUpdateBankProfiles: (profiles: BankProfile[]) => void;
}

export const ExpensesScreen: React.FC<ExpensesScreenProps> = ({
  expenses,
  onAddExpense,
  onDeleteExpense,
  bankProfiles,
}) => {
  const [filterType, setFilterType] = useState<'all' | 'expense' | 'income'>('all');
  const [isAddOpen, setIsAddOpen] = useState(false);
  const [isSmsOpen, setIsSmsOpen] = useState(false);
  const [smsInput, setSmsInput] = useState('');
  const [smsResult, setSmsResult] = useState<any>(null);

  // Form State
  const [title, setTitle] = useState('');
  const [amount, setAmount] = useState('');
  const [category, setCategory] = useState('خرید');
  const [type, setType] = useState<'expense' | 'income'>('expense');

  const totalExpense = expenses
    .filter(e => e.type === 'expense' || !e.type)
    .reduce((acc, curr) => acc + curr.amount, 0);

  const totalIncome = expenses
    .filter(e => e.type === 'income')
    .reduce((acc, curr) => acc + curr.amount, 0);

  const filteredExpenses = expenses.filter(e => {
    if (filterType === 'all') return true;
    if (filterType === 'income') return e.type === 'income';
    return e.type === 'expense' || !e.type;
  });

  const handleManualAdd = (e: React.FormEvent) => {
    e.preventDefault();
    const parsedAmount = parseInt(amount.replace(/[^0-9]/g, ''), 10);
    if (!title.trim() || isNaN(parsedAmount) || parsedAmount <= 0) return;

    onAddExpense({
      title: title.trim(),
      amount: parsedAmount,
      category,
      type,
      date: '۱۴۰۵/۰۸/۰۵',
      isSmsParsed: false
    });

    setTitle('');
    setAmount('');
    setIsAddOpen(false);
  };

  const handleParseSms = () => {
    if (!smsInput.trim()) return;
    const parsed = parseBankSms(smsInput, { customProfiles: bankProfiles, existingExpenses: expenses });
    if (parsed && parsed.amount > 0) {
      setSmsResult(parsed);
    } else {
      setSmsResult({ error: 'الگوی پیامک بانکی شناسایی نشد' });
    }
  };

  const handleConfirmSms = () => {
    if (!smsResult || smsResult.error) return;
    onAddExpense({
      title: smsResult.merchant || `${smsResult.bankName} - تراکنش هوشمند`,
      amount: smsResult.amount,
      category: 'پیامک بانکی',
      type: smsResult.type,
      date: '۱۴۰۵/۰۸/۰۵',
      bankName: smsResult.bankName,
      trackingCode: smsResult.trackingCode,
      rawSms: smsInput,
      isSmsParsed: true
    });
    setSmsInput('');
    setSmsResult(null);
    setIsSmsOpen(false);
  };

  return (
    <div className="space-y-6 font-['Vazirmatn',sans-serif]">
      {/* Header */}
      <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4">
        <div>
          <h1 className="text-xl sm:text-2xl font-bold text-slate-100 flex items-center gap-2">
            <Wallet className="w-6 h-6 text-cyan-400" />
            <span>مدیریت مالی و هزینه‌ها</span>
          </h1>
          <p className="text-xs sm:text-sm text-slate-400">ثبت دستی یا اسکن هوشمند پیامک‌های بانکی کشور</p>
        </div>
        <div className="flex items-center gap-2 w-full sm:w-auto">
          <button
            onClick={() => setIsSmsOpen(true)}
            className="flex-1 sm:flex-initial px-3 sm:px-4 py-2 bg-gradient-to-r from-blue-600 to-indigo-600 text-white rounded-xl text-xs sm:text-sm font-medium hover:from-blue-500 hover:to-indigo-500 transition-all flex items-center justify-center gap-2 shadow-lg shadow-blue-500/20"
          >
            <Sparkles className="w-4 h-4 text-cyan-300" />
            <span>اسکن پیامک بانک</span>
          </button>
          <button
            onClick={() => setIsAddOpen(true)}
            className="flex-1 sm:flex-initial px-3 sm:px-4 py-2 bg-gradient-to-r from-cyan-500 to-blue-600 text-white rounded-xl text-xs sm:text-sm font-medium hover:from-cyan-400 hover:to-blue-500 transition-all flex items-center justify-center gap-2 shadow-lg shadow-cyan-500/20"
          >
            <Plus className="w-4 h-4" />
            <span>ثبت هزینه / واریز</span>
          </button>
        </div>
      </div>

      {/* Financial Summary Cards */}
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
        <div className="glass-card rounded-2xl p-5 border border-slate-800">
          <div className="flex items-center justify-between">
            <span className="text-xs text-slate-400">مجموع برداشت / هزینه</span>
            <div className="w-8 h-8 rounded-xl bg-rose-500/10 text-rose-400 flex items-center justify-center">
              <TrendingDown className="w-4 h-4" />
            </div>
          </div>
          <p className="text-xl sm:text-2xl font-bold text-rose-400 mt-2">
            {formatToman(totalExpense)}
          </p>
        </div>

        <div className="glass-card rounded-2xl p-5 border border-slate-800">
          <div className="flex items-center justify-between">
            <span className="text-xs text-slate-400">مجموع واریزها</span>
            <div className="w-8 h-8 rounded-xl bg-emerald-500/10 text-emerald-400 flex items-center justify-center">
              <TrendingUp className="w-4 h-4" />
            </div>
          </div>
          <p className="text-xl sm:text-2xl font-bold text-emerald-400 mt-2">
            {formatToman(totalIncome)}
          </p>
        </div>

        <div className="glass-card rounded-2xl p-5 border border-slate-800">
          <div className="flex items-center justify-between">
            <span className="text-xs text-slate-400">تعداد کل تراکنش‌ها</span>
            <div className="w-8 h-8 rounded-xl bg-cyan-500/10 text-cyan-400 flex items-center justify-center">
              <FileText className="w-4 h-4" />
            </div>
          </div>
          <p className="text-xl sm:text-2xl font-bold text-cyan-400 mt-2">
            {toPersianDigits(expenses.length)} مورد
          </p>
        </div>
      </div>

      {/* Filter and List */}
      <div className="glass-card rounded-2xl p-4 sm:p-6 border border-slate-800">
        <div className="flex items-center justify-between border-b border-slate-800/80 pb-4 mb-4">
          <h2 className="text-sm sm:text-base font-semibold text-slate-200">ریز تراکنش‌ها</h2>
          <div className="flex items-center gap-1 bg-slate-900/60 p-1 rounded-xl border border-slate-800">
            <button
              onClick={() => setFilterType('all')}
              className={`px-3 py-1 rounded-lg text-xs font-medium transition-all ${
                filterType === 'all' ? 'bg-cyan-500 text-white' : 'text-slate-400 hover:text-slate-200'
              }`}
            >
              همه
            </button>
            <button
              onClick={() => setFilterType('expense')}
              className={`px-3 py-1 rounded-lg text-xs font-medium transition-all ${
                filterType === 'expense' ? 'bg-rose-500 text-white' : 'text-slate-400 hover:text-slate-200'
              }`}
            >
              هزینه‌ها
            </button>
            <button
              onClick={() => setFilterType('income')}
              className={`px-3 py-1 rounded-lg text-xs font-medium transition-all ${
                filterType === 'income' ? 'bg-emerald-500 text-white' : 'text-slate-400 hover:text-slate-200'
              }`}
            >
              واریزها
            </button>
          </div>
        </div>

        {filteredExpenses.length === 0 ? (
          <div className="text-center py-12 text-slate-500 text-sm">
            هیچ تراکنشی در این دسته‌بندی ثبت نشده است.
          </div>
        ) : (
          <div className="space-y-3">
            {filteredExpenses.map((item) => {
              const isIncome = item.type === 'income';
              return (
                <div
                  key={item.id}
                  className="flex items-center justify-between p-3.5 rounded-xl bg-slate-900/50 hover:bg-slate-900/80 border border-slate-800/70 transition-all"
                >
                  <div className="flex items-center gap-3">
                    <div className={`w-9 h-9 rounded-xl flex items-center justify-center ${
                      isIncome ? 'bg-emerald-500/10 text-emerald-400' : 'bg-rose-500/10 text-rose-400'
                    }`}>
                      {isIncome ? <ArrowDownLeft className="w-5 h-5" /> : <ArrowUpRight className="w-5 h-5" />}
                    </div>
                    <div>
                      <p className="text-sm font-semibold text-slate-200">{item.title}</p>
                      <div className="flex items-center gap-2 mt-0.5">
                        <span className="text-[11px] text-slate-400">{item.date}</span>
                        {item.bankName && (
                          <span className="text-[10px] bg-slate-800 text-slate-300 px-1.5 py-0.5 rounded border border-slate-700">
                            {item.bankName}
                          </span>
                        )}
                        {item.trackingCode && (
                          <span className="text-[10px] text-slate-500 font-mono">
                            پیگیری: {toPersianDigits(item.trackingCode)}
                          </span>
                        )}
                      </div>
                    </div>
                  </div>

                  <div className="flex items-center gap-3">
                    <span className={`text-sm sm:text-base font-bold font-mono ${
                      isIncome ? 'text-emerald-400' : 'text-rose-400'
                    }`}>
                      {isIncome ? '+' : '-'}{formatToman(item.amount)}
                    </span>
                    <button
                      onClick={() => onDeleteExpense(item.id)}
                      className="p-1.5 text-slate-500 hover:text-rose-400 transition-colors"
                      title="حذف"
                    >
                      <Trash2 className="w-4 h-4" />
                    </button>
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </div>

      {/* Manual Add Modal */}
      {isAddOpen && (
        <div className="fixed inset-0 bg-black/70 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="glass-card rounded-2xl p-6 border border-slate-700 max-w-md w-full bg-slate-900">
            <h3 className="text-lg font-bold text-slate-100 mb-4">ثبت تراکنش مالی جدید</h3>
            <form onSubmit={handleManualAdd} className="space-y-4">
              <div>
                <label className="text-xs text-slate-400 block mb-1">نوع تراکنش</label>
                <div className="grid grid-cols-2 gap-2">
                  <button
                    type="button"
                    onClick={() => setType('expense')}
                    className={`py-2 rounded-xl text-xs font-semibold ${
                      type === 'expense' ? 'bg-rose-500 text-white' : 'bg-slate-800 text-slate-300'
                    }`}
                  >
                    هزینه / برداشت
                  </button>
                  <button
                    type="button"
                    onClick={() => setType('income')}
                    className={`py-2 rounded-xl text-xs font-semibold ${
                      type === 'income' ? 'bg-emerald-500 text-white' : 'bg-slate-800 text-slate-300'
                    }`}
                  >
                    درآمد / واریز
                  </button>
                </div>
              </div>
              <div>
                <label className="text-xs text-slate-400 block mb-1">عنوان تراکنش</label>
                <input
                  type="text"
                  value={title}
                  onChange={(e) => setTitle(e.target.value)}
                  placeholder="مثال: خرید خواربار، حقوق ماهانه"
                  className="w-full bg-slate-800 border border-slate-700 rounded-xl px-3 py-2 text-sm text-slate-200 focus:outline-none focus:border-cyan-500"
                  required
                />
              </div>
              <div>
                <label className="text-xs text-slate-400 block mb-1">مبلغ (تومان)</label>
                <input
                  type="number"
                  value={amount}
                  onChange={(e) => setAmount(e.target.value)}
                  placeholder="مثال: 450000"
                  className="w-full bg-slate-800 border border-slate-700 rounded-xl px-3 py-2 text-sm text-slate-200 focus:outline-none focus:border-cyan-500 font-mono"
                  required
                />
              </div>
              <div>
                <label className="text-xs text-slate-400 block mb-1">دسته‌بندی</label>
                <select
                  value={category}
                  onChange={(e) => setCategory(e.target.value)}
                  className="w-full bg-slate-800 border border-slate-700 rounded-xl px-3 py-2 text-sm text-slate-200 focus:outline-none focus:border-cyan-500"
                >
                  <option value="خرید">خرید روزمره</option>
                  <option value="غذا">غذا و کافه</option>
                  <option value="حمل و نقل">حمل و نقل</option>
                  <option value="قبوض">قبوض و شارژ</option>
                  <option value="آموزش">آموزش و کتاب</option>
                  <option value="سایر">سایر موارد</option>
                </select>
              </div>
              <div className="flex items-center justify-end gap-2 pt-3">
                <button
                  type="button"
                  onClick={() => setIsAddOpen(false)}
                  className="px-4 py-2 bg-slate-800 text-slate-300 rounded-xl text-xs hover:bg-slate-700"
                >
                  انصراف
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 bg-cyan-500 text-white rounded-xl text-xs font-semibold hover:bg-cyan-400"
                >
                  ذخیره تراکنش
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* SMS Scanner Modal */}
      {isSmsOpen && (
        <div className="fixed inset-0 bg-black/70 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="glass-card rounded-2xl p-6 border border-slate-700 max-w-lg w-full bg-slate-900">
            <h3 className="text-lg font-bold text-slate-100 mb-2 flex items-center gap-2">
              <Sparkles className="w-5 h-5 text-cyan-400" />
              <span>تحلیل خودکار پیامک بانک</span>
            </h3>
            <p className="text-xs text-slate-400 mb-4">
              متن کامل پیامک ارسالی بانک (ملت، سامان، ملی، بلو و...) را پیست کنید:
            </p>
            <textarea
              rows={4}
              value={smsInput}
              onChange={(e) => setSmsInput(e.target.value)}
              placeholder="مثال: بانک ملت - برداشت مبلغ ۱,۲۵۰,۰۰۰ ریال از حساب ... در تاریخ ... پذیرنده فروشگاه رفاه"
              className="w-full bg-slate-800 border border-slate-700 rounded-xl p-3 text-xs sm:text-sm text-slate-200 focus:outline-none focus:border-cyan-500 font-sans"
            />
            <div className="flex items-center justify-between mt-3">
              <button
                type="button"
                onClick={handleParseSms}
                className="px-4 py-2 bg-blue-600 text-white rounded-xl text-xs font-semibold hover:bg-blue-500"
              >
                تحلیل و استخراج اطلاعات
              </button>
              <button
                type="button"
                onClick={() => {
                  setIsSmsOpen(false);
                  setSmsResult(null);
                  setSmsInput('');
                }}
                className="px-4 py-2 bg-slate-800 text-slate-300 rounded-xl text-xs hover:bg-slate-700"
              >
                بستن
              </button>
            </div>

            {smsResult && !smsResult.error && (
              <div className="mt-4 p-4 rounded-xl bg-cyan-950/40 border border-cyan-500/30 space-y-2">
                <div className="flex items-center justify-between">
                  <span className="text-xs text-cyan-300 font-semibold">{smsResult.bankName}</span>
                  <span className={`text-xs px-2 py-0.5 rounded font-bold ${
                    smsResult.type === 'income' ? 'bg-emerald-500/20 text-emerald-400' : 'bg-rose-500/20 text-rose-400'
                  }`}>
                    {smsResult.type === 'income' ? 'واریز' : 'برداشت'}
                  </span>
                </div>
                <p className="text-base font-bold text-white font-mono">
                  {formatToman(smsResult.amount)}
                </p>
                {smsResult.merchant && (
                  <p className="text-xs text-slate-300">پذیرنده/محل: {smsResult.merchant}</p>
                )}
                {smsResult.trackingCode && (
                  <p className="text-xs text-slate-400">کد پیگیری: {smsResult.trackingCode}</p>
                )}
                <button
                  type="button"
                  onClick={handleConfirmSms}
                  className="w-full mt-2 py-2 bg-emerald-600 hover:bg-emerald-500 text-white text-xs font-bold rounded-xl flex items-center justify-center gap-1"
                >
                  <CheckCircle2 className="w-4 h-4" />
                  <span>تایید و افزودن به هزینه‌ها</span>
                </button>
              </div>
            )}

            {smsResult?.error && (
              <p className="mt-3 text-xs text-rose-400 bg-rose-500/10 p-2 rounded-lg border border-rose-500/20">
                {smsResult.error}
              </p>
            )}
          </div>
        </div>
      )}
    </div>
  );
};
