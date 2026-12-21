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

package com.davils.kiro.ui.components.dateinput

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
internal class SegmentLook(val layout: DateLayout, val style: DateInputStyle, val isInvalid: Boolean) {
    fun colorOf(isFocused: Boolean, isFilled: Boolean): Color {
        val resting = Color.Unspecified.takeIf { isFilled } ?: style.placeholderColor
        return style.focusContent.takeIf { isFocused } ?: resting
    }

    override fun equals(other: Any?): Boolean =
        other is SegmentLook && layout == other.layout && style == other.style && isInvalid == other.isInvalid

    override fun hashCode(): Int = layout.hashCode() + style.hashCode() + isInvalid.hashCode()
}
