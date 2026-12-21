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

package com.davils.kiro.ui.code.console

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.davils.kiro.ui.code.primitive.codeStyleOf
import com.davils.kiro.ui.code.primitive.keyScrollOf
import com.davils.kiro.ui.code.primitive.scrollToLast
import com.davils.kiro.ui.code.texts.CodeTexts
import com.davils.kiro.ui.components.primitive.interaction.focusOutline
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.lucide.CircleX
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.TriangleExclamationPoint
import kotlinx.coroutines.launch

@Composable
internal fun ConsoleLog(lines: List<ConsoleLine>, style: ConsoleStyle, modifier: Modifier = Modifier) {
    val frame = Modifier.surface(shape = style.shape, color = style.container, border = style.border)
    if (lines.isEmpty()) {
        Text(
            text = style.emptyLabel,
            modifier = modifier.then(Modifier.fillMaxWidth().then(frame).padding(style.padding)),
            style = style.lineStyle,
            color = style.emptyColor,
        )
        return
    }
    val list = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val source = remember { MutableInteractionSource() }
    val step = with(LocalDensity.current) { style.lineStep.toPx() }
    LaunchedEffect(key1 = list, key2 = lines.size) { list.scrollToItem(index = lines.lastIndex) }
    val keys = Modifier.onKeyEvent { event ->
        val move = list.keyScrollOf(event = event, step = step, toEnd = list::scrollToLast)
        move?.let { action -> scope.launch { action() } }
        move != null
    }
    val outline = Modifier.focusOutline(
        source = source,
        shape = style.shape,
        color = style.focusColor,
        width = style.focusWidth,
    )
    SelectionContainer(modifier = modifier) {
        LazyColumn(
            modifier = Modifier
                .then(frame)
                .fillMaxWidth()
                .heightIn(max = style.height)
                .then(outline)
                .semantics { contentDescription = style.label }
                .then(keys)
                .focusAnchor()
                .focusable(interactionSource = source),
            state = list,
            contentPadding = style.padding,
        ) {
            itemsIndexed(items = lines) { _, line -> Message(line = line, style = style) }
        }
    }
}

@Composable
private fun Message(line: ConsoleLine, style: ConsoleStyle) {
    val level = line.level
    val colors = mapOf(
        ConsoleLevel.Log to style.logColor,
        ConsoleLevel.Warn to style.warnColor,
        ConsoleLevel.Error to style.errorColor,
    )
    val containers = mapOf(ConsoleLevel.Warn to style.warnContainer, ConsoleLevel.Error to style.errorContainer)
    val icons = mapOf(ConsoleLevel.Warn to style.warnIcon, ConsoleLevel.Error to style.errorIcon)
    val labels = mapOf(ConsoleLevel.Warn to style.warnLabel, ConsoleLevel.Error to style.errorLabel)
    val color = colors.getValue(level)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(containers[level] ?: Color.Transparent)
            .padding(style.linePadding),
        horizontalArrangement = Arrangement.spacedBy(style.lineGap),
        verticalAlignment = Alignment.Top,
    ) {
        icons[level]?.let { icon ->
            Icon(
                icon = icon,
                contentDescription = labels[level],
                style = IconStyle(size = style.iconSize.scaledWithText(), color = color),
            )
        }
        Text(text = line.text, style = style.lineStyle, color = color)
    }
}

internal fun defaultConsoleStyle(theme: Theme): ConsoleStyle {
    val colors = theme.colors
    val status = colors.status
    val texts = CodeTexts.console
    val formats = theme.formats
    return ConsoleStyle(
        shape = RoundedCornerShape(theme.radii.md),
        container = colors.surface.sunken,
        border = Border(width = theme.borders.thin, color = colors.stroke.hairline),
        padding = PaddingValues(vertical = theme.spacing(steps = 1f)),
        height = theme.spacing(steps = 48f),
        label = texts.label.text(formats),
        lineStyle = theme.codeStyleOf(size = theme.typography.scale.xs),
        logColor = colors.content.default,
        warnColor = status.warning.content,
        errorColor = status.critical.content,
        warnContainer = status.warning.soft,
        errorContainer = status.critical.soft,
        warnIcon = Lucide.TriangleExclamationPoint,
        errorIcon = Lucide.CircleX,
        iconSize = theme.sizes.xs.icon,
        warnLabel = texts.warning.text(formats),
        errorLabel = texts.error.text(formats),
        linePadding = PaddingValues(horizontal = theme.spacing(steps = 3f), vertical = theme.spacing(steps = 0.5f)),
        lineGap = theme.spacing(steps = 2f),
        emptyLabel = texts.empty.text(formats),
        emptyColor = colors.content.subtle,
        lineStep = theme.spacing(steps = 5f),
        focusColor = colors.stroke.focus,
        focusWidth = theme.borders.thick,
    )
}
