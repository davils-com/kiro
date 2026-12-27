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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalFocusManager
import com.davils.kiro.platform.web.view.NativeView
import kotlinx.coroutines.flow.filter

@Composable
internal fun NativeSurface(view: NativeView, look: PageLook, modifier: Modifier) {
    val window = LocalAwtWindow.current
    val placement = remember(view, window) { NativePlacement(view = view, window = AwtPageWindow(window)) }
    val hasPage = look.places.hasPageHere(onEmpty = view::detach)
    var isFocused by remember { mutableStateOf(false) }
    val hasKeyboard = isFocused && !look.isResting
    DisposableEffect(key1 = placement, key2 = look.isLayered, key3 = hasPage) {
        if (hasPage) placement.attach(look.isLayered)
        onDispose {}
    }
    SideEffect {
        placement.isHidden = look.isHidden
        placement.hasPage = hasPage
    }
    if (hasPage) KeyboardEffect(view = view, requester = placement.requester, hasKeyboard = hasKeyboard, look = look)
    PageHostKeys(view)
    val hole = Color.Transparent.takeIf { look.isLayered && !look.isHidden } ?: Color.Unspecified
    val placed = modifier.drawBehind { cut(hole) }.onGloballyPositioned(placement::move)
    val typed = placed.reaching(view).onKeyEvent { event -> hasKeyboard && NativeKeys.handle(event, view) }
    val focused = typed.focusRequester(placement.requester).onFocusChanged { focus -> isFocused = focus.isFocused }
    Spacer(modifier = focused.focusable(enabled = look.isFocusable(isFocused), interactionSource = look.source))
}

@Composable
private fun KeyboardEffect(view: NativeView, requester: FocusRequester, hasKeyboard: Boolean, look: PageLook) {
    val manager = LocalFocusManager.current
    val isResting by rememberUpdatedState(look.isResting)
    DisposableEffect(view, hasKeyboard) {
        view.focus(hasKeyboard)
        onDispose {}
    }
    LaunchedEffect(view, requester) {
        view.focus.filter { isFocused -> isFocused }.collect {
            if (isResting) view.focus(false)
            if (!isResting) requester.requestFocus()
        }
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
