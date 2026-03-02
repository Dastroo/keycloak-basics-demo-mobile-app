package com.reply.fincon.keycloak_basics_demo_mobile_app

import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import net.openid.appauth.AuthState
import net.openid.appauth.AuthorizationException
import net.openid.appauth.AuthorizationRequest
import net.openid.appauth.AuthorizationResponse
import net.openid.appauth.AuthorizationService
import net.openid.appauth.AuthorizationServiceConfiguration
import net.openid.appauth.ResponseTypeValues
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    val authService: AuthorizationService,
    private val serviceConfig: AuthorizationServiceConfiguration,
    val authStateStorage: AuthStateStorage
) {
    private val _isLoggedInFlow = MutableStateFlow(authStateStorage.read()?.isAuthorized == true)
    val isLoggedInFlow: StateFlow<Boolean> = _isLoggedInFlow

    private val _jwtFlow: MutableStateFlow<String?> = MutableStateFlow(null)
    val jwtFlow: StateFlow<String?> = _jwtFlow

    private val scope = CoroutineScope(Dispatchers.Default)

    init {
        // Update StateFlow whenever AuthState changes
        authStateStorage.readAsFlow()
            .map { it?.isAuthorized == true }
            .onEach { _isLoggedInFlow.value = it }
            .launchIn(scope)

        authStateStorage.readAsFlow()
            .map { it?.accessToken?.let { token -> decodeJwt(token) } }
            .onEach { _jwtFlow.value = it }
            .launchIn(scope)
    }

    private fun decodeJwt(token: String): String {
        return try {
            val parts = token.split(".")
            if (parts.size != 3) return "Invalid JWT"

            val payload = parts[1]
            val decodedBytes = Base64.decode(payload, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
            val jsonString = String(decodedBytes, Charsets.UTF_8)

            // Prettify JSON
            val jsonObject = org.json.JSONObject(jsonString)
            jsonObject.toString(4) // 4-space indentation
        } catch (e: Exception) {
            "Failed to decode JWT: ${e.localizedMessage}"
        }
    }

    fun createAuthRequest(
        clientId: String = CLIENT_ID,
        redirectUri: Uri = REDIRECT_URI,
        scope: String = "openid profile email",
        extraParams: Map<String, String> = emptyMap()
    ): AuthorizationRequest {
        return AuthorizationRequest.Builder(
            serviceConfig,
            clientId,
            ResponseTypeValues.CODE,
            redirectUri
        )
            .setScopes(scope)
            .setAdditionalParameters(extraParams)
            .build()
    }

    fun updateAuthState(response: AuthorizationResponse?, ex: AuthorizationException?): AuthState {
        val current = authStateStorage.read() ?: AuthState(serviceConfig)
        current.update(response, ex)
        authStateStorage.save(current)
        return current
    }

    fun exchangeToken(
        response: AuthorizationResponse,
        callback: (Boolean) -> Unit
    ) {
        val tokenRequest = response.createTokenExchangeRequest()

        authService.performTokenRequest(tokenRequest) { tokenResponse, ex ->
            val state = authStateStorage.read() ?: AuthState(serviceConfig)

            state.update(tokenResponse, ex)
            authStateStorage.save(state)

            callback(tokenResponse != null)
        }
    }

    fun getAccessToken(callback: (String?) -> Unit) {
        val state = authStateStorage.read()

        if (state == null) {
            callback(null)
            return
        }

        state.performActionWithFreshTokens(authService) { accessToken, _, ex ->
            if (ex != null) {
                callback(null)
            } else {
                authStateStorage.save(state) // important: state may change after refresh
                callback(accessToken)
            }
        }
    }

    fun logout() {
        authStateStorage.clear()
    }

    fun isLoggedIn(): Boolean {
        return authStateStorage.read()?.isAuthorized == true
    }

    fun dispose() {
        authService.dispose()
    }
}