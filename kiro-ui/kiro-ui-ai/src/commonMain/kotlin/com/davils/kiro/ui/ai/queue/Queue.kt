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

package com.davils.kiro.ui.ai.queue

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.ai.conversation.conversationText
import com.davils.kiro.ui.ai.texts.AiTexts
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.badge.Badge
import com.davils.kiro.ui.components.badge.BadgeStyleKey
import com.davils.kiro.ui.components.badge.BadgeVariant
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyleKey
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.collapsible.Collapsible
import com.davils.kiro.ui.components.collapsible.CollapsibleStyleKey
import com.davils.kiro.ui.components.collapsible.CollapsibleTrigger
import com.davils.kiro.ui.components.primitive.interaction.rememberTouchReveal
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.focus.LocalInputModality
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.lucide.ChevronDown
import com.davils.kiro.ui.icons.lucide.ChevronRight
import com.davils.kiro.ui.icons.lucide.Circle
import com.davils.kiro.ui.icons.lucide.CircleCheck
import com.davils.kiro.ui.icons.lucide.CircleDot
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kore.core.annotation.DavilsInternal

private const val MIRRORED: Float = -1f

/**
 * Shows what waits for an assistant, such as messages queued while it answers and the steps of its work, as a panel
 * of [QueueSection]s.
 *
 * @param modifier the modifier of the panel, which fills the available width.
 * @param style the look of the queue.
 * @param content the sections of the queue.
 * @since 1.0.0
 */
@Composable
public fun Queue(
    modifier: Modifier = Modifier,
    style: QueueStyle = queueStyle(),
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier.then(
            Modifier
                .fillMaxWidth()
                .surface(shape = style.shape, color = style.container, border = style.border)
                .padding(style.padding),
        ),
        verticalArrangement = Arrangement.spacedBy(style.sectionGap),
        content = content,
    )
}

/**
 * Shows a group of a [Queue] under a header that shows and hides its items, with the number of items beside its
 * title.
 *
 * @param title the title of the section, such as "Queued messages".
 * @param count the number of items, formatted in the language of the theme.
 * @param modifier the modifier of the section.
 * @param initiallyExpanded whether the items are shown at first.
 * @param style the look of the section.
 * @param content the items of the section, usually [QueueItem]s.
 * @since 1.0.0
 */
@Composable
public fun QueueSection(
    title: String,
    count: Int,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = true,
    style: QueueStyle = queueStyle(),
    content: @Composable ColumnScope.() -> Unit,
) {
    var isExpanded by remember { mutableStateOf(initiallyExpanded) }
    var hasFocus by remember { mutableStateOf(false) }
    val isKeyboard = LocalInputModality.current?.isKeyboard != false
    val ring = style.focusRing.takeIf { hasFocus && isKeyboard }
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val collapsed = style.collapsedIcon
    Collapsible(
        expanded = isExpanded,
        onExpandedChange = { expanded -> isExpanded = expanded },
        modifier = modifier.fillMaxWidth(),
        style = style.collapsible,
    ) {
        CollapsibleTrigger(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = style.headerHeight.scaledWithText())
                .surface(shape = style.itemShape, color = Color.Transparent, ring = ring)
                .onFocusChanged { focus -> hasFocus = focus.hasFocus },
            contentPadding = PaddingValues(horizontal = style.itemPadding),
            indicator = {},
        ) {
            val icon = style.expandedIcon.takeIf { isExpanded } ?: collapsed
            Row(
                horizontalArrangement = Arrangement.spacedBy(style.headerGap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Mark(icon = icon, color = style.iconColor, style = style, isMirrored = isRtl && !isExpanded)
                Text(text = title, style = style.headerStyle, color = style.headerColor)
                Badge(style = style.count) { Text(Theme.current.formats.number(count.toLong())) }
            }
        }
        AnimatedVisibility(visible = isExpanded, enter = style.collapsible.enter, exit = style.collapsible.exit) {
            Column(verticalArrangement = Arrangement.spacedBy(style.itemGap), content = content)
        }
    }
}

/**
 * Shows one entry of a [QueueSection]: a mark of its state, its text, an optional description and attachments, and
 * actions that appear while the pointer is on the item or the focus is in it.
 *
 * The actions stay reachable with the keyboard: they appear as soon as one of them takes the focus.
 *
 * @param text the text of the item.
 * @param modifier the modifier of the item.
 * @param state the state of the item, which decides its mark and is said to a screen reader.
 * @param description a second line below the text, or `null` for none.
 * @param style the look and the texts of the item.
 * @param attachments the attachments of the item below its texts, such as small attachment chips, or `null` for none.
 * @param actions the actions of the item, usually [QueueItemAction]s.
 * @since 1.0.0
 */
