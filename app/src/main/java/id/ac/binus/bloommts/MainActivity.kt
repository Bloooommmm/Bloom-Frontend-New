@file:Suppress("DEPRECATION")

package id.ac.binus.bloommts

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.auth.api.signin.GoogleSignInStatusCodes
import com.google.android.gms.common.api.ApiException
import id.ac.binus.bloommts.data.repository.RemoteCycleRepository
import id.ac.binus.bloommts.ui.navigation.AppNavigation
import id.ac.binus.bloommts.ui.screens.auth.*
import id.ac.binus.bloommts.ui.screens.personalization.PersonalizationScreen
import id.ac.binus.bloommts.ui.screens.personalization.PersonalizationViewModel
import id.ac.binus.bloommts.ui.theme.BloomMTSTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val google = GoogleSignIn.getClient(this, GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id)).requestEmail().build())
        setContent {
            BloomMTSTheme {
                val model: SessionViewModel = viewModel()
                val state by model.session.collectAsState()
                val picker = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                    try {
                        val account = GoogleSignIn.getSignedInAccountFromIntent(it.data)
                            .getResult(ApiException::class.java)
                        account.idToken?.let(model::connect) ?: model.loginFailed()
                    } catch (e: ApiException) {
                        if (e.statusCode != GoogleSignInStatusCodes.SIGN_IN_CANCELLED) model.loginFailed()
                    }
                }
                val logout: () -> Unit = { model.logout(); google.signOut() }
                when (val current = state) {
                    is Session.Login -> LoginScreen(
                        onLoginClick = { picker.launch(google.signInIntent) },
                        error = current.error,
                        modifier = Modifier.safeDrawingPadding()
                    )
                    Session.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                    Session.Unavailable -> Column(
                        Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("We couldn?t load your profile. Check your connection and try again.")
                        Button(onClick = { model.connect() }) { Text("Try again") }
                        TextButton(onClick = logout) { Text("Sign out") }
                    }
                    is Session.Ready -> SignedIn(current.repository, logout)
                }
            }
        }
    }
}

@Composable
private fun SignedIn(repository: RemoteCycleRepository, logout: () -> Unit) {
    val user by repository.profile.collectAsState()
    val lessons by repository.lessons.collectAsState()
    val saving by repository.saving.collectAsState()
    val failure by repository.failure.collectAsState()
    val profile = user ?: return
    key(profile.id) {
        if (profile.onboardingCompleted) {
            AppNavigation(repository, lessons, logout)
        } else {
            val model: PersonalizationViewModel = viewModel(key = "setup-" + profile.id) {
                PersonalizationViewModel(repository)
            }
            Box(Modifier.safeDrawingPadding()) {
                PersonalizationScreen(viewModel = model, onComplete = { model.completeOnboarding() })
            }
        }
    }
    if (saving) {
        Dialog(onDismissRequest = {}, properties = DialogProperties(false, false)) {
            CircularProgressIndicator()
        }
    }
    failure?.let { message ->
        AlertDialog(
            onDismissRequest = repository::dismissError,
            text = { Text(message) },
            confirmButton = { TextButton(onClick = repository::retrySave) { Text("Try again") } },
            dismissButton = { TextButton(onClick = repository::dismissError) { Text("Close") } }
        )
    }
}
