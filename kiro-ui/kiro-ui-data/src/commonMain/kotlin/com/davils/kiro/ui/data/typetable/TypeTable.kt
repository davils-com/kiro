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

package com.davils.kiro.ui.data.typetable

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.primitive.interaction.animateColor
import com.davils.kiro.ui.components.primitive.interaction.focusOutline
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.motion.fadeTransition
import com.davils.kiro.ui.core.motion.sizeTransition
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.state.pressableCursor
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.data.texts.DataTexts
import com.davils.kiro.ui.data.toggled
import com.davils.kiro.ui.icons.lucide.ChevronDown
import com.davils.kiro.ui.icons.lucide.Lucide

private const val NAME_FRACTION: Float = 0.4f
private const val HALF_TURN: Float = 180f
private const val LABEL_STEPS: Float = 24f

private val metricsBySize: Map<TypeTableSize, (Theme) -> TypeTableMetrics> = mapOf(
    TypeTableSize.Default to { theme ->
        TypeTableMetrics(control = theme.sizes.lg, text = theme.typography.scale.sm, padding = 4f)
    },
    TypeTableSize.Compact to { theme ->
        TypeTableMetrics(control = theme.sizes.sm, text = theme.typography.scale.xs, padding = 3f)
    },
)

/**
 * A reference table of an API: one row for each property, parameter or function with its name and its type, which
 * opens to its description, its whole type, its default, its parameters and what it returns.
 *
 * Any number of rows can be open at once. A row is a button: a click, Enter or the space bar opens and closes it, and
 * it says whether it is open.
 *
 * @param entries the rows of the table; the name of an entry identifies its row.
 * @param expanded the names of the entries whose rows are open.
 * @param onExpandedChange called with the names of the open rows when a row is opened or closed.
 * @param modifier the modifier of the table.
 * @param size the size of the rows and of the text.
 * @param style the look, the motion and the texts of the table.
 * @param indicator the mark at the end of a row that shows whether it is open, by default a chevron that turns.
 * @param details what an open row shows below it, by default the description and the facts of its entry.
 * @since 1.0.0
 */
@Composable
public fun TypeTable(
    entries: List<TypeEntry>,
    expanded: Set<String>,
    onExpandedChange: (Set<String>) -> Unit,
    modifier: Modifier = Modifier,
    size: TypeTableSize = TypeTableSize.Default,
    style: TypeTableStyle = typeTableStyle(size),
    indicator: @Composable (isExpanded: Boolean) -> Unit = { isExpanded ->
        TypeIndicator(isExpanded = isExpanded, style = style)
    },
    details: @Composable (entry: TypeEntry) -> Unit = { entry -> TypeDetails(entry = entry, style = style) },
) {
    val frame = Modifier
        .surface(shape = style.shape, color = style.container, border = style.border)
        .padding(style.border.width)
        .clip(style.shape)
    Column(modifier = modifier.then(frame)) {
        Columns(style = style, modifier = Modifier.background(style.headContainer)) {
            Heading(text = style.nameHeader, fraction = style.nameFraction, style = style)
            Heading(text = style.typeHeader, fraction = 1f - style.nameFraction, style = style)
            Box(modifier = Modifier.size(style.indicatorSize.scaledWithText()))
        }
        entries.forEach { entry ->
            val isExpanded = entry.name in expanded
            Divider(style = style)
            TypeRow(
                entry = entry,
                isExpanded = isExpanded,
                style = style,
                indicator = indicator,
                onToggle = { onExpandedChange(toggled(names = expanded, name = entry.name)) },
            )
            AnimatedVisibility(visible = isExpanded, enter = style.enter, exit = style.exit) { details(entry) }
        }
    }
}

