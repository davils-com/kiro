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

package com.davils.kiro.ui.data.kanban

import androidx.compose.runtime.Immutable

/**
 * A card of a [Kanban] board, such as a task or an issue.
 *
 * @property id the identifier of the card, unique on the whole board.
 * @property title the title of the card, which also names it to a screen reader.
 * @property description a line about the card below its title; empty for none.
 * @since 1.0.0
 */
@Immutable
public class KanbanCard(public val id: String, public val title: String, public val description: String = "") {
    /**
     * Returns a copy of this [KanbanCard] with the given values replaced and every other value kept.
     *
     * @param id the new value of [id].
     * @param title the new value of [title].
     * @param description the new value of [description].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        id: String = this.id,
        title: String = this.title,
        description: String = this.description,
    ): KanbanCard = KanbanCard(id = id, title = title, description = description)

    override fun equals(other: Any?): Boolean = other is KanbanCard && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "KanbanCard(id=$id, title=$title, description=$description)"

    private fun values(): List<Any> = listOf(id, title, description)
}
