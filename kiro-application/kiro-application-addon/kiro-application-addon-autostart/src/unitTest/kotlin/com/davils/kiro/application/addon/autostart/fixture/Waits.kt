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

package com.davils.kiro.application.addon.autostart.fixture

import com.davils.katalog.files.Disk
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

internal val WAIT: Duration = 10.seconds

internal fun disk(dispatcher: CoroutineDispatcher = Dispatchers.IO): Disk = Disk(dispatcher)

internal fun io(dispatcher: CoroutineDispatcher = Dispatchers.IO): CoroutineDispatcher = dispatcher

internal suspend fun eventually(check: suspend () -> Boolean) {
    withTimeout(WAIT) { while (!check()) delay(10.milliseconds) }
}

internal suspend fun <T> scoped(
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    block: suspend (CoroutineScope) -> T,
): T {
    val scope = CoroutineScope(SupervisorJob() + dispatcher)
    try {
        return withContext(dispatcher) { block(scope) }
    } finally {
        scope.cancel()
    }
}
