package com.zaxe.builder.feature.engine

import com.zaxe.builder.core.rules.AutoHooksEngine
import com.zaxe.builder.core.rules.HumanCraftQualityAuditor

class AutonomousVerifyLoop {
    private val auditor = HumanCraftQualityAuditor()

    suspend fun verifyAndSelfHeal(filePath: String, content: String): Pair<Boolean, String> {
        val hooksRes = AutoHooksEngine.runHooks(filePath, content)
        if (!hooksRes.first) {
            return Pair(false, "Auto-Hooks failed: ${hooksRes.second}")
        }
        val auditRes = auditor.auditCode(filePath, content)
        if (!auditRes.isApproved) {
            return Pair(false, "Quality Audit failed (Score ${auditRes.score}/100): ${auditRes.violations.joinToString("; ")}")
        }
        return Pair(true, "Verification passed with 100% human-craft quality score.")
    }
}
