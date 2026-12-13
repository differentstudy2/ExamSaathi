package com.example.ui.components

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.PrimaryIndigo
import org.json.JSONArray
import org.json.JSONObject

private sealed interface MdBlock {
    data class Heading(val level: Int, val text: String) : MdBlock
    data class Paragraph(val text: String) : MdBlock
    data class BulletItem(val indent: Int, val text: String) : MdBlock
    data class OrderedItem(val marker: String, val text: String) : MdBlock
    data class Blockquote(val text: String) : MdBlock
    data class CodeBlock(val language: String, val code: String) : MdBlock
    data class DisplayMath(val latex: String) : MdBlock
    data class Table(val headers: List<String>, val rows: List<List<String>>) : MdBlock
    data object Divider : MdBlock
}

private data class InlineRichSegment(
    val type: String, // "text", "code", "math"
    val value: String,
    val bold: Boolean = false,
    val italic: Boolean = false,
    val strike: Boolean = false
)

private val COMPLEX_LATEX_REGEX = Regex(
    """\\(frac|dfrac|tfrac|cfrac|sqrt|sum|int|iint|oint|prod|lim|binom|begin|end|overline|underline|vec|overrightarrow|hat|widehat|tilde|overset|underset|stackrel|matrix|pmatrix|bmatrix|cases|left|right)\b"""
)

private val TABLE_SEPARATOR_REGEX = Regex("""^\s*\|?(\s*:?-{2,}:?\s*\|)+\s*:?-{2,}:?\s*\|?\s*$""")
private val ORDERED_LIST_REGEX = Regex("""^(\s*)([\p{Nd}]+[.)])\s+(.+)$""")
private val HEADING_REGEX = Regex("""^(#{1,6})\s+(.+)$""")
private val DIVIDER_REGEX = Regex("""^\s*(?:---+|\*\*\*+|___+)\s*$""")

/**
 * Full GitHub-Flavored Markdown + KaTeX math renderer designed for ExamSaathi AI.
 *
 * - Renders headings, bold/italic/strikethrough, inline code, fenced code blocks,
 *   GFM tables, blockquotes, nested bullet & Bengali/English numbered lists natively in Compose.
 * - Renders display math (`$$...$$`, `\[...\]`) and structural inline LaTeX (`\frac`, `\sqrt`,
 *   `\sum`, `\int`, matrices, etc.) with real KaTeX typesetting via a hardened sandboxed WebView
 *   with automatic Unicode fallback when offline or streaming.
 */
@Composable
fun MarkdownKaTeXContent(
    markdown: String,
    isStreaming: Boolean,
    isBengali: Boolean,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val textColor = MaterialTheme.colorScheme.onBackground
    val secondaryColor = MaterialTheme.colorScheme.onSurfaceVariant
    val accentColor = if (isDark) Color(0xFFA5B4FC) else PrimaryIndigo
    val inlineCodeBg = if (isDark) Color(0xFF2B2D31) else Color(0xFFEEF0F6)
    val surfaceCardBg = if (isDark) Color(0xFF1B1D21) else Color(0xFFF7F8FC)
    val borderColor = if (isDark) Color(0xFF2E3138) else Color(0xFFE3E6F0)
    val quoteBg = if (isDark) Color(0xFF1E2030) else Color(0xFFF4F3FF)

    val blocks = remember(markdown) { parseMarkdownBlocks(markdown) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        blocks.forEachIndexed { index, block ->
            when (block) {
                is MdBlock.Heading -> {
                    val fontSize = when (block.level) {
                        1 -> 19.sp
                        2 -> 17.5.sp
                        3 -> 16.sp
                        else -> 15.sp
                    }
                    RichInlineLineOrKaTeX(
                        text = block.text,
                        isStreaming = isStreaming,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = fontSize,
                            fontWeight = FontWeight.Bold,
                            lineHeight = (fontSize.value + 7f).sp,
                            letterSpacing = (-0.15).sp
                        ),
                        textColor = textColor,
                        accentColor = accentColor,
                        inlineCodeBg = inlineCodeBg,
                        isDark = isDark,
                        modifier = Modifier.padding(top = if (index == 0) 0.dp else 4.dp)
                    )
                }

                is MdBlock.Paragraph -> {
                    RichInlineLineOrKaTeX(
                        text = block.text,
                        isStreaming = isStreaming,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 15.sp,
                            lineHeight = 23.sp
                        ),
                        textColor = textColor,
                        accentColor = accentColor,
                        inlineCodeBg = inlineCodeBg,
                        isDark = isDark
                    )
                }

                is MdBlock.BulletItem -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = (4 + block.indent * 12).dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 9.dp)
                                .size(if (block.indent == 0) 5.5.dp else 4.5.dp)
                                .clip(CircleShape)
                                .background(accentColor)
                        )
                        RichInlineLineOrKaTeX(
                            text = block.text,
                            isStreaming = isStreaming,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 15.sp,
                                lineHeight = 23.sp
                            ),
                            textColor = textColor,
                            accentColor = accentColor,
                            inlineCodeBg = inlineCodeBg,
                            isDark = isDark,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                is MdBlock.OrderedItem -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 2.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = block.marker,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 23.sp
                            ),
                            color = accentColor
                        )
                        RichInlineLineOrKaTeX(
                            text = block.text,
                            isStreaming = isStreaming,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 15.sp,
                                lineHeight = 23.sp
                            ),
                            textColor = textColor,
                            accentColor = accentColor,
                            inlineCodeBg = inlineCodeBg,
                            isDark = isDark,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                is MdBlock.Blockquote -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(quoteBg)
                            .height(IntrinsicSize.Min)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.5.dp)
                                .fillMaxHeight()
                                .background(accentColor)
                        )
                        RichInlineLineOrKaTeX(
                            text = block.text,
                            isStreaming = isStreaming,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 14.5.sp,
                                lineHeight = 22.sp
                            ),
                            textColor = textColor,
                            accentColor = accentColor,
                            inlineCodeBg = inlineCodeBg,
                            isDark = isDark,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 12.dp, vertical = 9.dp)
                        )
                    }
                }

                is MdBlock.CodeBlock -> {
                    MarkdownCodeBlockCard(
                        language = block.language,
                        code = block.code,
                        isBengali = isBengali,
                        isDark = isDark,
                        surfaceBg = surfaceCardBg,
                        borderColor = borderColor,
                        secondaryColor = secondaryColor
                    )
                }

                is MdBlock.DisplayMath -> {
                    KaTeXDisplayMathCard(
                        latex = block.latex,
                        isStreaming = isStreaming,
                        isBengali = isBengali,
                        isDark = isDark,
                        textColor = textColor,
                        accentColor = accentColor,
                        surfaceBg = surfaceCardBg,
                        borderColor = borderColor
                    )
                }

                is MdBlock.Table -> {
                    MarkdownTableCard(
                        headers = block.headers,
                        rows = block.rows,
                        isDark = isDark,
                        textColor = textColor,
                        accentColor = accentColor,
                        inlineCodeBg = inlineCodeBg,
                        surfaceBg = surfaceCardBg,
                        borderColor = borderColor
                    )
                }

                MdBlock.Divider -> {
                    HorizontalDivider(
                        color = borderColor,
                        thickness = 1.dp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun RichInlineLineOrKaTeX(
    text: String,
    isStreaming: Boolean,
    style: TextStyle,
    textColor: Color,
    accentColor: Color,
    inlineCodeBg: Color,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val segments = remember(text) { tokenizeInlineRichText(text) }
    val needsKaTeXWebView = remember(segments, isStreaming) {
        !isStreaming && segments.any { seg ->
            seg.type == "math" && COMPLEX_LATEX_REGEX.containsMatchIn(seg.value)
        }
    }

    if (needsKaTeXWebView) {
        KaTeXInlineRichWebView(
            segments = segments,
            fontSizeSp = style.fontSize.value.takeIf { it > 0f } ?: 15f,
            isBoldDefault = (style.fontWeight?.weight ?: 400) >= 600,
            textColor = textColor,
            accentColor = accentColor,
            inlineCodeBg = inlineCodeBg,
            isDark = isDark,
            modifier = modifier.fillMaxWidth()
        )
    } else {
        val annotated = remember(text, isDark) {
            formatInlineMarkdownAndMath(
                raw = text,
                inlineCodeBg = inlineCodeBg,
                accentColor = accentColor
            )
        }
        Text(
            text = annotated,
            style = style,
            color = textColor,
            modifier = modifier
        )
    }
}

@Composable
private fun MarkdownCodeBlockCard(
    language: String,
    code: String,
    isBengali: Boolean,
    isDark: Boolean,
    surfaceBg: Color,
    borderColor: Color,
    secondaryColor: Color
) {
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isDark) Color(0xFF16181C) else surfaceBg,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("md_code_block")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (isDark) Color(0xFF202329) else Color(0xFFECEFF6))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = language.ifBlank { "code" }.lowercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = secondaryColor
                )
                IconButton(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(code))
                        Toast.makeText(
                            context,
                            if (isBengali) "কোড কপি করা হয়েছে" else "Code copied",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ContentCopy,
                        contentDescription = if (isBengali) "কোড কপি করুন" else "Copy code",
                        tint = secondaryColor,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Text(
                    text = code,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    ),
                    color = if (isDark) Color(0xFFE2E8F0) else Color(0xFF1E293B)
                )
            }
        }
    }
}

