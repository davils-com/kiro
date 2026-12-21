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

package com.davils.kiro.application.addon.navigation.host

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.window.ApplicationScope
import com.davils.katalog.files.FilePath
import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.host.internal.linkTextOf
import com.davils.kiro.application.addon.navigation.host.internal.quit
import com.davils.kiro.application.addon.navigation.link.LinkResult
import com.davils.kiro.application.addon.navigation.link.LinkTarget
import com.davils.kiro.ui.window.application.ApplicationMenu
import kotlinx.coroutines.launch

/**
 * Connects [router] to the application menu of the operating system for as long as this call stays in the
 * composition, next to [Windows]:
 *
 * - **Quit.** When the user or the system asks the application to quit, every window is closed with
 *   [LeaveReason.Exit] through the leave guards of its entries. The application quits once all of them closed, and
 *   keeps running when a guard refused, failed or the request was cancelled.
 * - **Links.** A link the system opens with the application, such as `app://host/servers/3?tab=logs`, is opened in the
 *   router with its scheme, authority and fragment taken away, here `/servers/3?tab=logs`; its path and query are
 *   parsed as strictly as every link, and a link without a path is refused.
 * - **Reopen.** When the user activates the running application again, the focused window is brought to the front.
 *
 * About, Settings and the files the system opens are passed on as they are.
 *
 * @param router the navigation.
 * @param onAbout called when the user chooses About, or `null` for the panel of the system.
 * @param onSettings called when the user chooses Settings, or `null` to leave the item out.
 * @param onOpenFiles called with the files the system opens with the application, or `null` for none.
 * @param linkTarget where a link that the system opens is shown.
 * @param onLink called with how opening a link that the system opened ended.
 * @param onReopen called when the user activates the running application again, or `null` for nothing.
 * @since 1.0.0
 */
@Composable
public fun ApplicationScope.ApplicationMenu(
    router: Router,
    onAbout: (() -> Unit)? = null,
    onSettings: (() -> Unit)? = null,
    onOpenFiles: ((List<FilePath>) -> Unit)? = null,
    linkTarget: LinkTarget = LinkTarget.Focused,
    onLink: (result: LinkResult) -> Unit = { _ -> },
    onReopen: (() -> Unit)? = {
        val windows = router.windows
        windows.focused.value?.let { window -> val _ = windows.focus(window) }
    },
) {
    val scope = rememberCoroutineScope()
    val linked by rememberUpdatedState(onLink)
    val target by rememberUpdatedState(linkTarget)
    ApplicationMenu(
        onQuitRequest = { request -> quit(scope = scope, windows = router.windows, request = request) },
        onAbout = onAbout,
        onSettings = onSettings,
        onOpenFiles = onOpenFiles,
        onOpenUri = { uri ->
            val text = linkTextOf(uri)
            val _ = scope.launch { linked(router.links.open(text = text, target = target)) }
        },
        onReopen = onReopen,
    )
}
