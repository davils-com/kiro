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

package com.davils.kiro.application.addon.job

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.createAddon
import com.davils.kaddon.core.health.HealthStatus
import com.davils.kiro.application.addon.filesystem.FileSystem
import com.davils.kiro.application.addon.job.internal.JobSession
import com.davils.kiro.application.addon.job.internal.JobsOverlays
import com.davils.kiro.application.addon.system.System
import kotlinx.coroutines.flow.MutableStateFlow

private const val ID: String = "com.davils.kiro.jobs"

/**
 * The jobs of an application, configured by [JobsBuilder] and installed next to `FileSystem` with `install(Jobs)`; its
 * id is `com.davils.kiro.jobs`. Its instance is the [JobBoard].
 *
 * The jobs run with kron in the scope of the addon: those of the application from [JobsBuilder], those other addons
 * contribute through [JobDefinitions] and those scheduled through [JobBoard.schedule]. They are scheduled once every
 * addon of the host started, so that the settings of an administrator, which `install(Config) { jobs() }` connects,
 * apply before any job fires; a job that the application describes and that is refused refuses the start.
 *
 * - **Every run is bounded.** A job without a timeout of its own gets `defaultTimeout`, and an infinite one is refused.
 * - **A job never stops the others.** A failure or a timeout ends the run, is logged with the id of the job, reported
 *   to the failure handler of the application and counted; `failureThreshold` failed runs in a row degrade the health.
 *   A timeout cancels the coroutine of the run; one that blocks its thread goes on, is logged and degrades the health.
 * - **Runs of a job never overlap** unless its options allow it, also not when it is scheduled anew.
 * - **Persistent jobs run in one instance at a time.** Their records lie below `state://jobs`, and they run only in the
 *   instance that holds the lock `state://jobs/jobs.lock`; another one waits in [JobStatus.Standby], tries again every
 *   `standbyPoll` and takes over once the lock is free. An instance that loses the lock cancels their runs at once.
 *   A run that was cut off runs once more after the takeover or the next start, or not at all with `Misfire.Skip`.
 * - **The settings of an administrator win.** A disabled job never fires, not even by [JobHandle.runNow]; a run that
 *   waits for its turn is left out, and one that runs while the job is disabled ends as it would.
 * - **Its stop closes what its start opened.** A shutdown first waits for the runs, before any addon stops, up to
 *   `drainTimeout` and at most half of the time it has left, and cancels the rest; an unload waits in the stop. Then
 *   the lock is released. No run starts once the shutdown began.
 * - **Jobs follow the clock of the system.** With the addon `System`, a sleep and a jump of the clock reconcile every
 *   scheduler of kron, and so does a new time zone while neither the application nor the settings name a zone. A job
 *   with `keepsAwake` keeps the system awake while it runs, as far as the policy of `System` allows.
 * - **Nothing leaks.** Records, events and `toString` show ids, states and counts, never an action, a setting or the
 *   message of an exception.
 *
 * @since 1.0.0
 */
public val Jobs: Addon<JobsBuilder, JobsConfiguration, JobBoard> =
    createAddon(id = ID, configuration = ::JobsBuilder) {
        val settings = configuration
        val files = requires(FileSystem)
        val definitions = declare(JobDefinitions)
        val overlays = declare(JobsOverlays)
        val system = optional(System)
        val running = MutableStateFlow<JobSession?>(null)
        health { _ -> running.value?.health() ?: HealthStatus.Down }
        start {
            val session = JobSession(
                context = this,
                configuration = settings,
                files = files.get(),
                definitions = definitions,
                overlays = overlays,
                system = system::get,
            )
            running.value = session
            session
        }
        started { running.value?.begin() }
        shutdown { _ ->
            drain {
                task("$ID.drain") {
                    timeout = settings.drainTimeout * 2
                    action { running.value?.drain(remaining / 2) }
                }
            }
        }
        stop { _ ->
            val session = running.value
            running.value = null
            session?.close()
        }
    }
