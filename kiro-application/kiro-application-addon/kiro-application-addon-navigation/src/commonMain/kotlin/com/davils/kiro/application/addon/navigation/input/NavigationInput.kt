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

package com.davils.kiro.application.addon.navigation.input

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.davils.kiro.application.addon.navigation.input.internal.ClaimedShortcuts
import com.davils.kiro.application.addon.navigation.input.internal.LocalClaimedShortcuts
import com.davils.kiro.application.addon.navigation.input.internal.mouseHistory
import com.davils.kiro.application.addon.navigation.menu.MenuTree
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import kotlinx.coroutines.launch

/**
 * Binds the inputs of the navigation of a window around [content]:
 *
 * - the keys of [NavigationKeys]: Alt+Left and Alt+Right, the primary modifier with `[` and `]`, and the shortcuts of
 *   [menus];
 * - the back and forward buttons of a mouse;
 * - the system back of the platform through the navigation events of Compose, while the stack has an entry to go
 *   back to and no dialog or sheet is open, which close themselves on Escape. On the desktop the system back is the
 *   Escape key.
 *
 * The box around [content] takes the focus when it enters the composition, so that the keys work before anything in
 * the window has the focus; a focusable child that asks for the focus later keeps it.
 *
 * @param pages the page router of the window.
 * @param modifier the modifier of the box around [content].
 * @param menus the menus whose shortcuts are bound.
 * @param isEnabled whether the inputs are bound.
 * @param isSystemBackEnabled whether the system back goes back in [pages].
 * @param content the content of the window.
 * @since 1.0.0
 */
@Composable
public fun NavigationInput(
    pages: PageRouter,
    modifier: Modifier = Modifier,
    menus: List<MenuTree> = emptyList(),
    isEnabled: Boolean = true,
    isSystemBackEnabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val claimed = remember { ClaimedShortcuts() }
    val keys = remember(pages, menus, scope) {
        NavigationKeys(pages = pages, menus = menus, scope = scope, claimed = claimed)
    }
    val stack by pages.stack.collectAsState()
    val focus = remember { FocusRequester() }
    val isBackHandled = isEnabled && isSystemBackEnabled && stack.hasBack && stack.overlays.isEmpty()
    NavigationBackHandler(
        state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
        isBackEnabled = isBackHandled,
    ) { scope.launch { val _ = pages.back() } }
    LaunchedEffect(focus) { focus.requestFocus() }
    val bound = Modifier
        .focusRequester(focus)
        .focusTarget()
        .onPreviewKeyEvent { event -> isEnabled && keys.handle(event) }
        .mouseHistory(pages = pages, isEnabled = isEnabled, scope = scope)
    Box(
        modifier = modifier.then(bound),
    ) {
        CompositionLocalProvider(LocalClaimedShortcuts provides claimed, content = content)
    }
}
