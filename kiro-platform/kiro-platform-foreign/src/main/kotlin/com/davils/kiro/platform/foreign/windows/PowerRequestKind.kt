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

package com.davils.kiro.platform.foreign.windows

import com.davils.kore.core.annotation.DavilsInternal

/**
 * What a [PowerRequest] keeps awake, as `POWER_REQUEST_TYPE` of `winnt.h` numbers it.
 *
 * @property code the number of the type.
 * @since 1.0.0
 */
@DavilsInternal
public enum class PowerRequestKind(public val code: Int) {
    /**
     * `PowerRequestDisplayRequired`: the display stays on.
     *
     * @since 1.0.0
     */
    DisplayRequired(code = 0),

    /**
     * `PowerRequestSystemRequired`: the system does not sleep when idle.
     *
     * @since 1.0.0
     */
    SystemRequired(code = 1),

    /**
     * `PowerRequestAwayModeRequired`: the system enters away mode instead of sleep.
     *
     * @since 1.0.0
     */
    AwayModeRequired(code = 2),

    /**
     * `PowerRequestExecutionRequired`: the process keeps running.
     *
     * @since 1.0.0
     */
    ExecutionRequired(code = 3),
}
