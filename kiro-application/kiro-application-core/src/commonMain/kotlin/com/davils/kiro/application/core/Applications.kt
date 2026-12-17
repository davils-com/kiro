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

import com.davils.knot.shutdown.ShutdownReason
import com.davils.knot.shutdown.report.ShutdownReport
import com.davils.kore.core.identity.UuidV7
import com.davils.kore.core.identity.generator.UuidGenerator
import com.davils.kore.core.identity.generator.UuidV7Generator
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.failureOrNull
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

private const val RUN_SOURCE: String = "kiro.application.run"

/**
 * Describes an application for the desktop or the web, in the manner of an application of Ktor: an identity and the
 * plugins it is assembled from, each with a validated configuration.
 *
 * ```
 * val application = kiro(scope) {
 *     identity {
 *         name = "atlas"
 *         version = "1.0.0"
 *     }
 *     install(Kontext) { modules(storage) }
 *     install(Greeter) { greeting = "Hello" }
 * }
 * application.run()
 * ```
 *
 * Every problem of the description, a missing identity, an invalid configuration, a plugin that is installed twice,
 * a missing dependency, a cycle or a plugin whose setup fails, is reported at once, and nothing starts. The returned
 * application is [ApplicationState.Created]; [Application.start] or [run] starts it. Nothing global is created: every
 * coroutine of the application runs in [scope] and on [dispatcher].
 *
 * @param scope the scope the application runs in; the application stops its own coroutines when it stops, and every
 *   coroutine is cancelled with [scope].
 * @param dispatcher the dispatcher the plugins start and work on; [Dispatchers.Default] by default.
 * @param instances the source of the identifier of this instance of the application.
 * @param configure describes the application.
 * @return the application, not started yet.
 * @throws com.davils.kore.core.validation.report.ValidationException if the description is invalid.
 * @since 1.0.0
 */
public fun kiro(
    scope: CoroutineScope,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    instances: UuidGenerator<UuidV7> = UuidV7Generator,
    configure: ApplicationBuilder.() -> Unit,
): Application {
    val builder = ApplicationBuilder(instances.next())
    builder.configure()
    return Application(configuration = builder.build(), scope = scope, dispatcher = dispatcher)
}

/**
 * Starts the application and waits until its shutdown ended, in the manner of `start(wait = true)` of Ktor.
 *
 * When the start fails, every plugin that already started is stopped, the shutdown of the application runs to release
 * what the application holds, and the failure is returned. Otherwise the call returns once a caller, a plugin or a
 * fatal failure shut the application down.
 *
 * @receiver the application, not started yet.
 * @return the report of the shutdown, or why the application did not start.
 * @since 1.0.0
 */
public suspend fun Application.run(): Outcome<ShutdownReport, StartFailure> {
    val failure = start().failureOrNull()
    if (failure != null) {
        val _ = stop(ShutdownReason.Requested(source = RUN_SOURCE))
        return Outcome.Failure(failure)
    }
    return Outcome.Success(shutdown.awaitTermination())
}
