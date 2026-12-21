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
import androidx.compose.ui.graphics.painter.Painter

/**
 * Where the tiles of a [Map] come from: the application paints a tile or hands one over that it loaded, for instance
 * from a tile server it chose, and the map draws it. The module loads nothing itself.
 *
 * Tiles follow the scheme of Web Mercator: at zoom level `zoom` the world has `2^zoom` columns and rows, counted from
 * the west and from the north. The map asks while it draws, so the source answers at once from what it holds; a source
 * that loads in the background returns `null` until the tile is there, keeps its tiles in snapshot state and lets the
 * map draw again when one arrives. The map draws a grid in place of a missing tile.
 *
 * @since 1.0.0
 */
@Stable
public fun interface MapTileSource {
    /**
     * Returns the tile at [x] and [y] of [zoom], or `null` while there is none.
     *
     * @param x the column of the tile, from 0 in the west.
     * @param y the row of the tile, from 0 in the north.
     * @param zoom the zoom level of the tile.
     * @return the tile, painted into the square of a tile, or `null`.
     * @since 1.0.0
     */
    public fun tileOf(x: Int, y: Int, zoom: Int): Painter?

    /**
     * Holds the source of a map without tiles.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * A source without tiles: the map shows its grid alone.
         *
         * @since 1.0.0
         */
        public val None: MapTileSource = MapTileSource { _, _, _ -> null }
    }
}
