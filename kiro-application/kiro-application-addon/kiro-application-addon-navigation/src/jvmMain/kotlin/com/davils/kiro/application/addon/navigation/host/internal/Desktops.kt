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

package com.davils.kiro.application.addon.navigation.host.internal

import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.window.LastWindowPolicy
import com.davils.kiro.application.addon.navigation.window.WindowCloseResult
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowRouter
import com.davils.kiro.ui.window.application.QuitRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.net.URI

private val PREFIX: Regex = Regex("^(?:[A-Za-z][A-Za-z0-9+.-]*:)?(?://[^/?]*)?")

internal fun isLastClosed(previous: List<WindowHandle>, current: List<WindowHandle>): Boolean {
    val last = previous.lastOrNull() ?: return false
    return current.isEmpty() && last.kind.onLastClosed == LastWindowPolicy.Exit
}

internal fun quit(scope: CoroutineScope, windows: WindowRouter, request: QuitRequest) {
    val job = scope.launch {
        val result = windows.closeAll(LeaveReason.Exit)
        if (result == WindowCloseResult.Closed) request.confirm()
    }
    val _ = job.invokeOnCompletion { _ -> request.cancel() }
}

internal fun linkTextOf(uri: URI): String = linkTextOf(uri.toString())

internal fun linkTextOf(link: String): String {
    val target = link.substringBefore('#').replaceFirst(PREFIX, replacement = "")
    val path = target.substringBefore('?')
    return "/".takeIf { path.isEmpty() }.orEmpty() + target
}
