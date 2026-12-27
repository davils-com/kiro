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

package com.davils.kiro.ui.components.minicalendar

import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyleKey
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.calendar.formatterOf
import com.davils.kiro.ui.components.calendar.rememberCurrentDay
import com.davils.kiro.ui.components.calendar.today
import com.davils.kiro.ui.components.field.fieldControl
import com.davils.kiro.ui.components.primitive.colorTransition
import com.davils.kiro.ui.components.primitive.controlColors
import com.davils.kiro.ui.components.primitive.interaction.animate
import com.davils.kiro.ui.components.primitive.interaction.collectInteractionState
import com.davils.kiro.ui.components.primitive.interaction.isChord
import com.davils.kiro.ui.components.primitive.interaction.rememberFocusGate
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.primitive.textfield.disabledAlphaOf
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.disabledAlpha
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.core.state.pressableCursor
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.lucide.ChevronLeft
import com.davils.kiro.ui.icons.lucide.ChevronRight
import com.davils.kiro.ui.icons.lucide.Lucide
import kotlinx.datetime.LocalDate

private const val GAP_STEPS: Float = 1f
private const val DAY_HEIGHT_STEPS: Float = 13f
private const val LABEL_GAP_STEPS: Float = 0.5f
private const val SEPARATOR: String = ", "

/**
 * One line of days that follow each other, of which one is chosen, with buttons to the days before and after.
 *
 * Use it where a day close to today is picked, such as for a delivery or an appointment; a calendar shows a whole
 * month. Every day is a toggle button with its weekday and its number, named by its full date: a press selects it, and
 * a press on the selected day clears the selection. The days take the focus once. The arrow keys left and right move by
 * a day and turn the page at the ends of the line, Home and End go to its first and last day. Days before [min] and
 * after [max] cannot be chosen, and the buttons rest where no further day can be.
 *
 * @param selected the selected day, or `null` for none.
 * @param onSelectedChange called with the day that was pressed, or with `null` when the selected day was pressed.
 * @param modifier the modifier of the calendar.
 * @param state the state that holds the shown days; by default five days from the selected day, or from today.
 * @param min the first day that can be chosen, or `null` for no limit.
 * @param max the last day that can be chosen, or `null` for no limit.
 * @param enabled whether a day can be chosen.
 * @param style the look, the texts and the date format of the calendar.
 * @since 1.0.0
 */
@Composable
public fun MiniCalendar(
    selected: LocalDate?,
    onSelectedChange: (LocalDate?) -> Unit,
    modifier: Modifier = Modifier,
    state: MiniCalendarState = rememberMiniCalendarState(initialStart = selected ?: today()),
    min: LocalDate? = null,
    max: LocalDate? = null,
    enabled: Boolean = true,
    style: MiniCalendarStyle = miniCalendarStyle(),
) {
    val today = rememberCurrentDay()
    val window = MiniCalendarWindow(start = state.start, days = state.days, min = min, max = max)
    val isReversed = LocalLayoutDirection.current == LayoutDirection.Rtl
    var focused by remember { mutableStateOf<LocalDate?>(null) }
    var requested by remember { mutableStateOf<LocalDate?>(null) }
    val tabbable = window.tabbable(candidates = listOf(focused, selected, today))
    val move = { date: LocalDate, key: Key ->
        val target = window.target(key = key, date = date, isReversed = isReversed)
        target?.let { day ->
            state.show(day)
            focused = day
            requested = day
        }
        target != null
    }
    Row(
        modifier = modifier.fieldControl(value = selected?.let(style.formatter::date)),
        horizontalArrangement = Arrangement.spacedBy(style.gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NavButton(
            icon = style.nextIcon.takeIf { isReversed } ?: style.previousIcon,
            label = style.previousLabel,
            isEnabled = enabled && window.isBefore,
            style = style,
            onClick = state::showPrevious,
        )
        window.dates.forEach { date ->
            val cell = MiniCalendarCell(
                date = date,
                isSelected = date == selected,
                isToday = date == today,
                isEnabled = enabled && window.isEnabled(date),
                isTabbable = enabled && date == tabbable,
                isFocusRequested = date == requested,
            )
            key(date) {
                Day(
                    cell = cell,
                    style = style,
                    onToggle = { onSelectedChange(date.takeUnless { cell.isSelected }) },
                    onFocused = {
                        focused = date
                        requested = null
                    },
                    onKey = { pressed -> move(date, pressed) },
                )
            }
        }
        NavButton(
            icon = style.previousIcon.takeIf { isReversed } ?: style.nextIcon,
            label = style.nextLabel,
            isEnabled = enabled && window.isAfter,
            style = style,
            onClick = state::showNext,
        )
    }
}

@Composable
private fun NavButton(
    icon: IconGraphic,
    label: String,
    isEnabled: Boolean,
    style: MiniCalendarStyle,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = Modifier.semantics { contentDescription = label },
        variant = ButtonVariant.Ghost,
        size = ButtonSize.IconSm,
        enabled = isEnabled,
        style = style.navButton,
    ) {
        Icon(icon = icon, placement = IconPlacement.Inline)
    }
}

