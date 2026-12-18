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

package com.davils.kiro.application.addon.navigation

import com.davils.kore.core.annotation.DavilsDsl
import com.davils.kore.core.dsl.ValidatingBuilder
import kotlin.time.Duration

/**
 * Describes the [Timeouts] of a navigation. Each timeout must be positive and at most [Limits.MAX_TIMEOUT].
 *
 * Not thread-safe; it lives for one description.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class TimeoutsBuilder internal constructor() : ValidatingBuilder<Timeouts>() {
    override val subject: String get() = "timeouts"

    /**
     * How long one route guard may take; 5 seconds by default.
     *
     * @since 1.0.0
     */
    public var guard: Duration = Timeouts.DEFAULT_GUARD
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * How long one leave guard may take, a question to the user included; 2 minutes by default.
     *
     * @since 1.0.0
     */
    public var leave: Duration = Timeouts.DEFAULT_LEAVE
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * How long one handler of the close of an entry may take; 5 seconds by default.
     *
     * @since 1.0.0
     */
    public var close: Duration = Timeouts.DEFAULT_CLOSE
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * How long one run of a pipeline of the navigation may take; 3 minutes by default.
     *
     * @since 1.0.0
     */
    public var pipeline: Duration = Timeouts.DEFAULT_PIPELINE
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * How long one load or save of the snapshot store may take; 5 seconds by default.
     *
     * @since 1.0.0
     */
    public var store: Duration = Timeouts.DEFAULT_STORE
        set(value) {
            checkOpen()
            field = value
        }

    override fun assemble(): Timeouts = Timeouts(
        guard = guard,
        leave = leave,
        close = close,
        pipeline = pipeline,
        store = store,
    )
}
