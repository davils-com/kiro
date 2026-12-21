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

package com.davils.kiro.ui.ai.task

import androidx.compose.runtime.Immutable

/**
 * One item of a [Task], such as a step that an assistant took, with the files it touched.
 *
 * @property text the text of the item.
 * @property files the names of the files the item names, each shown as a badge after the text.
 * @since 1.0.0
 */
@Immutable
public class TaskItem(
    public val text: String,
    public val files: List<String> = emptyList(),
) {
    /**
     * Returns a copy of this [TaskItem] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(text: String = this.text, files: List<String> = this.files): TaskItem = TaskItem(
        text = text,
        files = files,
    )

    override fun equals(other: Any?): Boolean = other is TaskItem && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "TaskItem(" +
        "text=$text, " +
        "files=$files)"

    private fun values(): List<Any?> = listOf(
        text,
        files,
    )
}
