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
import androidx.compose.animation.core.rememberTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.davils.kiro.ui.components.field.OutsideField
import com.davils.kiro.ui.core.accessibility.pane
import com.davils.kiro.ui.core.focus.layerInput
import com.davils.kiro.ui.core.layer.LocalOpenLayers
import com.davils.kiro.ui.core.layer.openLayer

@Composable
internal fun ModalLayer(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    isScrimDismissing: Boolean,
    scrim: Color,
    transitions: ModalTransitions,
    alignment: Alignment,
    content: @Composable () -> Unit,
) {
    val presence = remember { MutableTransitionState(false) }
    val bond = remember { PaneBond() }
    val dismiss by rememberUpdatedState { if (isOpen) onDismiss() }
    presence.targetState = isOpen
    val isShown = presence.currentState || presence.targetState
    if (!isShown) return
    val layers = openLayer(isModal = true)
    val transition = rememberTransition(presence)
    val escape = Modifier.onKeyEvent { event ->
        val isEscape = event.type == KeyEventType.KeyDown && event.key == Key.Escape
        if (isEscape) dismiss()
        isEscape
    }
    Popup(
        popupPositionProvider = WindowPositionProvider,
        onDismissRequest = { dismiss() },
        properties = PopupProperties(focusable = true, dismissOnClickOutside = false),
    ) {
        val input = Modifier.inputGate(isClosed = !isOpen).then(escape)
        Box(modifier = Modifier.fillMaxSize().layerInput().then(input)) {
            transition.AnimatedVisibility(
                visible = { isVisible -> isVisible },
                enter = transitions.scrimEnter,
                exit = transitions.scrimExit,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(scrim)
                        .pointerInput(isScrimDismissing) { detectTapGestures { if (isScrimDismissing) dismiss() } },
                )
            }
            transition.AnimatedVisibility(
                visible = { isVisible -> isVisible },
                modifier = Modifier.align(alignment),
                enter = transitions.panelEnter,
                exit = transitions.panelExit,
            ) {
                val panel = Modifier
                    .pointerInput(Unit) { detectTapGestures {} }
                    .pane(title = bond.title, description = bond.description, isModal = true)
                CompositionLocalProvider(LocalPane provides bond, LocalOpenLayers provides layers) {
                    Box(modifier = panel) { OutsideField(content) }
                }
            }
        }
    }
}
