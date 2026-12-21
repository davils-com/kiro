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

package com.davils.kiro.ui.media.device

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size

internal class PhoneGeometry(private val width: Float, private val height: Float, look: PhoneLook) {
    val depth: Float = width * look.buttonDepth / (1f + 2f * look.buttonDepth)
    val body: Rect = Rect(left = depth, top = 0f, right = width - depth, bottom = height)
    val bodyRadius: Float = body.width * look.cornerRadius
    private val bezel: Float = body.width * look.bezel
    val screen: Rect = body.deflate(bezel)
    val screenRadius: Float = (bodyRadius - bezel).coerceAtLeast(0f)
    val cutout: Rect = Rect(
        offset = Offset(
            x = body.center.x - body.width * look.cutout.width / 2f,
            y = screen.top + body.width * look.cutoutTop,
        ),
        size = Size(width = body.width * look.cutout.width, height = body.width * look.cutout.height),
    )

    fun button(button: PhoneButton): Rect {
        val top = height * button.offset
        val bottom = top + height * button.length
        if (button.edge == PhoneEdge.Left) return Rect(left = 0f, top = top, right = body.left + depth, bottom = bottom)
        return Rect(left = body.right - depth, top = top, right = width, bottom = bottom)
    }
}