@Composable
private fun MarkdownTableCard(
    headers: List<String>,
    rows: List<List<String>>,
    isDark: Boolean,
    textColor: Color,
    accentColor: Color,
    inlineCodeBg: Color,
    surfaceBg: Color,
    borderColor: Color
) {
    val colCount = maxOf(headers.size, rows.maxOfOrNull { it.size } ?: 0).coerceAtLeast(1)
    val headerBg = if (isDark) Color(0xFF232634) else Color(0xFFEEF1FA)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = surfaceBg,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("md_table_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            // Header row
            Row(
                modifier = Modifier
                    .background(headerBg)
                    .padding(vertical = 9.dp, horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (c in 0 until colCount) {
                    val cellText = headers.getOrElse(c) { "" }
                    val formatted = remember(cellText, isDark) {
                        formatInlineMarkdownAndMath(cellText, inlineCodeBg, accentColor)
                    }
                    Text(
                        text = formatted,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        ),
                        color = textColor,
                        modifier = Modifier
                            .widthIn(min = 112.dp, max = 210.dp)
                            .padding(horizontal = 8.dp)
                    )
                }
            }
            HorizontalDivider(color = borderColor, thickness = 1.dp)

            rows.forEachIndexed { rowIdx, rowCells ->
                Row(
                    modifier = Modifier
                        .background(
                            if (rowIdx % 2 == 1) {
                                if (isDark) Color(0xFF1F2128) else Color(0xFFF3F5FA)
                            } else {
                                Color.Transparent
                            }
                        )
                        .padding(vertical = 8.dp, horizontal = 8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    for (c in 0 until colCount) {
                        val cellText = rowCells.getOrElse(c) { "" }
                        val formatted = remember(cellText, isDark) {
                            formatInlineMarkdownAndMath(cellText, inlineCodeBg, accentColor)
                        }
                        Text(
                            text = formatted,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 13.sp,
                                lineHeight = 19.sp
                            ),
                            color = textColor,
                            modifier = Modifier
                                .widthIn(min = 112.dp, max = 210.dp)
                                .padding(horizontal = 8.dp)
                        )
                    }
                }
                if (rowIdx < rows.lastIndex) {
                    HorizontalDivider(color = borderColor.copy(alpha = 0.7f), thickness = 0.7.dp)
                }
            }
        }
    }
}

@Composable
private fun KaTeXDisplayMathCard(
    latex: String,
    isStreaming: Boolean,
    isBengali: Boolean,
    isDark: Boolean,
    textColor: Color,
    accentColor: Color,
    surfaceBg: Color,
    borderColor: Color
) {
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = surfaceBg,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("katex_display_math_card")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (isStreaming) {
                val preview = remember(latex) { latexToReadableUnicode(latex) }
                Text(
                    text = preview,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp,
                        lineHeight = 24.sp
                    ),
                    color = accentColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                )
            } else {
                KaTeXDisplayWebView(
                    latex = latex,
                    textColor = textColor,
                    isDark = isDark,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 10.dp, end = 10.dp, top = 22.dp, bottom = 10.dp)
                )
                IconButton(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(latex))
                        Toast.makeText(
                            context,
                            if (isBengali) "সূত্র কপি করা হয়েছে" else "Formula copied",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 2.dp, end = 2.dp)
                        .size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ContentCopy,
                        contentDescription = if (isBengali) "সূত্র কপি করুন" else "Copy formula",
                        tint = textColor.copy(alpha = 0.55f),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun KaTeXDisplayWebView(
    latex: String,
    textColor: Color,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    var measuredHeightDp by remember(latex) { mutableStateOf(52.dp) }
    val textHex = remember(textColor) { colorToCssHex(textColor) }
    val fallbackText = remember(latex) { latexToReadableUnicode(latex) }

    val html = remember(latex, textHex, isDark) {
        buildKaTeXDisplayHtml(
            latex = latex,
            fallbackText = fallbackText,
            textHex = textHex
        )
    }

    KaTeXSandboxedWebView(
        html = html,
        measuredHeightDp = measuredHeightDp,
        onMeasuredCssHeight = { cssHeightPx ->
            val targetDp = (cssHeightPx.coerceIn(28f, 480f)).dp
            if (kotlin.math.abs(targetDp.value - measuredHeightDp.value) > 1.5f) {
                measuredHeightDp = targetDp
            }
        },
        modifier = modifier
    )
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun KaTeXInlineRichWebView(
    segments: List<InlineRichSegment>,
    fontSizeSp: Float,
    isBoldDefault: Boolean,
    textColor: Color,
    accentColor: Color,
    inlineCodeBg: Color,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    var measuredHeightDp by remember(segments) { mutableStateOf(36.dp) }
    val textHex = remember(textColor) { colorToCssHex(textColor) }
    val accentHex = remember(accentColor) { colorToCssHex(accentColor) }
    val codeBgHex = remember(inlineCodeBg) { colorToCssHex(inlineCodeBg) }

    val html = remember(segments, fontSizeSp, isBoldDefault, textHex, accentHex, codeBgHex, isDark) {
        buildKaTeXInlineRichHtml(
            segments = segments,
            fontSizeSp = fontSizeSp,
            isBoldDefault = isBoldDefault,
            textHex = textHex,
            accentHex = accentHex,
            codeBgHex = codeBgHex
        )
    }

    KaTeXSandboxedWebView(
        html = html,
        measuredHeightDp = measuredHeightDp,
        onMeasuredCssHeight = { cssHeightPx ->
            val targetDp = (cssHeightPx.coerceIn(24f, 640f)).dp
            if (kotlin.math.abs(targetDp.value - measuredHeightDp.value) > 1.5f) {
                measuredHeightDp = targetDp
            }
        },
        modifier = modifier
    )
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun KaTeXSandboxedWebView(
    html: String,
    measuredHeightDp: Dp,
    onMeasuredCssHeight: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val latestCallback by rememberUpdatedState(onMeasuredCssHeight)

    AndroidView(
        factory = { context ->
            WebView(context).apply {
                setBackgroundColor(AndroidColor.TRANSPARENT)
                isVerticalScrollBarEnabled = false
                isHorizontalScrollBarEnabled = false
                overScrollMode = WebView.OVER_SCROLL_NEVER

                settings.javaScriptEnabled = true
                settings.domStorageEnabled = false
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                settings.cacheMode = WebSettings.LOAD_CACHE_ELSE_NETWORK
                settings.loadsImagesAutomatically = true

                addJavascriptInterface(
                    object {
                        @JavascriptInterface
                        fun onHeight(cssHeightPx: Float) {
                            mainHandler.post {
                                latestCallback(cssHeightPx)
                            }
                        }
                    },
                    "KaTeXBridge"
                )

                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): Boolean = true
                }
            }
        },
        update = { webView ->
            if (webView.tag != html) {
                webView.tag = html
                webView.loadDataWithBaseURL(
                    "https://katex.local/",
                    html,
                    "text/html",
                    "UTF-8",
                    null
                )
            }
        },
        modifier = modifier.height(measuredHeightDp)
    )
}

