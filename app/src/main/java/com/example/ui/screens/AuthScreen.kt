package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.ui.theme.AppCard
import com.example.ui.theme.AppDesign
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.WrongRed
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

enum class AuthMode {
    SIGN_IN,
    SIGN_UP,
    FORGOT_PASSWORD
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AuthScreen(
    isBengali: Boolean,
    isLoading: Boolean,
    errorMessage: String?,
    successMessage: String?,
    districts: List<String> = com.example.util.WestBengalData.districts,
    districtSchoolsMap: Map<String, List<String>> = com.example.util.WestBengalData.districtSchoolsMap,
    isLoadingDistricts: Boolean = false,
    onSignIn: (email: String, pass: String) -> Unit,
    onSignUp: (name: String, school: String, district: String, targetExam: String, email: String, pass: String) -> Unit,
    onForgotPassword: (email: String) -> Unit,
    onContinueAsGuest: () -> Unit,
    onClearError: () -> Unit,
    onGoogleSignIn: (idToken: String, displayName: String?, email: String?) -> Unit,
    modifier: Modifier = Modifier
) {
    var authMode by remember { mutableStateOf(AuthMode.SIGN_IN) }
    var localError by remember { mutableStateOf<String?>(null) }
    var showSha1Dialog by remember { mutableStateOf(false) }
    var showNoAccountDialog by remember { mutableStateOf(false) }
    var isGoogleLoading by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }
    var selectedTermsTab by remember { mutableIntStateOf(0) }
    var termsAccepted by remember { mutableStateOf(false) }

