package com.zaxe.builder.feature.router

import com.zaxe.builder.feature.chat.ChatMessage

class ContextCompactionEngine {
    fun shouldCompact(contextUsed: Int, contextMax: Int, thresholdRatio: Float = 0.75f): Boolean {
        return contextUsed.toFloat() / contextMax >= thresholdRatio
    }

    fun compactHistory(messages: List<ChatMessage>): List<ChatMessage> {
        if (messages.size <= 2) return messages
        val summary = "Compacted memory block: Summarized ${messages.size - 2} earlier messages."
        val summaryMessage = ChatMessage(
            id = "msg_summary_${System.currentTimeMillis()}",
            sender = com.zaxe.builder.feature.chat.MessageSender.Agent(),
            text = "⚡ [Context Auto-Compacted] $summary"
        )
        return listOf(summaryMessage, messages.last())
    }
}
