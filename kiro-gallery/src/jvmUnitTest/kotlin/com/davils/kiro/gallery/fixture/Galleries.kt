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

package com.davils.kiro.gallery.fixture

import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.gallery.navigation.gallery
import com.davils.kiro.gallery.navigation.navigationHost
import com.davils.kiro.gallery.navigation.startedRouter
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration.Companion.seconds

internal suspend fun <T> withGallery(
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    test: suspend (router: Router, window: WindowHandle) -> T,
): T {
    val scope = CoroutineScope(SupervisorJob() + dispatcher)
    val host = navigationHost(scope = scope) { gallery() }
    try {
        val router = checkNotNull(withContext(dispatcher) { host.startedRouter() })
        val window = withContext(dispatcher) { firstWindowOf(router) }
        val result = test(router, window)
        val _ = withContext(dispatcher) { host.stop() }
        return result
    } finally {
        scope.cancel()
    }
}

internal suspend fun firstWindowOf(router: Router): WindowHandle = withTimeout(5.seconds) {
    val open = router.windows.windows.first { windows -> windows.isNotEmpty() }
    open.first()
}
