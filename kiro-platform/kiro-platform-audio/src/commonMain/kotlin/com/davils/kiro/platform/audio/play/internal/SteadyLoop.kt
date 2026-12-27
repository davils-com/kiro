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

package com.davils.kiro.platform.audio.play.internal

import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.supervisorScope

internal class SteadyLoop(private val step: suspend () -> Unit, private val onError: () -> Unit) {
    private var isBroken = false

    suspend fun run() {
        while (true) round()
    }

    private suspend fun round() = supervisorScope {
        val steps = async(start = CoroutineStart.UNDISPATCHED) { steps() }
        steps.join()
        isBroken = true
    }

    private suspend fun steps() {
        if (isBroken) onError()
        isBroken = false
        while (true) step()
    }
}
