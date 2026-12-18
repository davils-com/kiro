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

package com.davils.kiro.application.addon.process.internal

import com.davils.kiro.application.core.process.ApplicationProcess
import com.davils.kiro.application.core.process.ProcessContext
import com.davils.kiro.application.core.process.ProcessProvider
import kotlinx.coroutines.CompletableDeferred

internal class AwaitedProvider(private val provider: ProcessProvider) : ProcessProvider {
    private val binding: CompletableDeferred<ApplicationProcess> = CompletableDeferred()

    override fun bind(context: ProcessContext): ApplicationProcess {
        val bound = runCatching { provider.bind(context) }
        val _ = bound.fold(onSuccess = binding::complete, onFailure = binding::completeExceptionally)
        return bound.getOrThrow()
    }

    suspend fun bound(): ApplicationProcess = binding.await()
}
