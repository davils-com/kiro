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

package com.davils.kiro.ui.components.primitive.overlay

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.takeOrElse
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.davils.kiro.ui.components.field.OutsideField
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.focus.layerInput
import com.davils.kiro.ui.core.layer.LocalOpenLayers
import com.davils.kiro.ui.core.layer.openLayer
import com.davils.kiro.ui.core.spacing.invoke

private const val COLLISION_STEPS: Float = 1.25f

@Composable
internal fun OverlayPopup(
    isOpen: Boolean,
    placement: Placement,
    isFocusable: Boolean,
    onDismiss: () -> Unit,
    onEscape: () -> Unit = onDismiss,
    isOutsideShared: Boolean = false,
    content: @Composable () -> Unit,
) {
    val presence = remember { MutableTransitionState(false) }
    val openings = remember { mutableIntStateOf(0) }
    if (isOpen && !presence.targetState) openings.intValue += 1
    presence.targetState = isOpen
    val isShown = presence.currentState || presence.targetState
    if (!isShown) return
    val layers = openLayer(isModal = false, isFocusable = isFocusable)
    val density = LocalDensity.current
    val gap = placement.sideOffset.takeOrElse { theme.spacing(steps = 1f) }
    val padding = placement.collisionPadding.takeOrElse { theme.spacing(steps = COLLISION_STEPS) }
    val physical = physicalSideOf(side = placement.side, isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl)
    val side = remember { mutableStateOf(physical) }
    val room = remember { OverlayRoom() }
    val provider = with(density) {
        AnchorPositionProvider(
            side = placement.side,
            align = placement.align,
            sideOffset = gap.roundToPx(),
            alignOffset = placement.alignOffset.roundToPx(),
            padding = padding.roundToPx(),
            onSide = { placed -> side.value = placed },
            onRoom = { height -> room.height = height },
        )
    }
    val motion = theme.motion
    val slide = slideOf(distance = motion.overlay.slideDistance, gap = gap)
    val transitions = overlayTransitionsOf(
        motion = motion,
        physical = physical,
        slide = with(density) { slide.roundToPx() },
    )
    Popup(
        popupPositionProvider = provider,
        onDismissRequest = { if (isOpen) onDismiss() },
        properties = propertiesOf(isFocusable = isFocusable, isOutsideShared = isOutsideShared),
    ) {
        val escape = Modifier.onKeyEvent { event ->
            val isEscape = event.type == KeyEventType.KeyDown && event.key == Key.Escape
            if (isEscape) onEscape()
            isEscape
        }
        Box(modifier = Modifier.layerInput().inputGate(isClosed = !isOpen).then(escape)) {
            AnimatedVisibility(
                visibleState = presence,
                enter = transitions.enter,
                exit = transitions.exit,
            ) {
                val fade = overlayFade(motion)
                key(openings.intValue) {
                    CompositionLocalProvider(
                        LocalOverlaySide provides side,
                        LocalOverlayRoom provides room,
                        LocalOpenLayers provides layers,
                    ) { Box(modifier = Modifier.spreadFade(fade::value)) { OutsideField(content) } }
                }
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
private fun propertiesOf(isFocusable: Boolean, isOutsideShared: Boolean): PopupProperties = PopupProperties(
    focusable = isFocusable,
    dismissOnClickOutside = !isOutsideShared,
    consumePointerInputOutside = isFocusable && !isOutsideShared,
)
