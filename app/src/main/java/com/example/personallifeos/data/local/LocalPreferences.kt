package com.example.personallifeos.data.local

import android.content.Context
import com.example.personallifeos.data.model.*
import org.json.JSONArray
import org.json.JSONObject

/** App-private durable state for settings and small collections that were held only in RAM. */
class LocalPreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("life_os_local_v1", Context.MODE_PRIVATE)

    var smsEnabled: Boolean
        get() = prefs.getBoolean("sms_enabled", false)
        set(value) { prefs.edit().putBoolean("sms_enabled", value).apply() }

    private fun <T> read(name: String, decode: (JSONObject) -> T): List<T> {
        val raw = prefs.getString(name, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).map { decode(array.getJSONObject(it)) }
        } catch (_: Exception) {
            // Preserve the original value for recovery rather than silently deleting it.
            emptyList()
        }
    }

    private fun <T> write(name: String, items: List<T>, encode: (T) -> JSONObject) {
        val array = JSONArray()
        items.forEach { array.put(encode(it)) }
        prefs.edit().putString(name, array.toString()).apply()
    }

    fun goals() = read("goals") { o -> GoalItem(
        o.getString("id"), o.getString("title"), o.getString("description"), o.getString("targetDate"),
        o.getInt("progress"), o.getString("nextAction"), TaskCategory.valueOf(o.getString("category")),
        if (o.isNull("targetBudget")) null else o.getLong("targetBudget")
    ) }
    fun saveGoals(items: List<GoalItem>) = write("goals", items) { g -> JSONObject().apply {
        put("id", g.id); put("title", g.title); put("description", g.description); put("targetDate", g.targetDate)
        put("progress", g.progressPercent); put("nextAction", g.nextAction); put("category", g.category.name)
        put("targetBudget", g.targetBudgetToman ?: JSONObject.NULL)
    } }

    fun budgets() = read("budgets") { o -> CategoryBudget(o.getString("category"), o.getLong("limit")) }
    fun saveBudgets(items: List<CategoryBudget>) = write("budgets", items) { b -> JSONObject().apply {
        put("category", b.category); put("limit", b.monthlyLimitToman)
    } }

    fun recurring() = read("recurring") { o -> RecurringExpenseItem(
        o.getString("id"), o.getString("title"), o.getLong("amount"), o.getString("category"),
        RecurringFrequency.valueOf(o.getString("frequency")), o.getString("nextDueDate"), o.getBoolean("active"),
        o.getString("note"), o.getString("createdAt")
    ) }
    fun saveRecurring(items: List<RecurringExpenseItem>) = write("recurring", items) { r -> JSONObject().apply {
        put("id", r.id); put("title", r.title); put("amount", r.amount); put("category", r.category)
        put("frequency", r.frequency.name); put("nextDueDate", r.nextDueDate); put("active", r.isActive)
        put("note", r.note); put("createdAt", r.createdAt)
    } }

    fun clear() { prefs.edit().clear().apply() }
}
