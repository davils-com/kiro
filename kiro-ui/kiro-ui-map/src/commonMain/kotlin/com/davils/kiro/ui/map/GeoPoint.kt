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

package com.davils.kiro.ui.map

import androidx.compose.runtime.Immutable

/**
 * A place on the earth by its latitude and its longitude in degrees, as a [Map] shows it.
 *
 * A longitude beyond its range goes around the earth, and a latitude beyond it stays at the edge of the map. A place
 * with a coordinate that is no finite number is nowhere: a map leaves it out.
 *
 * @property latitude the latitude in degrees, north positive, from -90 to 90.
 * @property longitude the longitude in degrees, east positive, from -180 to 180.
 * @since 1.0.0
 */
@Immutable
public class GeoPoint(public val latitude: Double, public val longitude: Double) {
    internal val isPlace: Boolean get() = latitude.isFinite() && longitude.isFinite()

    /**
     * Returns a copy of this [GeoPoint] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(latitude: Double = this.latitude, longitude: Double = this.longitude): GeoPoint =
        GeoPoint(latitude = latitude, longitude = longitude)

    override fun equals(other: Any?): Boolean =
        other is GeoPoint && latitude == other.latitude && longitude == other.longitude

    override fun hashCode(): Int = 31 * latitude.hashCode() + longitude.hashCode()

    override fun toString(): String = "GeoPoint(latitude=$latitude, longitude=$longitude)"
}
