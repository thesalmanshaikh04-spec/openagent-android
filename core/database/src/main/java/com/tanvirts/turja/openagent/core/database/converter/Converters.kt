package com.tanvirts.turja.openagent.core.database.converter

import androidx.room.TypeConverter
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import java.time.Instant
import java.util.Base64

object Converters {

    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    @JvmStatic
    fun fromInstant(value: Instant?): Long? = value?.toEpochMilli()

    @TypeConverter
    @JvmStatic
    fun toInstant(value: Long?): Instant? = value?.let { Instant.ofEpochMilli(it) }

    @TypeConverter
    @JvmStatic
    fun fromStringList(value: List<String>?): String? = value?.let { json.encodeToString(it) }

    @TypeConverter
    @JvmStatic
    fun toStringList(value: String?): List<String>? = value?.let {
        json.decodeFromString<List<String>>(it)
    }

    @TypeConverter
    @JvmStatic
    fun fromJsonObject(value: JsonObject?): String? =
        value?.let { json.encodeToString(JsonElement.serializer(), it) }

    @TypeConverter
    @JvmStatic
    fun toJsonObject(value: String?): JsonObject? = value?.let {
        json.decodeFromString<JsonObject>(it)
    }

    @TypeConverter
    @JvmStatic
    fun fromByteArray(value: ByteArray?): String? =
        value?.let { Base64.getEncoder().encodeToString(it) }

    @TypeConverter
    @JvmStatic
    fun toByteArray(value: String?): ByteArray? =
        value?.let { Base64.getDecoder().decode(it) }
}
