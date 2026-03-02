package com.reply.fincon.keycloak_basics_demo_mobile_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.reply.fincon.keycloak_basics_demo_mobile_app.ui.screen.AuthRoute
import com.reply.fincon.keycloak_basics_demo_mobile_app.ui.screen.HomeRoute
import com.reply.fincon.keycloak_basics_demo_mobile_app.ui.theme.KeycloakBasicsDemoMobileAppTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var authRepository: AuthRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KeycloakBasicsDemoMobileAppTheme {
                val loggedIn by authRepository.isLoggedInFlow.collectAsStateWithLifecycle()
                if (loggedIn) {
                    HomeRoute()
                } else {
                    AuthRoute()
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        authRepository.dispose()
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    KeycloakBasicsDemoMobileAppTheme {
    }
}