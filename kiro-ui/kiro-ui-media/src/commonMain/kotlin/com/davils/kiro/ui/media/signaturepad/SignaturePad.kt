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

package com.davils.kiro.ui.media.signaturepad

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.toSize
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.disabledAlpha
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.icons.lucide.Eraser
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Undo2
import com.davils.kiro.ui.media.texts.MediaTexts
import kotlin.math.roundToInt

private const val BASELINE: Float = 0.72f

/**
 * A pad to sign on: strokes drawn with a pointer or a finger, smoothed, on a line, with buttons that remove the last
 * stroke or the whole signature and an input that takes a typed name instead, because drawing is never the only way.
 *
 * The value belongs to the caller: the pad hands over a new [Signature] when a stroke ends, a stroke is removed or the
 * name changes. A typed name is shown on the line in the typed style. The pad says whether it holds a signature.
 *
 * @param value the signature.
 * @param onValueChange called with the signature the pad is asked to hold.
 * @param modifier the modifier of the pad and its controls.
 * @param enabled whether the pad takes strokes and its controls can be used.
 * @param style the look and the texts of the pad.
 * @param hint shown on an empty pad below the line, the hint text of the style by default.
 * @since 1.0.0
 */
@Composable
public fun SignaturePad(
    value: Signature,
    onValueChange: (Signature) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: SignaturePadStyle = signaturePadStyle(),
    hint: @Composable () -> Unit = { Text(text = style.hint, style = style.hintStyle, color = style.hintColor) },
) {
    val faded = Modifier.alpha(style.disabledAlpha.takeIf { !enabled } ?: 1f)
    Column(modifier = modifier.then(faded), verticalArrangement = Arrangement.spacedBy(style.gap)) {
        Pad(value = value, onValueChange = onValueChange, enabled = enabled, style = style, hint = hint)
        Controls(value = value, onValueChange = onValueChange, enabled = enabled, style = style)
    }
}

@Composable
private fun Pad(
    value: Signature,
    onValueChange: (Signature) -> Unit,
    enabled: Boolean,
    style: SignaturePadStyle,
    hint: @Composable () -> Unit,
) {
    val latest by rememberUpdatedState(value)
    val change by rememberUpdatedState(onValueChange)
    val spacing = with(LocalDensity.current) { style.pointSpacing.toPx() }
    val builder = remember(spacing) { StrokeBuilder(spacing = spacing) }
    val drawing = Modifier.pointerInput(enabled, builder) {
        if (enabled) awaitStrokes(builder = builder) { drawn -> change(Signature(strokes = latest.strokes + drawn)) }
    }
    val spoken = style.emptyText.takeIf { value.isEmpty } ?: style.signedText
    val pad = Modifier
        .fillMaxWidth()
        .heightIn(min = style.height.scaledWithText())
        .clip(style.shape)
        .surface(shape = style.shape, color = style.container, border = style.border)
        .then(drawing)
        .then(strokesOf(value = value, builder = builder, style = style))
        .semantics {
            contentDescription = style.label
            stateDescription = spoken
        }
    Box(modifier = pad) {
        val onLine = anchoredTo(fraction = style.baseline, padding = style.padding, isBelow = false)
        val line = Modifier.matchParentSize().then(onLine)
        if (value.strokes.isEmpty() && value.typedName.isNotBlank()) {
            Box(modifier = line) { Text(text = value.typedName, style = style.typedStyle, color = style.strokeColor) }
        }
        if (value.isEmpty) {
            val below = anchoredTo(fraction = style.baseline, padding = style.padding, isBelow = true)
            Box(modifier = Modifier.matchParentSize().then(below)) { hint() }
        }
    }
}

@Composable
private fun Controls(value: Signature, onValueChange: (Signature) -> Unit, enabled: Boolean, style: SignaturePadStyle) {
    Row(horizontalArrangement = Arrangement.spacedBy(style.gap), verticalAlignment = Alignment.CenterVertically) {
        Input(
            value = value.typedName,
            onValueChange = { name -> onValueChange(Signature(typedName = name)) },
            modifier = Modifier.weight(1f).semantics { contentDescription = style.typedLabel },
            placeholder = style.typedLabel,
            enabled = enabled,
        )
        Button(
            onClick = { onValueChange(value.copy(strokes = value.strokes.dropLast(1))) },
            modifier = Modifier.semantics { contentDescription = style.undoLabel },
            variant = ButtonVariant.Ghost,
            size = ButtonSize.Icon,
            enabled = enabled && value.strokes.isNotEmpty(),
        ) { Icon(icon = style.undoIcon, placement = IconPlacement.Inline) }
        Button(
            onClick = { onValueChange(Signature()) },
            modifier = Modifier.semantics { contentDescription = style.clearLabel },
            variant = ButtonVariant.Ghost,
            size = ButtonSize.Icon,
            enabled = enabled && !value.isEmpty,
        ) { Icon(icon = style.clearIcon, placement = IconPlacement.Inline) }
    }
}

