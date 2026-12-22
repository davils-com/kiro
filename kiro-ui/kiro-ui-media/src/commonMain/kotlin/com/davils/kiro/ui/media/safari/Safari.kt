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

package com.davils.kiro.ui.media.safari

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.media.Framed

private const val WINDOW_BUTTONS: Int = 3

/**
 * A browser window frame around your content: window buttons, an address bar with the text of an address and an
 * optional strip of tabs, drawn from flat shapes in the colors of the style.
 *
 * The frame is a picture of a window: its buttons and tabs take no focus and do nothing, the address and the titles
 * of the tabs are read as text. It loads no page; the content is yours.
 *
 * @param modifier the modifier of the frame.
 * @param url the address in the address bar, or `null` for a toolbar without one.
 * @param tabs the titles of the tabs below the toolbar; without titles the strip is left out.
 * @param selectedTab the index of the tab that is shown as the open one.
 * @param style the look of the frame.
 * @param content the content of the window below the toolbar.
 * @since 1.0.0
 */
@Composable
public fun Safari(
    modifier: Modifier = Modifier,
    url: String? = null,
    tabs: List<String> = emptyList(),
    selectedTab: Int = 0,
    style: SafariStyle = safariStyle(),
    content: @Composable BoxScope.() -> Unit,
) {
    Framed(shape = style.shape, color = style.container, border = style.border, modifier = modifier) {
        Column {
            Toolbar(url = url, style = style)
            if (tabs.isNotEmpty()) TabStrip(tabs = tabs, selectedTab = selectedTab, style = style)
            val line = Modifier.surface(shape = RectangleShape, color = style.barBorder.color)
            Box(modifier = Modifier.fillMaxWidth().height(style.barBorder.width).then(line))
            Box(modifier = Modifier.fillMaxWidth(), content = content)
        }
    }
}

@Composable
private fun Toolbar(url: String?, style: SafariStyle) {
    val count = style.buttonColors.size
    val buttons = style.buttonSize * count + style.buttonGap * (count - 1).coerceAtLeast(0)
    val bar = Modifier
        .fillMaxWidth()
        .surface(shape = RectangleShape, color = style.barContainer)
        .heightIn(min = style.barHeight.scaledWithText())
        .padding(horizontal = style.barPadding)
    Row(
        modifier = bar,
        horizontalArrangement = Arrangement.spacedBy(style.barGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(style.buttonGap)) {
            style.buttonColors.forEach { color ->
                Box(modifier = Modifier.size(style.buttonSize).surface(shape = CircleShape, color = color))
            }
        }
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            url?.let { address -> Address(address = address, style = style) }
        }
        Spacer(modifier = Modifier.width(buttons))
    }
}

@Composable
private fun Address(address: String, style: SafariStyle) {
    val field = Modifier
        .widthIn(max = style.addressWidth)
        .fillMaxWidth()
        .heightIn(min = style.addressHeight.scaledWithText())
        .surface(shape = style.addressShape, color = style.addressContainer, border = style.addressBorder)
        .padding(horizontal = style.addressPadding)
    Box(modifier = field, contentAlignment = Alignment.Center) {
        Text(
            text = address,
            style = style.addressStyle,
            color = style.addressColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun TabStrip(tabs: List<String>, selectedTab: Int, style: SafariStyle) {
    val strip = Modifier
        .fillMaxWidth()
        .surface(shape = RectangleShape, color = style.barContainer)
        .padding(start = style.barPadding, end = style.barPadding, bottom = style.tabGap)
    Row(modifier = strip, horizontalArrangement = Arrangement.spacedBy(style.tabGap)) {
        tabs.forEachIndexed { index, title ->
            val isSelected = index == selectedTab
            val face = Modifier.surface(
                shape = style.tabShape,
                color = style.selectedTabContainer.takeIf { isSelected } ?: Color.Transparent,
                border = style.selectedTabBorder.takeIf { isSelected },
            )
            val tab = Modifier
                .weight(1f)
                .heightIn(min = style.tabHeight.scaledWithText())
                .then(face)
                .padding(horizontal = style.tabPadding)
            Box(modifier = tab, contentAlignment = Alignment.Center) {
                Text(
                    text = title,
                    style = style.tabStyle,
                    color = style.selectedTabColor.takeIf { isSelected } ?: style.tabColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

internal fun defaultSafariStyle(theme: Theme): SafariStyle {
    val colors = theme.colors
    val sizes = theme.sizes
    val hairline = Border(width = theme.borders.thin, color = colors.stroke.default)
    val field = theme.radii.shape(theme.radii.md)
    val text = theme.textStyleOf(size = theme.typography.scale.xs)
    return SafariStyle(
        shape = theme.radii.shape(theme.radii.xl),
        container = colors.surface.canvas,
        border = hairline,
        barContainer = colors.surface.sunken,
        barBorder = hairline,
        barHeight = sizes.lg.height,
        barPadding = theme.spacing(steps = 3f),
        barGap = theme.spacing(steps = 3f),
        buttonSize = theme.spacing(steps = 3f),
        buttonGap = theme.spacing(steps = 2f),
        buttonColors = List(size = WINDOW_BUTTONS) { colors.stroke.strong },
        addressShape = field,
        addressContainer = colors.surface.canvas,
        addressBorder = hairline,
        addressHeight = sizes.xs.height,
        addressPadding = sizes.xs.padding,
        addressWidth = theme.spacing(steps = 90f),
        addressStyle = text,
        addressColor = colors.content.subtle,
        tabHeight = sizes.xs.height,
        tabPadding = sizes.xs.padding,
        tabGap = theme.spacing(steps = 1f),
        tabShape = field,
        tabStyle = text.copy(fontWeight = FontWeight.Medium),
        tabColor = colors.content.subtle,
        selectedTabColor = colors.content.strong,
        selectedTabContainer = colors.surface.canvas,
        selectedTabBorder = hairline,
    )
}
