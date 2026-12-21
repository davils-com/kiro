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

package com.davils.kiro.ui.ai.openinchat

import androidx.compose.runtime.Immutable
import com.davils.kiro.ui.components.button.ButtonStyle
import com.davils.kiro.ui.components.menu.MenuStyle
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look and the texts of an [OpenInChat] menu.
 *
 * @property trigger the look of the button that opens the menu.
 * @property triggerIcon the icon at the end of the button.
 * @property menu the look of the menu.
 * @property copyIcon the icon of the entry that copies the prompt.
 * @property triggerLabel the text of the button that opens the menu.
 * @property heading the label above the chats in the menu.
 * @property copyLabel the text of the entry that copies the prompt.
 * @since 1.0.0
 */
@Immutable
public class OpenInChatStyle(
    public val trigger: ButtonStyle,
    public val triggerIcon: IconGraphic,
    public val menu: MenuStyle,
    public val copyIcon: IconGraphic,
    public val triggerLabel: String,
    public val heading: String,
    public val copyLabel: String,
) {
    /**
     * Returns a copy of this [OpenInChatStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        trigger: ButtonStyle = this.trigger,
        triggerIcon: IconGraphic = this.triggerIcon,
        menu: MenuStyle = this.menu,
        copyIcon: IconGraphic = this.copyIcon,
        triggerLabel: String = this.triggerLabel,
        heading: String = this.heading,
        copyLabel: String = this.copyLabel,
    ): OpenInChatStyle = OpenInChatStyle(
        trigger = trigger,
        triggerIcon = triggerIcon,
        menu = menu,
        copyIcon = copyIcon,
        triggerLabel = triggerLabel,
        heading = heading,
        copyLabel = copyLabel,
    )

    override fun equals(other: Any?): Boolean = other is OpenInChatStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "OpenInChatStyle(" +
        "trigger=$trigger, " +
        "triggerIcon=$triggerIcon, " +
        "menu=$menu, " +
        "copyIcon=$copyIcon, " +
        "triggerLabel=$triggerLabel, " +
        "heading=$heading, " +
        "copyLabel=$copyLabel)"

    private fun values(): List<Any?> = listOf(
        trigger,
        triggerIcon,
        menu,
        copyIcon,
        triggerLabel,
        heading,
        copyLabel,
    )
}
