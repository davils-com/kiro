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

package com.davils.kiro.ui.window.frame.linux.internal

import com.davils.kiro.ui.window.frame.ResizeEdge

private val clockwise: List<ResizeEdge> = listOf(
    ResizeEdge.NorthWest,
    ResizeEdge.North,
    ResizeEdge.NorthEast,
    ResizeEdge.East,
    ResizeEdge.SouthEast,
    ResizeEdge.South,
    ResizeEdge.SouthWest,
    ResizeEdge.West,
)

internal val moving: Long = clockwise.size.toLong()

internal fun directionOf(edge: ResizeEdge): Long = clockwise.indexOf(edge).toLong()
