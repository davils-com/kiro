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

package com.davils.kiro.ui.components.actionbar

import androidx.compose.runtime.Composable

internal class ActionBarScopeImpl(private val style: ActionBarStyle, private val onClose: () -> Unit) : ActionBarScope {
    private val collected = mutableListOf<ActionBarEntry>()

    val entries: List<ActionBarEntry> get() = collected.toList()

    override fun selection(count: Int) {
        collected += passive(ActionBarPart.Selection) {
            ActionBarSelection(count = count, style = style)
        }
    }

    override fun content(key: Any?, content: @Composable () -> Unit) {
        collected += passive(key = key, content = content)
    }

    override fun action(enabled: Boolean, key: Any?, content: @Composable () -> Unit) {
        collected += ActionBarEntry(key = key, isStop = true, isEnabled = enabled, content = content)
    }

    override fun separator() {
        collected += passive(ActionBarPart.Separator) { ActionBarSeparator(style = style) }
    }

    override fun close(content: (@Composable (onClose: () -> Unit) -> Unit)?) {
        val closing = onClose
        val look = style
        val button = content ?: { close -> ActionBarClose(onClick = close, style = look) }
        collected += ActionBarEntry(key = ActionBarPart.Close, isStop = true, isEnabled = true) { button(closing) }
    }

    private fun passive(key: Any?, content: @Composable () -> Unit): ActionBarEntry =
        ActionBarEntry(key = key, isStop = false, isEnabled = false, content = content)
}
