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

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.createAddon
import com.davils.kiro.application.addon.process.internal.AwaitedProvider
import com.davils.kiro.application.core.process.ApplicationProcess
import com.davils.kiro.application.core.process.ApplicationProcesses

private const val ID: String = "com.davils.kiro.process"

/**
 * The tie of an application to what it runs in, configured by [ProcessBuilder] and installed with `install(Process)` in
 * the `kaddon { }` of `kiro { }`; its id is `com.davils.kiro.process`.
 *
 * - **On the JVM** a shutdown hook runs the shutdown when the process ends, such as on `SIGTERM`, a watchdog halts a
 *   shutdown that overruns its grace period, every exception that no thread handled is reported to the failure handler
 *   and, once a fatal failure was reported and the application shut down, the process ends with the exit code of the
 *   shutdown. `install(Process) { jvm { … } }` tunes it.
 * - **In the browser** the errors and the unhandled rejections of the window are reported to the failure handler with
 *   an origin of the kind `browser`. Closing the page runs no shutdown, because a browser does not wait for it. Under
 *   Node.js there is no window and nothing is reported.
 *
 * The application makes the tie as soon as its host is described, before any addon starts, whatever the order of the
 * addons is, and gives it back once its shutdown ended, when its description is refused or when the addon is unloaded.
 * A process has one shutdown hook and one handler of uncaught exceptions to give, so at most one application of a
 * process installs it.
 *
 * The name is that of `java.lang.Process`, which Kotlin imports by default on the JVM; the import of this addon wins.
 *
 * The instance is the [ApplicationProcess], which the application releases.
 *
 * @since 1.0.0
 */
public val Process: Addon<ProcessBuilder, ProcessConfiguration, ApplicationProcess> =
    createAddon(id = ID, configuration = ::ProcessBuilder) {
        val provider = AwaitedProvider(configuration.provider)
        extend(ApplicationProcesses, provider)
        start { provider.bound() }
    }
