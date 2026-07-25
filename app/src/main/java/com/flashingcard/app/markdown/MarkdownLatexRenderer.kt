package com.flashingcard.app.markdown

import android.widget.TextView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import io.noties.markwon.Markwon
import io.noties.markwon.ext.latex.JLatexMathPlugin
import io.noties.markwon.ext.strikethrough.StrikethroughPlugin
import io.noties.markwon.inlineparser.MarkwonInlineParserPlugin
import androidx.compose.ui.Modifier

/**
 * ponytail: Markwon inline `$...$` is flaky with our Compose/AndroidView setup;
 * normalize single-dollar math to block `$$...$$` which JLatexMathPlugin reliably renders.
 * Ceiling: mid-sentence math becomes a block; upgrade = native inline spans or KaTeX WebView.
 */
internal fun normalizeLatexDelimiters(markdown: String): String {
    val out = StringBuilder(markdown.length + 16)
    var i = 0
    while (i < markdown.length) {
        if (i + 1 < markdown.length && markdown[i] == '$' && markdown[i + 1] == '$') {
            val end = markdown.indexOf("$$", i + 2)
            if (end < 0) {
                out.append(markdown.substring(i))
                break
            }
            out.append(markdown, i, end + 2)
            i = end + 2
        } else if (markdown[i] == '$') {
            val end = markdown.indexOf('$', i + 1)
            if (end < 0 || (end + 1 < markdown.length && markdown[end + 1] == '$')) {
                out.append(markdown[i])
                i++
            } else {
                out.append("$$").append(markdown, i + 1, end).append("$$")
                i = end + 1
            }
        } else {
            out.append(markdown[i])
            i++
        }
    }
    return out.toString()
}

@Composable
fun MarkdownLatexText(
    markdown: String,
    modifier: Modifier = Modifier,
    textSizeSp: TextUnit = 18.sp,
    textColor: Color = Color.Unspecified
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    // JLatexMathPlugin expects pixels (TextView.getTextSize()), not raw SP values
    val inlinePx = with(density) { textSizeSp.toPx() }
    val blockPx = inlinePx * 1.15f

    val markwon = remember(context, inlinePx, blockPx) {
        Markwon.builder(context)
            .usePlugin(MarkwonInlineParserPlugin.create())
            .usePlugin(
                JLatexMathPlugin.create(
                    inlinePx,
                    blockPx,
                    JLatexMathPlugin.BuilderConfigure { builder ->
                        builder.inlinesEnabled(true)
                        builder.blocksEnabled(true)
                    }
                )
            )
            .usePlugin(StrikethroughPlugin.create())
            .build()
    }

    val rendered = remember(markdown) { normalizeLatexDelimiters(markdown) }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            TextView(ctx).apply {
                textSize = textSizeSp.value
                setLineSpacing(0f, 1.25f)
            }
        },
        update = { tv ->
            tv.textSize = textSizeSp.value
            if (textColor != Color.Unspecified) {
                tv.setTextColor(textColor.toArgb())
            }
            markwon.setMarkdown(tv, rendered.ifBlank { " " })
        }
    )
}
