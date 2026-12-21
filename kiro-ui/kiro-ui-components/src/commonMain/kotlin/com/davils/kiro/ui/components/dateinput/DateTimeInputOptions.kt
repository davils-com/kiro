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

package com.davils.kiro.ui.components.dateinput

import androidx.compose.runtime.Immutable
import kotlinx.datetime.LocalDateTime

private const val NONE: String = "none"

/**
 * How exact a [DateTimeInput] is and which moments it takes.
 *
 * @property granularity the smallest part the field shows.
 * @property min the earliest moment the field takes, or `null` for no limit.
 * @property max the latest moment the field takes, or `null` for no limit.
 * @since 1.0.0
 */
@Immutable
public class DateTimeInputOptions(
    public val granularity: DateGranularity = DateGranularity.Minute,
    public val min: LocalDateTime? = null,
    public val max: LocalDateTime? = null,
) {
    /**
     * Returns a copy of this [DateTimeInputOptions] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        granularity: DateGranularity = this.granularity,
        min: LocalDateTime? = this.min,
        max: LocalDateTime? = this.max,
    ): DateTimeInputOptions = DateTimeInputOptions(
        granularity = granularity,
        min = min,
        max = max,
    )

    override fun equals(other: Any?): Boolean = other is DateTimeInputOptions && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "DateTimeInputOptions(" +
        "granularity=$granularity, " +
        "min=${min ?: NONE}, " +
        "max=${max ?: NONE})"

    private fun values(): List<Any?> = listOf(
        granularity,
        min,
        max,
    )
}
