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

import com.davils.kiro.application.addon.process.internal.platformProcess
import com.davils.kiro.application.core.ApplicationBuilder

/**
 * Ties the application to what it runs in, with the defaults of the platform.
 *
 * ```
 * kiro {
 *     identity { … }
 *     process()
 *     kaddon { … }
 * }
 * ```
 *
 * - **On the JVM** a shutdown hook runs the shutdown when the process ends, such as on `SIGTERM`, a watchdog halts a
 *   shutdown that overruns its grace period, every exception that no thread handled is reported to the failure handler
 *   and a fatal failure ends the process once its report was written. `process { }` with a block tunes it.
 * - **In the browser** the errors and the unhandled rejections of the window are reported to the failure handler with
 *   an origin of the kind `browser`. Closing the page runs no shutdown, because a browser does not wait for it. Under
 *   Node.js there is no window and nothing is reported.
 *
 * The tie is made while the application is described and given back once its shutdown ended or its description is
 * refused. A process has one shutdown hook and one handler of uncaught exceptions to give, so at most one application
 * of a process enables it.
 *
 * @since 1.0.0
 */
public fun ApplicationBuilder.process() {
    process(platformProcess())
}
