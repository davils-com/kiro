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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.web.drive.internal.linux

import com.davils.kiro.platform.web.drive.internal.DriverHost
import com.davils.kiro.platform.web.drive.internal.DriverOpener
import com.davils.kiro.platform.web.drive.internal.WebDriver
import com.davils.kiro.platform.web.drive.internal.remote.RemoteDriver
import com.davils.kiro.platform.web.drive.internal.remote.RemoteSetup
import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.outcome.Outcome

@DavilsPlatformBinding
internal object GtkOpener : DriverOpener {
    override suspend fun open(host: DriverHost): Outcome<WebDriver, WebFailure> {
        val helper = HelperProcesses()
        val setup = RemoteSetup(options = host.options, dialect = GtkDialect, folders = LinuxProfiles::folderOf)
        val driver = RemoteDriver(host = host, setup = setup, starter = helper) { send ->
            GtkView(opener = helper, send = send)
        }
        val failure = driver.start()
        return failure?.let { problem -> Outcome.Failure(problem) } ?: Outcome.Success(driver)
    }
}