private fun strokesOf(value: Signature, builder: StrokeBuilder, style: SignaturePadStyle): Modifier =
    Modifier.drawWithCache {
        val width = style.strokeWidth.toPx()
        val drawn = value.strokes.map { stroke ->
            val points = scaled(stroke = stroke, size = size)
            points to smoothPath(points = points)
        }
        val current = Path()
        val inset = style.padding.toPx()
        val lineY = size.height * style.baseline
        onDrawBehind {
            drawLine(
                color = style.baselineColor,
                start = Offset(x = inset, y = lineY),
                end = Offset(x = size.width - inset, y = lineY),
                strokeWidth = style.baselineWidth.toPx(),
            )
            drawn.forEach { [points, path] ->
                drawStroke(points = points, path = path, color = style.strokeColor, width = width)
            }
            val points = builder.current
            val path = smoothPath(points = points, path = current)
            drawStroke(points = points, path = path, color = style.strokeColor, width = width)
        }
    }

private fun anchoredTo(fraction: Float, padding: Dp, isBelow: Boolean): Modifier =
    Modifier.layout { measurable, constraints ->
        val inset = padding.roundToPx()
        val room = (constraints.maxWidth - inset * 2).coerceAtLeast(0)
        val placeable = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0, maxWidth = room))
        val line = (constraints.maxHeight * fraction).roundToInt()
        val top = (line + inset / 2).takeIf { isBelow } ?: line - placeable.height
        layout(width = constraints.maxWidth, height = constraints.maxHeight) {
            placeable.placeRelative(x = inset, y = top)
        }
    }

internal fun defaultSignaturePadStyle(theme: Theme): SignaturePadStyle {
    val colors = theme.colors
    val scale = theme.typography.scale
    val texts = MediaTexts.signaturePad
    return SignaturePadStyle(
        height = theme.spacing(steps = 40f),
        shape = theme.radii.shape(theme.radii.lg),
        container = colors.surface.raised,
        border = Border(width = theme.borders.thin, color = colors.stroke.default),
        padding = theme.spacing(steps = 4f),
        gap = theme.spacing(steps = 2f),
        strokeColor = colors.content.strong,
        strokeWidth = theme.borders.thick,
        pointSpacing = theme.borders.thin,
        baselineColor = colors.stroke.default,
        baselineWidth = theme.borders.thin,
        baseline = BASELINE,
        hintStyle = theme.textStyleOf(size = scale.sm),
        hintColor = colors.content.subtle,
        typedStyle = theme.textStyleOf(size = scale.xl3).copy(
            fontFamily = theme.typography.families.heading,
            fontStyle = FontStyle.Italic,
        ),
        undoIcon = Lucide.Undo2,
        clearIcon = Lucide.Eraser,
        disabledAlpha = theme.disabledAlpha,
        label = texts.label.text(theme.formats),
        emptyText = texts.empty.text(theme.formats),
        signedText = texts.signed.text(theme.formats),
        hint = texts.hint.text(theme.formats),
        undoLabel = texts.undo.text(theme.formats),
        clearLabel = texts.clear.text(theme.formats),
        typedLabel = texts.typed.text(theme.formats),
    )
}

private suspend fun PointerInputScope.awaitStrokes(builder: StrokeBuilder, onStroke: (SignatureStroke) -> Unit) {
    awaitEachGesture {
        val down = awaitFirstDown()
        down.consume()
        try {
            builder.start(point = down.position, size = size.toSize())
            val isDone = drag(down.id) { pointer ->
                pointer.consume()
                builder.add(point = pointer.position, size = size.toSize())
            }
            if (isDone) builder.finish(size = size.toSize())?.let(onStroke)
        } finally {
            builder.cancel()
        }
    }
}
