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

@file:OptIn(ExperimentalComposeUiApi::class)

package com.davils.kiro.ui.web.surface.internal

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.awt.LocalAwtWindow
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalFocusManager
import com.davils.kiro.platform.web.view.NativeView

@Composable
internal fun NativeSurface(view: NativeView, look: PageLook, modifier: Modifier) {
    val window = LocalAwtWindow.current
    val placement = remember(view, window) { NativePlacement(view = view, window = AwtPageWindow(window)) }
    DisposableEffect(placement, look.isLayered) {
        placement.attach(look.isLayered)
        onDispose(view::detach)
    }
    SideEffect { placement.isHidden = look.isHidden }
    KeyboardEffect(view = view, requester = placement.requester)
    val hole = Color.Transparent.takeIf { look.isLayered && !look.isHidden } ?: Color.Unspecified
    val placed = modifier.drawBehind { cut(hole) }.onGloballyPositioned(placement::move)
    val focused = placed.reaching(view).focusRequester(placement.requester)
    val watched = focused.onFocusChanged { focus -> view.focus(focus.isFocused) }
    Spacer(modifier = watched.focusable(enabled = !look.isHidden, interactionSource = look.source))
}

@Composable
private fun KeyboardEffect(view: NativeView, requester: FocusRequester) {
    val manager = LocalFocusManager.current
    LaunchedEffect(view, requester) {
        view.focus.collect { isFocused -> if (isFocused) requester.requestFocus() }
    }
    LaunchedEffect(view, manager) {
        view.exits.collect { isBackward ->
            val direction = FocusDirection.Previous.takeIf { isBackward } ?: FocusDirection.Next
            manager.moveFocus(direction)
        }
    }
}

private fun DrawScope.cut(hole: Color) {
    if (hole.isSpecified) drawRect(color = hole, blendMode = BlendMode.Clear)
}

private fun Modifier.reaching(view: NativeView): Modifier = pointerInput(view) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent()
            view.reach(event.type != PointerEventType.Exit)
            if (event.type == PointerEventType.Press) view.replay(event.changes.first().uptimeMillis)
        }
    }
}
