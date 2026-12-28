package com.lifeos.core.domain.finance

import com.lifeos.core.common.calendar.JalaliDate
import com.lifeos.core.common.money.Money
import com.lifeos.core.domain.model.Budget
import kotlinx.datetime.LocalDate

/** The Jalali month that contains a given civil date, with its inclusive Gregorian [range]. */
data class CurrentJalaliMonth(val year: Int, val month: Int, val range: DateRange)

/**
 * The WHOLE Jalali month that contains [today] (including the days after [today]); null if the calendar engine
 * cannot build its range. Single source for "this month" so the finance home and the dashboard card cannot drift
 * apart (closes D-20). No clock: the caller supplies [today] in Iran's zone.
 */
fun currentJalaliMonth(today: LocalDate): CurrentJalaliMonth? {
    val jalali = JalaliDate.fromGregorian(today)
    val range = jalaliMonthRange(jalali.year, jalali.month) ?: return null
    return CurrentJalaliMonth(jalali.year, jalali.month, range)
}

/**
 * The monthly cap passed to Safe-to-Spend: the SUM of all budget limits, or null when there is no budget
 * (PROGRESS P3-1b assumption 1, to be confirmed). Throws `ArithmeticException` on Long overflow (see [Money.plus]);
 * callers turn that into a failed state.
 */
fun monthlyBudgetCap(budgets: List<Budget>): Money? =
    if (budgets.isEmpty()) null else budgets.fold(Money.zero()) { sum, budget -> sum + budget.monthlyLimit }
