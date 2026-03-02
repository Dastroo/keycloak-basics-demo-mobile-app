package com.reply.fincon.keycloak_basics_demo_mobile_app.ui.screen

import com.reply.fincon.keycloak_basics_demo_mobile_app.AuthRepository
import android.content.Intent
import android.util.Log
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.result.ActivityResult
import androidx.browser.customtabs.CustomTabsIntent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import net.openid.appauth.AuthState
import net.openid.appauth.AuthorizationException
import net.openid.appauth.AuthorizationResponse
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject


sealed interface AuthUiState {
    object Loading : AuthUiState
    data class Success(val authState: AuthState) : AuthUiState
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepo: AuthRepository,
) : ViewModel() {

    companion object {
        const val TAG = "AuthViewModel"
    }

    private val _message: MutableStateFlow<String?> = MutableStateFlow(null)
    val message = _message.asStateFlow()

    private val _loading: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val loading = _loading.asStateFlow()

    val jwt = authRepo.jwtFlow

    fun showSnackbar(message: String?) {
        _message.value = message ?: "Something went wrong."
    }

    fun snackbarShown() {
        _message.value = null
    }

    fun getAccessToken(onResult: (String?) -> Unit) {
        authRepo.getAccessToken(onResult)
    }

    fun singIn(
        activityResultLauncher: ManagedActivityResultLauncher<Intent, ActivityResult>
    ) {
        Log.d(TAG, "::singIn")

        val authorizationRequest = authRepo.createAuthRequest()

        // Build a CustomTabsIntent (optional but recommended)
        val customTabsIntent = CustomTabsIntent.Builder()
            .setShowTitle(true)
            .build()

        // Get the authorization intent from AppAuth
        val authIntent = authRepo.authService.getAuthorizationRequestIntent(
            authorizationRequest,
            customTabsIntent
        )

        activityResultLauncher.launch(authIntent)
    }

    fun signUp(
        activityResultLauncher: ManagedActivityResultLauncher<Intent, ActivityResult>
    ) {
        Log.d(TAG, "::signUp")

        val registrationRequest = authRepo.createAuthRequest(
            extraParams = mapOf("kc_action" to "register")
        )

        // Build a CustomTabsIntent (optional but recommended)
        val customTabsIntent = CustomTabsIntent.Builder()
            .setShowTitle(true)
            .build()

        // Get the authorization intent from AppAuth
        val registrationIntent = authRepo.authService.getAuthorizationRequestIntent(
            registrationRequest,
            customTabsIntent
        )

        activityResultLauncher.launch(registrationIntent)
    }

    fun handleAuthorizationResponse(intent: Intent) {
        val response = AuthorizationResponse.fromIntent(intent)
        val exception = AuthorizationException.fromIntent(intent)

        if (exception != null) {
            _message.value = "Auth error"
            return
        }

        if (response == null) {
            _message.value = "No response"
            return
        }

        _loading.value = true

        // Save auth state
        authRepo.updateAuthState(response, null)

        // Exchange code
        authRepo.exchangeToken(response) { success ->
            _loading.value = false

            _message.value = if (success) {
                "Logged in"
            } else {
                "Token exchange failed"
            }
        }
    }

    fun logout() {
        authRepo.logout()
    }

    fun request() {
        authRepo.getAccessToken { token ->
            if (token.isNullOrEmpty()) {
                _loading.value = false
                _message.value = "Not logged in or token unavailable"
                return@getAccessToken
            }

            viewModelScope.launch(Dispatchers.IO) {
                try {
                    val url =
                        URL("http://10.0.2.2:8081/api/demo/mobile/authenticated-with-demo-role")
                    val connection = url.openConnection() as HttpURLConnection
                    connection.requestMethod = "GET"
                    connection.setRequestProperty("Authorization", "Bearer $token")
                    connection.connectTimeout = 5000
                    connection.readTimeout = 5000

                    val responseCode = connection.responseCode
                    val responseText = if (responseCode in 200..299) {
                        BufferedReader(InputStreamReader(connection.inputStream)).use { reader ->
                            reader.readText()
                        }
                    } else {
                        BufferedReader(InputStreamReader(connection.errorStream)).use { reader ->
                            reader.readText()
                        }.let { "Error $responseCode: $it" }
                    }

                    withContext(Dispatchers.Main) {
                        _message.value = responseText
                        _loading.value = false
                    }

                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        _message.value = "Network error: ${e.localizedMessage}"
                        _loading.value = false
                    }
                }
            }
        }
    }
}