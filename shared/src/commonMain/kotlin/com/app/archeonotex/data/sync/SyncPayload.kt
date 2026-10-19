package com.app.archeonotex.data.sync

import kotlinx.datetime.LocalDate
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonObjectBuilder
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put
import kotlin.time.Instant


internal class MalformedRecordException(message: String) : RuntimeException(message)

internal fun JsonObjectBuilder.put(key: String, value: Instant?) { put(key, value?.toString()) }
internal fun JsonObjectBuilder.put(key: String, value: LocalDate?) { put(key, value?.toString()) }

internal class PayloadReader(private val record: SyncRecord) {
    private val o: JsonObject = record.payload

    private fun bad(key: String, why: String): Nothing =
        throw MalformedRecordException("${record.entityType}/${record.entityId}: field '$key' $why")

    private fun prim(key: String): JsonPrimitive? {
        val e = o[key] ?: return null
        if (e is JsonNull) return null
        return e as? JsonPrimitive ?: bad(key, "is not a primitive value")
    }

    private fun required(key: String): JsonPrimitive = prim(key) ?: bad(key, "is required but missing")

    fun string(key: String): String = required(key).content
    fun stringOrNull(key: String): String? = prim(key)?.content
    fun long(key: String): Long = required(key).longOrNull ?: bad(key, "is not an integer")
    fun longOrNull(key: String): Long? = prim(key)?.let { it.longOrNull ?: bad(key, "is not an integer") }
    fun doubleOrNull(key: String): Double? = prim(key)?.let { it.doubleOrNull ?: bad(key, "is not a number") }
    fun bool(key: String): Boolean = required(key).booleanOrNull ?: bad(key, "is not a boolean")

    fun instant(key: String): Instant = parseInstant(key, string(key))
    fun instantOrNull(key: String): Instant? = prim(key)?.let { parseInstant(key, it.content) }
    fun date(key: String): LocalDate = parseDate(key, string(key))
    fun dateOrNull(key: String): LocalDate? = prim(key)?.let { parseDate(key, it.content) }

    fun deletedAt(): Instant? =
        if (!record.deleted) null else instantOrNull("deletedAt") ?: instant("updatedAt")

    private fun parseInstant(key: String, s: String): Instant =
        try { Instant.parse(s) } catch (_: IllegalArgumentException) { bad(key, "is not an ISO-8601 instant: '$s'") }

    private fun parseDate(key: String, s: String): LocalDate =
        try { LocalDate.parse(s) } catch (_: IllegalArgumentException) { bad(key, "is not an ISO-8601 date: '$s'") }
}