@Composable
private fun Day(
    cell: MiniCalendarCell,
    style: MiniCalendarStyle,
    onToggle: () -> Unit,
    onFocused: () -> Unit,
    onKey: (Key) -> Boolean,
) {
    val source = remember { MutableInteractionSource() }
    val requester = remember { FocusRequester() }
    val gate = rememberFocusGate()
    val toggle = gate.first(onToggle)
    LaunchedEffect(cell.isFocusRequested) { if (cell.isFocusRequested) requester.requestFocus() }
    val state = source.collectInteractionState(isDisabled = !cell.isEnabled)
    val palette = style.selected.takeIf { cell.isSelected } ?: style.day
    val colors = palette.animate(state = state, animation = style.colorAnimation)
    val names = listOfNotNull(style.formatter.day(cell.date), style.todayLabel.takeIf { cell.isToday })
    val edge = style.todayBorder.color.takeIf { cell.isToday && !state.isFocusVisible } ?: colors.border
    val face = Modifier.surface(
        shape = style.dayShape,
        color = colors.container,
        border = Border(width = style.todayBorder.width, color = edge),
        ring = Border(width = style.ringWidth, color = colors.ring),
    )
    val toggling = Modifier.toggleable(
        value = cell.isSelected,
        interactionSource = source,
        indication = null,
        enabled = cell.isEnabled,
        role = Role.Button,
        onValueChange = { toggle() },
    )
    val day = Modifier
        .width(style.dayWidth.scaledWithText())
        .heightIn(min = style.dayHeight.scaledWithText())
        .alpha(disabledAlphaOf(isDisabled = !cell.isEnabled, alpha = style.disabledAlpha))
        .then(face)
        .semantics { contentDescription = names.joinToString(separator = SEPARATOR) }
        .focusRequester(requester)
        .onFocusChanged { focus -> if (focus.isFocused) onFocused() }
        .onKeyEvent { event -> event.type == KeyEventType.KeyDown && !event.isChord && onKey(event.key) }
        .then(gate.item(cell.isTabbable))
        .hoverable(interactionSource = source, enabled = cell.isEnabled)
        .pressableCursor(enabled = cell.isEnabled)
        .focusAnchor()
        .then(toggling)
    Column(
        modifier = day,
        verticalArrangement = Arrangement.spacedBy(style.labelGap, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = style.formatter.weekday(cell.date.dayOfWeek),
            style = style.weekdayStyle,
            color = style.selectedWeekdayColor.takeIf { cell.isSelected } ?: style.weekdayColor,
        )
        Text(text = style.formatter.dayOfMonth(cell.date), style = style.numberStyle, color = colors.content)
    }
}

internal fun defaultMiniCalendarStyle(theme: Theme): MiniCalendarStyle {
    val colors = theme.colors
    val scale = theme.typography.scale
    val buttons = theme.components.resolve(ButtonStyleKey, theme)
    return MiniCalendarStyle(
        gap = theme.spacing(steps = GAP_STEPS),
        dayWidth = theme.sizes.lg.height,
        dayHeight = theme.spacing(steps = DAY_HEIGHT_STEPS),
        dayShape = theme.radii.shape(theme.radii.lg),
        labelGap = theme.spacing(steps = LABEL_GAP_STEPS),
        weekdayStyle = theme.textStyleOf(size = scale.xs),
        weekdayColor = colors.content.subtle,
        selectedWeekdayColor = colors.accent.onSolid,
        numberStyle = theme.textStyleOf(size = scale.sm, weight = FontWeight.Medium),
        day = theme.controlColors(
            container = StateValue(
                default = Color.Transparent,
                hovered = colors.fill.hover,
                pressed = colors.fill.pressed,
            ),
            content = StateValue(default = colors.content.strong),
        ),
        selected = theme.controlColors(
            container = StateValue(
                default = colors.accent.solid,
                hovered = colors.accent.hover,
                pressed = colors.accent.pressed,
            ),
            content = StateValue(default = colors.accent.onSolid),
        ),
        todayBorder = Border(width = theme.borders.thin, color = colors.stroke.strong),
        ringWidth = theme.focusRing.width,
        navButton = buttons.resolve(theme, ButtonVariant.Ghost, ButtonSize.IconSm),
        previousIcon = Lucide.ChevronLeft,
        nextIcon = Lucide.ChevronRight,
        colorAnimation = theme.colorTransition(),
        disabledAlpha = theme.disabledAlpha,
        formatter = formatterOf(theme.formats),
        previousLabel = ComponentTexts.miniCalendar.previous.text(theme.formats),
        nextLabel = ComponentTexts.miniCalendar.next.text(theme.formats),
        todayLabel = ComponentTexts.miniCalendar.today.text(theme.formats),
    )
}
