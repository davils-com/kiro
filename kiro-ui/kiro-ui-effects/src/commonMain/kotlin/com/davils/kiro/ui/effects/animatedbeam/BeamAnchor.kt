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

package com.davils.kiro.ui.effects.animatedbeam

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.neverEqualPolicy
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.LayoutCoordinates

/**
 * An end of an [AnimatedBeam]: the element whose center the beam starts or ends at. Create one with
 * [rememberBeamAnchor] and mark its element with [beamAnchor].
 *
 * @since 1.0.0
 */
@Stable
public class BeamAnchor internal constructor() {
    internal var coordinates: LayoutCoordinates? by mutableStateOf(value = null, policy = neverEqualPolicy())
}
