package com.zaxe.builder.feature.chat

data class AttachedItem(
    val id: String,
    val name: String,
    val type: String, // "IMAGE" or "FILE"
    val payload: String
)

enum class AgentPermissionMode(val label: String) {
    ALLOW_ALL("Allow All"),
    ASK_BEFORE_EDIT("Ask Edit"),
    PLAN_ONLY("Plan Only")
}

class AttachmentPickerManager {
    fun createTextAttachment(name: String, content: String): AttachedItem {
        val capped = if (content.length > 20000) content.take(20000) + "\n...[truncated]" else content
        return AttachedItem(
            id = "att_${System.currentTimeMillis()}",
            name = name,
            type = "FILE",
            payload = capped
        )
    }
}
