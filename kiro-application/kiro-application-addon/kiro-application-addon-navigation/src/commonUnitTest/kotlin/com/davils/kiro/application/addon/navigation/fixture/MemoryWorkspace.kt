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

import com.davils.kiro.application.addon.navigation.state.SnapshotRefusal
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceRecord
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceStore
import com.davils.kore.core.outcome.getOrNull
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

internal class MemoryWorkspace(record: WorkspaceRecord? = null) : WorkspaceStore {
    val record: MutableStateFlow<WorkspaceRecord?> = MutableStateFlow(record)
    val saves: MutableStateFlow<Int> = MutableStateFlow(0)
    val refused: MutableStateFlow<List<WorkspaceRecord>> = MutableStateFlow(emptyList())
    val failure: MutableStateFlow<Throwable?> = MutableStateFlow(null)
    val refusing: MutableStateFlow<Throwable?> = MutableStateFlow(null)

    val links: Int
        get() {
            val views = record.value?.views.orEmpty()
            return views.sumOf { view -> view.links.size }
        }

    constructor(text: String) : this(checkNotNull(WorkspaceRecord.parse(text).getOrNull()))

    override suspend fun load(): WorkspaceRecord? {
        failure.value?.let { cause -> throw cause }
        return record.value
    }

    override suspend fun save(record: WorkspaceRecord) {
        failure.value?.let { cause -> throw cause }
        this.record.value = record
        saves.update { count -> count + 1 }
    }

    override suspend fun refused(record: WorkspaceRecord, refusal: SnapshotRefusal) {
        refusing.value?.let { cause -> throw cause }
        failure.value?.let { cause -> throw cause }
        refused.update { found -> found + record }
    }
}