@Composable
public fun QueueItem(
    text: String,
    modifier: Modifier = Modifier,
    state: QueueItemState = QueueItemState.Pending,
    description: String? = null,
    style: QueueStyle = queueStyle(),
    attachments: (@Composable RowScope.() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val source = remember { MutableInteractionSource() }
    val isHovered by source.collectIsHoveredAsState()
    var hasFocus by remember { mutableStateOf(false) }
    val touch = rememberTouchReveal()
    val isShown = isHovered || hasFocus || touch.isRevealed
    val isDone = state == QueueItemState.Done
    val spoken = labelOf(state = state, style = style)
    val textStyle = style.textStyle.copy(textDecoration = style.doneDecoration).takeIf { isDone } ?: style.textStyle
    Row(
        modifier = modifier.then(
            Modifier
                .fillMaxWidth()
                .surface(shape = style.itemShape, color = style.itemHover.takeIf { isHovered } ?: Color.Transparent)
                .hoverable(interactionSource = source)
                .then(touch.area)
                .onFocusChanged { focus -> hasFocus = focus.hasFocus }
                .padding(style.itemPadding),
        ),
        horizontalArrangement = Arrangement.spacedBy(style.itemGap),
        verticalAlignment = Alignment.Top,
    ) {
        Mark(icon = iconOf(state = state, style = style), color = colorOf(state = state, style = style), style = style)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(style.headerGap)) {
            Text(
                text = text,
                modifier = Modifier.semantics { stateDescription = spoken },
                style = textStyle,
                color = style.doneColor.takeIf { isDone } ?: style.textColor,
            )
            description?.let { line ->
                Text(text = line, style = style.descriptionStyle, color = style.descriptionColor)
            }
            attachments?.let { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(style.headerGap), content = row)
            }
        }
        Row(
            modifier = touch.guard().graphicsLayer { alpha = 1f.takeIf { isShown } ?: 0f },
            horizontalArrangement = Arrangement.spacedBy(style.headerGap),
            verticalAlignment = Alignment.CenterVertically,
            content = actions,
        )
    }
}

/**
 * An icon button for an action on a [QueueItem], such as removing it or sending it at once.
 *
 * @param onClick called when the action is pressed.
 * @param icon the icon of the action.
 * @param label the text that names the action to a screen reader.
 * @param modifier the modifier of the button.
 * @param style the look of the button.
 * @since 1.0.0
 */
@Composable
public fun QueueItemAction(
    onClick: () -> Unit,
    icon: IconGraphic,
    label: String,
    modifier: Modifier = Modifier,
    style: QueueStyle = queueStyle(),
) {
    Button(
        onClick = onClick,
        modifier = modifier.semantics { contentDescription = label },
        variant = ButtonVariant.Ghost,
        size = ButtonSize.IconXs,
        style = style.action,
    ) {
        Icon(icon = icon, placement = IconPlacement.Inline)
    }
}

@Composable
private fun Mark(icon: IconGraphic, color: Color, style: QueueStyle, isMirrored: Boolean = false) {
    CompositionLocalProvider(LocalContentColor provides color) {
        Icon(
            icon = icon,
            contentDescription = null,
            modifier = Modifier.graphicsLayer { scaleX = MIRRORED.takeIf { isMirrored } ?: 1f },
            style = IconStyle(size = style.iconSize),
        )
    }
}

private fun iconOf(state: QueueItemState, style: QueueStyle): IconGraphic = when (state) {
    QueueItemState.Pending -> style.pendingIcon
    QueueItemState.Active -> style.activeIcon
    QueueItemState.Done -> style.doneIcon
}

private fun colorOf(state: QueueItemState, style: QueueStyle): Color = when (state) {
    QueueItemState.Pending -> style.pendingColor
    QueueItemState.Active -> style.activeColor
    QueueItemState.Done -> style.doneIconColor
}

private fun labelOf(state: QueueItemState, style: QueueStyle): String = when (state) {
    QueueItemState.Pending -> style.pendingLabel
    QueueItemState.Active -> style.activeLabel
    QueueItemState.Done -> style.doneLabel
}

internal fun defaultQueueStyle(theme: Theme): QueueStyle {
    val colors = theme.colors
    val scale = theme.typography.scale
    val components = theme.components
    return QueueStyle(
        container = colors.surface.raised,
        border = Border(width = theme.borders.thin, color = colors.stroke.default),
        shape = theme.radii.shape(theme.radii.lg),
        padding = theme.sizes.sm.gap,
        sectionGap = theme.sizes.sm.gap,
        collapsible = components.resolve(CollapsibleStyleKey, theme).resolve(theme),
        headerHeight = theme.sizes.sm.height,
        headerGap = theme.sizes.xs.gap,
        headerStyle = theme.conversationText(size = scale.sm, weight = FontWeight.Medium),
        headerColor = colors.content.strong,
        expandedIcon = Lucide.ChevronDown,
        collapsedIcon = Lucide.ChevronRight,
        iconSize = theme.sizes.sm.icon,
        iconColor = colors.content.subtle,
        count = components.resolve(BadgeStyleKey, theme).resolve(theme, BadgeVariant.Secondary),
        focusRing = Border(width = theme.borders.thick, color = colors.stroke.focus),
        itemShape = theme.radii.shape(theme.radii.md),
        itemPadding = theme.sizes.sm.padding,
        itemGap = theme.sizes.sm.gap,
        itemHover = colors.fill.hover,
        textStyle = theme.conversationText(size = scale.sm),
        textColor = colors.content.strong,
        doneColor = colors.content.subtle,
        doneDecoration = TextDecoration.LineThrough,
        descriptionStyle = theme.conversationText(size = scale.xs),
        descriptionColor = colors.content.subtle,
        pendingIcon = Lucide.Circle,
        activeIcon = Lucide.CircleDot,
        doneIcon = Lucide.CircleCheck,
        pendingColor = colors.content.subtle,
        activeColor = colors.accent.solid,
        doneIconColor = colors.status.success.solid,
        action = components.resolve(ButtonStyleKey, theme).resolve(theme, ButtonVariant.Ghost, ButtonSize.IconXs),
        pendingLabel = AiTexts.queue.pending.text(theme.formats),
        activeLabel = AiTexts.queue.active.text(theme.formats),
        doneLabel = AiTexts.queue.done.text(theme.formats),
    )
}
