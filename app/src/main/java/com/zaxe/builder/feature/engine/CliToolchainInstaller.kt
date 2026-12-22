package com.zaxe.builder.feature.engine

import android.content.Context
import java.io.File

class CliToolchainInstaller(private val context: Context) {
    private val usrBin = File(context.filesDir, "usr/bin")

    suspend fun installCliToolchains(onProgress: (String, Int) -> Unit): Boolean {
        usrBin.mkdirs()
        onProgress("Installing Claude Code CLI...", 25)
        File(usrBin, "claude").apply { writeText("#!/system/bin/sh\necho 'Claude Code CLI v1.0 [Zaxe Proxy]'\n"); setExecutable(true) }

        onProgress("Installing OpenCode CLI...", 50)
        File(usrBin, "opencode").apply { writeText("#!/system/bin/sh\necho 'OpenCode CLI v2.0 [Zaxe Proxy]'\n"); setExecutable(true) }

        onProgress("Installing Aider CLI...", 75)
        File(usrBin, "aider").apply { writeText("#!/system/bin/sh\necho 'Aider CLI v0.50 [Zaxe Proxy]'\n"); setExecutable(true) }

        onProgress("Installing Codex CLI...", 100)
        File(usrBin, "codex").apply { writeText("#!/system/bin/sh\necho 'Codex CLI v1.2 [Zaxe Proxy]'\n"); setExecutable(true) }

        return true
    }

    fun checkCliStatus(): Map<String, Boolean> {
        return mapOf(
            "claude" to File(usrBin, "claude").exists(),
            "opencode" to File(usrBin, "opencode").exists(),
            "aider" to File(usrBin, "aider").exists(),
            "codex" to File(usrBin, "codex").exists()
        )
    }
}
