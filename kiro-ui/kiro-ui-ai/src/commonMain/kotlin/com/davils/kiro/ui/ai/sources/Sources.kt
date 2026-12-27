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

package com.davils.kiro.ui.ai.sources

import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import com.davils.kiro.ui.ai.disclosure.Disclosure
import com.davils.kiro.ui.ai.disclosure.defaultDisclosureStyle
import com.davils.kiro.ui.components.primitive.interaction.focusOutline
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.linesScaledWithText
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.lucide.BookOpen
import com.davils.kiro.ui.icons.lucide.Link
import com.davils.kiro.ui.icons.lucide.Lucide

/**
 * Shows which sources an assistant used for an answer: a header that names their number and, while expanded, one
 * link per source with its title and address.
 *
 * A source is announced as a button, since Compose knows no role for a link; [onSourceClick] decides what opening it
 * means, such as handing its address to the browser. A press opens only the source it began on, also when the list
 * changes before it ends. The address is shown without its line breaks, and an invisible character in it is shown as
 * a replacement character, so that no part of it is hidden.
 *
 * @param sources the sources, in the order they are listed.
 * @param expanded whether the list of sources is shown.
 * @param onExpandedChange called with the new value when the header asks to show or hide the list.
 * @param onSourceClick called with a source when it is clicked or chosen with the keyboard.
 * @param modifier the modifier of the sources, which fill the width of their parent.
 * @param style the look and the texts of the sources.
 * @since 1.0.0
 */
@Composable
public fun Sources(
    sources: List<Source>,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSourceClick: (Source) -> Unit,
    modifier: Modifier = Modifier,
    style: SourcesStyle = sourcesStyle(),
) {
    val icon = IconStyle(size = style.iconSize.scaledWithText())
    Disclosure(
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        style = style.disclosure,
        modifier = modifier,
        header = {
            Icon(icon = style.icon, contentDescription = null, style = icon)
            Text(text = style.title(sources.size), style = style.titleStyle)
        },
    ) {
        Column(
            modifier = Modifier.padding(start = style.indent),
            verticalArrangement = Arrangement.spacedBy(style.listGap),
        ) {
            val repeats = mutableMapOf<Source, Int>()
            sources.forEach { source ->
                val repeat = repeats[source] ?: 0
                repeats[source] = repeat + 1
                key(source, repeat) { SourceLink(source = source, style = style) { onSourceClick(source) } }
            }
        }
    }
}

@Composable
private fun SourceLink(source: Source, style: SourcesStyle, onClick: () -> Unit) {
    val interactions = remember { MutableInteractionSource() }
    val isHovered by interactions.collectIsHoveredAsState()
    val isUnderlined = isHovered && style.isUnderlinedOnHover
    val title = style.linkStyle.takeUnless { isUnderlined } ?: style.linkStyle.copy(
        textDecoration = TextDecoration.Underline,
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .focusOutline(source = interactions, shape = style.focusShape)
            .hoverable(interactionSource = interactions)
            .pointerHoverIcon(PointerIcon.Hand)
            .focusAnchor()
            .clickable(interactionSource = interactions, indication = null, role = Role.Button, onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(style.linkGap),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            icon = style.linkIcon,
            contentDescription = null,
            style = IconStyle(size = style.iconSize.scaledWithText(), color = style.linkColor),
        )
        Column {
            Text(
                text = source.title,
                style = title,
                color = style.linkColor,
                maxLines = 1.linesScaledWithText(),
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = addressTextOf(source.address),
                style = style.addressStyle,
                color = style.addressColor,
                maxLines = 1.linesScaledWithText(),
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

internal fun defaultSourcesStyle(theme: Theme): SourcesStyle {
    val size = theme.sizes.sm
    val scale = theme.typography.scale
    val sans = theme.typography.families.sans
    return SourcesStyle(
        disclosure = defaultDisclosureStyle(theme),
        icon = Lucide.BookOpen,
        iconSize = size.icon,
        titleStyle = TextStyle(fontFamily = sans, fontSize = scale.sm.fontSize, lineHeight = scale.sm.lineHeight),
        title = SourcesText(theme.formats)::title,
        linkIcon = Lucide.Link,
        linkStyle = TextStyle(
            fontFamily = sans,
            fontSize = scale.sm.fontSize,
            lineHeight = scale.sm.lineHeight,
            fontWeight = FontWeight.Medium,
        ),
        linkColor = theme.colors.accent.content,
        isUnderlinedOnHover = true,
        addressStyle = TextStyle(fontFamily = sans, fontSize = scale.xs.fontSize, lineHeight = scale.xs.lineHeight),
        addressColor = theme.colors.content.subtle,
        linkGap = size.gap,
        listGap = theme.spacing(steps = 2f),
        indent = size.icon + size.gap,
        focusShape = theme.radii.shape(theme.radii.sm),
    )
}
