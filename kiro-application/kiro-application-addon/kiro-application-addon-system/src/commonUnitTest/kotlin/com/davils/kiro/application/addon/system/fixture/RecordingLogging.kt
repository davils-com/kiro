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

package com.davils.kiro.application.addon.system.fixture

import com.davils.kaddon.testing.RecordingLogger
import com.davils.kiro.application.core.logging.ApplicationLogging
import com.davils.kiro.application.core.logging.LoggingContext
import com.davils.kiro.application.core.logging.LoggingProvider
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

internal class RecordingLogging : LoggingProvider, ApplicationLogging {
    override val closeTimeout: Duration = 3.seconds

    override val logger: RecordingLogger = RecordingLogger()

    val messages: List<String> get() = logger.records.map { record -> record.message }

    fun fieldsOf(message: String): List<Map<String, String>> = logger.records
        .filter { record -> record.message == message }
        .map { record -> record.fields.mapValues { [_, value] -> "$value".removeSurrounding("\"") } }

    override fun open(context: LoggingContext): ApplicationLogging = this

    override suspend fun close(timeout: Duration) = Unit
}
