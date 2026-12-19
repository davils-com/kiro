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

package com.davils.kiro.application.core.fixture

import com.davils.kaddon.core.Host
import com.davils.kaddon.core.HostState
import com.davils.kaddon.core.StartFailure
import com.davils.kaddon.core.run
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.core.ui.ApplicationInterface
import com.davils.knot.shutdown.report.ShutdownReport
import com.davils.kore.core.outcome.Outcome

internal class RecordingInterface(
    private val failure: Throwable? = null,
    private val checkFailure: Throwable? = null,
) : ApplicationInterface {
    var checked: Host? = null
        private set

    var application: Application? = null
        private set

    var stateBefore: HostState? = null
        private set

    override fun check(host: Host) {
        checkFailure?.let { cause -> throw cause }
        checked = host
    }

    override suspend fun run(application: Application): Outcome<ShutdownReport, StartFailure> {
        this.application = application
        stateBefore = application.host.state.value
        failure?.let { cause ->
            val _ = application.start()
            throw cause
        }
        return application.host.run()
    }
}
