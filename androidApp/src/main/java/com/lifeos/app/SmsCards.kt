package com.lifeos.app

import android.content.Context
import android.util.AtomicFile
import com.lifeos.core.common.PersianDigits
import com.lifeos.core.common.money.MoneyFormat
import com.lifeos.core.data.DeviceKeys
import com.lifeos.feature.sms.BankType
import com.lifeos.feature.sms.SmsParseResult
import com.lifeos.feature.sms.SmsTransactionDirection
import com.lifeos.feature.sms.extractCardLastFour
import com.lifeos.feature.sms.matchCard
import com.lifeos.feature.sms.parseBankSms
import java.io.File
import java.security.MessageDigest
import java.util.UUID
import org.json.JSONArray
import org.json.JSONObject

internal data class SmsCard(val id: String, val bank: BankType, val sender: String, val lastFour: String)

/** A message read from a registered card's sender. The message text is never stored. */
internal data class SmsItem(
    val key: String, val cardId: String, val time: Long,
    val direction: SmsTransactionDirection?, val amount: String?, val balance: String?,
)

internal data class SmsData(
    val enabled: Boolean = true,
    val cards: List<SmsCard> = emptyList(),
    val items: List<SmsItem> = emptyList(),
)

internal fun senderKey(sender: String): String = PersianDigits.normalize(sender)
    .filterNot { it == ' ' || it == '-' }.lowercase()
    .removePrefix("+").removePrefix("0098").removePrefix("98")

/** Cards and recent results, sealed with their own device key. Nothing here is written to the ledger. */
internal object SmsStore {
    private fun file(context: Context) = AtomicFile(File(context.noBackupFilesDir, "sms.cards"))

    /** Throws when an existing file cannot be read, so that it is never silently overwritten. */
    @Synchronized
    fun load(context: Context): SmsData {
        val file = file(context)
        if (!file.baseFile.exists() && !File(file.baseFile.path + ".bak").exists()) return SmsData()
        val sealed = file.readFully()
        val plain = DeviceKeys.open(DeviceKeys.decryptor(DeviceKeys.Purpose.SMS, sealed), sealed)
        val json = JSONObject(plain.decodeToString())
        fun <T> list(name: String, read: (JSONObject) -> T): List<T> {
            val array = json.getJSONArray(name)
            return List(array.length()) { read(array.getJSONObject(it)) }
        }
        return SmsData(
            json.getBoolean("enabled"),
            list("cards") {
                SmsCard(it.getString("id"), BankType.valueOf(it.getString("bank")), it.getString("sender"),
                    it.getString("lastFour"))
            },
            list("items") {
                SmsItem(it.getString("key"), it.getString("cardId"), it.getLong("time"),
                    it.optString("direction").takeIf(String::isNotEmpty)?.let(SmsTransactionDirection::valueOf),
                    it.optString("amount").takeIf(String::isNotEmpty),
                    it.optString("balance").takeIf(String::isNotEmpty))
            },
        )
    }

    @Synchronized
    fun update(context: Context, change: (SmsData) -> SmsData): SmsData {
        val data = change(load(context))
        val json = JSONObject().put("enabled", data.enabled)
            .put("cards", JSONArray(data.cards.map {
                JSONObject().put("id", it.id).put("bank", it.bank.name).put("sender", it.sender)
                    .put("lastFour", it.lastFour)
            }))
            .put("items", JSONArray(data.items.map {
                JSONObject().put("key", it.key).put("cardId", it.cardId).put("time", it.time)
                    .put("direction", it.direction?.name).put("amount", it.amount).put("balance", it.balance)
            }))
        val sealed = DeviceKeys.seal(DeviceKeys.encryptor(DeviceKeys.Purpose.SMS), json.toString().encodeToByteArray())
        val file = file(context)
        val stream = file.startWrite()
        try {
            stream.write(sealed)
            file.finishWrite(stream)
        } catch (e: Exception) {
            file.failWrite(stream)
            throw e
        }
        return data
    }

    fun newCard(bank: BankType, sender: String, lastFour: String) =
        SmsCard(UUID.randomUUID().toString(), bank, sender.trim(), lastFour)

    /** Messages from senders without a registered card are ignored and leave no trace. */
    @Synchronized
    fun receive(context: Context, sender: String, body: String, time: Long) {
        val data = load(context)
        if (!data.enabled) return
        val matching = data.cards.filter { senderKey(it.sender) == senderKey(sender) }
        if (matching.isEmpty()) return
        val result = parseBankSms(body, sender)
        if (result is SmsParseResult.Rejected) return
        val read = result as? SmsParseResult.Recognized
        // Read from the body so that messages needing review are matched the same way.
        val card = matchCard(matching, extractCardLastFour(body)) { it.lastFour }
        val key = MessageDigest.getInstance("SHA-256").digest("$sender\n$time\n$body".encodeToByteArray())
            .joinToString("") { "%02x".format(it) }
        if (data.items.any { it.key == key }) return
        val item = SmsItem(key, card?.id.orEmpty(), time, read?.direction,
            read?.let { MoneyFormat.tomanDigits(it.amount) }, read?.balance?.let { MoneyFormat.tomanDigits(it) })
        update(context) { it.copy(items = (listOf(item) + it.items).take(50)) }
    }
}
