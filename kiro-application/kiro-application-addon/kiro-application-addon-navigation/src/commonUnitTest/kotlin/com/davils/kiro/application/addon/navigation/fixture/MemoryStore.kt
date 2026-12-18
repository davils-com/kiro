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

package com.davils.kiro.application.addon.navigation.fixture

import com.davils.kiro.application.addon.navigation.state.SnapshotStore
import kotlinx.coroutines.flow.MutableStateFlow

internal class MemoryStore(text: String? = null, private val failure: Throwable? = null) : SnapshotStore {
    val text: MutableStateFlow<String?> = MutableStateFlow(text)

    override suspend fun load(): String? {
        failure?.let { cause -> throw cause }
        return text.value
    }

    override suspend fun save(text: String) {
        failure?.let { cause -> throw cause }
        this.text.value = text
    }
}