private fun colorToCssHex(color: Color): String {
    val argb = color.toArgb()
    val rgb = argb and 0x00FFFFFF
    return String.format("#%06X", rgb)
}

private const val MULTILINGUAL_FONT_STACK =
    "\"Noto Sans Bengali\", \"Noto Sans Devanagari\", \"Noto Sans Tamil\", \"Noto Sans Telugu\", \"Noto Sans Gujarati\", \"Noto Sans Kannada\", \"Noto Sans Malayalam\", \"Noto Sans Gurmukhi\", \"Noto Sans Oriya\", \"Noto Sans Arabic\", \"Noto Sans CJK\", \"Noto Sans\", system-ui, -apple-system, BlinkMacSystemFont, \"Roboto\", sans-serif"

private fun buildKaTeXDisplayHtml(
    latex: String,
    fallbackText: String,
    textHex: String
): String {
    val preparedLatex = prepareLatexForKaTeX(latex)
    val quotedLatex = JSONObject.quote(preparedLatex)
    val quotedFallback = JSONObject.quote(fallbackText)
    return """
        <!DOCTYPE html>
        <html>
        <head>
          <meta charset="utf-8" />
          <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
          <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/katex@0.16.11/dist/katex.min.css" crossorigin="anonymous" />
          <script defer src="https://cdn.jsdelivr.net/npm/katex@0.16.11/dist/katex.min.js" crossorigin="anonymous"></script>
          <style>
            * { box-sizing: border-box; margin: 0; padding: 0; }
            html, body {
              background: transparent;
              color: $textHex;
              font-family: $MULTILINGUAL_FONT_STACK;
              overflow-x: auto;
              overflow-y: hidden;
            }
            #math-root {
              padding: 4px 4px;
              text-align: center;
              font-size: 16px;
              width: 100%;
              overflow-x: auto;
              -webkit-overflow-scrolling: touch;
            }
            #math-inner {
              display: inline-block;
              transform-origin: center top;
              white-space: nowrap;
            }
            .katex-display { margin: 0 !important; }
            .katex .mtext, .katex .text, .katex .mord.text {
              font-family: $MULTILINGUAL_FONT_STACK !important;
              font-style: normal !important;
            }
            .fallback-math {
              font-family: $MULTILINGUAL_FONT_STACK;
              font-style: normal;
              font-weight: 500;
              font-size: 15.5px;
              line-height: 1.55;
              white-space: pre-wrap;
              word-break: break-word;
            }
          </style>
        </head>
        <body>
          <div id="math-root"><div id="math-inner"></div></div>
          <script>
            var LATEX = $quotedLatex;
            var FALLBACK = $quotedFallback;
            function mergeTextRuns(rootEl) {
              try {
                var nodes = rootEl.querySelectorAll('.mtext, .mord.text');
                for (var n = 0; n < nodes.length; n++) {
                  var parent = nodes[n];
                  var child = parent.firstChild;
                  while (child) {
                    var next = child.nextSibling;
                    if (
                      child.nodeType === 1 &&
                      next &&
                      next.nodeType === 1 &&
                      child.tagName === 'SPAN' &&
                      next.tagName === 'SPAN' &&
                      child.className === next.className &&
                      !child.getAttribute('style') &&
                      !next.getAttribute('style') &&
                      child.children.length === 0 &&
                      next.children.length === 0
                    ) {
                      child.textContent = (child.textContent || '') + (next.textContent || '');
                      parent.removeChild(next);
                      continue;
                    }
                    child = next;
                  }
                }
              } catch (e) {}
            }
            function fitAndReportHeight() {
              try {
                var root = document.getElementById('math-root');
                var inner = document.getElementById('math-inner');
                inner.style.fontSize = '16px';
                var availW = root.clientWidth - 8;
                var contentW = inner.scrollWidth;
                if (availW > 0 && contentW > availW) {
                  var ratio = availW / contentW;
                  if (ratio >= 0.72) {
                    inner.style.fontSize = Math.max(11.5, Math.floor(16 * ratio * 10) / 10) + 'px';
                  } else {
                    inner.style.fontSize = '12.5px';
                  }
                }
                var h = Math.ceil(root.getBoundingClientRect().height) + 6;
                if (window.KaTeXBridge && h > 0) { window.KaTeXBridge.onHeight(h); }
              } catch (e) {}
            }
            function renderFallback() {
              var inner = document.getElementById('math-inner');
              inner.style.whiteSpace = 'normal';
              inner.textContent = '';
              var span = document.createElement('span');
              span.className = 'fallback-math';
              span.textContent = FALLBACK;
              inner.appendChild(span);
              fitAndReportHeight();
            }
            function renderMath() {
              var inner = document.getElementById('math-inner');
              if (typeof katex !== 'undefined') {
                try {
                  katex.render(LATEX, inner, { displayMode: true, throwOnError: true, strict: false, trust: false });
                  mergeTextRuns(inner);
                  fitAndReportHeight();
                  setTimeout(fitAndReportHeight, 140);
                } catch (e) {
                  renderFallback();
                }
              } else {
                renderFallback();
              }
            }
            window.addEventListener('load', renderMath);
            setTimeout(function() {
              if (!document.getElementById('math-inner').hasChildNodes()) { renderMath(); }
            }, 900);
          </script>
        </body>
        </html>
    """.trimIndent()
}

