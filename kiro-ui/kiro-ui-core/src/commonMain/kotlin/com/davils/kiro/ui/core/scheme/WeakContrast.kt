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

package com.davils.kiro.ui.core.scheme

import androidx.compose.runtime.Immutable
import com.davils.kiro.ui.core.color.ColorRole

/**
 * Two roles of a [ColorScheme] that are hard to tell apart.
 *
 * @property front the role in front, such as that of a text.
 * @property back the role behind it.
 * @property contrast how strongly they stand out from each other, as
 * [contrastTo][com.davils.kiro.ui.core.color.contrastTo] measures it.
 * @property required the contrast they should have.
 * @since 1.0.0
 */
@Immutable
public class WeakContrast(
    public val front: ColorRole,
    public val back: ColorRole,
    public val contrast: Float,
    public val required: Float,
) {
    override fun equals(other: Any?): Boolean = other is WeakContrast && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "WeakContrast(front=$front, back=$back, contrast=$contrast, required=$required)"

    private fun values(): List<Any> = listOf(front, back, contrast, required)
}
