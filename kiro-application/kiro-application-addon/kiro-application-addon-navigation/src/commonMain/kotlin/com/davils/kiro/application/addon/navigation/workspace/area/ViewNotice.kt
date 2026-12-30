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

package com.davils.kiro.application.addon.navigation.workspace.area

import androidx.compose.runtime.Immutable
import com.davils.kiro.ui.icons.IconGraphic

/**
 * What a [ViewPlaceholder] says about a view without pages.
 *
 * @property icon the icon above the title, or `null` for none.
 * @property title what is wrong.
 * @property description what it means for the user.
 * @since 1.0.0
 */
@Immutable
public class ViewNotice(
    public val icon: IconGraphic?,
    public val title: String,
    public val description: String,
) {
    /**
     * Returns a copy of this [ViewNotice] with the given values replaced and every other value kept.
     *
     * @param icon the new value of [icon].
     * @param title the new value of [title].
     * @param description the new value of [description].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        icon: IconGraphic? = this.icon,
        title: String = this.title,
        description: String = this.description,
    ): ViewNotice = ViewNotice(icon = icon, title = title, description = description)

    override fun equals(other: Any?): Boolean = other is ViewNotice && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ViewNotice(icon=${icon ?: "null"}, title=$title, description=$description)"

    private fun values(): List<Any?> = listOf(icon, title, description)
}
