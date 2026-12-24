/*
 * Copyright 2026 Davils
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.davils.kiro.gallery.page

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.texts.GalleryTexts
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.code.highlight.rememberCodeHighlighter
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.codeblock.CodeBlock
import com.davils.kiro.ui.components.codeblock.CodeBlockContent
import com.davils.kiro.ui.components.codeblock.CodeBlockCopyButton
import com.davils.kiro.ui.components.codeblock.CodeBlockSize
import com.davils.kiro.ui.components.codeblock.CodeBlockVariant
import com.davils.kiro.ui.components.codeblock.codeBlockStyle
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.scrollarea.ScrollArea
import com.davils.kiro.ui.components.separator.Separator
import com.davils.kiro.ui.components.tabs.Tabs
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.lucide.ChevronDown
import com.davils.kiro.ui.icons.lucide.ChevronRight
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.RotateCcw

private const val IMPORT: String = "import "

@Composable
internal fun DemoCard(section: DemoSection, modifier: Modifier = Modifier) {
    val code by produceState(initialValue = "", section) { value = section.source() }
    var view by remember(section) { mutableStateOf(DemoView.Preview) }
    var round by remember(section) { mutableIntStateOf(0) }
    val colors = theme.colors
    val shape = RoundedCornerShape(theme.radii.xl)
    val frame = Modifier.surface(
        shape = shape,
        color = colors.surface.canvas,
        border = Border(width = theme.borders.thin, color = colors.stroke.default),
    )
    Column(modifier = modifier.then(Modifier.fillMaxWidth().then(frame).clip(shape))) {
        DemoToolbar(
            file = section.file,
            code = code,
            view = view,
            onViewChange = { chosen -> view = chosen },
            onReset = { round += 1 },
        )
        Separator()
        when (view) {
            DemoView.Preview -> key(round) { DemoPreview(section) }
            DemoView.Code -> DemoCode(code)
        }
    }
}

@Composable
private fun DemoToolbar(
    file: String,
    code: String,
    view: DemoView,
    onViewChange: (DemoView) -> Unit,
    onReset: () -> Unit,
) {
    val reset = GalleryTexts.code.reset.text()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(theme.colors.surface.sunken)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Tabs(selected = view, onSelectedChange = onViewChange) {
            DemoView.entries.forEach { entry -> tab(value = entry) { Text(entry.label.text()) } }
        }
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = file,
            color = theme.colors.content.subtle,
            style = TextStyle(
                fontFamily = theme.typography.families.mono,
                fontSize = theme.typography.scale.xs.fontSize,
            ),
        )
        Button(
            onClick = onReset,
            modifier = Modifier.semantics { contentDescription = reset },
            variant = ButtonVariant.Ghost,
            size = ButtonSize.IconSm,
            enabled = view == DemoView.Preview,
        ) { Icon(icon = Lucide.RotateCcw, placement = IconPlacement.Inline) }
        CodeBlockCopyButton(value = code)
    }
}

@Composable
private fun DemoPreview(section: DemoSection) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 320.dp)
            .padding(40.dp),
        contentAlignment = Alignment.Center,
    ) {
        section.content()
    }
}

@Composable
private fun DemoCode(code: String) {
    val highlighter = rememberCodeHighlighter("kotlin")
    val lines = remember(code) { code.lines() }
    val body = remember(lines) { bodyStartOf(lines) }
    var isFolded by remember(code) { mutableStateOf(true) }
    val hidden = body.takeIf { isFolded } ?: 0
    val plain = codeBlockStyle(variant = CodeBlockVariant.Default, size = CodeBlockSize.Default).copy(
        shape = RectangleShape,
        border = Border(width = 0.dp, color = Color.Transparent),
        container = Color.Transparent,
    )
    ScrollArea(modifier = Modifier.fillMaxWidth().heightIn(min = 320.dp, max = 560.dp)) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (body > 0) {
                ImportsToggle(
                    count = lines.count { line -> line.startsWith(IMPORT) },
                    isFolded = isFolded,
                    onToggle = { isFolded = !isFolded },
                )
            }
            CodeBlock(modifier = Modifier.fillMaxWidth(), style = plain) {
                CodeBlockContent(
                    code = lines.drop(hidden).joinToString(separator = "\n"),
                    isLineNumbered = true,
                    startLine = hidden + 1,
                    highlighter = highlighter,
                )
            }
        }
    }
}

@Composable
private fun ImportsToggle(count: Int, isFolded: Boolean, onToggle: () -> Unit) {
    val icon = Lucide.ChevronRight.takeIf { isFolded } ?: Lucide.ChevronDown
    Button(
        onClick = onToggle,
        modifier = Modifier.padding(start = 8.dp, top = 8.dp),
        variant = ButtonVariant.Ghost,
        size = ButtonSize.Xs,
    ) {
        Icon(icon = icon, placement = IconPlacement.Leading)
        Text(GalleryTexts.code.imports(count.toLong()).text())
    }
}

private fun bodyStartOf(lines: List<String>): Int {
    val start = lines.indexOfFirst { line -> line.isNotBlank() && !line.startsWith(IMPORT) }
    return maxOf(a = start, b = 0)
}
