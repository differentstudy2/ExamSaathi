package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.toBengaliDigits
import com.example.ui.theme.ExamGold

data class BookmarkItem(
    val id: Int,
    val title: String,
    val category: String,
    val contentSnippet: String
)

private fun defaultBookmarksList(isBengali: Boolean): List<BookmarkItem> = if (isBengali) {
    listOf(
        BookmarkItem(
            1,
            "বয়েলের সূত্র ও চার্লসের সূত্রের সমন্বয় রূপ: PV = nRT",
            "ভৌতবিজ্ঞান",
            "চাপ, আয়তন এবং পরম তাপমাত্রার সমন্বিত সমীকরণ ও আদর্শ গ্যাসের আচরণ।"
        ),
        BookmarkItem(
            2,
            "মহাবিদ্রোহের (১৮৫৭) প্রধান কেন্দ্রগুলি ও নেতৃত্ব",
            "ইতিহাস",
            "দিল্লি: বাহাদুর শাহ জাফর, ঝাঁসি: রানি লক্ষ্মীবাই, কানপুর: নানা সাহেব।"
        ),
        BookmarkItem(
            3,
            "লম্ব বৃত্তাকার চোঙের আয়তন ও বক্রতলের ক্ষেত্রফল",
            "গণিত",
            "আয়তন = πr²h এবং বক্রতলের ক্ষেত্রফল = ২πrh (যেখানে r = ব্যাসার্ধ, h = উচ্চতা)।"
        ),
        BookmarkItem(
            4,
            "কোষ বিভাজন: মায়োসিস ও মাইটোসিসের মূল পার্থক্য",
            "জীবনবিজ্ঞান",
            "মায়োসিস হ্রাস বিভাজন (জনন মাতৃকোষে) এবং মাইটোসিস সমবিভাজন (দেহকোষে)।"
        )
    )
} else {
    listOf(
        BookmarkItem(
            1,
            "Combined Boyle's & Charles's Law: PV = nRT",
            "Physics",
            "Combined equation relating pressure, volume, and absolute temperature."
        ),
        BookmarkItem(
            2,
            "Revolt of 1857: Key Centers & Leaders",
            "History",
            "Delhi: Bahadur Shah Zafar, Jhansi: Rani Lakshmibai, Kanpur: Nana Saheb."
        ),
        BookmarkItem(
            3,
            "Right Circular Cylinder: Volume & Curved Area",
            "Math",
            "Volume = πr²h and Curved Surface Area = 2πrh."
        ),
        BookmarkItem(
            4,
            "Cell Division: Mitosis vs Meiosis",
            "Biology",
            "Meiosis is reduction division; Mitosis is equational somatic division."
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookmarkHubScreen(
    isBengali: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val colorScheme = MaterialTheme.colorScheme
    var bookmarks by remember(isBengali) { mutableStateOf(defaultBookmarksList(isBengali)) }
    var selectedCategory by remember(isBengali) { mutableStateOf("ALL") }

    val categories = remember(bookmarks) {
        listOf("ALL") + bookmarks.map { it.category }.distinct()
    }
    val filteredBookmarks = remember(bookmarks, selectedCategory) {
        if (selectedCategory == "ALL") bookmarks
        else bookmarks.filter { it.category == selectedCategory }
    }

    Scaffold(
        containerColor = colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Column {
                TopAppBar(
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    title = {
                        Column {
                            Text(
                                text = if (isBengali) "সংরক্ষিত নোটস" else "Bookmark Hub",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                ),
                                color = colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isBengali) {
                                    "দ্রুত পুনরালোচনার জন্য গুরুত্বপূর্ণ সূত্র ও তথ্য"
                                } else {
                                    "Saved formulas and revision notes"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                                color = colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("bookmark_hub_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (isBengali) "ফিরে যান" else "Back",
                                tint = colorScheme.onSurface
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = colorScheme.background
                    )
                )
                HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.5f))
            }
        },
        modifier = modifier.fillMaxSize()
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(colorScheme.background),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Editorial Illustrated Hero Banner
                item(key = "bookmark_hero") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colorScheme.surface,
                        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_subject_books),
                                contentDescription = if (isBengali) "সংরক্ষিত নোটস" else "Saved Notes",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = if (isBengali) "সংরক্ষিত সূত্র ও নোটস" else "Saved Formulas & Notes",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.5.sp
                                    ),
                                    color = colorScheme.onSurface
                                )
                                Text(
                                    text = if (isBengali) {
                                        "পরীক্ষার আগে দ্রুত পুনরালোচনার জন্য আপনার ব্যক্তিগত সংগ্রহ।"
                                    } else {
                                        "Your personal collection for quick last-minute exam revision."
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = if (isBengali) "${bookmarks.size.toBengaliDigits()}টি" else "${bookmarks.size}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                // Category Filter Chips
                if (categories.size > 2) {
                    item(key = "bookmark_filters") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            categories.forEach { cat ->
                                val isSelected = selectedCategory == cat
                                val label = if (cat == "ALL") {
                                    if (isBengali) "সব বিষয়" else "All Subjects"
                                } else cat
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) colorScheme.primary else colorScheme.surface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) colorScheme.primary else colorScheme.outlineVariant
                                    ),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { selectedCategory = cat }
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 12.sp
                                        ),
                                        color = if (isSelected) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Section Title
                item(key = "bookmark_list_header") {
                    Text(
                        text = if (isBengali) {
                            "আপনার সংরক্ষিত তালিকা (${filteredBookmarks.size.toBengaliDigits()}টি)"
                        } else {
                            "Your Bookmarks (${filteredBookmarks.size})"
                        },
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp
                        ),
                        color = colorScheme.onSurface
                    )
                }

                if (filteredBookmarks.isEmpty()) {
                    item(key = "bookmark_empty") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colorScheme.surface,
                            border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.65f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_subject_books),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(68.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                )
                                Text(
                                    text = if (isBengali) "কোনো সংরক্ষিত নোট নেই" else "No bookmarks saved",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                OutlinedButton(
                                    onClick = {
                                        bookmarks = defaultBookmarksList(isBengali)
                                        selectedCategory = "ALL"
                                    },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = if (isBengali) "প্রাথমিক সূত্র ফিরিয়ে আনুন" else "Restore Sample Formulas",
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                } else {
                    items(filteredBookmarks, key = { it.id }) { item ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colorScheme.surface,
                            border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("bookmark_item_${item.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = item.category,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            ),
                                            color = colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            bookmarks = bookmarks.filter { it.id != item.id }
                                            if (selectedCategory != "ALL" && bookmarks.none { it.category == selectedCategory }) {
                                                selectedCategory = "ALL"
                                            }
                                        },
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.BookmarkAdded,
                                            contentDescription = if (isBengali) "সংরক্ষণ সরান" else "Remove bookmark",
                                            tint = ExamGold,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        lineHeight = 21.sp
                                    ),
                                    color = colorScheme.onSurface
                                )
                                Text(
                                    text = item.contentSnippet,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 13.sp,
                                        lineHeight = 19.sp
                                    ),
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }
    }
}
