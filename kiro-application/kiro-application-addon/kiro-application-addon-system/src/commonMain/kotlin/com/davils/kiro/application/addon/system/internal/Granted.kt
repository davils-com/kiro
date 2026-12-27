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

package com.davils.kiro.application.addon.system.internal

import kotlinx.coroutines.suspendCancellableCoroutine

internal object Granted {
    suspend fun <T : Any> awaited(giveBack: (T) -> Unit, request: (answer: (T?) -> Unit) -> Unit): T? =
        suspendCancellableCoroutine { waiting ->
            request { found -> waiting.resume(found) { _, late, _ -> late?.let(giveBack) } }
        }

    override fun toString(): String = "Granted"
}
