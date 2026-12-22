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

package com.davils.kiro.ui.components.relativetime

import androidx.compose.runtime.Immutable
import com.davils.kore.core.failure.isolated
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.UtcOffset
import kotlinx.datetime.asTimeZone
import kotlinx.datetime.offsetIn
import kotlin.time.Instant

/**
 * A zone of a [RelativeTime]: the label of its row and the rules that say how far its time lies from UTC.
 *
 * @property label the label of the row, such as the name of a city.
 * @property timeZone the time zone, which follows daylight saving time when it was made from a name such as
 * `Europe/Berlin`.
 * @since 1.0.0
 */
@Immutable
public class RelativeTimeZone(public val label: String, public val timeZone: TimeZone) {
    /**
     * Creates a zone whose distance from UTC never changes.
     *
     * @param label the label of the row, such as the name of a city.
     * @param offset the distance of the time of the zone from UTC.
     * @since 1.0.0
     */
    public constructor(label: String, offset: UtcOffset) : this(label = label, timeZone = offset.asTimeZone())

    /**
     * Returns how far the time of this zone lies from UTC.
     *
     * @param instant the moment asked for, since daylight saving time changes the distance.
     * @return the distance from UTC.
     * @since 1.0.0
     */
    public fun offsetAt(instant: Instant): UtcOffset = instant.offsetIn(timeZone)

    /**
     * Returns a copy of this [RelativeTimeZone] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(label: String = this.label, timeZone: TimeZone = this.timeZone): RelativeTimeZone =
        RelativeTimeZone(label = label, timeZone = timeZone)

    override fun equals(other: Any?): Boolean =
        other is RelativeTimeZone && label == other.label && timeZone == other.timeZone

    override fun hashCode(): Int = listOf(label, timeZone).hashCode()

    override fun toString(): String = "RelativeTimeZone(label=$label, timeZone=${timeZone.id})"

    /**
     * Creates zones from the names of the time zone database.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * Returns the zone with a name of the time zone database, or one with a fixed distance from UTC where the
         * platform does not know the name.
         *
         * A browser has no such database unless the application brings one, so [fallback] is what it shows.
         *
         * @param label the label of the row, such as the name of a city.
         * @param id the name of the time zone, such as `Europe/Berlin`.
         * @param fallback the distance from UTC that holds without a database.
         * @return the zone.
         * @since 1.0.0
         */
        public fun of(label: String, id: String, fallback: UtcOffset): RelativeTimeZone {
            val known = isolated { TimeZoneContext.System.get(id) }
            return RelativeTimeZone(label = label, timeZone = known.getOrNull() ?: fallback.asTimeZone())
        }
    }
}