private fun buildKaTeXInlineRichHtml(
    segments: List<InlineRichSegment>,
    fontSizeSp: Float,
    isBoldDefault: Boolean,
    textHex: String,
    accentHex: String,
    codeBgHex: String
): String {
    val jsonSegments = JSONArray()
    segments.forEach { seg ->
        jsonSegments.put(
            JSONObject().apply {
                put("type", seg.type)
                put("value", if (seg.type == "math") prepareLatexForKaTeX(seg.value) else seg.value)
                put("bold", seg.bold)
                put("italic", seg.italic)
                put("strike", seg.strike)
                if (seg.type == "math") {
                    put("fallback", latexToReadableUnicode(seg.value))
                }
            }
        )
    }
    val weightCss = if (isBoldDefault) "700" else "400"
    return """
        <!DOCTYPE html>
        <html>
        <head>
          <meta charset="utf-8" />
          <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
          <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/katex@0.16.11/dist/katex.min.css" crossorigin="anonymous" />
          <script defer src="https://cdn.jsdelivr.net/npm/katex@0.16.11/dist/katex.min.js" crossorigin="anonymous"></script>
          <style>
            * { box-sizing: border-box; margin: 0; padding: 0; }
            html, body {
              background: transparent;
              color: $textHex;
              font-family: $MULTILINGUAL_FONT_STACK;
              font-size: ${fontSizeSp}px;
              font-weight: $weightCss;
              line-height: 1.58;
              overflow: hidden;
              word-wrap: break-word;
            }
            #line-root { padding: 2px 0; }
            code {
              font-family: monospace;
              font-weight: 600;
              color: $accentHex;
              background: $codeBgHex;
              padding: 1px 5px;
              border-radius: 5px;
              font-size: 0.92em;
            }
            .katex { font-size: 1.04em; }
            .katex .mtext, .katex .text, .katex .mord.text {
              font-family: $MULTILINGUAL_FONT_STACK !important;
              font-style: normal !important;
            }
            .math-fallback {
              font-family: $MULTILINGUAL_FONT_STACK;
              font-style: normal;
              font-weight: 500;
              color: $accentHex;
            }
          </style>
        </head>
        <body>
          <div id="line-root"></div>
          <script>
            var SEGMENTS = ${jsonSegments};
            function mergeTextRuns(rootEl) {
              try {
                var nodes = rootEl.querySelectorAll('.mtext, .mord.text');
                for (var n = 0; n < nodes.length; n++) {
                  var parent = nodes[n];
                  var child = parent.firstChild;
                  while (child) {
                    var next = child.nextSibling;
                    if (
                      child.nodeType === 1 &&
                      next &&
                      next.nodeType === 1 &&
                      child.tagName === 'SPAN' &&
                      next.tagName === 'SPAN' &&
                      child.className === next.className &&
                      !child.getAttribute('style') &&
                      !next.getAttribute('style') &&
                      child.children.length === 0 &&
                      next.children.length === 0
                    ) {
                      child.textContent = (child.textContent || '') + (next.textContent || '');
                      parent.removeChild(next);
                      continue;
                    }
                    child = next;
                  }
                }
              } catch (e) {}
            }
            function reportHeight() {
              try {
                var h = Math.ceil(document.getElementById('line-root').getBoundingClientRect().height) + 4;
                if (window.KaTeXBridge && h > 0) { window.KaTeXBridge.onHeight(h); }
              } catch (e) {}
            }
            function renderAll() {
              var root = document.getElementById('line-root');
              root.textContent = '';
              var hasKatex = (typeof katex !== 'undefined');
              for (var i = 0; i < SEGMENTS.length; i++) {
                var s = SEGMENTS[i];
                var node;
                if (s.type === 'code') {
                  node = document.createElement('code');
                  node.textContent = s.value;
                } else if (s.type === 'math') {
                  node = document.createElement('span');
                  if (hasKatex) {
                    try {
                      katex.render(s.value, node, { displayMode: false, throwOnError: true, strict: false, trust: false });
                      mergeTextRuns(node);
                    } catch (e) {
                      node.className = 'math-fallback';
                      node.textContent = s.fallback || s.value;
                    }
                  } else {
                    node.className = 'math-fallback';
                    node.textContent = s.fallback || s.value;
                  }
                } else {
                  node = document.createElement('span');
                  node.textContent = s.value;
                }
                if (s.bold) { node.style.fontWeight = '700'; }
                if (s.italic) { node.style.fontStyle = 'italic'; }
                if (s.strike) { node.style.textDecoration = 'line-through'; }
                root.appendChild(node);
              }
              reportHeight();
              setTimeout(reportHeight, 120);
            }
            window.addEventListener('load', renderAll);
            setTimeout(function() {
              if (!document.getElementById('line-root').hasChildNodes()) { renderAll(); }
            }, 900);
          </script>
        </body>
        </html>
    """.trimIndent()
}

/**
 * Ensures bare non-Latin script runs (Bengali, Hindi/Devanagari, Tamil, Arabic, CJK, etc.)
 * inside LaTeX math are wrapped in `\text{...}` so KaTeX renders them in text mode
 * without splitting Indic/Arabic grapheme clusters.
 */
private fun prepareLatexForKaTeX(raw: String): String {
    val sb = StringBuilder(raw.length + 16)
    var i = 0
    val len = raw.length
    var textCmdBraceDepth = 0
    val braceStack = ArrayDeque<Boolean>() // true = inside a \text-like command

    while (i < len) {
        val ch = raw[i]

        // Detect \text{, \textrm{, \textbf{, \textit{, \textsf{, \texttt{, \operatorname{
        if (ch == '\\') {
            var cmdEnd = i + 1
            while (cmdEnd < len && raw[cmdEnd].isLetter()) cmdEnd++
            val cmdName = raw.substring(i, cmdEnd)
            val isTextCmd = cmdName in setOf(
                "\\text", "\\textrm", "\\textbf", "\\textit", "\\textsf", "\\texttt", "\\operatorname"
            )
            sb.append(cmdName)
            i = cmdEnd
            if (isTextCmd) {
                while (i < len && raw[i] == ' ') {
                    sb.append(raw[i])
                    i++
                }
                if (i < len && raw[i] == '{') {
                    sb.append('{')
                    braceStack.addLast(true)
                    textCmdBraceDepth++
                    i++
                }
            }
            continue
        }

        if (ch == '{') {
            sb.append('{')
            braceStack.addLast(false)
            i++
            continue
        }

        if (ch == '}') {
            sb.append('}')
            if (braceStack.isNotEmpty()) {
                val wasTextCmd = braceStack.removeLast()
                if (wasTextCmd && textCmdBraceDepth > 0) textCmdBraceDepth--
            }
            i++
            continue
        }

        // If outside \text{...} and we hit a non-Latin multilingual script character,
        // wrap the entire contiguous multilingual phrase in \text{...}
        if (textCmdBraceDepth == 0 && isMultilingualScriptChar(ch)) {
            val start = i
            i++
            while (i < len) {
                val c = raw[i]
                if (isMultilingualScriptChar(c) || isCombiningOrFormatChar(c)) {
                    i++
                } else if (c == ' ' || c == '-' || c == '।' || c == '॥') {
                    // Include spaces/hyphens only if followed by more multilingual script chars
                    var look = i + 1
                    while (look < len && (raw[look] == ' ' || raw[look] == '-')) look++
                    if (look < len && isMultilingualScriptChar(raw[look])) {
                        i++
                    } else {
                        break
                    }
                } else {
                    break
                }
            }
            sb.append("\\text{").append(raw.substring(start, i)).append("}")
            continue
        }

        sb.append(ch)
        i++
    }
    return sb.toString()
}

