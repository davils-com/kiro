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

package com.davils.kiro.application.addon.navigation.state.internal

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.internal.Names
import com.davils.kiro.application.addon.navigation.state.SnapshotRefusal
import com.davils.kiro.application.addon.navigation.window.WindowGeometry
import com.davils.kore.core.outcome.Outcome

internal object PlaceFormat {
    private const val SPACE: Char = ' '

    fun read(
        lines: List<String>,
        geometry: (String) -> WindowGeometry?,
    ): Outcome<Map<String, WindowGeometry>, SnapshotRefusal> {
        val places = lines.associate { line ->
            line.substringBefore(SPACE) to geometry(line.substringAfter(delimiter = SPACE, missingDelimiterValue = ""))
        }
        val refusal = SnapshotRefusal.TooManyPlaces.takeIf { lines.size > Limits.MAX_PLACES }
            ?: SnapshotRefusal.InvalidKind.takeUnless { places.keys.all(Names.DESTINATION::matches) }
            ?: SnapshotRefusal.InvalidGeometry.takeIf { places.values.any { found -> found == null } }
            ?: SnapshotRefusal.Malformed.takeIf { places.size < lines.size }
        if (refusal != null) return Outcome.Failure(refusal)
        return Outcome.Success(places.mapNotNull { (kind, found) -> found?.let { kind to it } }.toMap())
    }
}
