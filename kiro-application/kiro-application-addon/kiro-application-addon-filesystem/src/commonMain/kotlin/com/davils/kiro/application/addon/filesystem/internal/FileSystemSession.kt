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

package com.davils.kiro.application.addon.filesystem.internal

import com.davils.kaddon.core.addon.AddonContext
import com.davils.kaddon.core.addon.AddonId
import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.file.FileFailure
import com.davils.katalog.core.file.FileResult
import com.davils.katalog.core.fileSystem
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.path.Scheme
import com.davils.kiro.application.addon.filesystem.ChangeablePolicy
import com.davils.kiro.application.addon.filesystem.FileSystemConfiguration
import com.davils.knot.shutdown.ShutdownPhase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val APPLICATION: AddonId = AddonId("com.davils.kiro.application")

internal class FileSystemSession(private val configuration: FileSystemConfiguration, private val storage: Storage) {
    private val current: MutableStateFlow<Opened?> = MutableStateFlow(null)

    suspend fun open(context: AddonContext): FileSystem {
        val log = FileSystemLog(context.logger)
        verifyPolicy(log)
        val opened = reachable(context, log, storage) ?: volatile(context, log)
        current.value = opened
        val _ = context.scope.coroutineContext.job.invokeOnCompletion { _ ->
            if (!context.shutdown.isStarted) opened.scope.cancel()
        }
        val files = opened.files
        val polling = Polling(files = files, storage = opened.storage, log = log)
        val _ = opened.scope.launch { polling.run() }
        log.opened(backend = opened.storage.backend, mounts = files.mounts.size)
        return files
    }

    fun flushing(): List<String> {
        val context = current.value?.context ?: return emptyList()
        val tasks = context.shutdown.configuration.tasks
        val flushing = tasks.filter { task -> task.phase == ShutdownPhase.Flush }
        val application = context.addons.find(APPLICATION, Any::class)
        val logging = application?.let { _ -> "kiro.${context.host.name}.logging" }
        return flushing.map { task -> task.name.value } + listOfNotNull("kaddon.${context.host.name}.finish", logging)
    }

    suspend fun close() {
        val opened = current.getAndUpdate { null } ?: return
        close(opened)
    }

    private suspend fun close(opened: Opened) {
        try {
            opened.files.close()
        } finally {
            opened.scope.cancel()
        }
    }

    private suspend fun verifyPolicy(log: FileSystemLog) {
        if (!storage.isPolicyChangeable()) return
        check(configuration.changeablePolicy == ChangeablePolicy.Warn) {
            "The user of the application can change the directory of the policy"
        }
        log.changeablePolicy()
    }

    private suspend fun reachable(context: AddonContext, log: FileSystemLog, storage: Storage): Opened? {
        val opened = opened(context, storage)
        var isKept = false
        try {
            val failed = storage.areas.firstNotNullOfOrNull { area -> failureOf(opened.files, area)?.let(area::to) }
            isKept = failed == null
            failed?.let { [area, failure] ->
                log.unreachable(area = area, failure = failure::class.simpleName.orEmpty())
            }
        } finally {
            if (!isKept) withContext(NonCancellable) { close(opened) }
        }
        return opened.takeIf { isKept }
    }

    private suspend fun volatile(context: AddonContext, log: FileSystemLog): Opened {
        check(configuration.isVolatileAllowed) { "The storage of the application cannot be reached" }
        log.volatile()
        return opened(context, MemoryStorage(storage.areas))
    }

    private suspend fun opened(context: AddonContext, storage: Storage): Opened {
        val inherited = context.scope.coroutineContext.minusKey(Job)
        val scope = CoroutineScope(inherited + SupervisorJob())
        val surveyed = storage.surveyed()
        val files = fileSystem(scope) {
            timeSource = context.timeSource
            entropy = context.entropy
            tracer = context.tracer
            events = context.events
            meters = context.meters
            logging { logger = context.logger }
            surveyed.mount(this)
            configuration.configure(this)
        }
        return Opened(files = files, scope = scope, context = context, storage = surveyed)
    }

    private suspend fun failureOf(files: FileSystem, area: Scheme): FileFailure? {
        val listed = files.list(Path.parse("${area.value}://"))
        return (listed as? FileResult.Failure)?.failure
    }

    private class Opened(
        val files: FileSystem,
        val scope: CoroutineScope,
        val context: AddonContext,
        val storage: Storage,
    )
}
