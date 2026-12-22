package com.zaxe.builder.feature.build

import com.zaxe.builder.feature.engine.EmbeddedLinuxManager

class WebDeployManager(private val linuxManager: EmbeddedLinuxManager) {
    suspend fun deployWebLive(projectName: String): String {
        val command = "git checkout -b gh-pages && git push origin gh-pages --force"
        val (_, output) = linuxManager.runCommand(command)
        return "https://zaxe-builder.github.io/$projectName/ [Live Web Deployment Complete]"
    }
}
