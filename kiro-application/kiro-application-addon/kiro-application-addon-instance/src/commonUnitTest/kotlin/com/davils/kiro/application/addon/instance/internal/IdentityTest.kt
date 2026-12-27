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

package com.davils.kiro.application.addon.instance.internal

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TestTimeSource

class IdentityTest : FunSpec({
    test("names the local server by the host and the installation") {
        Identity.nameOf(host = "My Studio!", id = "0123456789abcdef0123") shouldBe "kiro-my-studio-0123456789abcdef"
        Identity.electionOf(host = "---") shouldBe "kiro-app"
        Identity.nameOf(host = "---", id = "01") shouldBe "kiro-app-01"
        Identity.nameOf(host = "a-very-long-application-name", id = "01") shouldBe "kiro-a-very-long-appl-01"
        Identity.nameOf(host = "abcdefghijklmno-x", id = "01") shouldBe "kiro-abcdefghijklmno-01"
    }

    test("names the election by the whole name of the application") {
        Identity.electionOf(host = "control-center-berlin") shouldBe "kiro-control-center-berlin"
        Identity.electionOf(host = "control-center-bonn") shouldBe "kiro-control-center-bonn"
    }

    test("limits how often a handoff is taken within a second") {
        val time = TestTimeSource()
        val bucket = TokenBucket(perSecond = 2, time = time)
        bucket.tryTake() shouldBe true
        bucket.tryTake() shouldBe true
        bucket.tryTake() shouldBe false
        time += 500.milliseconds
        bucket.tryTake() shouldBe true
        bucket.tryTake() shouldBe false
    }
})
