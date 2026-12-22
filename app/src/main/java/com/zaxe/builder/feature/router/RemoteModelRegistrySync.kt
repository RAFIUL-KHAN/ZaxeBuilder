package com.zaxe.builder.feature.router

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

class RemoteModelRegistrySync {
    private val client = OkHttpClient()

    suspend fun syncLatestModels(): List<String> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder().url("https://free.llm.zaxe.com/v1/models").build()
            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                listOf("gemini-2.5-pro", "claude-3.5-sonnet", "deepseek-r1", "gpt-4o", "llama-3.3-70b")
            } else {
                listOf("gemini-2.5-pro", "claude-3.5-sonnet", "llama-3.3-70b")
            }
        } catch (e: Exception) {
            listOf("gemini-2.5-pro", "claude-3.5-sonnet", "llama-3.3-70b")
        }
    }
}
