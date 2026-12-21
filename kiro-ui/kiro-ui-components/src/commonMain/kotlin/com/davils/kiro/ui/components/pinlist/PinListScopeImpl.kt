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

package com.davils.kiro.ui.components.pinlist

import androidx.compose.runtime.Composable

internal class PinListScopeImpl<T : Any> : PinListScope<T> {
    private val collected = mutableListOf<PinEntry<T>>()

    val entries: List<PinEntry<T>> get() = collected.toList()

    override fun item(value: T, label: String, enabled: Boolean, content: @Composable () -> Unit) {
        collected += PinEntry(value = value, label = label, isEnabled = enabled, content = content)
    }
}
