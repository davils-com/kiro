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

package com.davils.kiro.gallery.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import com.davils.kaddon.core.Host
import com.davils.kiro.application.addon.navigation.NavigationBuilder
import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.window.WindowPlatform
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

@Composable
internal fun rememberRouter(
    platform: WindowPlatform = WindowPlatform.MULTIPLE,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    configure: NavigationBuilder.() -> Unit,
): Router? {
    val router by produceState<Router?>(initialValue = null) {
        val scope = CoroutineScope(SupervisorJob() + dispatcher)
        val host = navigationHost(scope = scope, platform = platform, configure = configure)
        try {
            value = host.startedRouter()
            awaitCancellation()
        } finally {
            stop(host = host, scope = scope, dispatcher = dispatcher)
        }
    }
    return router
}

private fun stop(host: Host, scope: CoroutineScope, dispatcher: CoroutineDispatcher) {
    val stopping = CoroutineScope(dispatcher).launch { val _ = host.stop() }
    val _ = stopping.invokeOnCompletion { _ -> scope.cancel() }
}
