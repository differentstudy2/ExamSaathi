package com.example.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.auth.AuthUserState
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.AppSettings
import com.example.ui.viewmodel.DeshExamViewModel
import com.example.util.ExamSaathiConfig

/**
 * Grouped SaaS Workspace, Cloud Account, Preferences, Privacy, and Danger Zone items
 * rendered inside the Profile LazyColumn.
 */
internal fun LazyListScope.profileAccountAndSettingsItems(
    viewModel: DeshExamViewModel,
    authUser: AuthUserState?,
    isGuest: Boolean,
    isUnder13: Boolean,
    isAuthLoading: Boolean,
    appSettings: AppSettings,
    isBengali: Boolean,
    context: Context,
    onToggleLanguage: () -> Unit,
    onOpenSettings: () -> Unit,
    onRequestSignOut: () -> Unit,
    onRequestDeleteAccount: () -> Unit
) {
    // 1. Cloud Account & Sync Card
    item(key = "account_cloud_sync") {
        var isSyncing by remember { mutableStateOf(false) }

        SaaSProfileCard {
            val isSignedIn = authUser != null && !isGuest
            val statusBadge = when {
                isSignedIn -> if (isBengali) "সিঙ্কড" else "Synced"
                isUnder13 -> if (isBengali) "নিরাপদ মোড" else "Safe Mode"
                else -> if (isBengali) "গেস্ট মোড" else "Guest"
            }
            val statusColor = when {
                isSignedIn -> CorrectGreen
                isUnder13 -> PrimaryIndigo
                else -> TertiaryAmber
            }

            SaaSSectionHeader(
                title = if (isBengali) "ক্লাউড অ্যাকাউন্ট ও ব্যাকআপ" else "Cloud Account & Backup",
                subtitle = when {
                    authUser?.email != null -> authUser.email
                    isUnder13 -> if (isBengali) "১৩ বছরের কম শিক্ষার্থীদের জন্য সুরক্ষিত গেস্ট মোড" else "Protected guest mode for under-13 learners"
                    else -> if (isBengali) "আপনার অগ্রগতি ক্লাউডে সংরক্ষণ করতে সাইন ইন করুন" else "Sign in to back up progress across devices"
                },
                badgeText = statusBadge,
                badgeColor = statusColor
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isSignedIn) {
                    Button(
                        onClick = {
                            if (!isSyncing) {
                                isSyncing = true
                                viewModel.syncAllDataWithFirebase { ok, msg ->
                                    isSyncing = false
                                    val feedback = msg.ifBlank {
                                        if (ok) {
                                            if (isBengali) "ডেটা সফলভাবে ক্লাউডে সিঙ্ক হয়েছে" else "Synced successfully"
                                        } else {
                                            if (isBengali) "সিঙ্ক করা যায়নি, আবার চেষ্টা করুন" else "Sync failed, please retry"
                                        }
                                    }
                                    Toast.makeText(context, feedback, Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        enabled = !isSyncing,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("profile_cloud_sync_btn")
                    ) {
                        if (isSyncing) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(17.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isSyncing) {
                                if (isBengali) "সিঙ্ক হচ্ছে..." else "Syncing..."
                            } else {
                                if (isBengali) "এখনই ক্লাউড সিঙ্ক করুন" else "Sync Cloud Data"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                } else if (!isUnder13) {
                    Button(
                        onClick = { viewModel.navigateTo(AppScreen.AUTH) },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("profile_guest_signin_btn")
                    ) {
                        Icon(Icons.Default.Login, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isBengali) "ক্লাউড অ্যাকাউন্টে সাইন ইন করুন" else "Sign In for Cloud Sync",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }

    // 2. Grouped SaaS Preferences & Security Card
    item(key = "account_preferences_group") {
        var isChangingPassword by remember { mutableStateOf(false) }
        var newPassword by remember { mutableStateOf("") }
        var confirmPassword by remember { mutableStateOf("") }
        var showPassword by remember { mutableStateOf(false) }
        val focusManager = LocalFocusManager.current
        val isAdmin = remember(authUser?.email) { viewModel.isCurrentUserAdmin() }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
            shadowElevation = 0.5.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (isBengali) "অ্যাপ ও পছন্দসমূহ" else "App & Preferences",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.2.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp)
                )

                // Dark Mode Toggle
                SaaSToggleRow(
                    icon = Icons.Default.DarkMode,
                    iconTint = PrimaryIndigo,
                    title = if (isBengali) "ডার্ক মোড" else "Dark Mode",
                    subtitle = if (isBengali) "রাতের পড়াশোনার জন্য আরামদায়ক থিম" else "Comfortable low-light interface",
                    checked = appSettings.isDarkMode,
                    onCheckedChange = { viewModel.toggleDarkMode() },
                    modifier = Modifier.testTag("profile_toggle_dark_mode")
                )

                SaaSHairlineDivider()

                // Sound Effects Toggle
                SaaSToggleRow(
                    icon = Icons.Default.VolumeUp,
                    iconTint = CorrectGreen,
                    title = if (isBengali) "সাউন্ড ও ভাইব্রেশন" else "Sound & Haptics",
                    subtitle = if (isBengali) "কুইজের সঠিক ও ভুল উত্তরের অডিও প্রতিক্রিয়া" else "Quiz feedback audio effects",
                    checked = appSettings.soundEffectsEnabled,
                    onCheckedChange = { viewModel.toggleSoundEffects(it) },
                    modifier = Modifier.testTag("profile_toggle_sound")
                )

                SaaSHairlineDivider()

                // Language Toggle Row
                SaaSSettingsRow(
                    icon = Icons.Default.Translate,
                    iconTint = ExamCyan,
                    title = if (isBengali) "অ্যাপের ভাষা" else "App Language",
                    subtitle = if (isBengali) "বর্তমান: বাংলা (English এ বদলান)" else "Current: English (Switch to বাংলা)",
                    trailingBadge = if (isBengali) "বাংলা" else "EN",
                    onClick = onToggleLanguage,
                    modifier = Modifier.testTag("toggle_language_btn")
                )

                // Password & Security (only for email-authenticated users)
                if (authUser?.email != null) {
                    SaaSHairlineDivider()

                    SaaSSettingsRow(
                        icon = Icons.Default.LockReset,
                        iconTint = TertiaryAmber,
                        title = if (isBengali) "পাসওয়ার্ড ও নিরাপত্তা" else "Password & Security",
                        subtitle = if (isBengali) "পাসওয়ার্ড আপডেট বা রিসেট লিংক পাঠান" else "Update password or send reset email",
                        onClick = { isChangingPassword = !isChangingPassword },
                        modifier = Modifier.testTag("profile_row_password")
                    )

                    AnimatedVisibility(visible = isChangingPassword) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = newPassword,
                                onValueChange = { newPassword = it },
                                label = { Text(if (isBengali) "নতুন পাসওয়ার্ড" else "New Password") },
                                singleLine = true,
                                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { showPassword = !showPassword }) {
                                        Icon(
                                            imageVector = if (showPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                            contentDescription = if (isBengali) "পাসওয়ার্ড দেখান" else "Toggle password visibility"
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = confirmPassword,
                                onValueChange = { confirmPassword = it },
                                label = { Text(if (isBengali) "পাসওয়ার্ড নিশ্চিত করুন" else "Confirm Password") },
                                singleLine = true,
                                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        authUser.email?.let { viewModel.sendPasswordReset(it) }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                ) {
                                    Text(
                                        text = if (isBengali) "রিসেট লিংক" else "Reset Email",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                                Button(
                                    onClick = {
                                        focusManager.clearFocus()
                                        if (newPassword.length >= 6 && newPassword == confirmPassword) {
                                            viewModel.updateAccountPassword(newPassword)
                                            newPassword = ""
                                            confirmPassword = ""
                                            isChangingPassword = false
                                        }
                                    },
                                    enabled = !isAuthLoading && newPassword.length >= 6 && newPassword == confirmPassword,
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                ) {
                                    Text(
                                        text = if (isBengali) "আপডেট করুন" else "Update",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                    }
                }

                // Admin Panel (only for authorized admins)
                if (isAdmin) {
                    SaaSHairlineDivider()
                    SaaSSettingsRow(
                        icon = Icons.Default.AdminPanelSettings,
                        iconTint = PrimaryIndigo,
                        title = if (isBengali) "অ্যাডমিন কন্ট্রোল প্যানেল" else "Admin Control Panel",
                        subtitle = if (isBengali) "কনটেন্ট ও কুইজ ম্যানেজমেন্ট" else "Manage curriculum & content",
                        onClick = { viewModel.navigateTo(AppScreen.ADMIN_PANEL) },
                        modifier = Modifier.testTag("profile_row_admin_panel")
                    )
                }

                SaaSHairlineDivider()

                // Privacy Policy (External Browser — Play Policy Compliant)
                SaaSSettingsRow(
                    icon = Icons.Default.PrivacyTip,
                    iconTint = PrimaryIndigo,
                    title = if (isBengali) "গোপনীয়তা নীতি" else "Privacy Policy",
                    subtitle = if (isBengali) "ব্রাউজারে আমাদের গোপনীয়তা নীতি পড়ুন" else "Read our privacy policy in browser",
                    trailingIcon = Icons.Default.OpenInNew,
                    onClick = { ExamSaathiConfig.openPrivacyPolicy(context, isBengali) },
                    modifier = Modifier.testTag("profile_privacy_policy_card")
                )
            }
        }
    }

    // 3. Account Control & Danger Zone (Sign Out + Play-Policy Permanent Deletion)
    item(key = "account_danger_zone") {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, WrongRed.copy(alpha = 0.25f)),
            shadowElevation = 0.5.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (isBengali) "অ্যাকাউন্ট পরিচালনা" else "Account Control",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.2.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp)
                )

                SaaSSettingsRow(
                    icon = Icons.AutoMirrored.Filled.Logout,
                    iconTint = PrimaryIndigo,
                    title = if (isBengali) "লগআউট / অ্যাকাউন্ট পরিবর্তন" else "Sign Out / Switch Account",
                    subtitle = if (isBengali) "ক্লাউডে সংরক্ষিত প্রগতি নিরাপদ থাকবে" else "Your cloud progress stays safely saved",
                    onClick = onRequestSignOut,
                    modifier = Modifier.testTag("profile_signout_btn")
                )

                SaaSHairlineDivider()

                SaaSSettingsRow(
                    icon = Icons.Default.DeleteForever,
                    iconTint = WrongRed,
                    title = if (isBengali) "স্থায়ীভাবে অ্যাকাউন্ট মুছুন" else "Delete Account Permanently",
                    titleColor = WrongRed,
                    subtitle = if (isBengali) "অ্যাকাউন্ট ও সমস্ত ডেটা চিরতরে মুছে ফেলা হবে" else "Permanently removes account and all data",
                    onClick = onRequestDeleteAccount,
                    modifier = Modifier.testTag("profile_delete_account_btn")
                )
            }
        }
    }
}

@Composable
private fun SaaSHairlineDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        thickness = 0.75.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    )
}

@Composable
private fun SaaSSettingsRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    trailingBadge: String? = null,
    trailingIcon: ImageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconTint.copy(alpha = 0.11f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(19.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (!trailingBadge.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = PrimaryIndigo.copy(alpha = 0.1f)
            ) {
                Text(
                    text = trailingBadge,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = PrimaryIndigo,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        } else {
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun SaaSToggleRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconTint.copy(alpha = 0.11f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(19.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
