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

package com.davils.kiro.ui.code.testresults

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private fun testOf(status: TestStatus): TestCase = TestCase(name = status.name, status = status)

class TestTallyTest : FunSpec({
    test("counts the outcomes of the tests") {
        val tally = TestTally.of(TestStatus.entries.map(::testOf) + testOf(TestStatus.Passed))

        listOf(tally.passed, tally.failed, tally.skipped, tally.total).joinToString(separator = " ") shouldBe "2 1 1 4"
        tally.share(tally.passed).shouldBe(expected = 0.5f)
    }

    test("fails when one test failed and is skipped only when every test was skipped") {
        TestTally(passed = 3, failed = 1, skipped = 0).status shouldBe TestStatus.Failed
        TestTally(passed = 0, failed = 0, skipped = 2).status shouldBe TestStatus.Skipped
        TestTally(passed = 1, failed = 0, skipped = 1).status shouldBe TestStatus.Passed
        TestTally(passed = 0, failed = 0, skipped = 0).status shouldBe TestStatus.Passed
    }

    test("has no share without tests") {
        TestTally(passed = 0, failed = 0, skipped = 0).share(count = 0) shouldBe 0f
    }

    test("names the suites with a failed test") {
        val suites = listOf(
            TestSuite(name = "green", tests = listOf(testOf(TestStatus.Passed))),
            TestSuite(name = "red", tests = listOf(testOf(TestStatus.Passed), testOf(TestStatus.Failed))),
        )

        failingSuitesOf(suites) shouldBe setOf("red")
    }
})
