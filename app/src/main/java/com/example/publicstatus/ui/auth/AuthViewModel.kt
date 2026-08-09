package com.example.publicstatus.ui.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

enum class AuthMode {
    LOGIN, SIGNUP
}

class AuthViewModel : ViewModel() {
    private val auth: FirebaseAuth = Firebase.auth

    var authMode by mutableStateOf(AuthMode.LOGIN)
        private set

    var email by mutableStateOf("")
        private set

    var password by mutableStateOf("")
        private set

    var confirmPassword by mutableStateOf("")
        private set

    var emailError by mutableStateOf<String?>(null)
        private set

    var passwordError by mutableStateOf<String?>(null)
        private set

    var confirmPasswordError by mutableStateOf<String?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var generalError by mutableStateOf<String?>(null)
        private set

    var successMessage by mutableStateOf<String?>(null)
        private set

    var showVerificationDialog by mutableStateOf(false)
        private set

    var isVerificationEmailSent by mutableStateOf(false)
        private set

    var showResetPasswordDialog by mutableStateOf(false)
        private set

    var isResetEmailSent by mutableStateOf(false)
        private set

    var verificationError by mutableStateOf<String?>(null)
        private set

    fun updateEmail(value: String) {
        email = value
        emailError = null
        generalError = null
        successMessage = null
    }

    fun updatePassword(value: String) {
        password = value
        passwordError = null
        generalError = null
        successMessage = null
    }

    fun updateConfirmPassword(value: String) {
        confirmPassword = value
        confirmPasswordError = null
        generalError = null
        successMessage = null
    }

    fun toggleAuthMode() {
        authMode = if (authMode == AuthMode.LOGIN) AuthMode.SIGNUP else AuthMode.LOGIN
        emailError = null
        passwordError = null
        confirmPasswordError = null
        generalError = null
        successMessage = null
    }

    fun resetPassword() {
        if (email.isBlank()) {
            emailError = "Enter email to reset password"
            return
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailError = "Invalid email format"
            return
        }

        isLoading = true
        generalError = null
        successMessage = null
        showResetPasswordDialog = true
        isResetEmailSent = false

        auth.sendPasswordResetEmail(email)
            .addOnCompleteListener { task ->
                isLoading = false
                if (task.isSuccessful) {
                    isResetEmailSent = true
                } else {
                    showResetPasswordDialog = false
                    val exception = task.exception
                    generalError = if (exception is com.google.firebase.auth.FirebaseAuthInvalidUserException) {
                        "No account found with this email."
                    } else {
                        exception?.message ?: "Reset failed"
                    }
                }
            }
    }

    fun signOut() {
        auth.signOut()
        showVerificationDialog = false
        showResetPasswordDialog = false
        isVerificationEmailSent = false
        isResetEmailSent = false
        email = ""
        password = ""
        confirmPassword = ""
    }

    fun dismissResetPasswordDialog() {
        showResetPasswordDialog = false
    }

    fun checkEmailVerification(onVerified: () -> Unit) {
//        verificationError = null
        auth.currentUser?.reload()?.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                if (auth.currentUser?.isEmailVerified == true) {
                    showVerificationDialog = false
                    onVerified()
                } else {
                    verificationError = "Email not verified yet. Please check your inbox and spam folder."
                }
            } else {
                verificationError = task.exception?.message ?: "Failed to check verification status"
            }
        }
    }

    fun onAuthAction(onSuccess: () -> Unit) {
        if (!validateFields()) return

        isLoading = true
        generalError = null
        successMessage = null

        if (authMode == AuthMode.LOGIN) {
            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    isLoading = false
                    if (task.isSuccessful) {
                        if (auth.currentUser?.isEmailVerified == true) {
                            onSuccess()
                        } else {
                            isVerificationEmailSent = true
                            showVerificationDialog = true
                        }
                    } else {
                        generalError = task.exception?.message ?: "Login failed"
                    }
                }
        } else {
            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        showVerificationDialog = true
                        isVerificationEmailSent = false
                        auth.currentUser?.sendEmailVerification()
                            ?.addOnCompleteListener { verificationTask ->
                                isLoading = false
                                if (verificationTask.isSuccessful) {
                                    isVerificationEmailSent = true
                                } else {
                                    showVerificationDialog = false
                                    generalError = "Account created, but failed to send verification email."
                                }
                            }
                    } else {
                        isLoading = false
                        generalError = task.exception?.message ?: "Sign up failed"
                    }
                }
        }
    }

    private fun validateFields(): Boolean {
        var isValid = true

        if (email.isBlank()) {
            emailError = "Email cannot be empty"
            isValid = false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailError = "Invalid email format"
            isValid = false
        }

        if (password.length < 6) {
            passwordError = "Password must be at least 6 characters"
            isValid = false
        }

        if (authMode == AuthMode.SIGNUP && password != confirmPassword) {
            confirmPasswordError = "Passwords do not match"
            isValid = false
        }

        return isValid
    }
}