/**
 * Block-level GFM Markdown + LaTeX display math parser.
 */
private fun parseMarkdownBlocks(markdown: String): List<MdBlock> {
    val lines = markdown.replace("\r\n", "\n").split("\n")
    val blocks = mutableListOf<MdBlock>()
    val paragraphBuffer = mutableListOf<String>()

    fun flushParagraph() {
        if (paragraphBuffer.isNotEmpty()) {
            val joined = paragraphBuffer.joinToString("\n").trim()
            if (joined.isNotEmpty()) {
                blocks.add(MdBlock.Paragraph(joined))
            }
            paragraphBuffer.clear()
        }
    }

    var i = 0
    while (i < lines.size) {
        val rawLine = lines[i]
        val trimmed = rawLine.trim()

        // Blank line flushes active paragraph
        if (trimmed.isEmpty()) {
            flushParagraph()
            i++
            continue
        }

        // Fenced code block ```lang ... ```
        if (trimmed.startsWith("```")) {
            flushParagraph()
            val lang = trimmed.removePrefix("```").trim()
            val codeLines = mutableListOf<String>()
            i++
            while (i < lines.size && !lines[i].trim().startsWith("```")) {
                codeLines.add(lines[i])
                i++
            }
            if (i < lines.size) i++ // consume closing ```
            blocks.add(MdBlock.CodeBlock(lang, codeLines.joinToString("\n")))
            continue
        }

        // Display math block $$ ... $$ (single-line, with optional trailing text, or multi-line)
        if (trimmed.startsWith("$$")) {
            flushParagraph()
            val afterOpen = trimmed.removePrefix("$$")
            val sameLineClose = afterOpen.indexOf("$$")
            if (sameLineClose >= 0) {
                val inner = afterOpen.substring(0, sameLineClose).trim()
                val trailing = afterOpen.substring(sameLineClose + 2).trim()
                if (inner.isNotEmpty()) blocks.add(MdBlock.DisplayMath(inner))
                if (trailing.isNotEmpty()) paragraphBuffer.add(trailing)
                i++
            } else {
                val closingLineIdx = findClosingDisplayMathLine(lines, i + 1, "$$")
                if (closingLineIdx != -1) {
                    val mathLines = mutableListOf<String>()
                    if (afterOpen.isNotBlank()) mathLines.add(afterOpen)
                    for (j in (i + 1) until closingLineIdx) {
                        mathLines.add(lines[j])
                    }
                    val closingRaw = lines[closingLineIdx]
                    val closePos = closingRaw.indexOf("$$")
                    val beforeClose = closingRaw.substring(0, closePos).trim()
                    val trailing = closingRaw.substring(closePos + 2).trim()
                    if (beforeClose.isNotEmpty()) mathLines.add(beforeClose)
                    val latex = mathLines.joinToString("\n").trim()
                    if (latex.isNotEmpty()) blocks.add(MdBlock.DisplayMath(latex))
                    if (trailing.isNotEmpty()) paragraphBuffer.add(trailing)
                    i = closingLineIdx + 1
                } else {
                    // Unclosed $$ (e.g. mid-stream or stray delimiter): never swallow headings/rest of doc
                    val clean = afterOpen.trim()
                    if (clean.isNotEmpty()) {
                        paragraphBuffer.add(clean)
                    }
                    i++
                }
            }
            continue
        }

        // Display math block \[ ... \] (single-line, with optional trailing text, or multi-line)
        if (trimmed.startsWith("\\[")) {
            flushParagraph()
            val afterOpen = trimmed.removePrefix("\\[")
            val sameLineClose = afterOpen.indexOf("\\]")
            if (sameLineClose >= 0) {
                val inner = afterOpen.substring(0, sameLineClose).trim()
                val trailing = afterOpen.substring(sameLineClose + 2).trim()
                if (inner.isNotEmpty()) blocks.add(MdBlock.DisplayMath(inner))
                if (trailing.isNotEmpty()) paragraphBuffer.add(trailing)
                i++
            } else {
                val closingLineIdx = findClosingDisplayMathLine(lines, i + 1, "\\]")
                if (closingLineIdx != -1) {
                    val mathLines = mutableListOf<String>()
                    if (afterOpen.isNotBlank()) mathLines.add(afterOpen)
                    for (j in (i + 1) until closingLineIdx) {
                        mathLines.add(lines[j])
                    }
                    val closingRaw = lines[closingLineIdx]
                    val closePos = closingRaw.indexOf("\\]")
                    val beforeClose = closingRaw.substring(0, closePos).trim()
                    val trailing = closingRaw.substring(closePos + 2).trim()
                    if (beforeClose.isNotEmpty()) mathLines.add(beforeClose)
                    val latex = mathLines.joinToString("\n").trim()
                    if (latex.isNotEmpty()) blocks.add(MdBlock.DisplayMath(latex))
                    if (trailing.isNotEmpty()) paragraphBuffer.add(trailing)
                    i = closingLineIdx + 1
                } else {
                    val clean = afterOpen.trim()
                    if (clean.isNotEmpty()) {
                        paragraphBuffer.add(clean)
                    }
                    i++
                }
            }
            continue
        }

        // GFM Table: line contains '|' and next line matches separator |---|---|
        if (trimmed.contains("|") && i + 1 < lines.size && TABLE_SEPARATOR_REGEX.matches(lines[i + 1])) {
            flushParagraph()
            val headers = splitTableCells(trimmed)
            i += 2 // skip header + separator
            val rows = mutableListOf<List<String>>()
            while (i < lines.size && lines[i].trim().contains("|") && lines[i].trim().isNotEmpty()) {
                rows.add(splitTableCells(lines[i].trim()))
                i++
            }
            blocks.add(MdBlock.Table(headers, rows))
            continue
        }

        // Horizontal divider
        if (DIVIDER_REGEX.matches(trimmed)) {
            flushParagraph()
            blocks.add(MdBlock.Divider)
            i++
            continue
        }

        // Heading # to ####
        val headingMatch = HEADING_REGEX.matchEntire(trimmed)
        if (headingMatch != null) {
            flushParagraph()
            val level = headingMatch.groupValues[1].length
            val text = headingMatch.groupValues[2].trim()
            blocks.add(MdBlock.Heading(level, text))
            i++
            continue
        }

        // Blockquote > ...
        if (trimmed.startsWith("> ")) {
            flushParagraph()
            val quoteLines = mutableListOf<String>()
            while (i < lines.size && lines[i].trim().startsWith(">")) {
                quoteLines.add(lines[i].trim().removePrefix(">").trim())
                i++
            }
            blocks.add(MdBlock.Blockquote(quoteLines.joinToString("\n")))
            continue
        }

        // Unordered bullet list (- , * , • )
        val leadingSpaces = rawLine.takeWhile { it == ' ' }.length
        if (trimmed.startsWith("- ") || trimmed.startsWith("* ") || trimmed.startsWith("• ")) {
            flushParagraph()
            val indentLevel = (leadingSpaces / 2).coerceIn(0, 2)
            val content = trimmed.drop(2).trim()
            blocks.add(MdBlock.BulletItem(indentLevel, content))
            i++
            continue
        }

        // Ordered numbered list (1. , 2) , ১. , ২) )
        val orderedMatch = ORDERED_LIST_REGEX.matchEntire(rawLine)
        if (orderedMatch != null) {
            flushParagraph()
            blocks.add(MdBlock.OrderedItem(orderedMatch.groupValues[2], orderedMatch.groupValues[3].trim()))
            i++
            continue
        }

        // Default: accumulate into paragraph
        paragraphBuffer.add(rawLine.trimEnd())
        i++
    }

    flushParagraph()
    return blocks
}

