package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AcademicClass
import com.example.data.model.AcademicClassProvider
import com.example.data.model.StudentProfile
import com.example.ui.components.StudentAvatar
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.PrimaryIndigo
import com.example.ui.viewmodel.DeshExamViewModel
import com.example.util.UserAgeBand

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    viewModel: DeshExamViewModel,
    profile: StudentProfile,
    isBengali: Boolean,
    districts: List<String>,
    districtSchoolsMap: Map<String, List<String>>,
    isLoadingDistricts: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val isAuthLoading by viewModel.isAuthLoading.collectAsStateWithLifecycle()
    val isUploadingPhoto by viewModel.isUploadingProfilePhoto.collectAsStateWithLifecycle()
    val authUserState by viewModel.authUserState.collectAsStateWithLifecycle()
    val userAgeBand by viewModel.userAgeBand.collectAsStateWithLifecycle()
    val allClassesList by AcademicClassProvider.ALL_CLASSES_FLOW.collectAsStateWithLifecycle()

    val focusManager = LocalFocusManager.current
    var showAvatarSelectionDialog by remember { mutableStateOf(false) }

    // Zero-permission Android Photo Picker (Google Play Policy compliant)
    val singlePhotoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                viewModel.updateProfileImageUri(uri.toString())
            }
        }
    )

    val auth = authUserState
    val defaultEditName = remember(profile.name, auth) {
        when {
            profile.name.isNotBlank() -> profile.name
            !auth?.displayName.isNullOrBlank() -> auth?.displayName ?: ""
            !auth?.email.isNullOrBlank() -> auth?.email?.substringBefore("@") ?: ""
            else -> ""
        }
    }

    var editName by remember(defaultEditName) { mutableStateOf(defaultEditName) }
    var editSchool by remember(profile.school) { mutableStateOf(profile.school) }
    var editDistrict by remember(profile.district) { mutableStateOf(profile.district) }

    val isUnder13 = userAgeBand == UserAgeBand.UNDER_13
    val filteredClasses = remember(allClassesList, isUnder13) {
        AcademicClassProvider.getClassesForAgeBand(isUnder13, allClassesList)
    }
    val normalizedClassId = remember(profile.classId, isUnder13) {
        AcademicClassProvider.normalizeClassIdForAgeBand(profile.classId, isUnder13)
    }
    var selectedClass by remember(normalizedClassId, filteredClasses) {
        mutableStateOf(
            filteredClasses.find { it.id == normalizedClassId }
                ?: filteredClasses.firstOrNull()
                ?: AcademicClassProvider.DEFAULT_CLASSES.first()
        )
    }

    val saveProfileChanges: () -> Unit = {
        focusManager.clearFocus()
        val safeName = editName.trim().ifBlank { profile.name }
        viewModel.updateProfileDetails(safeName, editSchool.trim(), editDistrict.trim(), selectedClass.targetExam)
        viewModel.switchActiveExamClass(selectedClass.id, "all")
        onBack()
    }

    val classRangeSubtitle = if (isUnder13) {
        if (isBengali) "পশ্চিমবঙ্গ পর্ষদ • ৫ম–৭ম শ্রেণি" else "WBBSE • Classes 5–7"
    } else {
        if (isBengali) "পশ্চিমবঙ্গ পর্ষদ • ৫ম–১০ম শ্রেণি" else "WBBSE • Classes 5–10"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .testTag("edit_profile_screen")
    ) {
        // Pinned Crisp SaaS Top Bar
        Surface(
            color = MaterialTheme.colorScheme.background,
            tonalElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_back_edit_profile")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isBengali) "ফিরে যান" else "Back",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isBengali) "প্রোফাইল সম্পাদনা" else "Edit Profile",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = classRangeSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = saveProfileChanges,
                    enabled = !isAuthLoading,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .height(40.dp)
                        .testTag("btn_save_profile_top")
                ) {
                    if (isAuthLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (isBengali) "সংরক্ষণ" else "Save",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }

        HorizontalDivider(
            thickness = 0.75.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Live Identity & Avatar Card (Fixed unclipped camera badge, clean SaaS look)
                item(key = "edit_profile_preview") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
                        shadowElevation = 0.5.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            PrimaryIndigo.copy(alpha = 0.06f),
                                            Color.Transparent
                                        )
                                    )
                                )
                                .padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                // Avatar with UNCLIPPED floating camera badge
                                Box(
                                    modifier = Modifier
                                        .size(76.dp)
                                        .clickable { showAvatarSelectionDialog = true }
                                        .testTag("btn_change_avatar"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(72.dp)
                                            .border(2.dp, PrimaryIndigo.copy(alpha = 0.65f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        StudentAvatar(
                                            profileImageUri = profile.profileImageUri,
                                            displayName = editName.ifBlank { profile.name },
                                            size = 64.dp,
                                            googlePhotoUrl = auth?.photoUrl
                                        )
                                        if (isUploadingPhoto) {
                                            Box(
                                                modifier = Modifier
                                                    .size(64.dp)
                                                    .clip(CircleShape)
                                                    .background(Color.Black.copy(alpha = 0.45f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                CircularProgressIndicator(
                                                    color = Color.White,
                                                    strokeWidth = 2.5.dp,
                                                    modifier = Modifier.size(26.dp)
                                                )
                                            }
                                        }
                                    }

                                    Surface(
                                        shape = CircleShape,
                                        color = PrimaryIndigo,
                                        border = BorderStroke(2.dp, MaterialTheme.colorScheme.surface),
                                        shadowElevation = 2.dp,
                                        modifier = Modifier
                                            .size(26.dp)
                                            .align(Alignment.BottomEnd)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.CameraAlt,
                                                contentDescription = if (isBengali) "ছবি পরিবর্তন" else "Change Photo",
                                                tint = Color.White,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = editName.ifBlank {
                                            if (isBengali) "শিক্ষার্থীর নাম" else "Student Name"
                                        },
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 17.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    val classShort = AcademicClassProvider.getBengaliClassShortBadge(selectedClass.classNumber)
                                    val distPart = editDistrict.takeIf { it.isNotBlank() }?.let { " • $it" } ?: ""
                                    Text(
                                        text = "${if (isBengali) "পশ্চিমবঙ্গ পর্ষদ" else "WBBSE"} • $classShort$distPart",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = PrimaryIndigo,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.School,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = editSchool.ifBlank {
                                                if (isBengali) "বিদ্যালয় নির্বাচন করুন" else "Select your school"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Text(
                                        text = if (isBengali) "ছবি বদলাতে অ্যাভাটারে ট্যাপ করুন" else "Tap avatar to change photo",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. Basic Information Form Card
                item(key = "edit_profile_basic_info") {
                    SaaSProfileCard {
                        SaaSSectionHeader(
                            title = if (isBengali) "ব্যক্তিগত তথ্য" else "Personal Details",
                            subtitle = if (isBengali) "আপনার নাম, জেলা ও বিদ্যালয়ের তথ্য আপডেট করুন" else "Update your name, district & school"
                        )

                        OutlinedTextField(
                            value = editName,
                            onValueChange = { editName = it },
                            label = { Text(if (isBengali) "শিক্ষার্থীর পুরো নাম" else "Full Name") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_edit_name_new")
                        )

                        // District Dropdown
                        var districtExpanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(
                            expanded = districtExpanded,
                            onExpandedChange = { districtExpanded = !districtExpanded },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = editDistrict,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text(if (isBengali) "জেলা" else "District") },
                                leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
                                trailingIcon = {
                                    if (isLoadingDistricts) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = districtExpanded)
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                                    .testTag("input_edit_district_dropdown_new")
                            )
                            ExposedDropdownMenu(
                                expanded = districtExpanded,
                                onDismissRequest = { districtExpanded = false }
                            ) {
                                districts.forEach { dist ->
                                    DropdownMenuItem(
                                        text = { Text(dist) },
                                        onClick = {
                                            editDistrict = dist
                                            districtExpanded = false
                                            val suggestedSchools = districtSchoolsMap[dist] ?: emptyList()
                                            if (suggestedSchools.isNotEmpty()) {
                                                editSchool = suggestedSchools.first()
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        // School Dropdown
                        var schoolExpanded by remember { mutableStateOf(false) }
                        val districtSchools = remember(editDistrict, districtSchoolsMap) {
                            districtSchoolsMap[editDistrict] ?: emptyList()
                        }
                        ExposedDropdownMenuBox(
                            expanded = schoolExpanded,
                            onExpandedChange = { schoolExpanded = !schoolExpanded },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = editSchool,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text(if (isBengali) "বিদ্যালয়ের নাম" else "School Name") },
                                leadingIcon = { Icon(Icons.Default.School, contentDescription = null) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = schoolExpanded) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                                    .testTag("input_edit_school_dropdown_new")
                            )
                            ExposedDropdownMenu(
                                expanded = schoolExpanded,
                                onDismissRequest = { schoolExpanded = false }
                            ) {
                                if (districtSchools.isEmpty()) {
                                    DropdownMenuItem(
                                        text = { Text(if (isBengali) "কোনো বিদ্যালয় পাওয়া যায়নি" else "No schools found") },
                                        onClick = { schoolExpanded = false }
                                    )
                                } else {
                                    districtSchools.forEach { sch ->
                                        DropdownMenuItem(
                                            text = { Text(sch) },
                                            onClick = {
                                                editSchool = sch
                                                schoolExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Clean Single-Surface Class Selection Card (No redundant Step 1 Board or Step 3 Stream!)
                item(key = "edit_profile_class_selector") {
                    val selectedBadge = AcademicClassProvider.getBengaliClassShortBadge(selectedClass.classNumber)
                    SaaSProfileCard(
                        modifier = Modifier.testTag("card_step_2_classes")
                    ) {
                        SaaSSectionHeader(
                            title = if (isBengali) "শ্রেণি নির্বাচন" else "Select Class",
                            subtitle = if (isUnder13) {
                                if (isBengali) "১৩ বছরের কম শিক্ষার্থীদের জন্য ৫ম–৭ম শ্রেণি" else "WBBSE Classes 5–7 for under-13 learners"
                            } else {
                                if (isBengali) "পাঠ্যক্রম অনুযায়ী আপনার শ্রেণি বেছে নিন" else "Choose your active WBBSE class"
                            },
                            badgeText = selectedBadge,
                            badgeColor = PrimaryIndigo
                        )

                        // Clean 3-column grid of class selection tiles (no duplicate chips + radio list!)
                        val rows = remember(filteredClasses) { filteredClasses.chunked(3) }
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            rows.forEach { rowClasses ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowClasses.forEach { cls ->
                                        SaaSClassOptionTile(
                                            cls = cls,
                                            isSelected = selectedClass.id == cls.id,
                                            onClick = { selectedClass = cls },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("class_option_${cls.id}")
                                        )
                                    }
                                    repeat(3 - rowClasses.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }

                        // Compact info line for selected class
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = PrimaryIndigo.copy(alpha = 0.07f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = CorrectGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (isBengali) {
                                        "নির্বাচিত: ${selectedClass.nameBengali} • ${selectedClass.targetExam}"
                                    } else {
                                        "Selected: ${selectedClass.name} • ${selectedClass.targetExam}"
                                    },
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // 4. Primary Save & Cancel Actions
                item(key = "edit_profile_actions") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = saveProfileChanges,
                            enabled = !isAuthLoading,
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("btn_save_profile_new_screen")
                        ) {
                            if (isAuthLoading) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isBengali) "পরিবর্তন সংরক্ষণ করুন" else "Save Changes",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onBack,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("btn_cancel_edit_profile")
                        ) {
                            Text(
                                text = if (isBengali) "বাতিল করুন" else "Cancel",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAvatarSelectionDialog) {
        AvatarSelectionDialog(
            profileImageUri = profile.profileImageUri,
            googlePhotoUrl = auth?.photoUrl,
            isBengali = isBengali,
            onDismiss = { showAvatarSelectionDialog = false },
            onPickFromGallery = {
                showAvatarSelectionDialog = false
                singlePhotoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onSelectUri = { uri ->
                showAvatarSelectionDialog = false
                viewModel.updateProfileImageUri(uri)
            }
        )
    }
}

@Composable
private fun SaaSClassOptionTile(
    cls: AcademicClass,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val badgeText = AcademicClassProvider.getBengaliClassShortBadge(cls.classNumber)
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) PrimaryIndigo else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) PrimaryIndigo else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
        ),
        modifier = modifier
            .heightIn(min = 66.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    ),
                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = if (cls.classNumber == 10) "মাধ্যমিক" else "পর্ষদ",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = if (isSelected) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AvatarSelectionDialog(
    profileImageUri: String,
    googlePhotoUrl: String?,
    isBengali: Boolean,
    onDismiss: () -> Unit,
    onPickFromGallery: () -> Unit,
    onSelectUri: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isBengali) "প্রোফাইল ছবি পরিবর্তন" else "Change Profile Photo",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = onPickFromGallery,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isBengali) "গ্যালারি থেকে ছবি বাছুন" else "Choose from Gallery")
                }

                if (!googlePhotoUrl.isNullOrBlank()) {
                    Button(
                        onClick = { onSelectUri(googlePhotoUrl) },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    ) {
                        Icon(Icons.Default.AccountCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isBengali) "গুগল অ্যাকাউন্ট ছবি ব্যবহার করুন" else "Use Google Photo")
                    }
                }

                if (profileImageUri.isNotBlank()) {
                    TextButton(
                        onClick = { onSelectUri("") },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Icon(
                            Icons.Default.DeleteOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isBengali) "ছবি মুছে ফেলুন" else "Remove Photo",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                Text(
                    text = if (isBengali) "অবতার বেছে নিন" else "Choose an Avatar",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val avatars = listOf(
                    "1" to "🎓", "2" to "🔭", "3" to "💻", "4" to "📚",
                    "5" to "🎨", "6" to "🚀", "7" to "🦁", "8" to "🧠"
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    avatars.chunked(4).forEach { rowItems ->
                        Row(
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            rowItems.forEach { (code, emoji) ->
                                val isCurrent = profileImageUri == "avatar:$code"
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when (code) {
                                                "1" -> Brush.linearGradient(listOf(Color(0xFF4F46E5), Color(0xFF7C3AED)))
                                                "2" -> Brush.linearGradient(listOf(Color(0xFF2563EB), Color(0xFF0891B2)))
                                                "3" -> Brush.linearGradient(listOf(Color(0xFF1E293B), Color(0xFF0F766E)))
                                                "4" -> Brush.linearGradient(listOf(Color(0xFF059669), Color(0xFF047857)))
                                                "5" -> Brush.linearGradient(listOf(Color(0xFFDB2777), Color(0xFFE11D48)))
                                                "6" -> Brush.linearGradient(listOf(Color(0xFFEA580C), Color(0xFFDC2626)))
                                                "7" -> Brush.linearGradient(listOf(Color(0xFFD97706), Color(0xFFB45309)))
                                                else -> Brush.linearGradient(listOf(Color(0xFF7C3AED), Color(0xFFC026D3)))
                                            }
                                        )
                                        .border(
                                            width = if (isCurrent) 2.5.dp else 0.dp,
                                            color = if (isCurrent) PrimaryIndigo else Color.Transparent,
                                            shape = CircleShape
                                        )
                                        .clickable { onSelectUri("avatar:$code") },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(emoji, fontSize = 22.sp)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isBengali) "বন্ধ করুন" else "Close")
            }
        }
    )
}
