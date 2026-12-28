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

package com.davils.kiro.application.addon.navigation.input.internal

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerButton
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

internal fun Modifier.mouseHistory(pages: PageRouter, isEnabled: Boolean, scope: CoroutineScope): Modifier =
    pointerInput(pages, isEnabled) {
        awaitPointerEventScope {
            while (scope.isActive) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                if (isEnabled) handle(event = event, pages = pages, scope = scope)
            }
        }
    }

@OptIn(ExperimentalComposeUiApi::class)
private fun handle(event: PointerEvent, pages: PageRouter, scope: CoroutineScope) {
    val button = event.button.takeIf { event.type == PointerEventType.Press } ?: sideButtonOf(event)
    val isBack = button == PointerButton.Back
    val isForward = button == PointerButton.Forward
    if (isBack) scope.launch { val _ = pages.back() }
    if (isForward) scope.launch { val _ = pages.forward() }
    if (isBack || isForward) event.changes.forEach { change -> change.consume() }
}
