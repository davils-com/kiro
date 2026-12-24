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

package com.davils.kiro.ui.diagram.flow.internal

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import com.davils.kiro.ui.diagram.level.internal.LevelItem
import com.davils.kiro.ui.diagram.level.internal.LevelPin
import com.davils.kiro.ui.diagram.level.internal.LevelPlan
import com.davils.kiro.ui.diagram.model.internal.FlowDirection

internal class Axes(private val direction: FlowDirection) {
    fun itemOf(size: Size): LevelItem {
        val sideways = LevelItem(across = size.height, along = size.width).takeIf { direction.isSideways }
        return sideways ?: LevelItem(across = size.width, along = size.height)
    }

    fun sizeOf(plan: LevelPlan): Size = Size(width = plan.along, height = plan.across).takeIf { direction.isSideways }
        ?: Size(width = plan.across, height = plan.along)

    fun shiftOf(port: Offset, size: Size): Float {
        val shift = port - Offset(x = size.width / 2, y = size.height / 2)
        return shift.y.takeIf { direction.isSideways } ?: shift.x
    }

    fun pointOf(point: Offset, plan: LevelPlan): Offset {
        val along = (plan.along - point.y).takeIf { direction.isBackward } ?: point.y
        return Offset(x = along, y = point.x).takeIf { direction.isSideways } ?: Offset(x = point.x, y = along)
    }

    fun borderOf(point: Offset, size: Size, side: LevelPin): Offset {
        val far = LevelPin.First.takeIf { direction.isBackward } ?: LevelPin.Last
        val isFar = side == far
        val across = size.width.takeIf { isFar } ?: 0f
        val along = size.height.takeIf { isFar } ?: 0f
        return Offset(x = across, y = point.y).takeIf { direction.isSideways } ?: Offset(x = point.x, y = along)
    }
}
