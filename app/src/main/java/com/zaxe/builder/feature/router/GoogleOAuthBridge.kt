package com.zaxe.builder.feature.router

import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import com.zaxe.builder.MainActivity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response

class GoogleOAuthBridge(context: androidx.activity.ComponentActivity) {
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
            val body = okhttp3.MediaType.get("application/x-www-form-urlencoded").run {
                okhttp3.BodyBuilder()
                    .setText("code=$authCode&client_id=$CLIENT_ID&redirect_uri=$REDIRECT_URI&grant_type=authorization_code")
                    .build()
            }
            val request = Request.Builder()
                .url(TOKEN_URL)
                .post(body)
                .addHeader("Content-Type", "application/x-www-form-urlencoded")
                .build()
            val response = client.newCall(request).execute()
            if (response.isSuccessful && response.body != null) {
                val json = JSONObject(response.body!!.string())
                json.getString("access_token")
            } else {
                "Google auth failed."
            }
        } catch (e: Exception) {
            "Google token fetch error: ${e.message}"
        }
    }

    @Composable
    fun showOAuthBrowser() {
        val customTabsIntent = CustomTabsIntent.Builder().build()
        val url = OAUTH_BASE_URL + "?client_id=$CLIENT_ID&redirect_uri=$REDIRECT_URI&scope=$SCOPE&response_type=code"
        customTabsIntent.launchUrl(androidx.core.content.Intent(Intent.ACTION_VIEW), android.app.PendingIntent.getActivity(
            context,
            0,
            androidx.core.content.Intent(Intent.ACTION_VIEW, Uri.parse(url)),
            null
        ))
    }
}