private fun splitTableCells(line: String): List<String> {
    return line
        .trim()
        .removePrefix("|")
        .removeSuffix("|")
        .split("|")
        .map { it.trim() }
}

/**
 * Recursively tokenizes inline Markdown (**bold**, *italic*, ~~strike~~, `code`) and
 * inline LaTeX (`$...$` and `\(...\)`) so nested patterns like `**$NADP^+$**`,
 * `**গুণ করলে $6$**`, or `**অজৈব ফসফেট ($P_i$)**` render cleanly with zero leaked `$`.
 */
private fun tokenizeInlineRichText(
    raw: String,
    bold: Boolean = false,
    italic: Boolean = false,
    strike: Boolean = false
): List<InlineRichSegment> {
    val result = mutableListOf<InlineRichSegment>()
    val textBuf = StringBuilder()

    fun flushText() {
        if (textBuf.isNotEmpty()) {
            result.add(
                InlineRichSegment(
                    type = "text",
                    value = textBuf.toString(),
                    bold = bold,
                    italic = italic,
                    strike = strike
                )
            )
            textBuf.clear()
        }
    }

    var idx = 0
    val len = raw.length
    while (idx < len) {
        when {
            // Escaped dollar sign \$ -> literal $
            raw.startsWith("\\$", idx) -> {
                textBuf.append('$')
                idx += 2
            }
            // Inline LaTeX \( ... \)
            raw.startsWith("\\(", idx) -> {
                val end = raw.indexOf("\\)", idx + 2)
                if (end > idx + 2) {
                    flushText()
                    result.add(
                        InlineRichSegment(
                            type = "math",
                            value = raw.substring(idx + 2, end).trim(),
                            bold = bold,
                            italic = italic,
                            strike = strike
                        )
                    )
                    idx = end + 2
                } else {
                    textBuf.append(raw[idx])
                    idx++
                }
            }
            // Inline LaTeX $$ ... $$ embedded inside a line
            raw.startsWith("$$", idx) -> {
                val end = raw.indexOf("$$", idx + 2)
                if (end > idx + 2) {
                    flushText()
                    result.add(
                        InlineRichSegment(
                            type = "math",
                            value = raw.substring(idx + 2, end).trim(),
                            bold = bold,
                            italic = italic,
                            strike = strike
                        )
                    )
                    idx = end + 2
                } else {
                    textBuf.append(raw[idx])
                    idx++
                }
            }
            // Inline LaTeX $ ... $
            raw[idx] == '$' && (idx == 0 || raw[idx - 1] != '\\') -> {
                val end = findClosingSingleDollar(raw, idx + 1)
                if (end > idx + 1) {
                    flushText()
                    result.add(
                        InlineRichSegment(
                            type = "math",
                            value = raw.substring(idx + 1, end).trim(),
                            bold = bold,
                            italic = italic,
                            strike = strike
                        )
                    )
                    idx = end + 1
                } else {
                    textBuf.append(raw[idx])
                    idx++
                }
            }
            // Bold Italic ***text***
            raw.startsWith("***", idx) -> {
                val end = raw.indexOf("***", idx + 3)
                if (end > idx + 3) {
                    flushText()
                    result.addAll(
                        tokenizeInlineRichText(
                            raw = raw.substring(idx + 3, end),
                            bold = true,
                            italic = true,
                            strike = strike
                        )
                    )
                    idx = end + 3
                } else {
                    textBuf.append(raw[idx])
                    idx++
                }
            }
            // Bold **text** (recursively parses inner $math$, `code`, *italic*)
            raw.startsWith("**", idx) -> {
                val end = raw.indexOf("**", idx + 2)
                if (end > idx + 2) {
                    flushText()
                    result.addAll(
                        tokenizeInlineRichText(
                            raw = raw.substring(idx + 2, end),
                            bold = true,
                            italic = italic,
                            strike = strike
                        )
                    )
                    idx = end + 2
                } else {
                    textBuf.append(raw[idx])
                    idx++
                }
            }
            // Strikethrough ~~text~~
            raw.startsWith("~~", idx) -> {
                val end = raw.indexOf("~~", idx + 2)
                if (end > idx + 2) {
                    flushText()
                    result.addAll(
                        tokenizeInlineRichText(
                            raw = raw.substring(idx + 2, end),
                            bold = bold,
                            italic = italic,
                            strike = true
                        )
                    )
                    idx = end + 2
                } else {
                    textBuf.append(raw[idx])
                    idx++
                }
            }
            // Inline code `code`
            raw[idx] == '`' -> {
                val end = raw.indexOf('`', idx + 1)
                if (end > idx + 1) {
                    flushText()
                    result.add(
                        InlineRichSegment(
                            type = "code",
                            value = raw.substring(idx + 1, end),
                            bold = bold,
                            italic = italic,
                            strike = strike
                        )
                    )
                    idx = end + 1
                } else {
                    textBuf.append(raw[idx])
                    idx++
                }
            }
            // Italic *text* (recursively parses inner $math$, `code`)
            raw[idx] == '*' && !(idx + 1 < len && raw[idx + 1] == ' ') -> {
                val end = raw.indexOf('*', idx + 1)
                if (end > idx + 1 && raw[end - 1] != ' ') {
                    flushText()
                    result.addAll(
                        tokenizeInlineRichText(
                            raw = raw.substring(idx + 1, end),
                            bold = bold,
                            italic = true,
                            strike = strike
                        )
                    )
                    idx = end + 1
                } else {
                    textBuf.append(raw[idx])
                    idx++
                }
            }
            else -> {
                textBuf.append(raw[idx])
                idx++
            }
        }
    }
    flushText()
    return result
}

private fun findClosingDisplayMathLine(
    lines: List<String>,
    startLine: Int,
    closingToken: String
): Int {
    val maxLookahead = (startLine + 25).coerceAtMost(lines.size)
    for (j in startLine until maxLookahead) {
        val raw = lines[j]
        if (raw.contains(closingToken)) return j
        val trimmed = raw.trim()
        if (trimmed.startsWith("```") || HEADING_REGEX.matches(trimmed) || DIVIDER_REGEX.matches(trimmed)) {
            return -1
        }
    }
    return -1
}

