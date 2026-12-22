package com.zaxe.builder.feature.engine

import android.content.Context
import java.io.File

class EngineSetupGuard(private val context: Context) {
    private val markerFile = File(context.filesDir, ".zaxe_engine_ready")

    fun isEngineReady(): Boolean {
        return markerFile.exists() && markerFile.length() > 0L
    }

    fun markEngineReady() {
        try {
            if (!markerFile.parentFile.exists()) {
                markerFile.parentFile.mkdirs()
            }
            markerFile.writeText("ZAXE_ENGINE_READY_${System.currentTimeMillis()}")
        } catch (e: Exception) {
            // Safe fallback
        }
    }

    fun exportSnapshot(): File? {
        return try {
            val backupDir = File(context.getExternalFilesDir(null), "ZaxeBuilder/backups")
            if (!backupDir.exists()) backupDir.mkdirs()
            val snap = File(backupDir, "engine_snapshot_${System.currentTimeMillis()}.bak")
            markerFile.copyTo(snap, overwrite = true)
            snap
        } catch (e: Exception) {
            null
        }
    }
}
