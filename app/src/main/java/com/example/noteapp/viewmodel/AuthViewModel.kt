package com.example.noteapp.viewmodel

import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.noteapp.repository.UserRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class AuthViewModel(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val userRepository: UserRepository = UserRepository(),
) : ViewModel() {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var loadingTimeoutJob: Job? = null
    private var authGeneration: Int = 0

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var isLoginSuccess by mutableStateOf(false)
        private set

    var isRegisterSuccess by mutableStateOf(false)
        private set

    var currentUser by mutableStateOf<FirebaseUser?>(auth.currentUser)
        private set

    var currentUserRole by mutableStateOf("user")
        private set

    init {
        // If user is already signed in when the app starts, load their role immediately
        val existingUid = auth.currentUser?.uid
        if (!existingUid.isNullOrBlank()) {
            viewModelScope.launch {
                currentUserRole = userRepository.getUserRole(existingUid)
            }
        }
    }

    private fun postToMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post(block)
        }
    }

    private fun beginAuthOperation() {
        loadingTimeoutJob?.cancel()
        val gen = ++authGeneration
        isLoading = true
        errorMessage = null
        loadingTimeoutJob = viewModelScope.launch {
            delay(AUTH_TIMEOUT_MS)
            postToMain {
                if (gen != authGeneration) return@postToMain
                if (isLoading) {
                    isLoading = false
                    errorMessage =
                        "No response from server. Check internet, emulator (Google Play image), and Firebase project."
                }
            }
        }
    }

    private fun endAuthOperation(gen: Int, block: () -> Unit) {
        postToMain {
            if (gen != authGeneration) return@postToMain
            loadingTimeoutJob?.cancel()
            loadingTimeoutJob = null
            block()
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            errorMessage = "Please enter email and password"
            return
        }
        beginAuthOperation()
        val gen = authGeneration
        auth.signInWithEmailAndPassword(email.trim(), password)
            .addOnCompleteListener { task ->
                endAuthOperation(gen) {
                    isLoading = false
                    if (task.isSuccessful) {
                        currentUser = auth.currentUser
                        isLoginSuccess = true
                        val uid = auth.currentUser?.uid.orEmpty()
                        viewModelScope.launch {
                            currentUserRole = userRepository.getUserRole(uid)
                        }
                    } else {
                        errorMessage = task.exception?.message ?: "Login failed"
                    }
                }
            }
    }

    fun register(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            errorMessage = "Please enter email and password"
            return
        }
        if (password.length < 6) {
            errorMessage = "Password must be at least 6 characters"
            return
        }
        beginAuthOperation()
        val gen = authGeneration
        auth.createUserWithEmailAndPassword(email.trim(), password)
            .addOnCompleteListener { task ->
                endAuthOperation(gen) {
                    isLoading = false
                    if (task.isSuccessful) {
                        val newUser = auth.currentUser
                        if (newUser != null) {
                            val assignedRole = if (newUser.email?.trim()
                                    ?.lowercase() in ADMIN_EMAILS
                            ) "admin" else "user"
                            viewModelScope.launch {
                                userRepository.createUserProfile(
                                    uid = newUser.uid,
                                    email = newUser.email.orEmpty(),
                                    role = assignedRole,
                                )
                            }
                        }
                        auth.signOut()
                        currentUser = null
                        isRegisterSuccess = true
                    } else {
                        errorMessage = task.exception?.message ?: "Registration failed"
                    }
                }
            }
    }

    fun logout() {
        authGeneration++
        loadingTimeoutJob?.cancel()
        loadingTimeoutJob = null
        isLoading = false
        auth.signOut()
        currentUser = null
        currentUserRole = "user"
        isLoginSuccess = false
        errorMessage = null
    }

    fun resetLoginSuccess() {
        isLoginSuccess = false
    }

    fun resetRegisterSuccess() {
        isRegisterSuccess = false
    }

    fun clearError() {
        errorMessage = null
    }

    companion object {
        private const val AUTH_TIMEOUT_MS = 45_000L

        /** Emails that are automatically granted "admin" role on registration. */
        private val ADMIN_EMAILS = setOf(
            "admin@gmail.com",
        )
    }
}
