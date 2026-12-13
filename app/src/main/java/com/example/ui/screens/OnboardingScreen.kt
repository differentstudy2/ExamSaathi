package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.graphics.luminance
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.auth.AuthUserState
import com.example.data.model.AcademicClass
import com.example.data.model.AcademicClassProvider
import com.example.data.model.StudentProfile
import com.example.data.model.toBengaliDigits
import com.example.ui.theme.AppCard
import com.example.ui.theme.AppDesign
import com.example.ui.theme.AppPrimaryButton

/**
 * Streamlined 1-screen onboarding for ExamSaathi:
 * - Collects only the student's Name and WBBSE Class (5–10)
 * - Zero unnecessary personal fields (no phone, gender, DOB, or unused goals)
 * - District & school are set lazily inside Leaderboard or Edit Profile
 */
@Composable
fun OnboardingScreen(
    profile: StudentProfile,
    isBengali: Boolean,
    districts: List<String> = emptyList(),
    districtSchoolsMap: Map<String, List<String>> = emptyMap(),
    isLoadingDistricts: Boolean = false,
    onCompleteOnboarding: (
        name: String,
        classLevel: String,
        district: String,
        school: String,
        targetExam: String,
        stream: String,
        studyGoals: List<String>,
        phone: String,
        gender: String,
        dob: String
    ) -> Unit,
    onNavigateToAuth: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    authUserState: AuthUserState? = null,
    isUnder13: Boolean = false
) {
    val focusManager = LocalFocusManager.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    val supportedClasses = remember(isUnder13) {
        AcademicClassProvider.getClassesForAgeBand(isUnder13, AcademicClassProvider.DEFAULT_CLASSES)
    }

    val defaultOnboardingName = remember(profile.name, authUserState) {
        when {
            profile.name.isNotBlank() &&
                !profile.name.equals("Student", ignoreCase = true) &&
                !profile.name.equals("শিক্ষার্থী", ignoreCase = true) -> profile.name
            authUserState?.displayName?.isNotBlank() == true -> authUserState.displayName
            authUserState?.email?.isNotBlank() == true -> authUserState.email.substringBefore("@")
            else -> ""
        }
    }

    val initialClassId = remember(profile.classId, isUnder13) {
        AcademicClassProvider.normalizeClassIdForAgeBand(profile.classId, isUnder13)
    }

    var name by rememberSaveable(defaultOnboardingName) { mutableStateOf(defaultOnboardingName) }
    var selectedClassId by rememberSaveable(initialClassId, isUnder13) { mutableStateOf(initialClassId) }

    val selectedClass = remember(selectedClassId, supportedClasses) {
        supportedClasses.find { it.id == selectedClassId } ?: supportedClasses.first()
    }

    val canSubmit = name.trim().isNotBlank() && selectedClassId.isNotBlank()

    val submitOnboarding: () -> Unit = {
        val cleanName = name.trim()
        if (cleanName.isNotBlank()) {
            focusManager.clearFocus()
            onCompleteOnboarding(
                cleanName,
                selectedClass.nameBengali,
                profile.district.trim(),
                profile.school.trim(),
                selectedClass.targetExam,
                "all",
                emptyList(),
                "",
                "",
                ""
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = AppDesign.Spacing.ScreenHorizontal, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Compact brand welcome header
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
                        modifier = Modifier.size(62.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_subject_books),
                            contentDescription = if (isBengali) "ExamSaathi স্বাগতম" else "ExamSaathi Welcome",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Text(
                        text = if (isBengali) "ExamSaathi-তে স্বাগতম" else "Welcome to ExamSaathi",
                        style = AppDesign.Text.Title,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (isBengali) {
                            "নাম ও শ্রেণি বেছে নিয়ে এখনই পড়াশোনা শুরু করুন"
                        } else {
                            "Pick your name and class to start learning right away"
                        },
                        style = AppDesign.Text.Caption,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                // 1. Name Card
                AppCard(
                    contentPadding = PaddingValues(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isBengali) "আপনার নাম" else "Your Name",
                        style = AppDesign.Text.BodyBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = { if (it.length <= 40) name = it },
                        placeholder = {
                            Text(
                                text = if (isBengali) "যেমন: অনির্বাণ" else "e.g., Anirban",
                                style = AppDesign.Text.Body,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        singleLine = true,
                        textStyle = AppDesign.Text.Body,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        ),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { focusManager.clearFocus() }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_name_input")
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isBengali) {
                            "লিডারবোর্ডে শুধু আপনার প্রথম নাম দেখানো হবে।"
                        } else {
                            "Only your first name is shown on leaderboards."
                        },
                        style = AppDesign.Text.Caption,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // 2. Class Selection Card (WBBSE Classes 5–10)
                AppCard(
                    contentPadding = PaddingValues(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isBengali) "আপনার শ্রেণি বেছে নিন" else "Select Your Class",
                            style = AppDesign.Text.BodyBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = if (isUnder13) {
                                    if (isBengali) "পর্ষদ • ৫ম–৭ম" else "WBBSE • 5–7"
                                } else {
                                    if (isBengali) "পশ্চিমবঙ্গ পর্ষদ" else "WBBSE"
                                },
                                style = AppDesign.Text.CaptionBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        supportedClasses.chunked(2).forEach { rowClasses ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowClasses.forEach { academicClass ->
                                    OnboardingClassTile(
                                        academicClass = academicClass,
                                        selected = academicClass.id == selectedClassId,
                                        isBengali = isBengali,
                                        isDark = isDark,
                                        onClick = { selectedClassId = academicClass.id },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (rowClasses.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (isUnder13) {
                            if (isBengali) {
                                "১৩ বছরের কম বয়সীদের জন্য পঞ্চম থেকে সপ্তম শ্রেণি নির্ধারিত রয়েছে।"
                            } else {
                                "Classes 5 to 7 are enabled for learners under 13."
                            }
                        } else {
                            if (isBengali) {
                                "জেলা ও স্কুল পরে প্রোফাইল বা লিডারবোর্ড থেকে যোগ করা যাবে।"
                            } else {
                                "You can add your district & school anytime from Leaderboard or Profile."
                            }
                        },
                        style = AppDesign.Text.Caption,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
            }

            // Bottom Pinned Action Bar
            Surface(
                color = MaterialTheme.colorScheme.background,
                tonalElevation = AppDesign.Elevation.None,
                shadowElevation = AppDesign.Elevation.None,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = AppDesign.Spacing.ScreenHorizontal, vertical = 12.dp)
                ) {
                    AppPrimaryButton(
                        text = if (isBengali) "পড়াশোনা শুরু করুন" else "Start Learning",
                        onClick = submitOnboarding,
                        enabled = canSubmit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_start_btn")
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingClassTile(
    academicClass: AcademicClass,
    selected: Boolean,
    isBengali: Boolean,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor = when {
        selected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.5f else 0.7f)
        else -> MaterialTheme.colorScheme.background
    }
    val borderColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        border = BorderStroke(if (selected) 1.75.dp else 1.dp, borderColor),
        modifier = modifier
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("onboarding_class_${academicClass.classNumber}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.primaryContainer
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isBengali) academicClass.classNumber.toBengaliDigits() else "${academicClass.classNumber}",
                    style = AppDesign.Text.BodyBold,
                    color = if (selected) Color.White else MaterialTheme.colorScheme.primary
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = if (isBengali) academicClass.nameBengali else academicClass.nameEnglish,
                    style = AppDesign.Text.BodyBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (academicClass.classNumber == 10) {
                        if (isBengali) "মাধ্যমিক" else "Madhyamik"
                    } else {
                        if (isBengali) "ক্লাস ${academicClass.classNumber.toBengaliDigits()}" else "Grade ${academicClass.classNumber}"
                    },
                    style = AppDesign.Text.Caption,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }

            if (selected) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = if (isBengali) "নির্বাচিত" else "Selected",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