    // Form inputs
    var name by remember { mutableStateOf("") }
    val district by remember { mutableStateOf("কলকাতা") }
    val school by remember { mutableStateOf("Kolkata Model High School") }
    val targetExam by remember { mutableStateOf("WBBSE Madhyamik 2026") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val fieldLabelColor = if (isDark) Color(0xFFC4B5FD) else Color(0xFF3E3B99)
    val fieldIconTint = if (isDark) Color(0xFFA5B4FC) else Color(0xFF4F46E5)

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = if (isDark) Color(0xFF212642) else Color.White,
        unfocusedContainerColor = if (isDark) Color(0xFF1A1E36) else Color(0xFFF3F5FA),
        focusedBorderColor = if (isDark) Color(0xFF8B7BFF) else Color(0xFF5B4CE6),
        unfocusedBorderColor = if (isDark) Color(0xFF32395C) else Color(0xFFD5DAE9),
        focusedLabelColor = fieldLabelColor,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
        unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.70f),
        focusedLeadingIconColor = fieldIconTint,
        unfocusedLeadingIconColor = fieldIconTint,
        focusedTrailingIconColor = fieldIconTint,
        unfocusedTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
        cursorColor = fieldIconTint
    )

    val triggerGoogleSignIn: () -> Unit = {
        if (!isGoogleLoading && !isLoading) {
            isGoogleLoading = true
            val webClientId = context.getString(R.string.default_web_client_id)
            val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(webClientId)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(signInWithGoogleOption)
                .build()

            val activityContext = generateSequence(context) { (it as? ContextWrapper)?.baseContext }
                .filterIsInstance<Activity>()
                .firstOrNull() ?: context

            scope.launch {
                try {
                    localError = null
                    val result = credentialManager.getCredential(
                        request = request,
                        context = activityContext
                    )
                    val credential = result.credential
                    if (credential is GoogleIdTokenCredential) {
                        onGoogleSignIn(
                            credential.idToken,
                            credential.displayName,
                            credential.id
                        )
                    }
                } catch (e: GetCredentialCancellationException) {
                    Log.w("Auth", "Google Sign-In cancelled or dismissed", e)
                    localError = null
                } catch (e: CancellationException) {
                    throw e
                } catch (_: NoCredentialException) {
                    showNoAccountDialog = true
                    localError = if (isBengali) {
                        "ডিভাইসে কোনো গুগল অ্যাকাউন্ট পাওয়া যায়নি। ফোনে একটি গুগল অ্যাকাউন্ট যোগ করুন অথবা ইমেইল ও পাসওয়ার্ড দিয়ে লগইন করুন।"
                    } else {
                        "No Google account found on this device. Please add a Google account or sign in with email and password."
                    }
                } catch (e: GetCredentialException) {
                    val errorMsg = e.message.orEmpty()
                    if (errorMsg.contains("No credentials available", ignoreCase = true) || errorMsg.contains("28434")) {
                        showNoAccountDialog = true
                        localError = if (isBengali) {
                            "ডিভাইসে কোনো গুগল অ্যাকাউন্ট পাওয়া যায়নি। ফোনে গুগল অ্যাকাউন্ট যোগ করুন অথবা ইমেইল ও পাসওয়ার্ড দিয়ে লগইন করুন।"
                        } else {
                            "No Google account found on this device. Please add a Google account or sign in with email and password."
                        }
                    } else if (errorMsg.contains("10") || errorMsg.contains("Developer console is not set up correctly", ignoreCase = true)) {
                        showSha1Dialog = true
                        localError = if (isBengali) {
                            "এই মুহূর্তে গুগল সাইন-ইন সম্পন্ন হয়নি। অনুগ্রহ করে ইমেইল ও পাসওয়ার্ড দিয়ে লগইন করুন।"
                        } else {
                            "Google Sign-In is temporarily unavailable. Please sign in with your email and password."
                        }
                    } else if (errorMsg.contains("cancel", ignoreCase = true) || errorMsg.contains("16")) {
                        localError = null
                    } else {
                        localError = if (isBengali) {
                            "গুগল সাইন-ইন সম্পন্ন করা যায়নি। অনুগ্রহ করে আবার চেষ্টা করুন।"
                        } else {
                            "Google Sign-In could not be completed. Please try again."
                        }
                    }
                } catch (e: Exception) {
                    val errorMsg = e.localizedMessage.orEmpty()
                    if (errorMsg.contains("No credentials available", ignoreCase = true) || errorMsg.contains("28434")) {
                        showNoAccountDialog = true
                        localError = if (isBengali) {
                            "ডিভাইসে কোনো গুগল অ্যাকাউন্ট পাওয়া যায়নি। ফোনে গুগল অ্যাকাউন্ট যোগ করুন অথবা ইমেইল ও পাসওয়ার্ড দিয়ে লগইন করুন।"
                        } else {
                            "No Google account found on this device. Please add a Google account or sign in with email and password."
                        }
                    } else if (errorMsg.contains("10") || errorMsg.contains("Developer console is not set up correctly", ignoreCase = true)) {
                        showSha1Dialog = true
                        localError = if (isBengali) {
                            "এই মুহূর্তে গুগল সাইন-ইন সম্পন্ন হয়নি। অনুগ্রহ করে ইমেইল ও পাসওয়ার্ড দিয়ে লগইন করুন।"
                        } else {
                            "Google Sign-In is temporarily unavailable. Please sign in with your email and password."
                        }
                    } else {
                        localError = if (isBengali) {
                            "ত্রুটি: ${e.localizedMessage ?: "Unknown error"}"
                        } else {
                            "Error: ${e.localizedMessage ?: "Unknown error"}"
                        }
                    }
                } finally {
                    isGoogleLoading = false
                }
            }
        }
    }

    BackHandler(enabled = authMode == AuthMode.FORGOT_PASSWORD) {
        authMode = AuthMode.SIGN_IN
        localError = null
        onClearError()
    }

    val fieldShape = RoundedCornerShape(14.dp)

    Box(
        modifier = modifier
            .fillMaxSize()
            .authAtmosphericBackdrop(isDark = isDark)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp)
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 1. Hero Brand Identity & Floating Academic Illustrations
                AuthHeroBrandSection(
                    authMode = authMode,
                    isBengali = isBengali,
                    isDark = isDark
                )

                Spacer(modifier = Modifier.height(18.dp))

                // 2. Frosted Glassmorphic Auth Card
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = if (isDark) {
                        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f)
                    } else {
                        Color.White.copy(alpha = 0.86f)
                    },
                    border = BorderStroke(
                        1.5.dp,
                        if (isDark) Color.White.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.95f)
                    ),
                    shadowElevation = 14.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_form_container")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Mode Switcher or Back Header for Forgot Password
                        if (authMode != AuthMode.FORGOT_PASSWORD) {
                            AuthModeSegmentedPill(
                                authMode = authMode,
                                isBengali = isBengali,
                                isDark = isDark,
                                onSelectMode = { targetMode ->
                                    authMode = targetMode
                                    localError = null
                                    onClearError()
                                }
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                IconButton(
                                    onClick = {
                                        authMode = AuthMode.SIGN_IN
                                        localError = null
                                        onClearError()
                                    },
                                    modifier = Modifier.size(AppDesign.Spacing.MinTouchTarget)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "লগইন স্ক্রিনে ফিরে যান",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(AppDesign.IconSize.Medium)
                                    )
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isBengali) "লগইন স্ক্রিনে ফিরে যান" else "Back to Sign In",
                                    style = AppDesign.Text.BodyBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        // Error & Success Banners
                        val displayError = errorMessage ?: localError
                        if (!displayError.isNullOrBlank()) {
                            val isSha1Error = displayError.contains("SHA-1") ||
                                displayError.contains("Developer console", ignoreCase = true) ||
                                displayError.contains("10")
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = WrongRed.copy(alpha = 0.09f),
                                border = BorderStroke(1.dp, WrongRed.copy(alpha = 0.30f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(
                                        if (isSha1Error) {
                                            Modifier.clickable { showSha1Dialog = true }
                                        } else {
                                            Modifier
                                        }
                                    )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ErrorOutline,
                                        contentDescription = "Error",
                                        tint = WrongRed,
                                        modifier = Modifier.size(AppDesign.IconSize.Small)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = displayError,
                                        style = AppDesign.Text.Caption,
                                        color = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isSha1Error) {
                                        Text(
                                            text = if (isBengali) "সাহায্য" else "Help",
                                            style = AppDesign.Text.CaptionBold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(start = 6.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (!successMessage.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = CorrectGreen.copy(alpha = 0.09f),
                                border = BorderStroke(1.dp, CorrectGreen.copy(alpha = 0.30f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Success",
                                        tint = CorrectGreen,
                                        modifier = Modifier.size(AppDesign.IconSize.Small)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = successMessage,
                                        style = AppDesign.Text.Caption,
                                        color = CorrectGreen,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        // Full Name (Sign Up)
                        AnimatedVisibility(visible = authMode == AuthMode.SIGN_UP) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (isBengali) "আপনার নাম" else "Full Name",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = fieldLabelColor
                                )
                                OutlinedTextField(
                                    value = name,
                                    onValueChange = { name = it },
                                    placeholder = {
                                        Text(
                                            text = if (isBengali) "আপনার পুরো নাম লিখুন" else "Enter your full name",
                                            style = AppDesign.Text.Body
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    },
                                    singleLine = true,
                                    textStyle = AppDesign.Text.Body,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                    keyboardActions = KeyboardActions(
                                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                                    ),
                                    shape = fieldShape,
                                    colors = textFieldColors,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("input_full_name")
                                )
                            }
                        }

                        // Email Input (External Label + Soft Rounded Input)
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (isBengali) "ইমেইল ঠিকানা" else "Email Address",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = fieldLabelColor
                            )
                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                placeholder = {
                                    Text(
                                        text = if (isBengali) "আপনার ইমেইল দিন" else "Enter your email",
                                        style = AppDesign.Text.Body
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Email,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                },
                                singleLine = true,
                                textStyle = AppDesign.Text.Body,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Email,
                                    imeAction = if (authMode == AuthMode.FORGOT_PASSWORD) ImeAction.Done else ImeAction.Next
                                ),
                                keyboardActions = KeyboardActions(
                                    onNext = { focusManager.moveFocus(FocusDirection.Down) },
                                    onDone = {
                                        focusManager.clearFocus()
                                        if (authMode == AuthMode.FORGOT_PASSWORD) {
                                            onForgotPassword(email)
                                        }
                                    }
                                ),
                                shape = fieldShape,
                                colors = textFieldColors,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_email")
                            )
                        }

                        // Password Input (External Label + Soft Rounded Input)
                        if (authMode != AuthMode.FORGOT_PASSWORD) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (isBengali) "পাসওয়ার্ড" else "Password",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = fieldLabelColor
                                )
                                OutlinedTextField(
                                    value = password,
                                    onValueChange = { password = it },
                                    placeholder = {
                                        Text(
                                            text = if (authMode == AuthMode.SIGN_UP) {
                                                if (isBengali) "কমপক্ষে ৬ অক্ষরের পাসওয়ার্ড" else "At least 6 characters"
                                            } else {
                                                "••••••••"
                                            },
                                            style = AppDesign.Text.Body
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    },
                                    trailingIcon = {
                                        IconButton(
                                            onClick = { showPassword = !showPassword },
                                            modifier = Modifier.size(AppDesign.Spacing.MinTouchTarget)
                                        ) {
                                            Icon(
                                                imageVector = if (showPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                                contentDescription = if (showPassword) "পাসওয়ার্ড লুকান" else "পাসওয়ার্ড দেখুন",
                                                modifier = Modifier.size(20.dp),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    },
                                    visualTransformation = if (showPassword) {
                                        VisualTransformation.None
                                    } else {
                                        PasswordVisualTransformation()
                                    },
                                    singleLine = true,
                                    textStyle = AppDesign.Text.Body,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Password,
                                        imeAction = if (authMode == AuthMode.SIGN_UP) ImeAction.Next else ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onNext = { focusManager.moveFocus(FocusDirection.Down) },
                                        onDone = {
                                            focusManager.clearFocus()
                                            onSignIn(email, password)
                                        }
                                    ),
                                    shape = fieldShape,
                                    colors = textFieldColors,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("input_password")
                                )
                            }
                        }

                        // Confirm Password + Terms (Sign Up)
                        if (authMode == AuthMode.SIGN_UP) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (isBengali) "পাসওয়ার্ড নিশ্চিতকরণ" else "Confirm Password",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = fieldLabelColor
                                )
                                OutlinedTextField(
                                    value = confirmPassword,
                                    onValueChange = { confirmPassword = it },
                                    placeholder = {
                                        Text(
                                            text = if (isBengali) "একই পাসওয়ার্ড পুনরায় লিখুন" else "Re-enter the same password",
                                            style = AppDesign.Text.Body
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    },
                                    trailingIcon = {
                                        IconButton(
                                            onClick = { showPassword = !showPassword },
                                            modifier = Modifier.size(AppDesign.Spacing.MinTouchTarget)
                                        ) {
                                            Icon(
                                                imageVector = if (showPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                                contentDescription = if (showPassword) "পাসওয়ার্ড লুকান" else "পাসওয়ার্ড দেখুন",
                                                modifier = Modifier.size(20.dp),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    },
                                    visualTransformation = if (showPassword) {
                                        VisualTransformation.None
                                    } else {
                                        PasswordVisualTransformation()
                                    },
                                    singleLine = true,
                                    textStyle = AppDesign.Text.Body,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Password,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onDone = {
                                            focusManager.clearFocus()
                                            if (!termsAccepted) {
                                                localError = if (isBengali) {
                                                    "অনুগ্রহ করে শর্তাবলী ও গোপনীয়তা নীতি মেনে নিয়ে চেকবক্সে টিক দিন।"
                                                } else {
                                                    "Please accept the Terms & Privacy Policy to proceed."
                                                }
                                            } else if (password == confirmPassword) {
                                                onSignUp(name, school, district, targetExam, email, password)
                                            } else {
                                                localError = if (isBengali) {
                                                    "দুটি পাসওয়ার্ড মেলেনি।"
                                                } else {
                                                    "Passwords do not match."
                                                }
                                            }
                                        }
                                    ),
                                    shape = fieldShape,
                                    colors = textFieldColors,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("input_confirm_password")
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Checkbox(
                                    checked = termsAccepted,
                                    onCheckedChange = { termsAccepted = it },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = fieldIconTint,
                                        uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                                FlowRow(
                                    modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "আমি ব্যবহারের ",
                                        style = AppDesign.Text.Caption,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "শর্তাবলী",
                                        style = AppDesign.Text.CaptionBold.copy(
                                            textDecoration = TextDecoration.Underline
                                        ),
                                        color = fieldIconTint,
                                        modifier = Modifier.clickable {
                                            selectedTermsTab = 0
                                            showTermsDialog = true
                                        }
                                    )
                                    Text(
                                        text = " ও ",
                                        style = AppDesign.Text.Caption,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "গোপনীয়তা নীতি",
                                        style = AppDesign.Text.CaptionBold.copy(
                                            textDecoration = TextDecoration.Underline
                                        ),
                                        color = fieldIconTint,
                                        modifier = Modifier.clickable {
                                            selectedTermsTab = 1
                                            showTermsDialog = true
                                        }
                                    )
                                    Text(
                                        text = " মেনে নিচ্ছি",
                                        style = AppDesign.Text.Caption,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // Forgot Password Right-Aligned Link with Chevron (accessible 48.dp touch target)
                        if (authMode == AuthMode.SIGN_IN) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = {
                                        authMode = AuthMode.FORGOT_PASSWORD
                                        localError = null
                                        onClearError()
                                    },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                                    modifier = Modifier.heightIn(min = AppDesign.Spacing.MinTouchTarget)
                                ) {
                                    Text(
                                        text = if (isBengali) "পাসওয়ার্ড ভুলে গেছেন?" else "Forgot password?",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = fieldLabelColor
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = fieldLabelColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        // Primary Glowing Gradient Pill CTA
                        AuthGradientPillButton(
                            text = when (authMode) {
                                AuthMode.SIGN_IN -> if (isBengali) "সাইন ইন করুন" else "Sign In"
                                AuthMode.SIGN_UP -> if (isBengali) "অ্যাকাউন্ট তৈরি করুন" else "Create Account"
                                AuthMode.FORGOT_PASSWORD -> if (isBengali) "রিসেট লিংক পাঠান" else "Send Reset Link"
                            },
                            isLoading = isLoading,
                            enabled = !isLoading && !isGoogleLoading,
                            onClick = {
                                focusManager.clearFocus()
                                localError = null
                                when (authMode) {
                                    AuthMode.SIGN_IN -> onSignIn(email, password)
                                    AuthMode.SIGN_UP -> {
                                        if (!termsAccepted) {
                                            localError = if (isBengali) {
                                                "অনুগ্রহ করে শর্তাবলী ও গোপনীয়তা নীতি মেনে নিয়ে চেকবক্সে টিক দিন।"
                                            } else {
                                                "Please accept the Terms & Privacy Policy to proceed."
                                            }
                                            return@AuthGradientPillButton
                                        }
                                        if (password != confirmPassword) {
                                            localError = if (isBengali) {
                                                "দুটি পাসওয়ার্ড মেলেনি।"
                                            } else {
                                                "Passwords do not match."
                                            }
                                            return@AuthGradientPillButton
                                        }
                                        onSignUp(name, school, district, targetExam, email, password)
                                    }
                                    AuthMode.FORGOT_PASSWORD -> onForgotPassword(email)
                                }
                            },
                            modifier = Modifier.testTag("auth_submit_btn")
                        )

                        // Social Auth Pill Divider + Elevated Pill Google Sign-In Button
                        if (authMode != AuthMode.FORGOT_PASSWORD) {
                            AuthOrPillDivider(
                                isBengali = isBengali,
                                isDark = isDark
                            )

                            Surface(
                                onClick = triggerGoogleSignIn,
                                enabled = !isLoading && !isGoogleLoading,
                                shape = CircleShape,
                                color = if (isDark) Color(0xFF232744) else Color.White,
                                border = BorderStroke(
                                    1.dp,
                                    if (isDark) Color.White.copy(alpha = 0.14f) else Color(0xFFE4E8F5)
                                ),
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 50.dp)
                                    .testTag("google_signin_btn")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 18.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    if (isGoogleLoading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = fieldIconTint
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = if (isBengali) "গুগল অ্যাকাউন্ট খোঁজা হচ্ছে..." else "Fetching Google account...",
                                            style = AppDesign.Text.BodyBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    } else {
                                        Image(
                                            painter = painterResource(id = R.drawable.ic_google_logo),
                                            contentDescription = "Google Logo",
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = if (authMode == AuthMode.SIGN_UP) {
                                                if (isBengali) "গুগল দিয়ে সাইন আপ করুন" else "Sign up with Google"
                                            } else {
                                                if (isBengali) "গুগল দিয়ে সাইন ইন করুন" else "Sign in with Google"
                                            },
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // 3. Floating Frosted Pill Guest Mode / Sign-In Switch Link below the Card
                AuthFloatingGuestPill(
                    authMode = authMode,
                    isBengali = isBengali,
                    isDark = isDark,
                    onClick = {
                        if (authMode == AuthMode.SIGN_UP) {
                            authMode = AuthMode.SIGN_IN
                            localError = null
                            onClearError()
                        } else {
                            onContinueAsGuest()
                        }
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        // User-friendly fallback dialog if Google Sign-In is temporarily unavailable
        if (showSha1Dialog) {
            AlertDialog(
                onDismissRequest = { showSha1Dialog = false },
                shape = AppDesign.Radius.CardShape,
                containerColor = MaterialTheme.colorScheme.surface,
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(AppDesign.IconSize.Medium)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isBengali) "গুগল সাইন-ইন সম্পন্ন হয়নি" else "Google Sign-In Unavailable",
                            style = AppDesign.Text.Title,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                text = {
                    Text(
                        text = if (isBengali) {
                            "এই মুহূর্তে গুগল সাইন-ইন সম্পন্ন করা যায়নি। অনুগ্রহ করে আপনার ইন্টারনেট সংযোগ পরীক্ষা করুন, অথবা ইমেইল ও পাসওয়ার্ড দিয়ে লগইন করুন।"
                        } else {
                            "Google Sign-In could not be completed right now. Please check your internet connection or sign in using your email and password."
                        },
                        style = AppDesign.Text.Body,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { showSha1Dialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = AppDesign.Radius.ButtonShape
                    ) {
                        Text(if (isBengali) "ঠিক আছে" else "OK", style = AppDesign.Text.CaptionBold)
                    }
                }
            )
        }

        // Dialog when no Google accounts exist on device (floating overlapping Google badge design)
        if (showNoAccountDialog) {
            val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
            val cardSurface = if (isDark) MaterialTheme.colorScheme.surfaceContainerHigh else Color.White
            val primaryActionColor = if (isDark) Color(0xFF6366F1) else Color(0xFF3E2FD1)
            val outlineBorderColor = if (isDark) Color(0xFF818CF8) else Color(0xFF4338CA)

            Dialog(
                onDismissRequest = { showNoAccountDialog = false },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .widthIn(max = 360.dp)
                        .testTag("no_google_account_dialog"),
                    contentAlignment = Alignment.TopCenter
                ) {
                    // Elevated Rounded Card positioned beneath the floating badge
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = cardSurface,
                        shadowElevation = if (isDark) 6.dp else 14.dp,
                        border = if (isDark) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 42.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 22.dp, end = 22.dp, top = 54.dp, bottom = 22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (isBengali) "গুগল অ্যাকাউন্ট পাওয়া যায়নি" else "No Google Account Found",
                                style = AppDesign.Text.Title.copy(
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    lineHeight = 25.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = if (isBengali) {
                                        "আপনার ডিভাইসে কোনো সক্রিয় গুগল অ্যাকাউন্ট যুক্ত নেই।"
                                    } else {
                                        "No active Google account is linked to your device."
                                    },
                                    style = AppDesign.Text.Body.copy(
                                        fontSize = 14.sp,
                                        lineHeight = 20.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(start = 4.dp),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "•",
                                        style = AppDesign.Text.BodyBold.copy(fontSize = 14.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = if (isBengali) {
                                            "ফোনের সেটিংস → অ্যাকাউন্টস থেকে গুগল অ্যাকাউন্ট যোগ করুন"
                                        } else {
                                            "Add a Google account from device Settings → Accounts"
                                        },
                                        style = AppDesign.Text.Body.copy(
                                            fontSize = 13.5.sp,
                                            lineHeight = 19.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(start = 4.dp),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "•",
                                        style = AppDesign.Text.BodyBold.copy(fontSize = 14.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = if (isBengali) {
                                            "অথবা ইমেইল ও পাসওয়ার্ড দিয়ে লগইন করুন"
                                        } else {
                                            "Or sign in using your email and password"
                                        },
                                        style = AppDesign.Text.Body.copy(
                                            fontSize = 13.5.sp,
                                            lineHeight = 19.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(22.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Left Outlined Pill Button -> Opens Android Account Settings
                                OutlinedButton(
                                    onClick = {
                                        showNoAccountDialog = false
                                        try {
                                            val addAccountIntent = Intent(Settings.ACTION_ADD_ACCOUNT).apply {
                                                putExtra(Settings.EXTRA_ACCOUNT_TYPES, arrayOf("com.google"))
                                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            }
                                            context.startActivity(addAccountIntent)
                                        } catch (_: Exception) {
                                            try {
                                                val syncIntent = Intent(Settings.ACTION_SYNC_SETTINGS).apply {
                                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                }
                                                context.startActivity(syncIntent)
                                            } catch (_: Exception) {
                                                try {
                                                    val settingsIntent = Intent(Settings.ACTION_SETTINGS).apply {
                                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                    }
                                                    context.startActivity(settingsIntent)
                                                } catch (_: Exception) {
                                                }
                                            }
                                        }
                                    },
                                    shape = CircleShape,
                                    border = BorderStroke(1.4.dp, outlineBorderColor),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                        .testTag("no_google_account_settings_btn")
                                ) {
                                    Text(
                                        text = if (isBengali) "সেটিংস-এ যান" else "Settings",
                                        style = AppDesign.Text.CaptionBold.copy(
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = outlineBorderColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                // Right Filled Royal Indigo Pill Button -> Dismiss
                                Button(
                                    onClick = { showNoAccountDialog = false },
                                    shape = CircleShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = primaryActionColor,
                                        contentColor = Color.White
                                    ),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                        .testTag("no_google_account_ok_btn")
                                ) {
                                    Text(
                                        text = if (isBengali) "ঠিক আছে" else "OK",
                                        style = AppDesign.Text.CaptionBold.copy(
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = Color.White,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // Floating Overlapping Google Logo + Amber Warning Badge
                    Box(
                        modifier = Modifier.size(86.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Outer frosted glass halo ring
                        Box(
                            modifier = Modifier
                                .size(86.dp)
                                .shadow(
                                    elevation = 10.dp,
                                    shape = CircleShape,
                                    ambientColor = Color.Black.copy(alpha = 0.22f),
                                    spotColor = Color.Black.copy(alpha = 0.22f)
                                )
                                .clip(CircleShape)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = if (isDark) 0.24f else 0.52f),
                                            Color.White.copy(alpha = if (isDark) 0.14f else 0.82f)
                                        )
                                    )
                                )
                                .border(
                                    width = 1.5.dp,
                                    color = Color.White.copy(alpha = if (isDark) 0.42f else 0.85f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            // Inner crisp white circle holding Google 'G' logo
                            Surface(
                                shape = CircleShape,
                                color = Color.White,
                                shadowElevation = 4.dp,
                                modifier = Modifier.size(66.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_google_logo),
                                        contentDescription = "Google",
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                            }
                        }

                        // Mini Amber Exclamation Badge at bottom-right
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 6.dp, bottom = 6.dp)
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF59E0B))
                                .border(2.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "!",
                                style = AppDesign.Text.CaptionBold.copy(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black
                                ),
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        // Terms of Service and Privacy Policy Dialog
        if (showTermsDialog) {
            AlertDialog(
                onDismissRequest = { showTermsDialog = false },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                shape = AppDesign.Radius.CardShape,
                containerColor = MaterialTheme.colorScheme.surface,
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VerifiedUser,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(AppDesign.IconSize.Small)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (isBengali) "শর্তাবলী ও নীতিমালা" else "Terms & Privacy Policy",
                                    style = AppDesign.Text.Title,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isBengali) "ExamSaathi মাধ্যমিক প্ল্যাটফর্ম" else "ExamSaathi Madhyamik Platform",
                                    style = AppDesign.Text.Caption,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(
                            onClick = { showTermsDialog = false },
                            modifier = Modifier.size(AppDesign.Spacing.MinTouchTarget)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(AppDesign.IconSize.Medium)
                            )
                        }
                    }
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .clip(AppDesign.Radius.ButtonShape)
                                .background(AppDesign.Colors.screenBackground())
                                .border(
                                    BorderStroke(1.dp, AppDesign.Colors.cardBorder()),
                                    AppDesign.Radius.ButtonShape
                                )
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(AppDesign.Radius.ButtonShape)
                                    .background(
                                        if (selectedTermsTab == 0) MaterialTheme.colorScheme.primary else Color.Transparent
                                    )
                                    .clickable { selectedTermsTab = 0 },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isBengali) "ব্যবহারের শর্তাবলী" else "Terms of Service",
                                    style = AppDesign.Text.CaptionBold,
                                    color = if (selectedTermsTab == 0) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(AppDesign.Radius.ButtonShape)
                                    .background(
                                        if (selectedTermsTab == 1) MaterialTheme.colorScheme.primary else Color.Transparent
                                    )
                                    .clickable { selectedTermsTab = 1 },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isBengali) "গোপনীয়তা নীতি" else "Privacy Policy",
                                    style = AppDesign.Text.CaptionBold,
                                    color = if (selectedTermsTab == 1) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (selectedTermsTab == 0) {
                                TermsSectionItem(
                                    number = "১",
                                    title = if (isBengali) "যোগ্যতা ও অ্যাকাউন্ট নিরাপত্তা" else "Eligibility & Account Security",
                                    desc = if (isBengali) {
                                        "ExamSaathi প্ল্যাটফর্মটি পশ্চিমবঙ্গ মধ্যশিক্ষা পর্ষদ (WBBSE) মাধ্যমিক দশম শ্রেণির ছাত্রছাত্রীদের পড়াশোনা ও প্রস্তুতির জন্য তৈরি। অ্যাকাউন্টের তথ্যের নির্ভুলতা বজায় রাখা শিক্ষার্থীর দায়িত্ব।"
                                    } else {
                                        "ExamSaathi is created for WBBSE Madhyamik Class 10 students for educational preparation. Each student is expected to maintain valid account details securely."
                                    }
                                )
                                TermsSectionItem(
                                    number = "২",
                                    title = if (isBengali) "পাঠ্যসূচি ও স্টাডি কনটেন্ট ব্যবহার" else "Curriculum & Study Materials",
                                    desc = if (isBengali) {
                                        "অ্যাপে উপলব্ধ সমস্ত নোট, সাজেশন, বিগত বছরের প্রশ্নপত্র, অধ্যায়ভিত্তিক কুইজ এবং ভিডিও লেসন সম্পূর্ণভাবে ব্যক্তিগত পড়াশোনার জন্য। এই কনটেন্ট বাণিজ্যিক উদ্দেশ্যে পুনঃবিক্রি, অনুলিপি বা অননুমোদিত বিতরণ কঠোরভাবে নিষিদ্ধ।"
                                    } else {
                                        "All notes, suggestions, PYQs, and video lessons are intended strictly for personal study. Any commercial redistribution or unauthorized copying is prohibited."
                                    }
                                )
                                TermsSectionItem(
                                    number = "৩",
                                    title = if (isBengali) "মক টেস্ট ও লিডারবোর্ড সততা" else "Mock Test & Fair Leaderboard",
                                    desc = if (isBengali) {
                                        "লাইভ মক টেস্ট, ডেইলি ১০ কুইজ এবং কুইজ ব্যাটেলে সৎভাবে অংশগ্রহণ আবশ্যক। কোনো অসদুপায় বা অটোমেশন টুলস ব্যবহার করলে অ্যাকাউন্টের লিডারবোর্ড র‍্যাঙ্ক বাতিল হতে পারে।"
                                    } else {
                                        "Students must participate honestly in live mock tests and daily quizzes. Any cheating or automated manipulation may result in ranking disqualification."
                                    }
                                )
                                TermsSectionItem(
                                    number = "৪",
                                    title = if (isBengali) "এআই স্টাডি কোচ ও সন্দেহ সমাধান" else "AI Study Coach & Assistance",
                                    desc = if (isBengali) {
                                        "এআই সহায়তাকারী টুল এবং স্টাডি টিপস শিক্ষার্থীদের দ্রুত সহায়তা করার জন্য সরবরাহ করা হয়েছে। জটিল ও সংশয়পূর্ণ বিষয়ে সরকারি পাঠ্যবই ও শিক্ষক-শিক্ষিকাদের নির্দেশনা চূড়ান্ত।"
                                    } else {
                                        "AI assistance is provided to guide learning. For final examination reference, standard WBBSE textbooks and school teachers' guidance are authoritative."
                                    }
                                )
                                TermsSectionItem(
                                    number = "৫",
                                    title = if (isBengali) "সেবা পরিমার্জন ও পরিবর্তন" else "Service Amendments",
                                    desc = if (isBengali) {
                                        "পরীক্ষার নতুন সিলেবাস ও পর্ষদের নির্দেশিকা অনুসারে যে কোনো সময় অ্যাপের স্টাডি কনটেন্ট পরিমার্জিত বা হালনাগাদ করা হতে পারে।"
                                    } else {
                                        "Course content and test series may be regularly updated in alignment with official WBBSE board notifications."
                                    }
                                )
                                TermsSectionItem(
                                    number = "৬",
                                    title = if (isBengali) "অ-সরকারি ডিসক্লেইমার ও তথ্যের সরকারি উৎস" else "Government Disclaimer & Source of Information",
                                    desc = if (isBengali) {
                                        "ExamSaathi একটি স্বাধীন বেসরকারি শিক্ষা অ্যাপ। এটি পশ্চিমবঙ্গ মধ্যশিক্ষা পর্ষদের (WBBSE) অফিসিয়াল অ্যাপ নয়। অফিসিয়াল তথ্যের জন্য ভিজিট করুন: WBBSE (https://wbbse.wb.gov.in)।"
                                    } else {
                                        "ExamSaathi is an independent private educational app. It does NOT represent or belong to any government entity or board. Official source: WBBSE (https://wbbse.wb.gov.in)."
                                    }
                                )
                            } else {
                                TermsSectionItem(
                                    number = "১",
                                    title = if (isBengali) "সংগৃহীত শিক্ষার্থীর তথ্য" else "Information Collected",
                                    desc = if (isBengali) {
                                        "শিক্ষার্থীর নাম, ইমেইল অথবা মোবাইল নম্বর, জেলা এবং স্কুলের নাম সংগ্রহ করা হয় কেবল প্রোফাইল তৈরি, ব্যাজ প্রদান ও রাজ্যভিত্তিক লিডারবোর্ডের জন্য।"
                                    } else {
                                        "Student name, email or phone number, district, and school information are collected solely for personalizing progress, certificates, and state leaderboards."
                                    }
                                )
                                TermsSectionItem(
                                    number = "২",
                                    title = if (isBengali) "তথ্যের ব্যবহার ও প্রগ্রেস ট্র্যাকিং" else "Data Usage & Progress Analytics",
                                    desc = if (isBengali) {
                                        "আপনার অধ্যায়ভিত্তিক পড়াশোনার অগ্রগতি, দুর্বল বিষয়ের বিশ্লেষণ, টেস্ট স্কোর এবং রিভিশন পরিকল্পনা সাজাতে এই তথ্য ব্যবহৃত হয়।"
                                    } else {
                                        "We analyze chapter progress, weak topics, and test scores solely to provide smart revision schedules and study recommendations."
                                    }
                                )
                                TermsSectionItem(
                                    number = "৩",
                                    title = if (isBengali) "ক্লাউড নিরাপত্তা ও এনক্রিপশন" else "Cloud Security & Encryption",
                                    desc = if (isBengali) {
                                        "ফায়ারবেস অথেনটিকেশন ও ক্লাউড ফায়ারস্টোরের শীর্ষস্থানীয় এনক্রিপশন প্রযুক্তির মাধ্যমে শিক্ষার্থীর সকল তথ্য নিরাপদে সংরক্ষিত থাকে। অফলাইন ডিভাইসে রুম ডেটাবেসে ক্যাশ সুরক্ষিত থাকে।"
                                    } else {
                                        "Data is securely stored using industry-standard Firebase authentication and cloud encryption protocols, with offline caching on device."
                                    }
                                )
                                TermsSectionItem(
                                    number = "৪",
                                    title = if (isBengali) "তৃতীয় পক্ষের সাথে শেয়ার না করা" else "Strict No-Third-Party Sharing",
                                    desc = if (isBengali) {
                                        "আমরা কোনো বাণিজ্যিক বিজ্ঞাপনদাতা বা বহিরাগত মার্কেটিং সংস্থার কাছে শিক্ষার্থীদের ব্যক্তিগত তথ্য বা ফোন নম্বর বিক্রি করি না।"
                                    } else {
                                        "We strictly do not sell, rent, or trade student personal data or contact details to any third-party advertisers."
                                    }
                                )
                                TermsSectionItem(
                                    number = "৫",
                                    title = if (isBengali) "শিক্ষার্থীর নিয়ন্ত্রণ ও ডেটা অধিকার" else "Student Rights & Data Control",
                                    desc = if (isBengali) {
                                        "শিক্ষার্থী যেকোনো সময় প্রোফাইল সেকশন থেকে নিজের বিবরণ সম্পাদনা করতে পারেন অথবা সম্পূর্ণ ডেটা রিসেট করার স্বাধীনতা উপভোগ করেন।"
                                    } else {
                                        "Students retain full control to edit their profile details or request progress reset directly from within the app settings."
                                    }
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            termsAccepted = true
                            showTermsDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = AppDesign.Radius.ButtonShape
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(AppDesign.IconSize.Small)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isBengali) "আমি সম্মত ও গ্রহণ করছি" else "I Agree & Accept",
                            style = AppDesign.Text.CaptionBold
                        )
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showTermsDialog = false }) {
                        Text(
                            text = if (isBengali) "বন্ধ করুন" else "Close",
                            style = AppDesign.Text.CaptionBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun TermsSectionItem(number: String, title: String, desc: String) {
    Surface(
        shape = AppDesign.Radius.ButtonShape,
        color = AppDesign.Colors.screenBackground(),
        border = BorderStroke(1.dp, AppDesign.Colors.cardBorder()),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = number,
                        style = AppDesign.Text.CaptionBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = AppDesign.Text.BodyBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = desc,
                style = AppDesign.Text.Caption,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
