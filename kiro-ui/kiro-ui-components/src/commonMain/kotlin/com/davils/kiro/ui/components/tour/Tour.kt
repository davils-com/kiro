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

package com.davils.kiro.ui.components.tour

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.roundToIntRect
import androidx.compose.ui.unit.toSize
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyleKey
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.primitive.interaction.isChord
import com.davils.kiro.ui.components.primitive.overlay.panel
import com.davils.kiro.ui.components.primitive.overlay.popoverPanel
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.announced
import com.davils.kiro.ui.core.accessibility.pane
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.content.LocalTextStyle
import com.davils.kiro.ui.core.focus.focusScope
import com.davils.kiro.ui.core.focus.initialFocus
import com.davils.kiro.ui.core.focus.rememberFocusScopeState
import com.davils.kiro.ui.core.motion.sizeTransition
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.X

private const val CUTOUT_STEPS: Float = 1.5f
private const val PADDING_STEPS: Float = 4f
private const val WIDTH_STEPS: Float = 80f
private const val OFFSET_STEPS: Float = 3f
private const val GAP_STEPS: Float = 2f

/**
 * A tour through the page in [content]: step by step it dims the page except for a cut-out around one target and
 * shows a panel beside it with a title, a description, the progress and buttons that go back, go on and close.
 *
 * Mark the targets in [content] with [tourTarget] and start the tour with [TourState.start]. While the tour runs the
 * page cannot be used: the panel is a dialog that takes the focus, the arrow keys to the left and to the right change
 * the step and the Escape key closes the tour, after which the focus is back where it was. A step whose target is not
 * on screen shows its panel in the center, over a page that is dimmed as a whole. The tour covers its own bounds
 * only, so wrap everything a step may point at.
 *
 * @param state the steps of the tour, whether it runs and which step it shows.
 * @param modifier the modifier of the box around the page.
 * @param style the look, the motion and the texts of the tour.
 * @param panel the content of the panel for a step, by default a [TourStepContent].
 * @param content the page the tour leads through.
 * @since 1.0.0
 */
@Composable
public fun Tour(
    state: TourState,
    modifier: Modifier = Modifier,
    style: TourStyle = tourStyle(),
    panel: @Composable ColumnScope.(step: TourStep) -> Unit = { step ->
        TourStepContent(step = step, state = state, style = style)
    },
    content: @Composable BoxScope.() -> Unit,
) {
    val page = rememberFocusScopeState()
    val wasOpen = remember { mutableStateOf(false) }
    val step = state.current
    val isOpen = step != null
    LaunchedEffect(isOpen) {
        val isClosed = wasOpen.value && !isOpen
        wasOpen.value = isOpen
        if (isClosed) {
            val _ = page.requestFocus()
        }
    }
    val placed = Modifier.onGloballyPositioned { coordinates ->
        state.area = Rect(offset = coordinates.positionInRoot(), size = coordinates.size.toSize())
    }
    Box(modifier = modifier.then(placed)) {
        Box(
            modifier = Modifier.focusScope(state = page, isEnabled = !isOpen),
            propagateMinConstraints = true,
            content = content,
        )
        step?.let { shown -> TourLayer(step = shown, state = state, style = style, panel = panel) }
    }
}

/**
 * The content of the panel of a [Tour] for one step: its title and its description beside a button that closes the
 * tour, and below them the progress and the buttons that show the step before and the next one.
 *
 * @param step the step the panel describes.
 * @param state the state of the tour the buttons change.
 * @param modifier the modifier of the column.
 * @param style the style that gives the look and the texts.
 * @since 1.0.0
 */
@Composable
public fun TourStepContent(
    step: TourStep,
    state: TourState,
    modifier: Modifier = Modifier,
    style: TourStyle = tourStyle(),
) {
    val progress = style.progress(state.index + 1, state.steps.size)
    val isLast = state.index == state.steps.lastIndex
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(style.gap)) {
        Row(horizontalArrangement = Arrangement.spacedBy(style.headerGap)) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(style.headerGap)) {
                Text(text = step.title, modifier = Modifier.semantics { heading() }, style = style.titleStyle)
                Text(text = step.description, style = style.descriptionStyle, color = style.descriptionColor)
            }
            Button(
                onClick = state::close,
                modifier = Modifier.semantics { contentDescription = style.closeLabel },
                style = style.close,
            ) { Icon(icon = style.closeIcon, placement = IconPlacement.Inline) }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(style.footerGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = progress,
                modifier = Modifier.weight(1f).announced(text = progress),
                style = style.progressStyle,
                color = style.progressColor,
            )
            Button(onClick = state::back, enabled = state.index > 0, style = style.back) {
                Text(text = style.backLabel)
            }
            Button(onClick = state::next, modifier = Modifier.initialFocus(), style = style.next) {
                Text(text = style.finishLabel.takeIf { isLast } ?: style.nextLabel)
            }
        }
    }
}

