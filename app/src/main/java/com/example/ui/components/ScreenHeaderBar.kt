package com.example.ui.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

/**
 * Delegates directly to the shared scroll-aware TopHeaderBar component so every screen
 * uses one consistent header matching the screen background colour.
 */
@Composable
fun ScreenHeaderBar(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    isBengali: Boolean = true,
    showBackButton: Boolean = true,
    isVisible: Boolean = true,
    containerColor: Color? = null,
    contentColor: Color? = null,
    actions: @Composable (RowScope.() -> Unit)? = null
) {
    TopHeaderBar(
        title = title,
        subtitle = subtitle,
        onBack = onBack,
        showBackButton = showBackButton,
        isVisible = isVisible,
        containerColor = containerColor,
        contentColor = contentColor,
        applyStatusBarsPadding = false,
        actions = actions,
        modifier = modifier
    )
}
