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
import com.davils.kaddon.core.health.HealthStatus
import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.file.FileFailure
import com.davils.katalog.core.file.FileResult
import com.davils.katalog.core.fileSystem
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.path.Scheme
import com.davils.kiro.application.addon.filesystem.FileSystemConfiguration
import com.davils.kiro.application.core.stage.ApplicationStage
import com.davils.knot.shutdown.ShutdownPhase
import com.davils.knot.shutdown.ShutdownRegistration
import com.davils.kore.core.annotation.DavilsInternal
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

@OptIn(DavilsInternal::class)
private val APPLICATION: AddonId = AddonId(ApplicationStage.ADDON)

@OptIn(DavilsInternal::class)
internal class FileSystemSession(private val configuration: FileSystemConfiguration, private val storage: Storage) {
    private val current: MutableStateFlow<Opened?> = MutableStateFlow(null)
    private val closing: MutableStateFlow<ShutdownRegistration.Registered?> = MutableStateFlow(null)
    private val fleeting: MutableStateFlow<Boolean> = MutableStateFlow(false)

    suspend fun open(context: AddonContext): FileSystem {
        val log = FileSystemLog(context.logger)
        val watch = PolicyWatch(shared = storage.shared, tolerance = configuration.changeablePolicy, log = log)
        val opened = reachable(Opening(context, watch), log) ?: volatile(Opening(context, watch), log)
        current.value = opened
        closing.value = closingOf(context)
        val _ = context.scope.coroutineContext.job.invokeOnCompletion { _ ->
            if (!opened.isOutliving) opened.scope.cancel()
        }
        val files = opened.files
        val _ = opened.scope.launch { watch.run() }
        val _ = opened.scope.launch { ask(log) }
        log.opened(backend = opened.storage.backend, mounts = files.mounts.size)
        return files
    }

    fun health(): HealthStatus {
        val opened = current.value ?: return HealthStatus.Down
        val isLasting = opened.storage === storage && !fleeting.value
        val status = HealthStatus.Up.takeIf { isLasting && opened.watch.isTrusted } ?: HealthStatus.Degraded
        return HealthStatus.Down.takeIf { opened.files.isClosed } ?: status
    }

    suspend fun release() {
        val isOutliving = current.value?.isOutliving == true
        if (isOutliving) return
        close()
        val _ = closing.getAndUpdate { null }?.unregister()
    }

    private fun closingOf(context: AddonContext): ShutdownRegistration.Registered {
        val longest = configuration.closeTimeout
        val registration = context.shutdown.register {
            flush {
                task(ApplicationStage.FILES) {
                    timeout = longest
                    flushing(context).forEach { task -> after(task) }
                    action { close() }
                }
            }
        }
        return registration.getOrThrow()
    }

    private fun flushing(context: AddonContext): List<String> {
        val tasks = context.shutdown.configuration.tasks
        val flushing = tasks.filter { task -> task.phase == ShutdownPhase.Flush }
        val application = context.addons.find(APPLICATION, Any::class)
        val logging = application?.let { _ -> "kiro.${context.host.name}.logging" }
        return flushing.map { task -> task.name.value } + listOfNotNull("kaddon.${context.host.name}.finish", logging)
    }

    private suspend fun close() {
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

    private suspend fun ask(log: FileSystemLog) {
        val isLasting = storage.isLasting()
        if (!isLasting) log.fleeting()
        fleeting.value = !isLasting
    }

    private suspend fun reachable(opening: Opening, log: FileSystemLog): Opened? {
        val opened = opened(opening, storage)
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

    private suspend fun volatile(opening: Opening, log: FileSystemLog): Opened {
        check(configuration.isVolatileAllowed) { "The storage of the application cannot be reached" }
        log.volatile()
        return opened(opening, MemoryStorage(storage))
    }

    private suspend fun opened(opening: Opening, storage: Storage): Opened {
        opening.watch.inspect()
        opening.watch.verify()
        val context = opening.context
        val inherited = context.scope.coroutineContext.minusKey(Job)
        val scope = CoroutineScope(inherited + SupervisorJob())
        val files = fileSystem(scope) {
            timeSource = context.timeSource
            entropy = context.entropy
            tracer = context.tracer
            events = context.events
            meters = context.meters
            logging { logger = context.logger }
            storage.mount(this)
            storage.shared.mount(this)
            configuration.configure(this)
        }
        return Opened(files = files, scope = scope, opening = opening, storage = storage)
    }

    private suspend fun failureOf(files: FileSystem, area: Scheme): FileFailure? {
        val listed = files.list(Path.parse("${area.value}://"))
        return (listed as? FileResult.Failure)?.failure
    }

    private class Opening(val context: AddonContext, val watch: PolicyWatch)

    private class Opened(
        val files: FileSystem,
        val scope: CoroutineScope,
        val storage: Storage,
        opening: Opening,
    ) {
        val context: AddonContext = opening.context

        val watch: PolicyWatch = opening.watch

        private val stage: ApplicationStage? =
            context.addons.find(APPLICATION, Any::class) as? ApplicationStage

        val isOutliving: Boolean get() = context.shutdown.isStarted || stage?.isStarting == true
    }
}
