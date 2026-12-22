package com.zaxe.builder.feature.projects

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class KnowledgeEntry(
    val id: String,
    val category: String,
    val lesson: String,
    val timestamp: Long = System.currentTimeMillis()
)

class KnowledgeBaseManager(context: Context, projectName: String) {
    private val kbFile = File(context.filesDir, "knowledge/$projectName.json")
    private val json = Json { ignoreUnknownKeys = true }

    fun loadEntries(): List<KnowledgeEntry> {
        if (!kbFile.exists()) return emptyList()
        return try {
            json.decodeFromString(kbFile.readText())
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun addEntry(category: String, lesson: String) {
        val current = loadEntries().toMutableList()
        current.add(KnowledgeEntry(id = "kb_${System.currentTimeMillis()}", category = category, lesson = lesson))
        kbFile.parentFile?.mkdirs()
        kbFile.writeText(json.encodeToString(current))
    }
}
