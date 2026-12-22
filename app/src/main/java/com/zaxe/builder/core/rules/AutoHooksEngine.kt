package com.zaxe.builder.core.rules

import com.zaxe.builder.feature.router.SecretScrubber

object AutoHooksEngine {
    fun runHooks(filePath: String, content: String): Pair<Boolean, String> {
        // Protected path check
        if (CoreRulesInjector.isPathProtected(filePath)) {
            return Pair(false, "AUTO-HOOK ERROR: Path '$filePath' is protected by core rules.")
        }

        // Secret leak check
        val scrubbed = SecretScrubber.scrub(content)
        if (scrubbed.contains("[REDACTED_SECRET]")) {
            return Pair(false, "AUTO-HOOK ERROR: Potential secret key leak detected in $filePath.")
        }

        // Brace balance check for kotlin/java/kts/json
        if (filePath.endsWith(".kt") || filePath.endsWith(".kts") || filePath.endsWith(".java") || filePath.endsWith(".json")) {
            val bs = content.count { it == '{' } - content.count { it == '}' }
            val pr = content.count { it == '(' } - content.count { it == ')' }
            val sq = content.count { it == '[' } - content.count { it == ']' }
            if (bs != 0 || pr != 0 || sq != 0) {
                return Pair(false, "AUTO-HOOK ERROR: Unbalanced syntax in $filePath (braces=$bs, parens=$pr, brackets=$sq).")
            }
        }

        return Pair(true, "All auto-hooks passed successfully.")
    }
}
