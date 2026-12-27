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

package com.davils.kiro.ui.data

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.components.primitive.interaction.animate
import com.davils.kiro.ui.components.primitive.interaction.collectInteractionState
import com.davils.kiro.ui.components.primitive.interaction.focusOutline
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.accessibility.announced
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.content.LocalTextStyle
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.focus.onOwnKeyEvent
import com.davils.kiro.ui.core.state.pressableCursor
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconStyle

private const val MIRRORED: Float = -1f

@Composable
internal fun TreeItem(
    row: TreeRow,
    look: TreeLook,
    isSelected: Boolean,
    stateText: String,
    toggleState: ToggleableState?,
    actions: TreeItemActions,
    content: @Composable RowScope.() -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val node = row.node
    val interaction = source.collectInteractionState(isDisabled = node.isDisabled, isSelected = isSelected)
    val palette = look.selectedColors.takeIf { isSelected } ?: look.colors
    val colors = palette.animate(state = interaction, animation = look.colorAnimation)
    val chevron = look.chevronSize.scaledWithText()
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val states = Modifier.semantics {
        selected = isSelected
        if (stateText.isNotEmpty()) stateDescription = stateText
        toggleState?.let { toggle -> toggleableState = toggle }
        val toggle = {
            actions.onToggle()
            true
        }
        if (node.isBranch && row.isExpanded) collapse(action = toggle)
        if (node.isBranch && !row.isExpanded) expand(action = toggle)
    }
    val clicking = Modifier.clickable(
        interactionSource = source,
        indication = null,
        enabled = !node.isDisabled,
        role = Role.Button,
        onClick = actions.onClick,
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = look.rowHeight.scaledWithText())
            .background(color = colors.container, shape = look.shape)
            .then(guidesOf(row = row, look = look, chevron = chevron, isRtl = isRtl))
            .focusOutline(source = source, shape = look.shape)
            .pressableCursor(enabled = !node.isDisabled)
            .onFocusChanged { focus -> if (focus.isFocused) actions.onFocused() }
            .focusRequester(actions.requester)
            .focusProperties { canFocus = actions.canFocus() }
            .onOwnKeyEvent(actions.onKey)
            .then(states)
            .focusAnchor()
            .then(clicking)
            .padding(start = look.padding + look.indent * row.depth, end = look.padding),
        horizontalArrangement = Arrangement.spacedBy(look.gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Chevron(row = row, look = look, size = chevron, onToggle = actions.onToggle)
        CompositionLocalProvider(LocalContentColor provides colors.content, LocalTextStyle provides look.textStyle) {
            content()
        }
    }
}

@Composable
internal fun TreeLoading(row: TreeRow, look: TreeLook) {
    val chevron = look.chevronSize.scaledWithText()
    val start = look.padding + look.indent * (row.depth + 1) + chevron + look.gap
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = look.rowHeight.scaledWithText())
            .padding(start = start, end = look.padding),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = look.texts.loading,
            modifier = Modifier.announced(look.texts.loading),
            style = look.textStyle,
            color = look.loadingColor,
        )
    }
}

@Composable
private fun Chevron(row: TreeRow, look: TreeLook, size: Dp, onToggle: () -> Unit) {
    val isBranch = row.node.isBranch
    val latest by rememberUpdatedState(onToggle)
    val tap = Modifier.pointerInput(row.id, isBranch) {
        if (isBranch) detectTapGestures { latest() }
    }
    Box(modifier = Modifier.size(size).then(tap), contentAlignment = Alignment.Center) {
        if (isBranch) {
            val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
            val mirror = MIRRORED.takeIf { isRtl } ?: 1f
            val turn by animateFloatAsState(
                targetValue = look.chevronTurn.takeIf { row.isExpanded } ?: 0f,
                animationSpec = look.chevronAnimation,
            )
            Icon(
                icon = look.chevron,
                contentDescription = null,
                modifier = Modifier.graphicsLayer {
                    rotationZ = turn * mirror
                    scaleX = mirror
                },
                style = IconStyle(size = size, color = look.chevronColor),
            )
        }
    }
}

private fun guidesOf(row: TreeRow, look: TreeLook, chevron: Dp, isRtl: Boolean): Modifier {
    val guide = look.guide
    if (row.depth == 0 || guide.width <= Dp.Hairline) return Modifier
    return Modifier.drawBehind {
        val width = guide.width.toPx()
        repeat(row.depth) { level ->
            val start = (look.padding + look.indent * level + chevron / 2).toPx()
            val x = (size.width - start).takeIf { isRtl } ?: start
            drawLine(
                color = guide.color,
                start = Offset(x = x, y = 0f),
                end = Offset(x = x, y = size.height),
                strokeWidth = width,
            )
        }
    }
}
