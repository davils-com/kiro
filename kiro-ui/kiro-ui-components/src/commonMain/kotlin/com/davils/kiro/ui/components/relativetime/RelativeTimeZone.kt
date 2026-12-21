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
import kotlinx.datetime.UtcOffset

/**
 * A zone of a [RelativeTime]: the label of its row and how far its time lies from UTC.
 *
 * The offset is fixed: it does not follow daylight saving time, so hand over the offset that holds now.
 *
 * @property label the label of the row, such as the name of a city.
 * @property offset the distance of the time of the zone from UTC.
 * @since 1.0.0
 */
@Immutable
public class RelativeTimeZone(public val label: String, public val offset: UtcOffset) {
    /**
     * Returns a copy of this [RelativeTimeZone] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(label: String = this.label, offset: UtcOffset = this.offset): RelativeTimeZone =
        RelativeTimeZone(label = label, offset = offset)

    override fun equals(other: Any?): Boolean =
        other is RelativeTimeZone && label == other.label && offset == other.offset

    override fun hashCode(): Int = listOf(label, offset).hashCode()

    override fun toString(): String = "RelativeTimeZone(label=$label, offset=$offset)"
}
