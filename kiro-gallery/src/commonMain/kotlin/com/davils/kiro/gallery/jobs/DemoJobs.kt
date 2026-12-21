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

package com.davils.kiro.gallery.jobs

import com.davils.katalog.core.path.Scheme
import com.davils.kiro.application.addon.filesystem.FileSystem
import com.davils.kiro.application.addon.job.JobBoard
import com.davils.kiro.application.addon.job.JobDefinition
import com.davils.kiro.application.addon.job.Jobs
import com.davils.kiro.application.addon.job.jobDefinition
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.core.kiro
import com.davils.kore.core.version.SemanticVersion
import com.davils.kron.core.JobId
import com.davils.kron.core.trigger.every
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private val Heartbeat: JobDefinition = jobDefinition(id = JobId("demo.heartbeat"), trigger = every(2.seconds)) {
    isPersistent = false
    action { delay(100.milliseconds) }
}

private val Report: JobDefinition = jobDefinition(id = JobId("demo.report"), trigger = every(5.seconds)) {
    options { timeout = 10.seconds }
    action { delay(500.milliseconds) }
}

internal class DemoJobs private constructor(private val application: Application) {
    val board: JobBoard? get() = application.host.addons.find(Jobs)

    suspend fun start() {
        val _ = application.start()
    }

    suspend fun stop() {
        val _ = application.stop()
    }

    companion object {
        fun of(name: String, storage: SharedStorage): DemoJobs {
            val application = kiro {
                identity {
                    this.name = "kiro-gallery-jobs-${name.lowercase()}"
                    version = SemanticVersion(major = 1, minor = 0, patch = 0)
                }
                kaddon {
                    install(FileSystem) {
                        isStorageMounted = false
                        katalog { mount(Scheme.of("state")) { provider = storage } }
                    }
                    install(Jobs) {
                        standbyPoll = 1.seconds
                        job(Heartbeat)
                        job(Report)
                    }
                }
            }
            return DemoJobs(application)
        }
    }
}
