package com.zaxe.builder.feature.router

import android.content.Context
import android.content.SharedPreferences
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

class KeyPoolStorage(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("zaxe_key_pool_prefs", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }

    fun saveKeys(keys: List<ApiKeyEntry>) {
        val encoded = json.encodeToString(keys)
        prefs.edit().putString("api_keys_json", encoded).apply()
    }

    fun loadKeys(): List<ApiKeyEntry> {
        val raw = prefs.getString("api_keys_json", null) ?: return emptyList()
        return try {
            json.decodeFromString(raw)
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveCustomGateway(gateway: CustomGatewayConfig?) {
        if (gateway == null) {
            prefs.edit().remove("custom_gateway_json").apply()
        } else {
            prefs.edit().putString("custom_gateway_json", json.encodeToString(gateway)).apply()
        }
    }

    fun loadCustomGateway(): CustomGatewayConfig? {
        val raw = prefs.getString("custom_gateway_json", null) ?: return null
        return try {
            json.decodeFromString(raw)
        } catch (e: Exception) {
            null
        }
    }
}
