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

package com.davils.kiro.application.core.kontext

import com.davils.kiro.application.core.plugin.Pipeline
import com.davils.kiro.application.core.plugin.Plugin
import com.davils.kiro.application.core.plugin.createPlugin
import com.davils.kontext.core.Container
import com.davils.kontext.core.container
import com.davils.kore.core.failure.attempted

private const val NAME: String = "kontext"
private const val CLOSE_TASK: String = "kontext.close"

/**
 * The container of kontext of an application, configured by [KontextBuilder].
 *
 * The container starts after every plugin it binds, on the dispatcher and with the tracer, the meters, the event bus,
 * the time source and the logger of the pipeline, and closes in the release phase of the shutdown, after the plugins
 * that use it stopped; a close that leaves instances open fails that task of the shutdown. When the declaration of a
 * bound plugin fails, the container is closed again before the start fails. Kiro never resolves from the container
 * itself, and a caller on the dispatcher of the application resolves with the suspending `await`, because `get` may
 * wait for another thread on the JVM. Nothing global is created: the container belongs to the application alone.
 *
 * The instance is the [Container] of kontext.
 *
 * @since 1.0.0
 */
public val Kontext: Plugin<KontextBuilder, KontextConfiguration, Container> =
    createPlugin(name = NAME, configuration = ::KontextBuilder) {
        val settings = configuration
        val bound = settings.bindings.map { binding -> binding.requiredBy(this) }
        shutdown { opened ->
            release {
                task(CLOSE_TASK) { action { closed(opened) } }
            }
        }
        start {
            val opened = containerOf(this, settings)
            val declared = attempted { bound.forEach { binding -> binding.declareIn(opened) } }
            declared.onFailure { val _ = opened.close() }
            declared.getOrThrow()
            opened
        }
    }

private suspend fun containerOf(pipeline: Pipeline, settings: KontextConfiguration): Container =
    container(settings.profile) {
        tracer = pipeline.tracer
        meters = pipeline.meters
        events = pipeline.events
        timeSource = pipeline.timeSource
        logger = pipeline.logger
        coroutineContext = pipeline.dispatcher
        modules(settings.modules)
    }

internal suspend fun closed(container: Container) {
    val report = container.close()
    check(report.isClean) { "${report.failures.size} instances of the container failed to close" }
}
