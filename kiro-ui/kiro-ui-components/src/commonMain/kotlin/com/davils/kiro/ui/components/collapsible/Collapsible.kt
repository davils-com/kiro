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

package com.davils.kiro.ui.components.collapsible

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.semantics
import com.davils.kiro.ui.components.primitive.colorTransition
import com.davils.kiro.ui.components.primitive.interaction.animateColor
import com.davils.kiro.ui.components.primitive.interaction.focusOutline
import com.davils.kiro.ui.components.primitive.motion.turnBy
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.state.pressableCursor
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconStyle

/**
 * A region that shows or hides its content when its trigger is clicked.
 *
 * Place a [CollapsibleTrigger] and a [CollapsibleContent] in [content]; the content is shown while [expanded] is
 * `true` and enters and exits with the transitions of [style].
 *
 * @param expanded whether the content is shown.
 * @param onExpandedChange called with the new value when the trigger asks to show or hide the content.
 * @param modifier the modifier of the column that holds the trigger and the content.
 * @param enabled whether the trigger reacts to clicks.
 * @param style the style of the collapsible, by default the style of the theme.
 * @param content the trigger and the content of the collapsible.
 * @since 1.0.0
 */
@Composable
public fun Collapsible(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: CollapsibleStyle = collapsibleStyle(),
    content: @Composable CollapsibleScope.() -> Unit,
) {
    val scope = CollapsibleScopeImpl(
        isExpanded = expanded,
        isEnabled = enabled,
        style = style,
        onExpandedChange = onExpandedChange,
    )
    Column(modifier = modifier) { scope.content() }
}

/**
 * The row of a [Collapsible] that shows or hides its content when it is clicked, announced as a button that can be
 * expanded or collapsed.
 *
 * The row is at least as high as the style asks for. A padding of the [modifier] lies outside the row; use
 * [contentPadding] for a larger area to click.
 *
 * @param modifier the modifier of the row.
 * @param contentPadding the padding between the edges of the area to click and the content.
 * @param indicator what shows the state after the content, by default the [CollapsibleChevron]; leave it empty when the
 * content shows the state itself.
 * @param content the content of the row, such as a label and an icon.
 * @since 1.0.0
 */
@Composable
public fun CollapsibleScope.CollapsibleTrigger(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    indicator: @Composable () -> Unit = { CollapsibleChevron() },
    content: @Composable RowScope.() -> Unit,
) {
    val scope = this as CollapsibleScopeImpl
    val toggled = {
        scope.toggle()
        true
    }
    val states = Modifier.semantics {
        if (scope.isExpanded) collapse(action = toggled)
        if (!scope.isExpanded) expand(action = toggled)
    }
    val source = remember { MutableInteractionSource() }
    val isHovered by source.collectIsHoveredAsState()
    val style = scope.style
    val hover by animateColor(
        targetValue = style.triggerHoverColor.takeIf { isHovered && scope.isEnabled } ?: Color.Transparent,
        animationSpec = theme.colorTransition(),
    )
    val click = Modifier.clickable(
        interactionSource = source,
        indication = null,
        enabled = scope.isEnabled,
        role = Role.Button,
        onClick = scope::toggle,
    )
    Row(
        modifier = modifier.then(
            Modifier
                .then(states)
                .drawBehind { drawHover(color = hover, style = style) }
                .focusOutline(source = source, shape = style.triggerShape)
                .pressableCursor(enabled = scope.isEnabled)
                .focusAnchor()
                .then(click)
                .heightIn(min = scope.style.triggerMinHeight.scaledWithText())
                .padding(contentPadding),
        ),
        horizontalArrangement = Arrangement.spacedBy(scope.style.triggerGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        content()
        indicator()
    }
}

private fun DrawScope.drawHover(color: Color, style: CollapsibleStyle) {
    val outset = style.triggerOutset.toPx()
    val area = Size(width = size.width + outset * 2, height = size.height)
    val outline = style.triggerShape.createOutline(size = area, layoutDirection = layoutDirection, density = this)
    translate(left = -outset) { drawOutline(outline = outline, color = color) }
}

/**
 * The chevron of a [CollapsibleTrigger], which turns while the content is shown. It is decoration: the trigger itself
 * tells assistive technology whether it is expanded.
 *
 * @param modifier the modifier of the chevron.
 * @since 1.0.0
 */
@Composable
public fun CollapsibleScope.CollapsibleChevron(modifier: Modifier = Modifier) {
    val style = (this as CollapsibleScopeImpl).style
    val turn = animateFloatAsState(
        targetValue = style.chevronTurn.takeIf { isExpanded } ?: 0f,
        animationSpec = style.chevronAnimation,
    )
    Icon(
        icon = style.chevron,
        contentDescription = null,
        modifier = modifier.turnBy(turn),
        style = IconStyle(size = style.chevronSize, color = style.chevronColor),
    )
}

/**
 * The content of a [Collapsible], shown while the collapsible is expanded with the transitions of its style.
 *
 * @param modifier the modifier of the content.
 * @param content the content.
 * @since 1.0.0
 */
@Composable
public fun CollapsibleScope.CollapsibleContent(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scope = this as CollapsibleScopeImpl
    AnimatedVisibility(
        visible = scope.isExpanded,
        modifier = modifier,
        enter = scope.style.enter,
        exit = scope.style.exit,
    ) {
        Column(content = content)
    }
}
