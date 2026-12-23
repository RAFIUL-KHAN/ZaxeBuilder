package com.zaxe.builder.feature.router

import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

class GoogleOAuthBridge(private val context: ComponentActivity) {
    companion object {
        const val OAUTH_BASE_URL = "https://accounts.google.com/o/oauth2/v2/auth"
        const val TOKEN_URL = "https://oauth2.googleapis.com/token"
        const val SCOPE = "https://www.googleapis.com/auth/userinfo.profile"
        const val CLIENT_ID = "811281560402-65b8k8qlj1plb7sdkgj3r4o8g314f3p7.apps.googleusercontent.com"
        const val REDIRECT_URI = "urn:ietf:wg:oauth:2.0:oob"
    }

    fun initiateOAuthFlow(): String = "Redirecting to Google OAuth..."

    suspend fun fetchGoogleToken(authCode: String): String = withContext(Dispatchers.IO) {
        try {
            val client = OkHttpClient()
            val body = FormBody.Builder()
                .add("code", authCode)
                .add("client_id", CLIENT_ID)
                .add("redirect_uri", REDIRECT_URI)
                .add("grant_type", "authorization_code")
                .build()
            val request = Request.Builder()
                .url(TOKEN_URL)
                .post(body)
                .build()
            val response = client.newCall(request).execute()
            val responseBody = response.body?.string()
            if (response.isSuccessful && responseBody != null) {
                val json = JSONObject(responseBody)
                json.optString("access_token", "Google auth failed.")
            } else {
                "Google auth failed."
            }
        } catch (e: Exception) {
            "Google token fetch error: ${e.message}"
        }
    }

    @Composable
    fun showOAuthBrowser() {
        val url = "$OAUTH_BASE_URL?client_id=$CLIENT_ID&redirect_uri=$REDIRECT_URI&scope=$SCOPE&response_type=code"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    }
}