@Composable
private fun BoxScope.TourLayer(
    step: TourStep,
    state: TourState,
    style: TourStyle,
    panel: @Composable ColumnScope.(step: TourStep) -> Unit,
) {
    val padding = with(LocalDensity.current) { style.cutoutPadding.toPx() }
    val target = state.cutout(step.key)?.inflate(padding)
    val hole = animatedCutout(target = target, animation = style.cutoutAnimation)
    Box(
        modifier = Modifier
            .matchParentSize()
            .pointerInput(Unit) { detectTapGestures {} }
            .tourScrim(hole = hole, style = style),
    )
    Layout(
        content = { StepPanel(step = step, state = state, style = style, panel = panel) },
        modifier = Modifier.matchParentSize(),
    ) { measurables, constraints ->
        val margin = style.margin.roundToPx()
        val area = IntSize(width = constraints.maxWidth, height = constraints.maxHeight)
        val widest = maxOf(a = area.width - margin * 2, b = 0)
        val placeable = measurables.first().measure(Constraints(maxWidth = widest))
        val placer = PanelPlacer(step = step, offset = style.offset.roundToPx(), margin = margin)
        val position = placer.position(
            anchor = target?.roundToIntRect(),
            area = area,
            size = IntSize(width = placeable.width, height = placeable.height),
            direction = layoutDirection,
        )
        layout(width = area.width, height = area.height) { placeable.place(position) }
    }
}

@Composable
private fun StepPanel(
    step: TourStep,
    state: TourState,
    style: TourStyle,
    panel: @Composable ColumnScope.(step: TourStep) -> Unit,
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val keys = Modifier.onKeyEvent { event ->
        event.type == KeyEventType.KeyDown && !event.isChord && state.pressed(key = event.key, isRtl = isRtl)
    }
    CompositionLocalProvider(LocalContentColor provides style.panel.content, LocalTextStyle provides style.textStyle) {
        Column(
            modifier = Modifier
                .width(style.width.scaledWithText())
                .pane(title = step.title, description = step.description, isModal = true)
                .panel(style.panel)
                .then(keys)
                .focusScope(state = rememberFocusScopeState(), isEntered = true),
            verticalArrangement = Arrangement.spacedBy(style.gap),
        ) { key(step.key) { panel(step) } }
    }
}

private fun TourState.pressed(key: Key, isRtl: Boolean): Boolean {
    val forward = Key.DirectionLeft.takeIf { isRtl } ?: Key.DirectionRight
    val backward = Key.DirectionRight.takeIf { isRtl } ?: Key.DirectionLeft
    val actions = mapOf(forward to ::next, backward to ::back, Key.Escape to ::close)
    val action = actions[key] ?: return false
    action()
    return true
}

internal fun defaultTourStyle(theme: Theme): TourStyle {
    val colors = theme.colors
    val typography = theme.typography
    val buttons = theme.components.resolve(ButtonStyleKey, theme)
    val texts = ComponentTexts.tour
    val body = theme.textStyleOf(size = typography.scale.sm)
    val panel = theme.popoverPanel(padding = theme.spacing(PADDING_STEPS), radius = theme.radii.xl)
    return TourStyle(
        scrim = colors.scrim.copy(alpha = colors.scrimAlpha),
        cutoutPadding = theme.spacing(CUTOUT_STEPS),
        cutoutRadius = theme.radii.md,
        cutoutBorder = Border(width = theme.borders.thick, color = colors.accent.solid),
        cutoutAnimation = theme.sizeTransition(),
        panel = panel.copy(shadow = theme.shadows.lg),
        width = theme.spacing(WIDTH_STEPS),
        offset = theme.spacing(OFFSET_STEPS),
        margin = theme.spacing(PADDING_STEPS),
        gap = theme.spacing(PADDING_STEPS),
        textStyle = body,
        headerGap = theme.spacing(GAP_STEPS),
        titleStyle = theme.textStyleOf(
            size = typography.scale.base,
            weight = FontWeight.Medium,
            family = typography.families.heading,
        ),
        descriptionStyle = body,
        descriptionColor = colors.content.subtle,
        progressStyle = body,
        progressColor = colors.content.subtle,
        footerGap = theme.spacing(GAP_STEPS),
        back = buttons.resolve(theme, ButtonVariant.Outline, ButtonSize.Sm),
        next = buttons.resolve(theme, ButtonVariant.Default, ButtonSize.Sm),
        close = buttons.resolve(theme, ButtonVariant.Ghost, ButtonSize.IconSm),
        closeIcon = Lucide.X,
        backLabel = texts.back.text(theme.formats),
        nextLabel = texts.next.text(theme.formats),
        finishLabel = texts.finish.text(theme.formats),
        closeLabel = texts.close.text(theme.formats),
        progress = TourText(theme.formats)::progress,
    )
}