private fun findClosingSingleDollar(raw: String, startIdx: Int): Int {
    var i = startIdx
    while (i < raw.length) {
        if (raw[i] == '\n') return -1
        if (raw[i] == '$' && raw[i - 1] != '\\') {
            return i
        }
        i++
    }
    return -1
}

private enum class InlineMathRunKind {
    LATIN_VAR,
    MATH_NUM_OP,
    MULTILINGUAL_TEXT
}

private fun isCombiningOrFormatChar(ch: Char): Boolean {
    val type = Character.getType(ch)
    return type == Character.NON_SPACING_MARK.toInt() ||
        type == Character.COMBINING_SPACING_MARK.toInt() ||
        type == Character.ENCLOSING_MARK.toInt() ||
        type == Character.FORMAT.toInt()
}

/**
 * Returns true for non-Latin human language scripts (Bengali, Devanagari/Hindi, Tamil, Telugu,
 * Gujarati, Kannada, Malayalam, Gurmukhi, Oriya, Arabic, Urdu, Hebrew, Thai, CJK, Hangul,
 * Cyrillic, etc.), excluding Greek/mathematical symbols so math variables stay cleanly styled.
 */
private fun isMultilingualScriptChar(ch: Char): Boolean {
    val code = ch.code
    if (code < 0x0080) return false
    if (code in 0x0370..0x03FF) return false // Greek math letters (α, β, θ, π, Δ, Ω)
    if (code in 0x2000..0x2BFF) return false // Math operators, arrows, superscripts, geometric shapes
    if (code in 0x00A0..0x00FF) {
        // Latin-1 symbols like ±, ×, ÷, ° are math ops, not complex scripts
        return Character.isLetter(ch)
    }
    return Character.isLetter(ch) ||
        Character.isDigit(ch) ||
        isCombiningOrFormatChar(ch) ||
        code == 0x0964 || // Devanagari/Bengali Danda ।
        code == 0x0965    // Double Danda ॥
}

private fun classifyInlineMathChar(ch: Char): InlineMathRunKind {
    if (isMultilingualScriptChar(ch) || isCombiningOrFormatChar(ch)) {
        return InlineMathRunKind.MULTILINGUAL_TEXT
    }
    if ((ch in 'A'..'Z') || (ch in 'a'..'z') || (ch.code in 0x03B1..0x03C9)) {
        return InlineMathRunKind.LATIN_VAR
    }
    return InlineMathRunKind.MATH_NUM_OP
}

/**
 * Fast native Compose formatter for inline Markdown + lightweight LaTeX math.
 * Safe for use in chat lines, tables, MCQ options, and flashcards.
 */
fun formatInlineMarkdownAndMath(
    raw: String,
    inlineCodeBg: Color,
    accentColor: Color
): AnnotatedString {
    val segments = tokenizeInlineRichText(raw)
    return buildAnnotatedString {
        segments.forEach { seg ->
            val baseWeight = if (seg.bold) FontWeight.Bold else null
            val baseStyle = if (seg.italic) FontStyle.Italic else null
            val baseDeco = if (seg.strike) TextDecoration.LineThrough else null

            when (seg.type) {
                "code" -> withStyle(
                    SpanStyle(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        color = accentColor,
                        background = inlineCodeBg,
                        textDecoration = baseDeco
                    )
                ) {
                    append(" ")
                    append(seg.value)
                    append(" ")
                }
                "math" -> appendStyledInlineLatex(
                    latex = seg.value,
                    accentColor = accentColor,
                    isBold = seg.bold
                )
                else -> {
                    if (seg.bold || seg.italic || seg.strike) {
                        withStyle(
                            SpanStyle(
                                fontWeight = baseWeight,
                                fontStyle = baseStyle,
                                textDecoration = baseDeco
                            )
                        ) {
                            append(seg.value)
                        }
                    } else {
                        append(seg.value)
                    }
                }
            }
        }
    }
}

/**
 * Renders lightweight inline LaTeX using contiguous script-grouped SpanStyles so HarfBuzz
 * shapes Indic/Bengali/Hindi/Arabic/CJK grapheme clusters natively with zero dotted circles.
 */
private fun AnnotatedString.Builder.appendStyledInlineLatex(
    latex: String,
    accentColor: Color,
    isBold: Boolean = false
) {
    val normalized = latexToReadableUnicode(latex, preserveSupSub = true)
    val mathWeight = if (isBold) FontWeight.Bold else FontWeight.Medium
    val len = normalized.length
    var i = 0

    while (i < len) {
        val ch = normalized[i]

        // Superscript / Subscript group
        if ((ch == '^' || ch == '_') && i + 1 < len) {
            val isSup = ch == '^'
            val content: String
            val nextIdx: Int
            if (normalized[i + 1] == '{') {
                val close = findMatchingBrace(normalized, i + 1)
                if (close > i + 1) {
                    content = normalized.substring(i + 2, close)
                    nextIdx = close + 1
                } else {
                    content = normalized[i + 1].toString()
                    nextIdx = i + 2
                }
            } else {
                // Consume a complete grapheme cluster (base char + combining marks / surrogate pair)
                var end = i + 2
                if (Character.isHighSurrogate(normalized[i + 1]) && end < len && Character.isLowSurrogate(normalized[end])) {
                    end++
                }
                while (end < len && isCombiningOrFormatChar(normalized[end])) {
                    end++
                }
                content = normalized.substring(i + 1, end)
                nextIdx = end
            }
            val hasMultilingual = content.any { isMultilingualScriptChar(it) }
            withStyle(
                SpanStyle(
                    fontFamily = if (hasMultilingual) null else FontFamily.Serif,
                    fontStyle = FontStyle.Normal,
                    fontWeight = mathWeight,
                    fontSize = 11.5.sp,
                    color = accentColor,
                    baselineShift = if (isSup) BaselineShift.Superscript else BaselineShift.Subscript
                )
            ) {
                append(content)
            }
            i = nextIdx
            continue
        }

        // Batch contiguous runs of the same script category into ONE single withStyle call
        val runKind = classifyInlineMathChar(ch)
        val runStart = i
        i++
        while (i < len) {
            val nextCh = normalized[i]
            if ((nextCh == '^' || nextCh == '_') && i + 1 < len) break
            val nextKind = classifyInlineMathChar(nextCh)
            val sameRun = when {
                nextKind == runKind -> true
                // Keep spaces inside a multilingual text phrase attached to the same run
                runKind == InlineMathRunKind.MULTILINGUAL_TEXT && nextCh == ' ' &&
                    i + 1 < len && classifyInlineMathChar(normalized[i + 1]) == InlineMathRunKind.MULTILINGUAL_TEXT -> true
                else -> false
            }
            if (!sameRun) break
            i++
        }

        val runText = normalized.substring(runStart, i)
        val spanStyle = when (runKind) {
            InlineMathRunKind.LATIN_VAR -> SpanStyle(
                fontFamily = FontFamily.Serif,
                fontStyle = FontStyle.Italic,
                fontWeight = mathWeight,
                color = accentColor
            )
            InlineMathRunKind.MATH_NUM_OP -> SpanStyle(
                fontFamily = FontFamily.Serif,
                fontStyle = FontStyle.Normal,
                fontWeight = mathWeight,
                color = accentColor
            )
            InlineMathRunKind.MULTILINGUAL_TEXT -> SpanStyle(
                fontStyle = FontStyle.Normal,
                fontWeight = mathWeight,
                color = accentColor
            )
        }
        withStyle(spanStyle) {
            append(runText)
        }
    }
}

