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

package com.davils.kiro.application.addon.navigation.outlet

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.SaveableStateHolder
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.application.addon.navigation.guard.LeaveConfirmation
import com.davils.kiro.application.addon.navigation.guard.LeaveRequest
import com.davils.kiro.application.addon.navigation.outlet.internal.LocalEntry
import com.davils.kiro.application.addon.navigation.outlet.internal.LocalHostedConfirmation
import com.davils.kiro.application.addon.navigation.outlet.internal.LocalParkedGuards
import com.davils.kiro.application.addon.navigation.outlet.internal.OverlayFrame
import com.davils.kiro.application.addon.navigation.outlet.internal.PageFrame
import com.davils.kiro.application.addon.navigation.outlet.internal.ParkedGuards
import com.davils.kiro.application.addon.navigation.outlet.internal.Shown
import com.davils.kiro.application.addon.navigation.outlet.internal.dismiss
import com.davils.kiro.application.addon.navigation.outlet.internal.framesOf
import com.davils.kiro.application.addon.navigation.outlet.internal.keyOf
import com.davils.kiro.application.addon.navigation.outlet.internal.sideOf
import com.davils.kiro.application.addon.navigation.outlet.internal.transitionOf
import com.davils.kiro.application.addon.navigation.route.Presentation
import com.davils.kiro.application.addon.navigation.stack.Entry
import com.davils.kiro.application.addon.navigation.stack.EntryId
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.shortcut.dispatch.KeyCover
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutLayer
import com.davils.kiro.ui.components.dialog.Dialog
import com.davils.kiro.ui.components.sheet.Sheet
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.focus.FocusScopeState
import com.davils.kiro.ui.core.focus.focusScope
import com.davils.kiro.ui.core.focus.rememberFocusScopeState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Shows the stack of [pages]: the top page entry with the content of its destination, and the entries of dialog and
 * sheet destinations above it in a `Dialog` or a `Sheet`.
 *
 * - **Transitions** follow the operation that changed the stack, derived from the entries before and after: a push,
 *   a pop, a replacement or a reset, never from whether a content exists. Their values come from [style], and with
 *   reduced motion of the theme pages change at once.
 * - **State** a page keeps with `rememberSaveable` is kept per entry, restored when the entry is shown again, such as
 *   after a back, and released when the entry closes.
 * - **Dialogs and sheets** close through a back of their entry when they are dismissed, with Escape, the scrim or
 *   their close button; a leave guard can keep them open.
 * - **The focus of the keyboard** goes to a page when it is shown: to the element that had it when the page was
 *   left, such as after a back, else to the element with `initialFocus`, else to the page, from where the Tab key
 *   leads to its first element. A page that is on its way out takes no focus. An outlet inside another one, such as
 *   the outlet of a section, takes the focus only from a page it showed before, so that it stays on the tabs that
 *   changed the section.
 * - **The leave confirmation** of [pages] is shown with [leaveDialog] while a leave guard asks it. An outlet inside
 *   another one, such as the outlet of a section, leaves it to the outer outlet that already shows the same
 *   confirmation.
 *
 * @param pages the page router whose stack the outlet shows.
 * @param modifier the modifier of the outlet.
 * @param style the look and motion of the outlet.
 * @param isFocusMoved whether a page that opens now takes the focus. Turn it off while the focus must stay where it is,
 *   such as in a search beside the outlet that opens pages while the user types.
 * @param leaveDialog shows the pending question of the leave confirmation, or `null` while none is pending.
 * @since 1.0.0
 */
@Composable
public fun Outlet(
    pages: PageRouter,
    modifier: Modifier = Modifier,
    style: OutletStyle = outletStyle(),
    isFocusMoved: Boolean = true,
    leaveDialog: @Composable (request: LeaveRequest?, confirmation: LeaveConfirmation) -> Unit = { request, asked ->
        LeaveDialog(request = request, onLeave = asked::confirm, onStay = asked::cancel)
    },
) {
    val holder = rememberSaveableStateHolder()
    val confirmation = pages.confirmation
    val isHosted = LocalHostedConfirmation.current === confirmation
    LaunchedEffect(pages, holder) { released(pages = pages, holder = holder) }
    val focus = rememberFocusScopeState()
    CompositionLocalProvider(LocalHostedConfirmation provides confirmation) {
        Box(modifier = modifier.focusScope(focus)) {
            PageLayer(
                pages = pages,
                holder = holder,
                style = style,
                focus = focus,
                isFocusMoved = isFocusMoved,
            )
            OverlayLayer(pages = pages, holder = holder, style = style)
        }
        if (!isHosted) {
            val request by confirmation.pending.collectAsState()
            if (request != null) KeyCover()
            leaveDialog(request, confirmation)
        }
    }
}

