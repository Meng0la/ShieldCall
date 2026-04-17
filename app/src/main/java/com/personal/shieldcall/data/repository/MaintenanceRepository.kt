package com.personal.shieldcall.data.repository

import android.content.Context
import com.personal.shieldcall.data.db.ShieldCallDatabase
import com.personal.shieldcall.data.db.entity.BlacklistEntity
import com.personal.shieldcall.data.db.entity.BlockedCallEntity
import com.personal.shieldcall.data.db.entity.SmsHistoryEntity
import com.personal.shieldcall.data.db.entity.WhitelistEntity
import com.personal.shieldcall.domain.model.BlockReason
import com.personal.shieldcall.domain.model.EntryType
import com.personal.shieldcall.domain.model.RuleAction
import com.personal.shieldcall.domain.model.SmsStatus
import dagger.hilt.android.qualifiers.ApplicationContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MaintenanceRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: ShieldCallDatabase,
    private val blockedCallRepository: BlockedCallRepository,
    private val smsHistoryRepository: SmsHistoryRepository,
    private val listRepository: ListRepository
) {
    suspend fun clearLocalDatabase() {
        database.clearAllTables()
    }

    suspend fun exportBlockedCallsCsv(): File {
        val dir = File(context.getExternalFilesDir(null), "exports").also { it.mkdirs() }
        val file = File(dir, "shieldcall_historico.csv")
        val header = "id,numero,normalizado,data_epoch,reason,regra,acao,sms_status,erro\n"
        val rows = blockedCallRepository.getAllOnce().joinToString(separator = "\n") { record ->
            listOf(
                record.id.toString(),
                record.phoneNumber.orEmpty(),
                record.normalizedNumber.orEmpty(),
                record.occurredAtEpochMillis.toString(),
                record.reason.name,
                record.appliedRule,
                record.action.name,
                record.smsStatus.name,
                record.errorMessage.orEmpty()
            ).joinToString(",") { it.csvEscape() }
        }
        file.writeText(header + rows)
        return file
    }

    suspend fun createLocalBackup(): File {
        val dir = File(context.getExternalFilesDir(null), "backups").also { it.mkdirs() }
        val file = File(dir, "shieldcall_backup.json")
        val whitelist = listRepository.whitelistOnce()
        val blacklist = listRepository.blacklistOnce()
        val blocked = blockedCallRepository.getAllOnce()
        val sms = smsHistoryRepository.getAllOnce()
        val json = JSONObject().apply {
            put("version", 1)
            put("whitelist", JSONArray().apply {
                whitelist.forEach { entry ->
                    put(JSONObject().put("value", entry.value).put("type", entry.type.name).put("note", entry.note).put("neverBlock", entry.neverBlock))
                }
            })
            put("blacklist", JSONArray().apply {
                blacklist.forEach { entry ->
                    put(JSONObject().put("value", entry.value).put("type", entry.type.name).put("note", entry.note))
                }
            })
            put("blocked_calls", JSONArray().apply {
                blocked.forEach { record ->
                    put(
                        JSONObject()
                            .put("phoneNumber", record.phoneNumber)
                            .put("normalizedNumber", record.normalizedNumber)
                            .put("occurredAtEpochMillis", record.occurredAtEpochMillis)
                            .put("reason", record.reason.name)
                            .put("appliedRule", record.appliedRule)
                            .put("action", record.action.name)
                            .put("smsStatus", record.smsStatus.name)
                            .put("errorMessage", record.errorMessage)
                    )
                }
            })
            put("sms_history", JSONArray().apply {
                sms.forEach { record ->
                    put(
                        JSONObject()
                            .put("phoneNumber", record.phoneNumber)
                            .put("normalizedNumber", record.normalizedNumber)
                            .put("message", record.message)
                            .put("attemptedAtEpochMillis", record.attemptedAtEpochMillis)
                            .put("status", record.status.name)
                            .put("errorMessage", record.errorMessage)
                    )
                }
            })
        }
        file.writeText(json.toString(2))
        return file
    }

    suspend fun restoreLatestBackup(): File? {
        val file = File(File(context.getExternalFilesDir(null), "backups"), "shieldcall_backup.json")
        if (!file.exists()) return null
        val json = JSONObject(file.readText())
        database.clearAllTables()
        val now = System.currentTimeMillis()

        json.optJSONArray("whitelist")?.forEachObject { item ->
            database.whitelistDao().upsert(
                WhitelistEntity(
                    value = item.optString("value"),
                    type = item.optString("type", EntryType.NUMBER.name),
                    note = item.optString("note"),
                    neverBlock = item.optBoolean("neverBlock", true),
                    createdAtEpochMillis = now
                )
            )
        }
        json.optJSONArray("blacklist")?.forEachObject { item ->
            database.blacklistDao().upsert(
                BlacklistEntity(
                    value = item.optString("value"),
                    type = item.optString("type", EntryType.NUMBER.name),
                    note = item.optString("note"),
                    createdAtEpochMillis = now
                )
            )
        }
        json.optJSONArray("blocked_calls")?.forEachObject { item ->
            database.blockedCallDao().insert(
                BlockedCallEntity(
                    phoneNumber = item.optNullableString("phoneNumber"),
                    normalizedNumber = item.optNullableString("normalizedNumber"),
                    occurredAtEpochMillis = item.optLong("occurredAtEpochMillis", now),
                    reason = item.optString("reason", BlockReason.NONE.name),
                    appliedRule = item.optString("appliedRule"),
                    action = item.optString("action", RuleAction.ALLOW.name),
                    smsStatus = item.optString("smsStatus", SmsStatus.NOT_APPLICABLE.name),
                    errorMessage = item.optNullableString("errorMessage")
                )
            )
        }
        json.optJSONArray("sms_history")?.forEachObject { item ->
            database.smsHistoryDao().insert(
                SmsHistoryEntity(
                    phoneNumber = item.optString("phoneNumber"),
                    normalizedNumber = item.optString("normalizedNumber"),
                    message = item.optString("message"),
                    attemptedAtEpochMillis = item.optLong("attemptedAtEpochMillis", now),
                    status = item.optString("status", SmsStatus.NOT_APPLICABLE.name),
                    errorMessage = item.optNullableString("errorMessage")
                )
            )
        }
        return file
    }

    suspend fun seedDemoData() {
        val now = System.currentTimeMillis()
        listRepository.addWhitelist("+5511999990000", EntryType.NUMBER, "Contato pessoal", true)
        listRepository.addBlacklist("+55114004", EntryType.PREFIX, "Prefixo indesejado")
        database.blockedCallDao().insert(
            BlockedCallEntity(
                phoneNumber = "+551140040000",
                normalizedNumber = "+551140040000",
                occurredAtEpochMillis = now - 60_000,
                reason = BlockReason.BLACKLIST.name,
                appliedRule = "Dados de teste",
                action = RuleAction.BLOCK.name,
                smsStatus = SmsStatus.FALLBACK_READY.name
            )
        )
        database.smsHistoryDao().insert(
            SmsHistoryEntity(
                phoneNumber = "+551140040000",
                normalizedNumber = "+551140040000",
                message = "Olá. No momento não recebo chamadas de números não salvos.",
                attemptedAtEpochMillis = now - 30_000,
                status = SmsStatus.FALLBACK_READY.name
            )
        )
    }

    private fun String.csvEscape(): String {
        val escaped = replace("\"", "\"\"")
        return "\"$escaped\""
    }

    private inline fun JSONArray.forEachObject(block: (JSONObject) -> Unit) {
        for (index in 0 until length()) {
            optJSONObject(index)?.let(block)
        }
    }

    private fun JSONObject.optNullableString(name: String): String? {
        if (!has(name) || isNull(name)) return null
        return optString(name)
    }
}
