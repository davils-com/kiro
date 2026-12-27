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

package com.davils.kiro.platform.web.drive.internal.macos

import com.davils.kiro.platform.web.drive.internal.DriverHost
import com.davils.kiro.platform.web.drive.internal.DriverOpener
import com.davils.kiro.platform.web.drive.internal.WebDriver
import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.platform.web.page.WebFailureReason
import com.davils.kiro.platform.web.policy.WebProfile
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.outcome.Outcome
import java.awt.Toolkit

@DavilsPlatformBinding
internal object WebKitOpener : DriverOpener {
    private const val TOO_OLD: String = "a stored profile needs macOS 14"

    override suspend fun open(host: DriverHost): Outcome<WebDriver, WebFailure> {
        val _ = Toolkit.getDefaultToolkit()
        val policy = host.options.policy
        val isKept = policy.profile !is WebProfile.Stored || MainThread.run(action = WebKitSetup::isKeeping)
        if (!isKept) return Outcome.Failure(WebFailure(reason = WebFailureReason.Unsupported, detail = TOO_OLD))
        val filter = WebKitFilters.of(policy)
        try {
            val driver = MainThread.run(onLost = WebKitDriver::release) { WebKitDriver(host = host, filter = filter) }
            return Outcome.Success(driver)
        } finally {
            WebKitFilters.release(filter)
        }
    }
}
