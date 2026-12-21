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

package com.davils.kiro.ui.data.datalist

import androidx.compose.runtime.Composable
import com.davils.kiro.ui.components.text.Text

internal class DataListScopeImpl : DataListScope {
    private val collected = mutableListOf<DataListEntry>()

    val entries: List<DataListEntry> get() = collected.toList()

    override fun item(label: @Composable () -> Unit, value: @Composable () -> Unit) {
        collected += DataListEntry(label = label, value = value)
    }

    override fun item(label: String, value: @Composable () -> Unit) {
        item(label = { Text(text = label) }, value = value)
    }

    override fun item(label: String, value: String) {
        item(label = label, value = { Text(text = value) })
    }
}
