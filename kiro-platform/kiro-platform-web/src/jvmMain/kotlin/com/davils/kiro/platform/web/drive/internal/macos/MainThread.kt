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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.web.drive.internal.macos

import com.davils.kiro.platform.foreign.macos.DispatchQueue
import com.davils.kiro.platform.foreign.macos.ObjectiveC
import com.davils.kiro.platform.web.drive.internal.Handover
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

@DavilsPlatformBinding
internal object MainThread {
    val patience: Duration = 30.seconds

    private val queue: DispatchQueue by lazy(DispatchQueue::main)

    fun post(action: () -> Unit) {
        val _ = queue.async { ObjectiveC.pooled(action) }
    }

    fun insist(action: () -> Unit) {
        val _ = queue.async(isRequired = true) { ObjectiveC.pooled(action) }
    }

    suspend fun <T : Any> run(onLost: (T) -> Unit = {}, action: () -> T): T {
        val made = Handover<T> { value -> insist { onLost(value) } }
        insist {
            val result = runCatching(action)
            result.fold(onSuccess = made::give, onFailure = made::fail)
        }
        return made.take(patience)
    }
}
