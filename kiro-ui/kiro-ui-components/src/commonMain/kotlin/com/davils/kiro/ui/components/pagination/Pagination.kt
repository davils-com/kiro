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

package com.davils.kiro.ui.components.pagination

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.InlineScope
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.button.buttonStyle
import com.davils.kiro.ui.components.primitive.layout.mirroredInRtl
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.LocalIconStyle
import com.davils.kore.core.annotation.DavilsInternal

/**
 * Lays out the links of a pagination in a row that fills the width of its parent and centers them, with the gap of the
 * style between them.
 *
 * @param modifier the modifier of the row.
 * @param style the style that gives the gap between the links.
 * @param content the links, such as [PaginationPrevious], [PaginationLink], [PaginationEllipsis] and [PaginationNext].
 * @since 1.0.0
 */
@Composable
public fun Pagination(
    modifier: Modifier = Modifier,
    style: PaginationStyle = paginationStyle(),
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier.fillMaxWidth().semantics { isTraversalGroup = true },
        horizontalArrangement = Arrangement.spacedBy(style.gap, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

/**
 * Shows a link to one page as a button: an outline button when it is the current page, a ghost button otherwise.
 *
 * @param onClick called when the link is clicked.
 * @param modifier the modifier of the link.
 * @param isActive whether the link leads to the current page; it is announced as selected.
 * @param size the size of the button.
 * @param enabled whether the link can be clicked.
 * @param content the content of the link, usually the number of the page.
 * @since 1.0.0
 */
@Composable
public fun PaginationLink(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isActive: Boolean = false,
    size: ButtonSize = ButtonSize.Icon,
    enabled: Boolean = true,
    content: @Composable InlineScope.() -> Unit,
) {
    val variant = ButtonVariant.Outline.takeIf { isActive } ?: ButtonVariant.Ghost
    Button(
        onClick = onClick,
        modifier = modifier.semantics { selected = isActive },
        variant = variant,
        size = size,
        enabled = enabled,
        style = buttonStyle(variant, size),
        content = content,
    )
}

/**
 * Shows a ghost button that leads to the previous page, with the previous icon of the style before its text.
 *
 * @param onClick called when the button is clicked.
 * @param modifier the modifier of the button.
 * @param text the text of the button.
 * @param enabled whether the button can be clicked.
 * @param style the style that gives the icon and the padding at the edge of the button.
 * @since 1.0.0
 */
@Composable
public fun PaginationPrevious(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String = ComponentTexts.pagination.previous.text(),
    enabled: Boolean = true,
    style: PaginationStyle = paginationStyle(),
) {
    EdgeLink(onClick = onClick, modifier = modifier, enabled = enabled, style = style) {
        EdgeIcon(icon = style.previousIcon, placement = IconPlacement.Leading)
        Text(text)
    }
}

/**
 * Shows a ghost button that leads to the next page, with the next icon of the style after its text.
 *
 * @param onClick called when the button is clicked.
 * @param modifier the modifier of the button.
 * @param text the text of the button.
 * @param enabled whether the button can be clicked.
 * @param style the style that gives the icon and the padding at the edge of the button.
 * @since 1.0.0
 */
@Composable
public fun PaginationNext(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String = ComponentTexts.pagination.next.text(),
    enabled: Boolean = true,
    style: PaginationStyle = paginationStyle(),
) {
    EdgeLink(onClick = onClick, modifier = modifier, enabled = enabled, style = style) {
        Text(text)
        EdgeIcon(icon = style.nextIcon, placement = IconPlacement.Trailing)
    }
}

/**
 * Shows the ellipsis icon of the style in place of skipped pages.
 *
 * @param contentDescription the text that accessibility services read for the ellipsis, such as `More pages`.
 * @param modifier the modifier of the ellipsis.
 * @param style the style that gives the icon, its size and the size of its box.
 * @since 1.0.0
 */
@Composable
public fun PaginationEllipsis(
    contentDescription: String,
    modifier: Modifier = Modifier,
    style: PaginationStyle = paginationStyle(),
) {
    Box(
        modifier = modifier.size(style.ellipsisBox.scaledWithText()).semantics {
            this.contentDescription =
                contentDescription
        },
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalIconStyle provides IconStyle(size = style.iconSize)) {
            Icon(icon = style.ellipsisIcon, contentDescription = null)
        }
    }
}

@Composable
private fun EdgeLink(
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    style: PaginationStyle,
    content: @Composable InlineScope.() -> Unit,
) {
    val base = buttonStyle(ButtonVariant.Ghost, ButtonSize.Default)
    Button(
        onClick = onClick,
        modifier = modifier,
        variant = ButtonVariant.Ghost,
        enabled = enabled,
        style = base.copy(iconEdgePadding = style.edgePadding),
        content = content,
    )
}

@Composable
private fun InlineScope.EdgeIcon(icon: IconGraphic, placement: IconPlacement) {
    val scope = this
    Box(modifier = Modifier.mirroredInRtl()) { scope.Icon(icon = icon, placement = placement) }
}
