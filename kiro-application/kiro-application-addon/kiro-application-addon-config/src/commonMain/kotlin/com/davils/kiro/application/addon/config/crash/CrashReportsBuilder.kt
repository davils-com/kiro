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

package com.davils.kiro.application.addon.config.crash

import com.davils.kore.core.annotation.DavilsDsl
import com.davils.kore.core.dsl.ValidatingBuilder
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days

/**
 * Describes how many crash reports are kept.
 *
 * Not thread-safe: a builder is used only while its block runs.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class CrashReportsBuilder internal constructor() : ValidatingBuilder<CrashReportsConfiguration>() {
    override val subject: String get() = "crash reports"

    /**
     * The most reports that are kept, from 1 to [CrashReportsConfiguration.MAX_KEEP]; 20 by default.
     *
     * @since 1.0.0
     */
    public var keep: Int = DEFAULT_KEEP
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * How long a report is kept, above zero; 30 days by default.
     *
     * @since 1.0.0
     */
    public var maxAge: Duration = DEFAULT_MAX_AGE
        set(value) {
            checkOpen()
            field = value
        }

    override fun assemble(): CrashReportsConfiguration = CrashReportsConfiguration(keep = keep, maxAge = maxAge)

    private companion object {
        const val DEFAULT_KEEP: Int = 20

        val DEFAULT_MAX_AGE: Duration = 30.days
    }
}
