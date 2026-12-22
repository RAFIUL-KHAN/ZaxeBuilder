package com.zaxe.builder.core.rules

/**
 * Core rules injector and protected path guard.
 * Ensures automated tasks never overwrite signed keystores or violate security constraints.
 */
object CoreRulesInjector {
    val protectedPaths: Set<String> = setOf(
        "*.jks",
        "*.keystore",
        "secrets.properties",
        ".git"
    )

    fun isPathProtected(path: String): Boolean {
        return protectedPaths.any { pattern ->
            if (pattern.startsWith("*.")) {
                path.endsWith(pattern.removePrefix("*"), ignoreCase = true)
            } else {
                path.contains(pattern, ignoreCase = true)
            }
        }
    }
}
