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

package com.davils.kiro.ui.components.creditcard

private const val HALF: Float = 0.5f
private const val HALF_TURN: Float = 180f

internal class CardTurn(private val progress: Float, private val isTurning: Boolean) {
    fun rotationOf(isBack: Boolean): Float {
        if (!isTurning) return 0f
        val angle = progress * HALF_TURN
        return (angle - HALF_TURN).takeIf { isBack } ?: angle
    }

    fun alphaOf(isBack: Boolean): Float {
        val faded = progress.takeIf { isBack } ?: 1f - progress
        if (!isTurning) return faded
        return 1f.takeIf { isBack == progress > HALF } ?: 0f
    }

    fun isShown(isBack: Boolean): Boolean = alphaOf(isBack) > 0f
}
