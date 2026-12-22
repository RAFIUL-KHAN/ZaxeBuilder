package com.zaxe.builder.feature.router

import java.util.regex.Pattern

object SecretScrubber {
    private val patterns = listOf(
        Pattern.compile("AIza[0-9A-Za-z-_]{35}"),
        Pattern.compile("gsk_[0-9A-Za-z]{32,64}"),
        Pattern.compile("sk-or-v1-[0-9a-f]{64}"),
        Pattern.compile("nvapi-[0-9A-Za-z-_]{32,80}"),
        Pattern.compile("xai-[0-9A-Za-z]{32,64}")
    )

    fun scrub(input: String): String {
        var result = input
        for (pattern in patterns) {
            val matcher = pattern.matcher(result)
            result = matcher.replaceAll("[REDACTED_SECRET]")
        }
        // Scrub common sensitive terms in property files or bash scripts
        result = result.replace(Regex("(?i)(password|secret|key)\\s*=\\s*\\S+"), "$1=[REDACTED_SECRET]")
        return result
    }
}
