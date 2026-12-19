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

package com.davils.kiro.translation.core.format

/**
 * How the hours of a day are counted.
 *
 * @since 1.0.0
 */
public enum class HourCycle {
    /**
     * As the region of the user does it.
     *
     * @since 1.0.0
     */
    Auto,

    /**
     * From 1 to 12 with the part of the day.
     *
     * @since 1.0.0
     */
    TwelveHours,

    /**
     * From 0 to 23.
     *
     * @since 1.0.0
     */
    TwentyFourHours,
}
