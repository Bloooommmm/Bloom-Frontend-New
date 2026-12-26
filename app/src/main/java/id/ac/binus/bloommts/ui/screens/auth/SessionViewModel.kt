package id.ac.binus.bloommts.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import id.ac.binus.bloommts.data.client.BloomApi
import id.ac.binus.bloommts.data.repository.RemoteCycleRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.tasks.await

sealed interface Session {
    data class Login(val error: String? = null) : Session
    data object Loading : Session
    data object Unavailable : Session
    data class Ready(val repository: RemoteCycleRepository) : Session
}

class SessionViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private var accountScope: CoroutineScope? = null
    val session = MutableStateFlow<Session>(Session.Login())

    init {
        if (auth.currentUser != null) connect()
    }

    fun connect(googleToken: String? = null) {
        if (session.value == Session.Loading) return
        accountScope?.cancel()
        val scope = CoroutineScope(viewModelScope.coroutineContext + SupervisorJob(viewModelScope.coroutineContext.job))
        accountScope = scope
        session.value = Session.Loading
        scope.launch {
            try {
                if (googleToken != null) {
                    auth.signInWithCredential(GoogleAuthProvider.getCredential(googleToken, null)).await()
                }
                val user = requireNotNull(auth.currentUser)
                val api = BloomApi { refresh ->
                    check(auth.currentUser?.uid == user.uid)
                    requireNotNull(user.getIdToken(refresh).await().token)
                }
                val repository = RemoteCycleRepository(api, scope)
                repository.load()
                ensureActive()
                session.value = Session.Ready(repository)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                if (auth.currentUser == null) loginFailed() else session.value = Session.Unavailable
            }
        }
    }

    fun loginFailed() {
        session.value = Session.Login("Couldn?t sign in. Check your connection and try again.")
    }

    fun logout() {
        accountScope?.cancel()
        accountScope = null
        auth.signOut()
        session.value = Session.Login()
    }
}
