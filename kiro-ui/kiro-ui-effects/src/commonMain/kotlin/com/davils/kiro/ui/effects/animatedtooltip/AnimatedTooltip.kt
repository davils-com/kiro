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

package com.davils.kiro.ui.effects.animatedtooltip

import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.zIndex
import com.davils.kiro.ui.components.avatar.Avatar
import com.davils.kiro.ui.components.avatar.AvatarGroup
import com.davils.kiro.ui.components.avatar.AvatarSize
import com.davils.kiro.ui.components.avatar.avatarStyle
import com.davils.kiro.ui.components.primitive.interaction.focusOutline
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.focus.focusAnchor
import com.davils.kiro.ui.core.motion.springOf
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.effects.isOver

private const val GAP_STEPS: Float = 2f
private const val PADDING_STEPS: Float = 3f
private const val PADDING_VERTICAL_STEPS: Float = 1.5f
private const val LEAN: Float = 12f
private const val RAISED: Float = 1f

/**
 * A row of overlapping avatars, such as the people of a team; the avatar under the pointer or with the focus shows a
 * name tag with the name and the description of its person, which springs in above it and leans with the pointer.
 *
 * Every avatar is a stop of the keyboard with the name and the description as its label, and shows the focus ring of
 * the theme; the name tag is a picture of the same text, hidden from a screen reader. It springs in without motion
 * while the theme asks for reduced motion.
 *
 * @param people the people of the row, in order.
 * @param modifier the modifier of the row.
 * @param size the size of the avatars.
 * @param style the look, the motion and the texts of the name tags.
 * @param avatar the avatar of a person; by default an [Avatar] with the picture or the initials of the name.
 * @since 1.0.0
 */
@Composable
public fun AnimatedTooltip(
    people: List<TooltipPerson>,
    modifier: Modifier = Modifier,
    size: AvatarSize = AvatarSize.Default,
    style: AnimatedTooltipStyle = animatedTooltipStyle(),
    avatar: @Composable (person: TooltipPerson) -> Unit = { person ->
        Avatar(size = size, image = person.picture) { Text(text = initialsOf(person.name)) }
    },
) {
    var hovered by remember { mutableStateOf<Int?>(null) }
    var focused by remember { mutableStateOf<Int?>(null) }
    val tilt = remember { mutableFloatStateOf(0f) }
    val shape = avatarStyle(size).shape
    val active = hovered ?: focused
    AvatarGroup(modifier = modifier, size = size) {
        people.forEachIndexed { index, person ->
            val source = remember { MutableInteractionSource() }
            val isActive = active == index
            val onHover: (Boolean) -> Unit = { isOn -> hovered = hovered.after(index = index, isOn = isOn) }
            val onFocus: (Boolean) -> Unit = { isOn -> focused = focused.after(index = index, isOn = isOn) }
            DisposableEffect(index) {
                onDispose {
                    onHover(false)
                    onFocus(false)
                }
            }
            val item = Modifier
                .zIndex(RAISED.takeIf { isActive } ?: 0f)
                .pointerInput(index) { watchPointer(tilt = tilt, onHover = onHover) }
                .onFocusChanged { state -> onFocus(state.isFocused) }
                .focusAnchor()
                .focusable(interactionSource = source)
                .focusOutline(source = source, shape = shape)
                .clearAndSetSemantics { contentDescription = style.person(person.name, person.description) }
            Box(modifier = item) {
                avatar(person)
                if (isActive) TooltipTag(person = person, tilt = tilt, style = style)
            }
        }
    }
}

private fun Int?.after(index: Int, isOn: Boolean): Int? = index.takeIf { isOn } ?: takeUnless { last -> last == index }

private suspend fun PointerInputScope.watchPointer(tilt: MutableFloatState, onHover: (Boolean) -> Unit) {
    var isHovered = false
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            isHovered = isOver(type = event.type, wasOver = isHovered)
            onHover(isHovered)
            val position = event.changes.firstOrNull()?.position
            if (isHovered && position != null) tilt.floatValue = leanOf(x = position.x, width = size.width.toFloat())
        }
    }
}

internal fun defaultAnimatedTooltipStyle(theme: Theme): AnimatedTooltipStyle {
    val colors = theme.colors
    val motion = theme.motion
    val scale = theme.typography.scale
    return AnimatedTooltipStyle(
        gap = theme.spacing(steps = GAP_STEPS),
        tagColor = colors.content.strong,
        tagContentColor = colors.surface.canvas,
        tagShape = theme.radii.shape(theme.radii.md),
        tagPadding = PaddingValues(
            horizontal = theme.spacing(steps = PADDING_STEPS),
            vertical = theme.spacing(steps = PADDING_VERTICAL_STEPS),
        ),
        nameStyle = theme.textStyleOf(size = scale.xs, weight = FontWeight.SemiBold),
        descriptionStyle = theme.textStyleOf(size = scale.xs),
        lean = LEAN,
        initialScale = motion.morph.initialScale,
        rise = motion.overlay.slideDistance,
        entrance = motion.springOf(motion.morph.spring),
        person = TooltipTexts(theme.formats)::person,
    )
}
