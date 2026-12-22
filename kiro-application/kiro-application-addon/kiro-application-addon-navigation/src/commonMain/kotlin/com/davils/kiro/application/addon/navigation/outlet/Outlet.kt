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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.application.addon.navigation.guard.LeaveConfirmation
import com.davils.kiro.application.addon.navigation.guard.LeaveRequest
import com.davils.kiro.application.addon.navigation.outlet.internal.LocalEntry
import com.davils.kiro.application.addon.navigation.outlet.internal.LocalHostedConfirmation
import com.davils.kiro.application.addon.navigation.outlet.internal.LocalParkedGuards
import com.davils.kiro.application.addon.navigation.outlet.internal.OverlayRetention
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
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutLayer
import com.davils.kiro.ui.components.dialog.Dialog
import com.davils.kiro.ui.components.sheet.Sheet
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.focus.FocusScopeState
import com.davils.kiro.ui.core.focus.focusScope
import com.davils.kiro.ui.core.focus.rememberFocusScopeState
import kotlinx.coroutines.delay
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
 * @param leaveDialog shows the pending question of the leave confirmation, or `null` while none is pending.
 * @since 1.0.0
 */
@Composable
public fun Outlet(
    pages: PageRouter,
    modifier: Modifier = Modifier,
    style: OutletStyle = outletStyle(),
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
            PageLayer(pages = pages, holder = holder, style = style, focus = focus)
            OverlayLayer(pages = pages, holder = holder, style = style)
        }
        if (!isHosted) {
            val request by confirmation.pending.collectAsState()
            leaveDialog(request, confirmation)
        }
    }
}

@Composable
private fun PageLayer(pages: PageRouter, holder: SaveableStateHolder, style: OutletStyle, focus: FocusScopeState) {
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
            val isFocusTaken = remember { !isNested || focus.hasFocus }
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
    val stack by pages.stack.collectAsState()
    val overlays = stack.overlays
    val retention = remember { OverlayRetention() }
    val scope = rememberCoroutineScope()
    LaunchedEffect(overlays) { retention.follow(overlays) }
    retention.shownWith(overlays).forEach { entry ->
        key(entry.id) {
            val isOpen = entry in overlays
            if (!isOpen) {
                LaunchedEffect(Unit) {
                    delay(style.overlayExit)
                    retention.release(entry)
                }
            }
            val onDismiss = { val _ = scope.launch { dismiss(pages, entry) } }
            Overlay(entry = entry, isOpen = isOpen, style = style, onDismiss = onDismiss) {
                EntryContent(entry = entry, holder = holder) {
                    ShortcutLayer { entry.destination.Shown(entry) }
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
