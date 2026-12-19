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

package com.davils.kiro.application.core.ui

import com.davils.kaddon.core.Host
import com.davils.kaddon.core.StartFailure
import com.davils.kiro.application.core.Application
import com.davils.knot.shutdown.report.ShutdownReport
import com.davils.kore.core.outcome.Outcome

/**
 * Shows an application to its user for as long as it runs; the extension an addon hands [ApplicationInterfaces].
 *
 * @since 1.0.0
 */
public interface ApplicationInterface {
    /**
     * Checks that it can show the application with the addons of [host], once, as soon as the host is described and
     * before anything starts. It only checks and changes nothing.
     *
     * @param host the host of the application.
     * @throws com.davils.kore.core.validation.report.ValidationException if it cannot; its violations join the report
     *   of the application under the addon.
     * @since 1.0.0
     */
    public fun check(host: Host)

    /**
     * Shows [application], starts it and waits until its shutdown ended. [Application.run] calls it and returns what it
     * returns.
     *
     * It starts the application itself, so that it can show how far the start is. When the start fails, it shuts the
     * application down before it returns. When it throws, the application reports the failure, shuts itself down and
     * throws it on.
     *
     * @param application the application, not started yet.
     * @return the report of the shutdown, or why the application did not start.
     * @since 1.0.0
     */
    public suspend fun run(application: Application): Outcome<ShutdownReport, StartFailure>
}
