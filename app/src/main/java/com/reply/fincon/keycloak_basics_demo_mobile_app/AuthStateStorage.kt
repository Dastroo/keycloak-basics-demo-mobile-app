package com.reply.fincon.keycloak_basics_demo_mobile_app

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import net.openid.appauth.AuthState
import javax.inject.Inject
import javax.inject.Singleton
import androidx.core.content.edit
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

@Singleton
class AuthStateStorage @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val prefs by lazy {
        context.getSharedPreferences("auth", Context.MODE_PRIVATE)
    }

    companion object {
        private const val KEY_AUTH_STATE = "auth_state"
    }

    fun save(state: AuthState) {
        prefs.edit {
            putString(KEY_AUTH_STATE, state.jsonSerializeString())
        }
    }

    fun read(): AuthState? {
        val json = prefs.getString(KEY_AUTH_STATE, null) ?: return null
        return AuthState.jsonDeserialize(json)
    }

    fun readAsFlow(): Flow<AuthState?> = callbackFlow {
        // Emit the current value first
        trySend(read())

        // Listen for changes
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == KEY_AUTH_STATE) {
                trySend(read())
            }
        }

        prefs.registerOnSharedPreferenceChangeListener(listener)

        // Cleanup when flow collection is cancelled
        awaitClose {
            prefs.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }

    fun clear() {
        prefs.edit { remove(KEY_AUTH_STATE) }
    }
}