private fun findMatchingBrace(s: String, openBraceIdx: Int): Int {
    if (openBraceIdx !in s.indices || s[openBraceIdx] != '{') return -1
    var depth = 0
    for (i in openBraceIdx until s.length) {
        when (s[i]) {
            '{' -> depth++
            '}' -> {
                depth--
                if (depth == 0) return i
            }
        }
    }
    return -1
}

/**
 * Unwraps brace-taking LaTeX commands like `\text{আসল}` -> `আসল` without leaving stray `{}`.
 */
private fun unwrapLatexBraceCommands(input: String, commands: List<String>): String {
    var result = input
    repeat(3) {
        var changed = false
        for (cmd in commands) {
            var searchFrom = 0
            while (true) {
                val idx = result.indexOf(cmd, searchFrom)
                if (idx == -1) break
                val afterCmd = idx + cmd.length
                var braceIdx = afterCmd
                while (braceIdx < result.length && result[braceIdx] == ' ') braceIdx++
                if (braceIdx < result.length && result[braceIdx] == '{') {
                    val closeIdx = findMatchingBrace(result, braceIdx)
                    if (closeIdx > braceIdx) {
                        val inner = result.substring(braceIdx + 1, closeIdx)
                        result = result.substring(0, idx) + inner + result.substring(closeIdx + 1)
                        searchFrom = idx + inner.length
                        changed = true
                        continue
                    }
                }
                searchFrom = afterCmd
            }
        }
        if (!changed) return result
    }
    return result
}

/**
 * Strips standalone grouping braces `{` / `}` while optionally keeping only `^{...}` and `_{...}`
 * groups for native Compose superscript/subscript rendering.
 */
private fun stripGroupingBraces(input: String, preserveSupSub: Boolean): String {
    if (!preserveSupSub) {
        return input.replace("{", "").replace("}", "")
    }
    val sb = StringBuilder(input.length)
    var i = 0
    val len = input.length
    while (i < len) {
        val ch = input[i]
        if ((ch == '^' || ch == '_') && i + 1 < len && input[i + 1] == '{') {
            val close = findMatchingBrace(input, i + 1)
            if (close > i + 1) {
                val inner = input.substring(i + 2, close).replace("{", "").replace("}", "")
                sb.append(ch).append('{').append(inner).append('}')
                i = close + 1
                continue
            }
        }
        if (ch != '{' && ch != '}') {
            sb.append(ch)
        }
        i++
    }
    return sb.toString()
}

/**
 * Converts common LaTeX commands into crisp Unicode math symbols for streaming preview,
 * TTS/copy readability, and offline KaTeX fallback.
 */
fun latexToReadableUnicode(raw: String, preserveSupSub: Boolean = false): String {
    val openSetPlaceholder = "\uE001"
    val closeSetPlaceholder = "\uE002"

    var s = raw.trim()
        .replace("\\{", openSetPlaceholder)
        .replace("\\}", closeSetPlaceholder)
        .replace("\\left", "")
        .replace("\\right", "")
        .replace("\\displaystyle", "")
        .replace("\\textstyle", "")
        .replace("\\limits", "")
        .replace("\\qquad", "   ")
        .replace("\\quad", "  ")
        .replace("\\enspace", " ")
        .replace("\\,", " ")
        .replace("\\;", " ")
        .replace("\\:", " ")
        .replace("\\!", "")
        .replace("\\%", "%")

    // Unwrap text/font wrapper commands cleanly (e.g., \text{আসল} -> আসল)
    s = unwrapLatexBraceCommands(
        s,
        listOf(
            "\\operatorname",
            "\\textrm",
            "\\textbf",
            "\\textit",
            "\\textsf",
            "\\texttt",
            "\\text",
            "\\mathrm",
            "\\mathbf",
            "\\mathit",
            "\\mathsf",
            "\\mathcal",
            "\\mathbb",
            "\\boxed",
            "\\underline",
            "\\overline"
        )
    )

    // Convert simple \frac{a}{b} -> (a)/(b) for fallback/preview
    val fracRegex = Regex("""\\[dtc]?frac\{([^{}]+)\}\{([^{}]+)\}""")
    repeat(3) {
        s = fracRegex.replace(s) { m -> "(${m.groupValues[1]})/(${m.groupValues[2]})" }
    }

    // Convert \sqrt{x} -> √(x)
    val sqrtRegex = Regex("""\\sqrt\{([^{}]+)\}""")
    s = sqrtRegex.replace(s) { m -> "√(${m.groupValues[1]})" }

    val replacements = listOf(
        "\\pm" to "±",
        "\\mp" to "∓",
        "\\times" to "×",
        "\\cdot" to "·",
        "\\div" to "÷",
        "\\neq" to "≠",
        "\\ne" to "≠",
        "\\leq" to "≤",
        "\\le" to "≤",
        "\\geq" to "≥",
        "\\ge" to "≥",
        "\\approx" to "≈",
        "\\equiv" to "≡",
        "\\propto" to "∝",
        "\\infty" to "∞",
        "\\rightarrow" to "→",
        "\\to" to "→",
        "\\leftarrow" to "←",
        "\\leftrightarrow" to "↔",
        "\\Rightarrow" to "⇒",
        "\\Leftarrow" to "⇐",
        "\\Leftrightarrow" to "⇔",
        "\\uparrow" to "↑",
        "\\downarrow" to "↓",
        "\\therefore" to "∴",
        "\\because" to "∵",
        "\\angle" to "∠",
        "\\triangle" to "△",
        "\\perp" to "⊥",
        "\\parallel" to "∥",
        "\\circ" to "°",
        "\\degree" to "°",
        "\\sqrt" to "√",
        "\\sum" to "∑",
        "\\int" to "∫",
        "\\alpha" to "α",
        "\\beta" to "β",
        "\\gamma" to "γ",
        "\\delta" to "δ",
        "\\Delta" to "Δ",
        "\\theta" to "θ",
        "\\lambda" to "λ",
        "\\mu" to "μ",
        "\\pi" to "π",
        "\\sigma" to "σ",
        "\\phi" to "φ",
        "\\omega" to "ω",
        "\\Omega" to "Ω",
        "\\in" to "∈",
        "\\notin" to "∉",
        "\\subset" to "⊂",
        "\\cup" to "∪",
        "\\cap" to "∩"
    )
    replacements.forEach { (cmd, sym) ->
        s = s.replace(cmd, sym)
    }

    s = stripGroupingBraces(s, preserveSupSub = preserveSupSub)
        .replace(openSetPlaceholder, "{")
        .replace(closeSetPlaceholder, "}")
    return s.trim()
}
