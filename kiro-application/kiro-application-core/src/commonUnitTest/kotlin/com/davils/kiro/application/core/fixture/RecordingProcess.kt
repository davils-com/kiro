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

package com.davils.kiro.application.core.fixture

import com.davils.kiro.application.core.process.ApplicationProcess
import com.davils.kiro.application.core.process.ProcessContext
import com.davils.kiro.application.core.process.ProcessProvider
import com.davils.knot.failure.FailureHandler
import com.davils.knot.failure.FailureHandlerBuilder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

internal class RecordingProcess(
    private val reserved: String? = null,
    private val releaseFailure: Throwable? = null,
) : ProcessProvider, ApplicationProcess {
    private val recorded: MutableStateFlow<List<String>> = MutableStateFlow(emptyList())

    val steps: List<String> get() = recorded.value

    var context: ProcessContext? = null
        private set

    var failures: FailureHandler? = null
        private set

    override fun bind(context: ProcessContext): ApplicationProcess {
        this.context = context
        record("bind")
        reserved?.let(context::reserved)
        return this
    }

    override fun endOnFatal(builder: FailureHandlerBuilder) {
        record("end-on-fatal")
    }

    override fun report(failures: FailureHandler) {
        this.failures = failures
        record("report")
    }

    override fun release() {
        record("release")
        releaseFailure?.let { cause -> throw cause }
    }

    fun record(step: String) {
        recorded.update { found -> found + step }
    }
}
