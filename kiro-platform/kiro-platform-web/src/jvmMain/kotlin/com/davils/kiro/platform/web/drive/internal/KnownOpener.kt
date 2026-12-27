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

package com.davils.kiro.platform.web.drive.internal

import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.platform.web.page.WebFailureReason
import com.davils.kiro.platform.web.policy.WebProfile
import com.davils.kore.core.outcome.Outcome

internal class KnownOpener(
    private val opener: DriverOpener,
    private val identity: () -> String? = ApplicationIdentity::current,
) : DriverOpener {
    override suspend fun open(host: DriverHost): Outcome<WebDriver, WebFailure> {
        val isKept = host.options.policy.profile is WebProfile.Stored
        if (!isKept || identity() != null) return opener.open(host)
        val failure = WebFailure(reason = WebFailureReason.Unsupported, detail = UNKNOWN)
        return Outcome.Failure(failure)
    }

    private companion object {
        const val UNKNOWN: String = "nothing tells this application apart from others, so it can have no stored profile"
    }
}
