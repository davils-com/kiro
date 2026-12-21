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

package com.davils.kiro.application.core

import com.davils.kiro.application.core.internal.Composition
import com.davils.kore.core.identity.UuidV7
import com.davils.kore.core.identity.generator.UuidGenerator
import com.davils.kore.core.identity.generator.UuidV7Generator
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlin.coroutines.EmptyCoroutineContext

/**
 * Describes an application of Kiro: the one entry point of a desktop or web application.
 *
 * ```
 * val application = kiro {
 *     identity {
 *         name = "studio"
 *         version = SemanticVersion.parse("1.0.0")
 *     }
 *     shutdown { gracePeriod = 20.seconds }
 *     failure { sinks { sink("disk", crashes) } }
 *     kaddon {
 *         install(Kontext) { modules(studio) }
 *     }
 * }
 * application.run()
 * ```
 *
 * Every application has a coordinated shutdown and a failure handler of Knot, whether [configure] mentions them or
 * not, and they cannot be switched off or replaced: [ApplicationBuilder.shutdown] and [ApplicationBuilder.failure] only
 * tune them. A fatal failure always runs the shutdown.
 *
 * What reaches outside of the application comes from an addon, installed in [ApplicationBuilder.kaddon] like any other:
 *
 * - `install(Logging)` of `kiro-application-addon-logging` writes the log with kheck. Without it the application logs
 *   through `kore-kheck` into nothing.
 * - `install(Process)` of `kiro-application-addon-process` ties the application to the process of the JVM or to the
 *   window of the browser. Without it nothing runs the shutdown when the process ends, such as on `SIGTERM`, and an
 *   exception that no thread handled never reaches the failure handler. An application in production installs it.
 *
 * Both take effect before this function returns, although the addons themselves start with [Application.start].
 *
 * Every problem of the description is reported at once, except that an addon that brings the logging or the tie to the
 * process is opened only once everything else is valid; what it refuses then is reported under its id. A description
 * that is refused, or whose blocks throw, leaves nothing behind: the process is released and every coroutine ends. The
 * blocks run while this function runs, in the order identity, telemetry, shutdown, failure and kaddon, whatever order
 * they are written in.
 *
 * The shutdown runs in [scope], everything else in a child of it that ends once the shutdown ended, so [scope] must
 * outlive the application and is never cancelled by it.
 *
 * [arguments] are the arguments of `main`, kept as [Application.arguments] and as the
 * [launch][com.davils.kiro.application.core.activation.Activations.launch] that addons such as Instance read files and
 * links from. More of them, or longer ones, than
 * [Limits][com.davils.kiro.application.core.activation.Limits] allows refuse the description with
 * [ViolationCodes.UNBOUNDED_ARGUMENTS]; the arguments themselves never appear in a report or a log.
 *
 * @param scope the scope the application runs in; one of its own by default.
 * @param dispatcher the dispatcher the addons start and work on; [Dispatchers.Default] by default.
 * @param instances the source of the identifier of this instance of the application.
 * @param arguments the arguments the process was started with, without the executable; none by default.
 * @param configure describes the application.
 * @return the application, not started yet.
 * @throws com.davils.kore.core.validation.report.ValidationException if the description is invalid.
 * @since 1.0.0
 */
public fun kiro(
    scope: CoroutineScope = CoroutineScope(EmptyCoroutineContext),
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    instances: UuidGenerator<UuidV7> = UuidV7Generator,
    arguments: List<String> = emptyList(),
    configure: ApplicationBuilder.() -> Unit,
): Application {
    val builder = ApplicationBuilder()
    builder.configure()
    val composition =
        Composition(plan = builder.plan, parent = scope, dispatcher = dispatcher, arguments = arguments.toList())
    try {
        composition.compose(instances)
        builder.refuse(composition.refusals)
        val _ = builder.build()
        return composition.finish()
    } finally {
        composition.settle()
    }
}
