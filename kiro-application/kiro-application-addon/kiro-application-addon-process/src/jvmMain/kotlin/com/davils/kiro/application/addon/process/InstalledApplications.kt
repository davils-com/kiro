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

package com.davils.kiro.application.addon.process

import com.davils.kiro.application.addon.process.internal.InstalledProcess
import com.davils.kiro.application.addon.process.internal.InstalledProvider
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.core.ApplicationBuilder
import com.davils.knot.shutdown.ShutdownReason
import com.davils.knot.shutdown.process.ProcessInstallationBuilder
import com.davils.knot.shutdown.process.ShutdownRuntime

/**
 * Ties the application to the process of the JVM, as `process()` describes, and tunes the tie with [block].
 *
 * Which failures are fatal is decided by [ApplicationBuilder.failure]. A
 * [FatalErrorPolicy.Exit][com.davils.knot.shutdown.process.FatalErrorPolicy.Exit] is refused, because it would end the
 * process before the report of the failure is written.
 *
 * @param runtime the process; a test hands in one that only records, such as `RecordingShutdownRuntime` of
 *   `knot-testing`.
 * @param block the shutdown hook and the escalation of the watchdog.
 * @since 1.0.0
 */
public fun ApplicationBuilder.process(
    runtime: ShutdownRuntime = ShutdownRuntime.Platform,
    block: ProcessInstallationBuilder.() -> Unit = {},
) {
    process(InstalledProvider(runtime = runtime, configure = block))
}

/**
 * Shuts the application down, unless it has been already, and ends the process of the JVM with the exit code of the
 * shutdown. Once called it cannot be cancelled.
 *
 * @param reason why the application ends.
 * @return never.
 * @throws IllegalStateException if the application is not tied to its process with `process { }`.
 * @since 1.0.0
 */
public suspend fun Application.exit(reason: ShutdownReason = ShutdownReason.Requested()): Nothing {
    val installed = checkNotNull(process as? InstalledProcess) {
        "Only an application that enables process { } ends its process"
    }
    installed.installation.exit(reason)
}
