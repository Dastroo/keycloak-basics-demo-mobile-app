package com.reply.fincon.keycloak_basics_demo_mobile_app.ui.screen


import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun HomeRoute(viewModel: AuthViewModel = hiltViewModel()) {
    val message by viewModel.message.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    val jwt by viewModel.jwt.collectAsStateWithLifecycle()

    HomeScreen(
        loading = loading,
        message = message,
        onMessageShown = viewModel::snackbarShown,
        logout = viewModel::logout,
        request = viewModel::request,
        jwt = jwt
    )
}

@Composable
fun HomeScreen(
    loading: Boolean,
    message: String?,
    onMessageShown: () -> Unit,
    logout: () -> Unit,
    request: () -> Unit,
    jwt: String?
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

            val scrollState = rememberScrollState()
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(top = 4.dp)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.SpaceAround,
                horizontalAlignment = CenterHorizontally
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Decoded JWT:", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.LightGray)
                            .padding(8.dp)
                    ) {
                        Text(jwt ?: "No token", style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Button(onClick = request) {
                    Text(text = "Test endpoint that requires authentication and a 'demo' mobile client role")
                }

                Box {}

                Button(onClick = logout) {
                    Text(text = "Logout")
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