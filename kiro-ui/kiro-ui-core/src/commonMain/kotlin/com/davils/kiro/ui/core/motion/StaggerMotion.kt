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

package com.davils.kiro.ui.core.motion

import androidx.compose.runtime.Immutable
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/**
 * How the items of a list appear one after the other.
 *
 * @property step the delay between two items.
 * @property limit the number of items that are delayed; every later item appears with the last of them.
 * @since 1.0.0
 */
@Immutable
public class StaggerMotion(
    public val step: Duration = 28.milliseconds,
    public val limit: Int = 12,
) {
    init {
        require(limit >= 0) { "The limit of a stagger must not be negative" }
    }

    /**
     * Returns a copy of this [StaggerMotion] with the given values replaced and every other value kept.
     *
     * @param step the new value of [step].
     * @param limit the new value of [limit].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(step: Duration = this.step, limit: Int = this.limit): StaggerMotion = StaggerMotion(
        step = step,
        limit = limit,
    )

    override fun equals(other: Any?): Boolean = other is StaggerMotion && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "StaggerMotion(" +
        "step=$step, " +
        "limit=$limit)"

    private fun values(): List<Any?> = listOf(
        step,
        limit,
    )
}
