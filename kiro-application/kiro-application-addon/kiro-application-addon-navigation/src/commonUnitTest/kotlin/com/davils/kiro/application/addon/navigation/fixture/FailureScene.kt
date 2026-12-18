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

package com.davils.kiro.application.addon.navigation.fixture

import com.davils.kaddon.core.Host
import com.davils.kaddon.testing.RecordingLogger
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.knot.failure.UnexpectedFailure
import kotlinx.coroutines.flow.StateFlow

private const val CONTAINED: String = "Code of the application failed and was contained"

internal class FailureScene(
    val host: Host,
    private val logger: RecordingLogger,
    val reported: StateFlow<List<UnexpectedFailure>>,
) {
    val window: WindowHandle
        get() {
            val windows = host.router.windows
            return windows.windows.value.first()
        }

    suspend fun awaitReport(origin: String) {
        val _ = reported.awaiting { found -> found.any { failure -> "${failure.origin}" == origin } }
    }

    fun calls(): List<String> = fieldsOf("call")

    fun causes(): List<String> = fieldsOf("cause")

    fun text(): String = logger.records.joinToString { record -> record.message + record.fields }

    private fun fieldsOf(name: String): List<String> {
        val contained = logger.records.filter { record -> record.message == CONTAINED }
        return contained.map { record -> "${record.fields[name]}".removeSurrounding("\"") }
    }
}
