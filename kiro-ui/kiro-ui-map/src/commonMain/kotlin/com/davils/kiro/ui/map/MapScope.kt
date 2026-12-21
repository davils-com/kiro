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

import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier

/**
 * The scope of the content of a [Map], in which a [Marker], a [Route] or any other content is placed on the map.
 *
 * @since 1.0.0
 */
@Stable
public interface MapScope {
    /**
     * Places this content on the map so that the middle of its bottom edge lies at [point], and keeps it there while
     * the map moves and zooms.
     *
     * @param point the place the content stands on.
     * @return this modifier, followed by the place.
     * @since 1.0.0
     */
    public fun Modifier.at(point: GeoPoint): Modifier
}
