package com.reply.fincon.keycloak_basics_demo_mobile_app.ui.screen

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.reply.fincon.keycloak_basics_demo_mobile_app.R

@Composable
fun AuthRoute(viewModel: AuthViewModel = hiltViewModel()) {
    val message by viewModel.message.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()

    val authorizationLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (it.resultCode == Activity.RESULT_OK)
                viewModel.handleAuthorizationResponse(it.data!!)
        }

    AuthScreen(
        loading = loading,
        onSignUp = { viewModel.signUp(authorizationLauncher) },
        onSignIn = { viewModel.singIn(authorizationLauncher) },
        message = message,
        onMessageShown = viewModel::snackbarShown
    )
}

@Composable
fun AuthScreen(
    loading: Boolean,
    message: String?,
    onSignUp: () -> Unit,
    onSignIn: () -> Unit,
    onMessageShown: () -> Unit
) {
    Surface {
        Box(modifier = Modifier.statusBarsPadding()) {

            val modifier =
                if (loading) Modifier.blur(2.dp)
                else Modifier

            if (loading)
                AlertDialog(
                    containerColor = Color.Transparent,
                    text = {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(modifier = Modifier.align(CenterHorizontally), text = "Loading")
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                Modifier
                                    .align(CenterHorizontally)
                                    .fillMaxWidth(.6f)
                            )
                        }
                    },
                    confirmButton = {},
                    onDismissRequest = { }
                )

            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(top = 4.dp),
                verticalArrangement = Arrangement.SpaceAround,
                horizontalAlignment = CenterHorizontally
            ) {
                Box {}

                Image(
                    modifier = Modifier.size(200.dp),
                    imageVector = ImageVector.vectorResource(id = R.drawable.ic_launcher_foreground),
                    contentDescription = "logo foreground",
                    colorFilter = ColorFilter.tint(
                        MaterialTheme.colorScheme.primary,
                        BlendMode.Modulate
                    )
                )

                Box {}

                Column(horizontalAlignment = CenterHorizontally) {
                    Button(onClick = onSignUp) {
                        Text(text = "Create account")
                    }
                }

                Row(
                    modifier = Modifier.navigationBarsPadding(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Already have an account ? ")
                    TextButton(onClick = onSignIn) {
                        Text(text = "Log in")
                    }
                }
            }

            val snackbarHostState = remember { SnackbarHostState() }
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .fillMaxHeight()
                    .statusBarsPadding()
            )

            // Check for user messages to display on the screen
            message?.let { message ->
                LaunchedEffect(snackbarHostState, message) {
                    snackbarHostState.showSnackbar(message)
                    onMessageShown()
                }
            }
        }
    }
}