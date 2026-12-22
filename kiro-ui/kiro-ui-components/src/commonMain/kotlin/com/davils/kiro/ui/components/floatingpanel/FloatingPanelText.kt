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

package com.davils.kiro.ui.components.floatingpanel

import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.floating.FloatPlacement
import com.davils.kiro.ui.components.texts.ComponentTexts

private val places: Map<FloatPlacement, Message> = mapOf(
    FloatPlacement.TopStart to ComponentTexts.floatingPanel.topLeft,
    FloatPlacement.TopEnd to ComponentTexts.floatingPanel.topRight,
    FloatPlacement.Center to ComponentTexts.floatingPanel.center,
    FloatPlacement.BottomStart to ComponentTexts.floatingPanel.bottomLeft,
    FloatPlacement.BottomEnd to ComponentTexts.floatingPanel.bottomRight,
)

internal class FloatingPanelText(private val formats: Formats) {
    fun handle(title: String): String = ComponentTexts.floatingPanel.handle(title = title).text(formats)

    fun move(placement: FloatPlacement): String = places.getValue(placement).text(formats)

    override fun equals(other: Any?): Boolean = other is FloatingPanelText && formats == other.formats

    override fun hashCode(): Int = formats.hashCode()
}
