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

package com.davils.kiro.ui.ai.disclosure

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.semantics
import com.davils.kiro.ui.components.collapsible.Collapsible
import com.davils.kiro.ui.components.collapsible.CollapsibleContent
import com.davils.kiro.ui.components.collapsible.CollapsibleScope
import com.davils.kiro.ui.components.primitive.interaction.animateColor
import com.davils.kiro.ui.components.primitive.interaction.focusOutline
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconStyle

@Composable
internal fun Disclosure(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    style: DisclosureStyle,
    header: @Composable RowScope.() -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Collapsible(
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        modifier = modifier.fillMaxWidth(),
        style = style.motion,
    ) {
        DisclosureHeader(style = style, header = header)
        CollapsibleContent {
            Column(modifier = Modifier.fillMaxWidth().padding(top = style.contentGap), content = content)
        }
    }
}

@Composable
private fun CollapsibleScope.DisclosureHeader(style: DisclosureStyle, header: @Composable RowScope.() -> Unit) {
    val source = remember { MutableInteractionSource() }
    val isHovered by source.collectIsHoveredAsState()
    val color by animateColor(style.headerHoverColor.takeIf { isHovered } ?: style.headerColor, style.colorAnimation)
    val turn = animateFloatAsState(style.chevronTurn.takeIf { isExpanded } ?: 0f, animationSpec = style.turnAnimation)
    val toggled = {
        toggle()
        true
    }
    val states = Modifier.semantics {
        if (isExpanded) collapse(action = toggled)
        if (!isExpanded) expand(action = toggled)
    }
    val chevron = IconStyle(size = style.chevronSize.scaledWithText(), color = color)
    CompositionLocalProvider(LocalContentColor provides color) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(states)
                .focusOutline(source = source, shape = style.focusShape)
                .hoverable(interactionSource = source)
                .pointerHoverIcon(PointerIcon.Hand)
                .focusAnchor()
                .clickable(interactionSource = source, indication = null, role = Role.Button, onClick = ::toggle)
                .padding(vertical = style.headerVerticalPadding),
            horizontalArrangement = Arrangement.spacedBy(style.headerGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            header()
            Icon(
                icon = style.chevron,
                contentDescription = null,
                modifier = Modifier.graphicsLayer { rotationZ = turn.value },
                style = chevron,
            )
        }
    }
}