@Composable
private fun PageLayer(
    pages: PageRouter,
    holder: SaveableStateHolder,
    style: OutletStyle,
    focus: FocusScopeState,
    isFocusMoved: Boolean,
) {
    val frames = remember(pages) { framesOf(pages.stack) }
    val frame by frames.collectAsState(initial = PageFrame.of(pages.stack.value))
    val isReduced = Theme.current.motion.isReduced
    val isReversed = LocalLayoutDirection.current == LayoutDirection.Rtl
    val isNested = LocalEntry.current != null
    AnimatedContent(
        targetState = frame,
        modifier = Modifier.fillMaxSize(),
        transitionSpec = {
            val operation = targetState.operation
            transitionOf(operation = operation, style = style, isReduced = isReduced, isReversed = isReversed)
        },
        contentKey = { shown -> shown.entry?.id },
    ) { shown ->
        shown.entry?.let { entry ->
            val isFocusTaken = remember { isFocusMoved && (!isNested || focus.hasFocus) }
            EntryContent(entry = entry, holder = holder) {
                Focused(isCurrent = entry === frame.entry, isFocusTaken = isFocusTaken) {
                    entry.destination.Shown(entry)
                }
            }
        }
    }
}

@Composable
private fun OverlayLayer(pages: PageRouter, holder: SaveableStateHolder, style: OutletStyle) {
    val released = remember(pages) { MutableStateFlow(emptySet<EntryId>()) }
    val frames = remember(pages) { OverlayFrame.follow(pages = pages, released = released) }
    val frame by frames.collectAsState(initial = OverlayFrame.of(pages))
    val scope = rememberCoroutineScope()
    frame.shown.forEach { entry ->
        key(entry.id) {
            val isOpen = frame.isOpen(entry)
            if (!isOpen) {
                LaunchedEffect(Unit) {
                    delay(style.overlayExit)
                    val shown = frame.shown.map { other -> other.id }.toSet()
                    released.update { found -> found.intersect(shown) + entry.id }
                }
            }
            val onDismiss = { val _ = scope.launch { dismiss(pages, entry) } }
            Overlay(entry = entry, isOpen = isOpen, style = style, onDismiss = onDismiss) {
                EntryContent(entry = entry, holder = holder) {
                    Leaving(isLeaving = !isOpen) {
                        ShortcutLayer { entry.destination.Shown(entry) }
                    }
                }
            }
        }
    }
}

@Composable
private fun Overlay(
    entry: Entry,
    isOpen: Boolean,
    style: OutletStyle,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    val onOpenChange = { open: Boolean -> if (!open) onDismiss() }
    when (val presentation = entry.destination.presentation) {
        Presentation.Page -> {
            content()
        }

        Presentation.Dialog -> {
            Dialog(
                open = isOpen,
                onOpenChange = onOpenChange,
                isCloseButtonShown = style.isCloseButtonShown,
                style = style.dialog,
            ) { content() }
        }

        is Presentation.Sheet -> {
            Sheet(
                open = isOpen,
                onOpenChange = onOpenChange,
                side = sideOf(presentation.side),
                isCloseButtonShown = style.isCloseButtonShown,
                style = style.sheet,
            ) { content() }
        }
    }
}

@Composable
private fun Leaving(isLeaving: Boolean, content: @Composable () -> Unit) {
    val still = Modifier
        .onPreviewKeyEvent { isLeaving }
        .pointerInput(isLeaving) { if (isLeaving) awaitPointerEventScope { while (true) consumeNext() } }
    Box(modifier = still, propagateMinConstraints = true) { content() }
}

private suspend fun AwaitPointerEventScope.consumeNext() {
    awaitPointerEvent(PointerEventPass.Initial).changes.forEach { change -> change.consume() }
}

@Composable
private fun EntryContent(entry: Entry, holder: SaveableStateHolder, content: @Composable () -> Unit) {
    val parked = remember(entry) { ParkedGuards() }
    DisposableEffect(entry, parked) {
        entry.state.keepGuards(emptyList())
        onDispose { entry.state.keepGuards(parked.take()) }
    }
    LaunchedEffect(parked) { parked.release() }
    CompositionLocalProvider(LocalEntry provides entry, LocalParkedGuards provides parked) {
        holder.SaveableStateProvider(key = keyOf(entry), content = content)
    }
}

@Composable
private fun Focused(isCurrent: Boolean, isFocusTaken: Boolean, content: @Composable () -> Unit) {
    val page = Modifier.focusScope(
        state = rememberFocusScopeState(),
        isEnabled = isCurrent,
        isEntered = isFocusTaken,
    )
    Box(modifier = page, propagateMinConstraints = true) { content() }
}

private suspend fun released(pages: PageRouter, holder: SaveableStateHolder) {
    var known = emptySet<String>()
    pages.stack.collect { stack ->
        val open = stack.entries.map { entry -> keyOf(entry) }
        val kept = open.toSet()
        known.filterNot { key -> key in kept }.forEach { key -> holder.removeState(key) }
        known = kept
    }
}
