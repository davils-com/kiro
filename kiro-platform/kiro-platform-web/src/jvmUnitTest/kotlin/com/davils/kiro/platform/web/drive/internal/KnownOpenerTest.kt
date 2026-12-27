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

import com.davils.kiro.platform.web.engine.WebOptions
import com.davils.kiro.platform.web.fixture.FakeHost
import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.platform.web.page.WebFailureReason
import com.davils.kiro.platform.web.policy.WebProfile
import com.davils.kiro.platform.web.policy.webPolicy
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private val reached = WebFailure(WebFailureReason.EngineMissing)
private val opener = DriverOpener { Outcome.Failure(reached) }
private val kept = WebOptions(webPolicy { profile = WebProfile.Stored("mail") })

private suspend fun failureOf(options: WebOptions, identity: String?): WebFailureReason? {
    val opened = KnownOpener(opener = opener, identity = { identity }).open(FakeHost(options))
    return opened.failureOrNull()?.reason
}

class KnownOpenerTest : FunSpec({
    test("an application nobody can tell from others gets no store it would share") {
        failureOf(options = kept, identity = null) shouldBe WebFailureReason.Unsupported
        failureOf(options = kept, identity = "mail") shouldBe reached.reason
        failureOf(options = WebOptions(), identity = null) shouldBe reached.reason
    }
})
