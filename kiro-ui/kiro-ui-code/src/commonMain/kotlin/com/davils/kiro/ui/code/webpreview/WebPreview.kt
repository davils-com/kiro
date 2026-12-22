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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.ui.code.webpreview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.code.console.ConsoleLine
import com.davils.kiro.ui.code.console.ConsoleLog
import com.davils.kiro.ui.code.console.defaultConsoleStyle
import com.davils.kiro.ui.code.disclosure.DisclosureContent
import com.davils.kiro.ui.code.disclosure.DisclosureRow
import com.davils.kiro.ui.code.disclosure.DisclosureState
import com.davils.kiro.ui.code.disclosure.DisclosureStyleKey
import com.davils.kiro.ui.code.disclosure.rememberDisclosureState
import com.davils.kiro.ui.code.primitive.edgeLine
import com.davils.kiro.ui.code.primitive.isSubmitted
import com.davils.kiro.ui.code.texts.CodeTexts
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyleKey
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.input.InputStyleKey
import com.davils.kiro.ui.components.primitive.layout.mirroredInRtl
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.lucide.ArrowLeft
import com.davils.kiro.ui.icons.lucide.ArrowRight
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.RotateCw
import com.davils.kore.core.annotation.DavilsInternal

/**
 * A frame like that of a browser around a page the caller shows: buttons that go back, go forward and reload, an
 * address field, the page and a console with the messages of the page.
 *
 * The preview has no web view of its own: [content] gets the address shown and draws whatever stands for the page,
 * and starts over on each reload. [state] keeps the address shown and the history, and the address field shows that
 * address once Enter is pressed in it. The console below the page shows [console] and is hidden while it has no
 * messages; its row shows and hides the messages.
 *
 * @param state the address shown, the history and the text of the address field.
 * @param modifier the modifier of the preview.
 * @param console the messages of the page.
 * @param consoleState whether the messages of the console are shown.
 * @param style the look and the texts of the preview.
 * @param content draws the page of an address; by default a text that no page is loaded, or the address.
 * @since 1.0.0
 */
@Composable
public fun WebPreview(
    state: WebPreviewState,
    modifier: Modifier = Modifier,
    console: List<ConsoleLine> = emptyList(),
    consoleState: DisclosureState = rememberDisclosureState(),
    style: WebPreviewStyle = webPreviewStyle(),
    content: @Composable (url: String) -> Unit = { url -> WebPreviewBlank(url = url, style = style) },
) {
    val frame = Modifier.surface(shape = style.shape, color = style.contentContainer, border = style.border)
    Column(modifier = modifier.then(frame.clip(style.shape))) {
        Toolbar(state = state, style = style)
        Box(modifier = Modifier.fillMaxWidth().height(style.contentHeight), contentAlignment = Alignment.Center) {
            key(state.reloads, state.url) { content(state.url) }
        }
        if (console.isNotEmpty()) Console(lines = console, state = consoleState, style = style)
    }
}

@Composable
private fun Toolbar(state: WebPreviewState, style: WebPreviewStyle) {
    val navigate = { state.navigate(state.address) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(style.container)
            .edgeLine(border = style.separator, isTop = false)
            .padding(style.toolbarPadding),
        horizontalArrangement = Arrangement.spacedBy(style.toolbarGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val mirrored = Modifier.mirroredInRtl()
        NavigationButton(
            icon = style.backIcon,
            label = style.backLabel,
            enabled = state.hasPrevious,
            onClick = state::back,
            style = style,
            modifier = mirrored,
        )
        NavigationButton(
            icon = style.forwardIcon,
            label = style.forwardLabel,
            enabled = state.hasNext,
            onClick = state::forward,
            style = style,
            modifier = mirrored,
        )
        NavigationButton(icon = style.reloadIcon, label = style.reloadLabel, onClick = state::reload, style = style)
        Input(
            value = state.address,
            onValueChange = { typed -> state.address = typed },
            modifier = Modifier
                .weight(1f)
                .semantics(mergeDescendants = true) { contentDescription = style.addressLabel }
                .onPreviewKeyEvent { event -> isSubmitted(event = event, submit = navigate) },
            style = style.address,
        )
    }
}

@Composable
private fun NavigationButton(
    icon: IconGraphic,
    label: String,
    onClick: () -> Unit,
    style: WebPreviewStyle,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        modifier = modifier.semantics { contentDescription = label },
        variant = ButtonVariant.Ghost,
        size = ButtonSize.IconSm,
        enabled = enabled,
        style = style.navigation,
    ) {
        Icon(icon = icon, placement = IconPlacement.Inline)
    }
}

@Composable
private fun Console(lines: List<ConsoleLine>, state: DisclosureState, style: WebPreviewStyle) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(style.container)
            .edgeLine(border = style.separator, isTop = true)
            .padding(style.consolePadding),
    ) {
        DisclosureRow(
            isExpanded = state.isExpanded,
            onToggle = { state.isExpanded = !state.isExpanded },
            style = style.disclosure,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = style.console.label, style = style.consoleTitleStyle, color = style.consoleTitleColor)
            Text(text = lines.size.toString(), style = style.consoleTitleStyle, color = style.consoleCountColor)
        }
        DisclosureContent(isExpanded = state.isExpanded, style = style.disclosure) {
            ConsoleLog(lines = lines, style = style.console)
        }
    }
}

@Composable
private fun WebPreviewBlank(url: String, style: WebPreviewStyle) {
    Text(text = url.ifEmpty { style.blankLabel }, style = style.blankStyle, color = style.blankColor)
}

internal fun defaultWebPreviewStyle(theme: Theme): WebPreviewStyle {
    val colors = theme.colors
    val scale = theme.typography.scale
    val texts = CodeTexts.webPreview
    val formats = theme.formats
    val buttons = theme.components.resolve(ButtonStyleKey, theme)
    val hairline = Border(width = theme.borders.thin, color = colors.stroke.hairline)
    return WebPreviewStyle(
        shape = RoundedCornerShape(theme.radii.lg),
        container = colors.surface.sunken,
        border = Border(width = theme.borders.thin, color = colors.stroke.default),
        toolbarPadding = PaddingValues(horizontal = theme.spacing(steps = 2f), vertical = theme.spacing(steps = 1.5f)),
        toolbarGap = theme.spacing(steps = 1f),
        separator = hairline,
        navigation = buttons.resolve(theme, ButtonVariant.Ghost, ButtonSize.IconSm),
        backIcon = Lucide.ArrowLeft,
        backLabel = texts.back.text(formats),
        forwardIcon = Lucide.ArrowRight,
        forwardLabel = texts.forward.text(formats),
        reloadIcon = Lucide.RotateCw,
        reloadLabel = texts.reload.text(formats),
        address = theme.components.resolve(InputStyleKey, theme).resolve(theme),
        addressLabel = texts.address.text(formats),
        contentHeight = theme.spacing(steps = 72f),
        contentContainer = colors.surface.canvas,
        blankLabel = texts.blank.text(formats),
        blankStyle = theme.textStyleOf(size = scale.sm),
        blankColor = colors.content.subtle,
        disclosure = theme.components.resolve(DisclosureStyleKey, theme).resolve(theme),
        consoleTitleStyle = theme.textStyleOf(size = scale.xs, weight = FontWeight.Medium),
        consoleTitleColor = colors.content.strong,
        consoleCountColor = colors.content.subtle,
        consolePadding = PaddingValues(all = theme.spacing(steps = 2f)),
        console = defaultConsoleStyle(theme),
    )
}
