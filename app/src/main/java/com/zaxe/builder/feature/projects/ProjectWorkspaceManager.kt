package com.zaxe.builder.feature.projects

import android.content.Context
import java.io.File

data class ProjectTemplate(
    val id: String,
    val name: String,
    val description: String,
    val starterFiles: Map<String, String>
)

class ProjectWorkspaceManager(private val context: Context) {
    val availableTemplates = listOf(
        ProjectTemplate(
            id = "liquid_glass",
            name = "Liquid Glass Android App",
            description = "Production-grade Jetpack Compose app with Haze 2.2.0 glass tokens.",
            starterFiles = mapOf(
                "app/src/main/java/com/sample/App.kt" to "package com.sample\n\nclass App {}\n",
                "README.md" to "# Liquid Glass Android App\n"
            )
        ),
        ProjectTemplate(
            id = "shizuku_tool",
            name = "Shizuku System Tool",
            description = "Root/Shizuku privileged background automation utility.",
            starterFiles = mapOf(
                "src/main/java/com/tool/ShizukuWorker.kt" to "package com.tool\n\nclass ShizukuWorker {}\n"
            )
        )
    )

    fun createProject(template: ProjectTemplate, projectName: String): File {
        val root = File(context.filesDir, "projects/$projectName")
        root.mkdirs()
        template.starterFiles.forEach { (path, content) ->
            val f = File(root, path)
            f.parentFile?.mkdirs()
            f.writeText(content)
        }
        // Inject AGENTS.md and DESIGN_SYSTEM.md
        File(root, "AGENTS.md").writeText("# Project Rules\nStrict compliance required.\n")
        File(root, ".protected-paths").writeText("*.jks\nsecrets.properties\n")
        return root
    }
}
