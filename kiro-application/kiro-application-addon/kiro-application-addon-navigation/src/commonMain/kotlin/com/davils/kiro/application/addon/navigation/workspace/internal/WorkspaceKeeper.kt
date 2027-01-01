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

package com.davils.kiro.application.addon.navigation.workspace.internal

import com.davils.kiro.application.addon.navigation.state.SnapshotRefusal
import com.davils.kiro.application.addon.navigation.window.internal.WindowObserver
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceRecord
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceStore
import com.davils.kiro.application.core.patience.Patience
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

@OptIn(DavilsInternal::class)
internal class WorkspaceKeeper(
    private val timeout: Duration,
    private val capture: () -> WorkspaceRecord,
    private val observer: WindowObserver,
) {
    private val used: MutableStateFlow<WorkspaceStore?> = MutableStateFlow(null)
    private val changes: MutableStateFlow<Long> = MutableStateFlow(0L)
    private val saved: MutableStateFlow<WorkspaceRecord?> = MutableStateFlow(null)
    private val saving: Mutex = Mutex()
    private val patience: Patience = Patience()

    suspend fun load(store: WorkspaceStore): WorkspaceSnapshot? {
        val loaded = patience.wait(timeout) { store.load() }
        if (loaded?.isSuccess != true) {
            observer.storeFailed(operation = LOAD, cause = loaded?.exceptionOrNull())
            return null
        }
        used.value = store
        return loaded.getOrNull()?.let { record -> read(record = record, store = store) }
    }

    fun start(scope: CoroutineScope) {
        val _ = scope.launch {
            var seen = 0L
            while (true) {
                val _ = changes.first { count -> count != seen }
                delay(QUIET)
                seen = changes.value
                save()
            }
        }
    }

    fun touch() {
        changes.update { count -> count + 1 }
    }

    suspend fun finish() {
        save()
        used.value = null
    }

    suspend fun save() {
        val store = used.value ?: return
        saving.withLock {
            val record = capture()
            val kept = patience.takeIf { record != saved.value }?.wait(timeout) { store.save(record) }
            when {
                kept?.isSuccess == true -> saved.value = record
                record != saved.value -> observer.storeFailed(operation = SAVE, cause = kept?.exceptionOrNull())
            }
        }
    }

    override fun toString(): String = "WorkspaceKeeper(isKept=${used.value != null})"

    private suspend fun read(record: WorkspaceRecord, store: WorkspaceStore): WorkspaceSnapshot? {
        val read = WorkspaceRecords.snapshotOf(record)
        saved.value = record.takeIf { read.isSuccess }
        read.failureOrNull()?.let { refusal -> refused(record = record, store = store, refusal = refusal) }
        return read.getOrNull()
    }

    private suspend fun refused(record: WorkspaceRecord, store: WorkspaceStore, refusal: SnapshotRefusal) {
        observer.refused(refusal)
        val told = patience.wait(timeout) { store.refused(record = record, refusal = refusal) }
        if (told?.isSuccess == true) return
        used.value = null
        observer.storeFailed(operation = REFUSED, cause = told?.exceptionOrNull())
    }

    private companion object {
        const val LOAD: String = "workspace-load"
        const val SAVE: String = "workspace-save"
        const val REFUSED: String = "workspace-refused"
        val QUIET: Duration = 500.milliseconds
    }
}
