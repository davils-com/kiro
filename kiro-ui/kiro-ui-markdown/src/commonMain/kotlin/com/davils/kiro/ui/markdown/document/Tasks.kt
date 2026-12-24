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

package com.davils.kiro.ui.markdown.document

private const val OPEN: String = "[ ]"
private const val DONE: String = "[x]"

/**
 * Checks or clears a task in the text of a document.
 *
 * @param item the task, from the document that was read from this text.
 * @param isChecked whether the task is done.
 * @return the text with the changed task, or this text if [item] is no task of it.
 * @since 1.0.0
 */
public fun String.withTask(item: ListItem, isChecked: Boolean): String {
    val start = indexOf(char = '[', startIndex = item.range.start)
    val end = start + OPEN.length
    val isInside = start >= 0 && end <= minOf(a = item.range.end, b = length)
    if (item.isChecked == null || !isInside || this[end - 1] != ']') return this
    val mark = DONE.takeIf { isChecked } ?: OPEN
    return replaceRange(startIndex = start, endIndex = end, replacement = mark)
}