@Composable
private fun Columns(style: TypeTableStyle, modifier: Modifier, content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = modifier.then(
            Modifier
                .fillMaxWidth()
                .heightIn(min = style.rowHeight.scaledWithText())
                .padding(horizontal = style.rowPadding),
        ),
        horizontalArrangement = Arrangement.spacedBy(style.columnGap),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
private fun RowScope.Heading(text: String, fraction: Float, style: TypeTableStyle) {
    Text(
        text = text,
        modifier = Modifier.weight(fraction).semantics { heading() },
        style = style.headStyle,
        color = style.headColor,
    )
}

@Composable
private fun Divider(style: TypeTableStyle) {
    if (style.divider.width > Dp.Hairline) {
        Box(modifier = Modifier.fillMaxWidth().height(style.divider.width).background(style.divider.color))
    }
}

@Composable
private fun TypeRow(
    entry: TypeEntry,
    isExpanded: Boolean,
    style: TypeTableStyle,
    indicator: @Composable (isExpanded: Boolean) -> Unit,
    onToggle: () -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val isHovered by source.collectIsHoveredAsState()
    val color = animateColor(
        targetValue = style.hoverColor.takeIf { isHovered } ?: Color.Transparent,
        animationSpec = style.colorAnimation,
    )
    val toggle = {
        onToggle()
        true
    }
    val states = Modifier.semantics {
        if (isExpanded) collapse(action = toggle)
        if (!isExpanded) expand(action = toggle)
    }
    val row = Modifier
        .drawBehind { drawRect(color = color.value) }
        .focusOutline(source = source, shape = style.focusShape)
        .pressableCursor()
        .then(states)
        .focusAnchor()
        .clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onToggle)
    Columns(style = style, modifier = row) {
        Row(modifier = Modifier.weight(style.nameFraction)) {
            Text(
                text = entry.name,
                modifier = Modifier.weight(weight = 1f, fill = false),
                style = style.nameStyle,
                color = style.nameColor,
            )
            if (entry.isRequired) {
                Text(
                    text = style.requiredMark,
                    modifier = Modifier.semantics { contentDescription = style.requiredLabel },
                    style = style.nameStyle,
                    color = style.requiredColor,
                )
            }
        }
        Text(
            text = entry.type,
            modifier = Modifier.weight(1f - style.nameFraction),
            style = style.typeStyle,
            color = style.typeColor,
        )
        indicator(isExpanded)
    }
}

internal fun defaultTypeTableStyle(theme: Theme, size: TypeTableSize): TypeTableStyle {
    val resolve = requireNotNull(metricsBySize[size]) { "No default style for the type table size $size." }
    val metrics = resolve(theme)
    val colors = theme.colors
    val mono = theme.textStyleOf(size = metrics.text, family = theme.typography.families.mono)
    val hairline = Border(width = theme.borders.thin, color = colors.stroke.default)
    val isStill = theme.motion.isReduced
    return TypeTableStyle(
        shape = theme.radii.shape(theme.radii.lg),
        container = Color.Transparent,
        border = hairline,
        divider = hairline,
        headStyle = theme.textStyleOf(size = metrics.text, weight = FontWeight.Medium),
        headColor = colors.content.subtle,
        headContainer = colors.fill.soft,
        nameHeader = DataTexts.typeTable.name.text(theme.formats),
        typeHeader = DataTexts.typeTable.type.text(theme.formats),
        rowHeight = metrics.control.height,
        rowPadding = theme.spacing(steps = metrics.padding),
        columnGap = theme.spacing(steps = metrics.padding),
        nameFraction = NAME_FRACTION,
        nameStyle = mono.copy(fontWeight = FontWeight.Medium),
        nameColor = colors.content.strong,
        typeStyle = mono,
        typeColor = colors.content.subtle,
        requiredMark = DataTexts.typeTable.requiredMark.text(theme.formats),
        requiredColor = colors.status.critical.content,
        requiredLabel = DataTexts.typeTable.required.text(theme.formats),
        hoverColor = colors.fill.hover,
        colorAnimation = theme.fadeTransition(),
        focusShape = RectangleShape,
        indicatorIcon = Lucide.ChevronDown,
        indicatorSize = metrics.control.icon,
        indicatorColor = colors.content.subtle,
        indicatorTurn = HALF_TURN,
        indicatorAnimation = theme.fadeTransition(),
        detailsPadding = theme.spacing(steps = metrics.padding),
        detailsGap = theme.spacing(steps = metrics.padding - 1f),
        detailsContainer = Color.Transparent,
        descriptionStyle = theme.textStyleOf(size = metrics.text),
        descriptionColor = colors.content.default,
        labelStyle = theme.textStyleOf(size = metrics.text),
        labelColor = colors.content.subtle,
        labelWidth = theme.spacing(steps = LABEL_STEPS),
        labelFraction = NAME_FRACTION,
        valueStyle = mono,
        valueColor = colors.content.strong,
        typeLabel = DataTexts.typeTable.type.text(theme.formats),
        defaultLabel = DataTexts.typeTable.defaultValue.text(theme.formats),
        parametersLabel = DataTexts.typeTable.parameters.text(theme.formats),
        returnsLabel = DataTexts.typeTable.returns.text(theme.formats),
        enter = EnterTransition.None.takeIf { isStill } ?: enterOf(theme),
        exit = ExitTransition.None.takeIf { isStill } ?: exitOf(theme),
    )
}

private fun enterOf(theme: Theme): EnterTransition =
    expandVertically(animationSpec = theme.sizeTransition()) + fadeIn(animationSpec = theme.fadeTransition())

private fun exitOf(theme: Theme): ExitTransition =
    shrinkVertically(animationSpec = theme.sizeTransition()) + fadeOut(animationSpec = theme.fadeTransition())
