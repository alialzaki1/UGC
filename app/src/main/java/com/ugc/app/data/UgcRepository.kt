package com.ugc.app.data

import android.content.Context
import com.ugc.app.model.AppData
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

class UgcRepository(context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = false
    }

    private val dataFile = File(context.filesDir, "ugc_data.json")
    private val backupFile = File(context.filesDir, "ugc_data.json.bak")
    private val tmpFile = File(context.filesDir, "ugc_data.json.tmp")

    fun load(): AppData {
        val loaded = readFromFile(dataFile) ?: readFromFile(backupFile)
        if (loaded != null) {
            return loaded
        }
        val initial = AppData(
            courses = SampleData.createCourses(isArabic = true),
            initialized = true
        )
        save(initial)
        return initial
    }

    private fun readFromFile(file: File): AppData? {
        return try {
            if (!file.exists()) return null
            val text = file.readText(Charsets.UTF_8)
            if (text.isBlank()) return null
            json.decodeFromString<AppData>(text)
        } catch (_: Exception) {
            null
        }
    }

    @Synchronized
    fun save(data: AppData) {
        try {
            val encoded = json.encodeToString(data)
            tmpFile.writeText(encoded, Charsets.UTF_8)
            if (dataFile.exists()) {
                dataFile.copyTo(backupFile, overwrite = true)
            }
            if (!tmpFile.renameTo(dataFile)) {
                dataFile.writeText(encoded, Charsets.UTF_8)
                tmpFile.delete()
            }
        } catch (_: Exception) {
            // Keep existing file intact if write fails
        }
    }
}
