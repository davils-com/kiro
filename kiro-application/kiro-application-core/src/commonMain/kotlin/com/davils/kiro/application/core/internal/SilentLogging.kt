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

package com.davils.kiro.application.core.internal

import com.davils.kiro.application.core.logging.ApplicationLogging
import com.davils.knot.shutdown.log.FailureLogging
import com.davils.kore.kheck.Logger
import kotlin.time.Duration

internal object SilentLogging : ApplicationLogging {
    override val logger: Logger get() = Logger.None

    override val failures: FailureLogging get() = FailureLogging.Type

    override val closeTimeout: Duration get() = Duration.ZERO

    override suspend fun close(timeout: Duration): Unit = Unit
}
