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

package com.davils.kiro.ui.data.gantt

/**
 * The unit of the time line of a [Gantt] chart: what one column stands for.
 *
 * @since 1.0.0
 */
public enum class GanttRange {
    /**
     * A column is a day, and the months stand above the days.
     *
     * @since 1.0.0
     */
    Daily,

    /**
     * A column is a month.
     *
     * @since 1.0.0
     */
    Monthly,

    /**
     * A column is a quarter of a year.
     *
     * @since 1.0.0
     */
    Quarterly,
}
