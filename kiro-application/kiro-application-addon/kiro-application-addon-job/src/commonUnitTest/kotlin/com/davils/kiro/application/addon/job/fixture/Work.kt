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

package com.davils.kiro.application.addon.job.fixture

import kotlinx.coroutines.CompletableDeferred

internal class Work {
    private val release: CompletableDeferred<Unit> = CompletableDeferred()
    private var running: Int = 0

    var started: Int = 0
        private set

    var mostAtOnce: Int = 0
        private set

    suspend fun run() {
        started += 1
        running += 1
        mostAtOnce = maxOf(a = mostAtOnce, b = running)
        try {
            release.await()
        } finally {
            running -= 1
        }
    }

    fun finish() {
        val _ = release.complete(Unit)
    }
}
