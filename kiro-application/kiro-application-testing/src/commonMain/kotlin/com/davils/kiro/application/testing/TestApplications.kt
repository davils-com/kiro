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

package com.davils.kiro.application.testing

import com.davils.kaddon.testing.TestHosts
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.core.ApplicationBuilder
import com.davils.kiro.application.core.kiro
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

/**
 * Creates an application for a test: [kiro] with the identity of [TestHosts]. It has its shutdown and its failure
 * handler as in production and is tied to no process, unless [configure] installs that.
 *
 * ```
 * val application = testApplication(scope) {
 *     kaddon { install(Billing) }
 * }
 * application.start()
 * application.stop()
 * ```
 *
 * A test of the tie to the process of the JVM installs `Process` of `kiro-application-addon-process` with
 * `jvm(runtime)` and a runtime that only records, such as `RecordingShutdownRuntime` of `knot-testing`.
 *
 * @param scope the scope the application runs in.
 * @param dispatcher the dispatcher of the application and of its addons.
 * @param configure describes everything but the identity.
 * @return the application, not started yet.
 * @throws com.davils.kore.core.validation.report.ValidationException if the description is invalid, also when
 *   [configure] declares an identity.
 * @since 1.0.0
 */
public fun testApplication(
    scope: CoroutineScope,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    configure: ApplicationBuilder.() -> Unit = {},
): Application = kiro(scope = scope, dispatcher = dispatcher, instances = { TestHosts.INSTANCE }) {
    identity {
        name = TestHosts.NAME
        version = TestHosts.VERSION
    }
    configure()
}
