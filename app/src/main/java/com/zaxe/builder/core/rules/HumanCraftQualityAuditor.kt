package com.zaxe.builder.core.rules

data class QualityAuditReport(
    val score: Int,
    val violations: List<String>,
    val isApproved: Boolean
)

class HumanCraftQualityAuditor {
    fun auditCode(filePath: String, content: String): QualityAuditReport {
        val violations = mutableListOf<String>()
        if (content.contains("TODO", ignoreCase = true)) {
            violations.add("$filePath: Contains unresolved TODO marker.")
        }
        if (content.contains("Placeholder", ignoreCase = true) || content.contains("Lorem ipsum", ignoreCase = true)) {
            violations.add("$filePath: Contains fake placeholder text.")
        }
        if (content.contains("color = Color(0xFF6200EE)", ignoreCase = true)) {
            violations.add("$filePath: Uses forbidden generic neon purple gradient / material default color.")
        }

        val score = maxOf(0, 100 - (violations.size * 25))
        return QualityAuditReport(
            score = score,
            violations = violations,
            isApproved = score >= 95
        )
    }
}
