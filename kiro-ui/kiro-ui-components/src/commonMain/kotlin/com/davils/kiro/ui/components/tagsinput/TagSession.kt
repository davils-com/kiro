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

package com.davils.kiro.ui.components.tagsinput

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.davils.kiro.ui.components.primitive.item.ItemKey
import com.davils.kiro.ui.components.primitive.item.ItemPlace
import com.davils.kiro.ui.components.primitive.item.itemKeysOf

private const val SEPARATOR: String = ", "
private const val SENTENCE: String = ". "

@Stable
internal class TagSession(private var style: TagsInputStyle) {
    private val marked = ItemPlace()

    var text: String by mutableStateOf("")
        private set

    var highlighted: Int? by marked::index
        private set

    val highlightedKey: ItemKey? get() = marked.key

    var keys: List<ItemKey> = emptyList()
        private set

    var said: String by mutableStateOf("")
        private set

    var commits: Int by mutableIntStateOf(0)
        private set

    private var tags: List<String> = emptyList()
    private var editor: TagEditor = TagEditor(TagsInputOptions())
    private var onTagsChange: (List<String>) -> Unit = {}

    fun bind(tags: List<String>, editor: TagEditor, style: TagsInputStyle, onTagsChange: (List<String>) -> Unit) {
        hold(tags)
        this.editor = editor
        this.style = style
        this.onTagsChange = onTagsChange
    }

    fun typed(value: String) {
        highlighted = null
        if (!editor.isSplit(text = value, before = text)) {
            text = value
            return
        }
        commit(value)
    }

    fun submit(): Boolean {
        if (text.isBlank()) return false
        commit(text)
        return true
    }

    fun erase(): Boolean {
        if (text.isNotEmpty() || tags.isEmpty()) return false
        val index = highlighted
        if (index == null) highlighted = tags.lastIndex
        if (index != null) remove(index)
        return true
    }

    fun delete(): Boolean {
        val index = highlighted ?: return false
        val next = editor.afterRemoval(index = index, count = tags.size)
        remove(index)
        highlighted = next
        return true
    }

    fun step(isForward: Boolean): Boolean {
        val isIdle = highlighted == null && (isForward || text.isNotEmpty())
        if (isIdle || tags.isEmpty()) return false
        highlighted = editor.stepped(highlighted = highlighted, count = tags.size, isForward = isForward)
        return true
    }

    fun release(): Boolean {
        val isHeld = highlighted != null
        highlighted = null
        return isHeld
    }

    fun remove(index: Int) {
        val tag = tags.getOrNull(index) ?: return
        highlighted = null
        said = style.removed(tag)
        change(tags.filterIndexed { position, _ -> position != index })
    }

    fun clear() {
        highlighted = null
        text = ""
        said = style.cleared
        change(emptyList())
    }

    private fun commit(value: String) {
        val (next, refused) = editor.merged(tags = tags, pieces = editor.pieces(value))
        val added = next.drop(tags.size)
        commits += 1
        val missing = refused.filterNot { piece -> piece in next }
        text = editor.joined(missing.ifEmpty { refused.takeIf { added.isEmpty() }.orEmpty() })
        said = spoken(added = added, refused = refused)
        if (added.isNotEmpty()) change(next)
    }

    private fun spoken(added: List<String>, refused: List<String>): String {
        val taken = style.added(added.joinToString(separator = SEPARATOR)).takeIf { added.isNotEmpty() }
        val denied = style.refused(refused.joinToString(separator = SEPARATOR)).takeIf { refused.isNotEmpty() }
        val parts = listOfNotNull(taken, denied)
        return parts.joinToString(separator = SENTENCE).ifEmpty { said }
    }

    private fun change(next: List<String>) {
        hold(next)
        onTagsChange(next)
    }

    private fun hold(next: List<String>) {
        if (next == tags) return
        tags = next.toList()
        keys = itemKeysOf(next)
        marked.bind(keys)
    }

    override fun toString(): String = "TagSession(isHighlighting=${highlighted != null})"
}
