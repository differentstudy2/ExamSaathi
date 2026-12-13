package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.AppDesign
import com.example.ui.theme.WrongRed
import com.example.ui.viewmodel.DeshExamViewModel
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch

/**
 * Shared re-authentication dialog triggered when Firebase requires a recent sign-in
 * (`FirebaseAuthRecentLoginRequiredException`) before permanent account deletion.
 */
@Composable
fun AccountDeleteReauthDialog(
    viewModel: DeshExamViewModel,
    isBengali: Boolean,
    onCompleted: (Boolean, String) -> Unit
) {
    val pending by viewModel.pendingDeleteReauth.collectAsStateWithLifecycle()
    val request = pending ?: return

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var password by remember(request) { mutableStateOf("") }
    var isWorking by remember(request) { mutableStateOf(false) }
    var inlineError by remember(request) { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = {
            if (!isWorking) viewModel.dismissDeleteReauth()
        },
        icon = {
            Icon(
                imageVector = Icons.Default.Security,
                contentDescription = null,
                tint = WrongRed,
                modifier = Modifier.size(28.dp)
            )
        },
        title = {
            Text(
                text = if (isBengali) "পুনরায় যাচাই প্রয়োজন" else "Re-authentication Required",
                style = AppDesign.Text.Title,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (request.usesGoogleProvider) {
                        if (isBengali) {
                            "নিরাপত্তার কারণে অ্যাকাউন্ট স্থায়ীভাবে মুছতে আপনার Google অ্যাকাউন্ট পুনরায় যাচাই করুন।"
                        } else {
                            "For your security, please verify your Google account again to permanently delete your account."
                        }
                    } else {
                        if (isBengali) {
                            "নিরাপত্তার কারণে অ্যাকাউন্ট স্থায়ীভাবে মুছতে আপনার বর্তমান পাসওয়ার্ড লিখুন।"
                        } else {
                            "For your security, please enter your password to permanently delete your account."
                        }
                    },
                    style = AppDesign.Text.Body,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (!request.usesGoogleProvider) {
                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            inlineError = null
                        },
                        label = {
                            Text(
                                text = if (isBengali) "পাসওয়ার্ড" else "Password",
                                style = AppDesign.Text.Caption
                            )
                        },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reauth_delete_password_input")
                    )
                }

                if (!inlineError.isNullOrBlank()) {
                    Text(
                        text = inlineError.orEmpty(),
                        style = AppDesign.Text.Caption,
                        color = WrongRed
                    )
                }

                if (isWorking) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text(
                            text = if (isBengali) "যাচাই ও মুছে ফেলা হচ্ছে..." else "Verifying and deleting...",
                            style = AppDesign.Text.Caption,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isWorking && (request.usesGoogleProvider || password.isNotBlank()),
                onClick = {
                    if (request.usesGoogleProvider) {
                        isWorking = true
                        inlineError = null
                        scope.launch {
                            try {
                                val webClientId = try {
                                    val resId = context.resources.getIdentifier(
                                        "default_web_client_id",
                                        "string",
                                        context.packageName
                                    )
                                    if (resId != 0) context.getString(resId) else ""
                                } catch (_: Exception) {
                                    ""
                                }
                                if (webClientId.isBlank()) {
                                    isWorking = false
                                    inlineError = if (isBengali) {
                                        "Google যাচাইকরণ কনফিগার করা হয়নি। অনুগ্রহ করে আবার লগইন করে চেষ্টা করুন।"
                                    } else {
                                        "Google verification is not configured. Please sign in again and retry."
                                    }
                                    return@launch
                                }
                                val googleIdOption = GetGoogleIdOption.Builder()
                                    .setFilterByAuthorizedAccounts(false)
                                    .setServerClientId(webClientId)
                                    .setAutoSelectEnabled(false)
                                    .build()
                                val credRequest = GetCredentialRequest.Builder()
                                    .addCredentialOption(googleIdOption)
                                    .build()
                                val result = credentialManager.getCredential(
                                    request = credRequest,
                                    context = context
                                )
                                val cred = result.credential
                                if (cred is GoogleIdTokenCredential) {
                                    viewModel.reauthenticateGoogleAndDeleteAccount(
                                        idToken = cred.idToken,
                                        isBengali = isBengali
                                    ) { ok, msg ->
                                        isWorking = false
                                        if (ok) {
                                            onCompleted(true, msg)
                                        } else {
                                            inlineError = msg
                                        }
                                    }
                                } else {
                                    isWorking = false
                                    inlineError = if (isBengali) "Google যাচাই ব্যর্থ হয়েছে।" else "Google verification failed."
                                }
                            } catch (_: GetCredentialCancellationException) {
                                isWorking = false
                            } catch (e: Exception) {
                                isWorking = false
                                inlineError = e.localizedMessage
                                    ?: if (isBengali) "পুনরায় যাচাই করা যায়নি।" else "Re-authentication failed."
                            }
                        }
                    } else {
                        isWorking = true
                        inlineError = null
                        val userEmail = request.email.orEmpty()
                        if (userEmail.isBlank()) {
                            isWorking = false
                            inlineError = if (isBengali) "ইমেইল পাওয়া যায়নি।" else "Account email not found."
                            return@Button
                        }
                        viewModel.reauthenticatePasswordAndDeleteAccount(
                            email = userEmail,
                            password = password,
                            isBengali = isBengali
                        ) { ok, msg ->
                            isWorking = false
                            if (ok) {
                                onCompleted(true, msg)
                            } else {
                                inlineError = msg
                            }
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = WrongRed),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("confirm_reauth_delete_btn")
            ) {
                Text(
                    text = if (request.usesGoogleProvider) {
                        if (isBengali) "Google দিয়ে যাচাই করুন" else "Verify with Google"
                    } else {
                        if (isBengali) "যাচাই করে মুছুন" else "Verify & Delete"
                    },
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            OutlinedButton(
                enabled = !isWorking,
                onClick = { viewModel.dismissDeleteReauth() },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("cancel_reauth_delete_btn")
            ) {
                Spacer(modifier = Modifier.width(2.dp))
                Text(if (isBengali) "বাতিল" else "Cancel")
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp)
    )
}
