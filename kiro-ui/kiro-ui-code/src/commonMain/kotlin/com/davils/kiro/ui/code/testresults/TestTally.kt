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

internal class TestTally(val passed: Int, val failed: Int, val skipped: Int) {
    val total: Int get() = passed + failed + skipped

    val status: TestStatus
        get() {
            if (failed > 0) return TestStatus.Failed
            return TestStatus.Skipped.takeIf { total > 0 && skipped == total } ?: TestStatus.Passed
        }

    fun share(count: Int): Float = (count.toFloat() / total).takeIf { total > 0 } ?: 0f

    companion object {
        fun of(tests: List<TestCase>): TestTally = TestTally(
            passed = tests.count { test -> test.status == TestStatus.Passed },
            failed = tests.count { test -> test.status == TestStatus.Failed },
            skipped = tests.count { test -> test.status == TestStatus.Skipped },
        )
    }
}

internal fun failingSuitesOf(suites: List<TestSuite>): Set<String> {
    val failing = suites.filter { suite -> suite.tests.any { test -> test.status == TestStatus.Failed } }
    return failing.mapTo(mutableSetOf(), TestSuite::name)
}
