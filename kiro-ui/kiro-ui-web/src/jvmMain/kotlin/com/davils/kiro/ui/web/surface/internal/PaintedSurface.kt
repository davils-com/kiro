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

package com.davils.kiro.ui.web.surface.internal

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.IntSize
import com.davils.kiro.platform.web.view.PaintedView
import com.davils.kiro.platform.web.view.ViewPointer

private val icons: Map<ViewPointer, PointerIcon> = mapOf(
    ViewPointer.Text to PointerIcon.Text,
    ViewPointer.Hand to PointerIcon.Hand,
)

@Composable
internal fun PaintedSurface(view: PaintedView, look: PageLook, modifier: Modifier) {
    val requester = remember { FocusRequester() }
    val manager = LocalFocusManager.current
    val hasPage = look.places.hasPageHere(onEmpty = { view.show(false) })
    val picture = pictureOf(view = view, hasPage = hasPage, isHidden = look.isHidden)
    val pointer by view.pointer.collectAsState()
    val writing by view.writing.collectAsState()
    val menu by view.menu.collectAsState()
    var isFocused by remember { mutableStateOf(false) }
    val hasKeyboard = (isFocused && !look.isResting) || menu != null
    LaunchedEffect(key1 = view, key2 = hasPage, key3 = hasKeyboard) { if (hasPage) view.input.focus(hasKeyboard) }
    LaunchedEffect(view, manager) {
        view.exits.collect { isBackward -> manager.moveFocus(directionOf(isBackward)) }
    }
    val painted = modifier.sizing(view, hasPage).clipToBounds()
    val drawn = painted.drawBehind { if (!look.isHidden) picture.draw(this) }
    val pointed = drawn.pointerHoverIcon(icons[pointer] ?: PointerIcon.Default).pointing(view, requester)
    val typed = pointed.onKeyEvent { event ->
        !look.isResting && PageKeys.handle(event = event, input = view.input, manager = manager)
    }
    val isWriting = isFocused && !look.isResting && writing != null
    val focused = typed.focusRequester(requester).onFocusChanged { focus -> isFocused = focus.isFocused }
    val written = focused.then(WritingElement(view = view, isWriting = isWriting))
    Box(modifier = written.focusable(enabled = look.isFocusable(isFocused), interactionSource = look.source)) {
        PageMenu(menu = menu.takeIf { hasPage }, onChoose = view::choose, onClosed = requester::requestFocus)
    }
}

@Composable
private fun pictureOf(view: PaintedView, hasPage: Boolean, isHidden: Boolean): PagePicture {
    val picture = remember(view) { PagePicture(view) }
    DisposableEffect(picture) { onDispose(picture::close) }
    DisposableEffect(key1 = view, key2 = hasPage, key3 = isHidden) {
        if (hasPage) view.show(!isHidden)
        onDispose {}
    }
    LaunchedEffect(picture, hasPage) { if (hasPage) view.paints.collect { picture.refresh() } }
    return picture
}

@Composable
private fun Modifier.sizing(view: PaintedView, hasPage: Boolean): Modifier {
    val scale = LocalDensity.current.density.toDouble()
    var size by remember { mutableStateOf(IntSize.Zero) }
    val shown = size.takeIf { hasPage } ?: IntSize.Zero
    LaunchedEffect(view, shown, scale) {
        val isVisible = shown.width > 0 && shown.height > 0
        if (isVisible) view.resize(width = shown.width, height = shown.height, scale = scale)
    }
    return onSizeChanged { measured -> size = measured }
}

private fun directionOf(isBackward: Boolean): FocusDirection =
    FocusDirection.Previous.takeIf { isBackward } ?: FocusDirection.Next
