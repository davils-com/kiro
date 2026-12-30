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

package com.davils.kiro.application.addon.navigation.workspace.internal

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.getAndUpdate

private const val CAUSES: Int = 16

internal class ViewTrace {
    private val composing: MutableStateFlow<String?> = MutableStateFlow(null)
    private val thrown: MutableStateFlow<Thrown?> = MutableStateFlow(null)

    fun begin(view: String) {
        composing.value = view
    }

    fun end() {
        composing.value = null
    }

    inline fun <T> within(view: String, block: () -> T): T {
        val result = runCatching(block)
        result.onFailure { failure -> thrown.value = Thrown(view = view, failure = failure) }
        return result.getOrThrow()
    }

    fun culpritOf(failure: Throwable): String? {
        val causes = generateSequence(failure) { found -> found.cause }
        val found = thrown.getAndUpdate { _ -> null }
        val open = composing.getAndUpdate { _ -> null }
        val traced = found?.takeIf { _ -> causes.take(CAUSES).any { cause -> cause === found.failure } }
        return traced?.view ?: open
    }

    override fun toString(): String = "ViewTrace(composing=${composing.value ?: "null"})"
}
