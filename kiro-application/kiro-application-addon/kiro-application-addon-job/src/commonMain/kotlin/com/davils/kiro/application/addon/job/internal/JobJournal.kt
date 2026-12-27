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

package com.davils.kiro.application.addon.job.internal

import com.davils.kaddon.core.addon.AddonContext
import com.davils.kiro.application.addon.job.JobsEvent
import com.davils.konfetti.core.publish.Emitter
import com.davils.kore.core.failure.isolated
import com.davils.kore.kheck.LogLevel
import com.davils.kore.kheck.log
import com.davils.kore.kheck.record.LogEventBuilder

internal class JobJournal(private val context: AddonContext) {
    private val emitter: Emitter<JobsEvent> = Emitter(context.events, JobsEvent.TOPIC)

    fun emit(event: () -> JobsEvent) {
        val _ = emitter.emit(event)
    }

    fun write(level: LogLevel, event: LogEventBuilder.() -> String) {
        val _ = isolated { context.logger.log(level) { event() } }
    }

    companion object {
        const val JOB: String = "job"
    }
}
