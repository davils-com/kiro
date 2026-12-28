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

package com.davils.kiro.ui.window.frame

import androidx.compose.ui.Alignment
import com.davils.kore.core.annotation.DavilsInternal
import java.awt.Cursor

/**
 * An edge or a corner of a window that the pointer holds to resize it.
 *
 * @since 1.0.0
 */
@DavilsInternal
public enum class ResizeEdge(
    internal val isLeft: Boolean,
    internal val isTop: Boolean,
    internal val isRight: Boolean,
    internal val isBottom: Boolean,
    internal val zone: ResizeZone,
    internal val cursor: Int,
    internal val alignment: Alignment,
) {
    /**
     * The upper edge.
     *
     * @since 1.0.0
     */
    North(
        isLeft = false,
        isTop = true,
        isRight = false,
        isBottom = false,
        zone = ResizeZone.Row,
        cursor = Cursor.N_RESIZE_CURSOR,
        alignment = Alignment.TopCenter,
    ),

    /**
     * The lower edge.
     *
     * @since 1.0.0
     */
    South(
        isLeft = false,
        isTop = false,
        isRight = false,
        isBottom = true,
        zone = ResizeZone.Row,
        cursor = Cursor.S_RESIZE_CURSOR,
        alignment = Alignment.BottomCenter,
    ),

    /**
     * The left edge.
     *
     * @since 1.0.0
     */
    West(
        isLeft = true,
        isTop = false,
        isRight = false,
        isBottom = false,
        zone = ResizeZone.Column,
        cursor = Cursor.W_RESIZE_CURSOR,
        alignment = Alignment.CenterStart,
    ),

    /**
     * The right edge.
     *
     * @since 1.0.0
     */
    East(
        isLeft = false,
        isTop = false,
        isRight = true,
        isBottom = false,
        zone = ResizeZone.Column,
        cursor = Cursor.E_RESIZE_CURSOR,
        alignment = Alignment.CenterEnd,
    ),

    /**
     * The upper left corner.
     *
     * @since 1.0.0
     */
    NorthWest(
        isLeft = true,
        isTop = true,
        isRight = false,
        isBottom = false,
        zone = ResizeZone.Corner,
        cursor = Cursor.NW_RESIZE_CURSOR,
        alignment = Alignment.TopStart,
    ),

    /**
     * The upper right corner.
     *
     * @since 1.0.0
     */
    NorthEast(
        isLeft = false,
        isTop = true,
        isRight = true,
        isBottom = false,
        zone = ResizeZone.Corner,
        cursor = Cursor.NE_RESIZE_CURSOR,
        alignment = Alignment.TopEnd,
    ),

    /**
     * The lower left corner.
     *
     * @since 1.0.0
     */
    SouthWest(
        isLeft = true,
        isTop = false,
        isRight = false,
        isBottom = true,
        zone = ResizeZone.Corner,
        cursor = Cursor.SW_RESIZE_CURSOR,
        alignment = Alignment.BottomStart,
    ),

    /**
     * The lower right corner.
     *
     * @since 1.0.0
     */
    SouthEast(
        isLeft = false,
        isTop = false,
        isRight = true,
        isBottom = true,
        zone = ResizeZone.Corner,
        cursor = Cursor.SE_RESIZE_CURSOR,
        alignment = Alignment.BottomEnd,
    ),
}
