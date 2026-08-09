package com.example.publicstatus.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.publicstatus.ui.theme.PublicStatusTheme
import kotlinx.coroutines.delay
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.ui.graphics.Color
import android.app.Activity
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
@Composable
fun AuthScreen(
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = viewModel(),
    onAuthSuccess: () -> Unit = {}
) {

    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window

            WindowCompat.getInsetsController(window, view)
                .isAppearanceLightStatusBars = true
        }
    }

    var passwordVisible by remember {
        mutableStateOf(false)
    }

    var confirmPasswordVisible by remember {
        mutableStateOf(false)
    }

    if (viewModel.showVerificationDialog) {
        LaunchedEffect(Unit) {
            while (viewModel.showVerificationDialog) {
                viewModel.checkEmailVerification(onAuthSuccess)
                delay(2000) // Poll every 2 seconds
            }
        }

        AlertDialog(
            onDismissRequest = { /* Cannot close */ },
            properties = DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false
            ),
            title = {
                Text(
                    if (viewModel.isVerificationEmailSent)
                        "Verification Email Sent"
                    else
                        "Sending Verification..."
                )
            },
            text = {
                Column {
                    if (viewModel.isVerificationEmailSent) {
                        Text("Please check your email (including the spam folder) and verify your account to continue.")
                        if (viewModel.verificationError != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = viewModel.verificationError!!,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(36.dp),
                                strokeWidth = 3.dp
                            )
                        }
                    }
                }
            },
            confirmButton = {
                if (viewModel.isVerificationEmailSent) {
                    Row {
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(onClick = { viewModel.checkEmailVerification(onAuthSuccess) }) {
                            Text("I've Verified")
                        }
                    }
                }
            }
        )
    }

    if (viewModel.showResetPasswordDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissResetPasswordDialog() },
            title = {
                Text(
                    if (viewModel.isResetEmailSent)
                        "Reset Email Sent"
                    else
                        "Sending Reset Link..."
                )
            },
            text = {
                Column {
                    if (viewModel.isResetEmailSent) {
                        Text(
                            "If an account exists for ${viewModel.email}, " +
                                    "a password reset link has been sent. " +
                                    "Please check your inbox and spam folder."
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(36.dp),
                                strokeWidth = 3.dp
                            )
                        }
                    }
                }
            },
            confirmButton = {
                if (viewModel.isResetEmailSent) {
                    Button(onClick = { viewModel.dismissResetPasswordDialog() }) {
                        Text("OK")
                    }
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        // Title
        Text(
            text = if (viewModel.authMode == AuthMode.LOGIN)
                "Welcome Back"
            else
                "Create Account",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        // Subtitle
        Text(
            text = if (viewModel.authMode == AuthMode.LOGIN)
                "Sign in to continue"
            else
                "Sign up to get started",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(
            modifier = Modifier.height(32.dp)
        )

        // General Error
        if (viewModel.generalError != null) {
            Text(
                text = viewModel.generalError!!,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        // Success Message
        if (viewModel.successMessage != null) {
            Text(
                text = viewModel.successMessage!!,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        // Email
        OutlinedTextField(
            value = viewModel.email,
            onValueChange = {
                viewModel.updateEmail(it)
            },
            label = {
                Text("Email")
            },
            modifier = Modifier.fillMaxWidth(),

            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = Color.Gray,
                focusedBorderColor = MaterialTheme.colorScheme.primary
            ),

            isError = viewModel.emailError != null,
            supportingText = {
                viewModel.emailError?.let {
                    Text(it)
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            ),
            singleLine = true
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        // Password
        OutlinedTextField(
            value = viewModel.password,
            onValueChange = {
                viewModel.updatePassword(it)
            },
            label = {
                Text("Password")
            },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = Color.Gray,
                focusedBorderColor = MaterialTheme.colorScheme.primary
            ),
            isError = viewModel.passwordError != null,
            supportingText = {
                viewModel.passwordError?.let {
                    Text(it)
                }
            },
            visualTransformation =
                if (passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            ),
            trailingIcon = {
                val image =
                    if (passwordVisible) {
                        Icons.Filled.Visibility
                    } else {
                        Icons.Filled.VisibilityOff
                    }

                val description =
                    if (passwordVisible) {
                        "Hide password"
                    } else {
                        "Show password"
                    }

                IconButton(
                    onClick = {
                        passwordVisible = !passwordVisible
                    }
                ) {
                    Icon(
                        imageVector = image,
                        contentDescription = description
                    )
                }
            },
            singleLine = true
        )

        // Forgot Password - Login only
        if (viewModel.authMode == AuthMode.LOGIN) {

            TextButton(
                onClick = {
                    viewModel.resetPassword()
                },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(
                    "Forgot Password?",
                    style = MaterialTheme.typography.bodySmall
                )
            }

        } else {

            Spacer(
                modifier = Modifier.height(16.dp)
            )
        }

        // Confirm Password - Signup only
        if (viewModel.authMode == AuthMode.SIGNUP) {

            OutlinedTextField(
                value = viewModel.confirmPassword,
                onValueChange = {
                    viewModel.updateConfirmPassword(it)
                },
                label = {
                    Text("Confirm Password")
                },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = Color.Gray,
                    focusedBorderColor = MaterialTheme.colorScheme.primary
                ),
                isError = viewModel.confirmPasswordError != null,
                supportingText = {
                    viewModel.confirmPasswordError?.let {
                        Text(it)
                    }
                },
                visualTransformation =
                    if (confirmPasswordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                ),
                trailingIcon = {
                    val image =
                        if (confirmPasswordVisible) {
                            Icons.Filled.Visibility
                        } else {
                            Icons.Filled.VisibilityOff
                        }

                    val description =
                        if (confirmPasswordVisible) {
                            "Hide password"
                        } else {
                            "Show password"
                        }

                    IconButton(
                        onClick = {
                            confirmPasswordVisible = !confirmPasswordVisible
                        }
                    ) {
                        Icon(
                            imageVector = image,
                            contentDescription = description
                        )
                    }
                },
                singleLine = true
            )
        }

        Spacer(
            modifier = Modifier.height(24.dp)
        )

        // Login / Sign Up Button
        Button(
            onClick = {
                viewModel.onAuthAction(onAuthSuccess)
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !viewModel.isLoading,
            shape = MaterialTheme.shapes.medium,
            colors = ButtonDefaults.buttonColors(
                disabledContainerColor = MaterialTheme.colorScheme.primary,
                disabledContentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (viewModel.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Text(
                    text = if (viewModel.authMode == AuthMode.LOGIN) "Login" else "Sign Up",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        // Switch Login / Signup
        TextButton(
            onClick = {
                viewModel.toggleAuthMode()
            }
        ) {
            Text(
                text = if (viewModel.authMode == AuthMode.LOGIN)
                    "Don't have an account? Sign Up"
                else
                    "Already have an account? Login",
                fontSize = 14.sp
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AuthScreenPreview() {
    PublicStatusTheme {
        AuthScreen()
    }
}