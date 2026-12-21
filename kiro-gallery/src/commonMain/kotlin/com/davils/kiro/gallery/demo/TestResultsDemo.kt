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

package com.davils.kiro.gallery.demo

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.code.testresults.TestCase
import com.davils.kiro.ui.code.testresults.TestResults
import com.davils.kiro.ui.code.testresults.TestStatus
import com.davils.kiro.ui.code.testresults.TestSuite
import kotlin.time.Duration.Companion.milliseconds

@Composable
internal fun TestResultsDemo() {
    TestResults(
        suites = listOf(
            TestSuite(
                name = "CartTest",
                tests = listOf(
                    TestCase(name = "adds an item", status = TestStatus.Passed, duration = 14.milliseconds),
                    TestCase(name = "removes an item", status = TestStatus.Passed, duration = 9.milliseconds),
                ),
                duration = 31.milliseconds,
            ),
            TestSuite(
                name = "CheckoutTest",
                tests = listOf(
                    TestCase(name = "totals the cart", status = TestStatus.Passed, duration = 22.milliseconds),
                    TestCase(
                        name = "pays with a saved card",
                        status = TestStatus.Failed,
                        duration = 310.milliseconds,
                        message = "Expected status 200 but was 402",
                        stackTrace = "at CheckoutTest.paysWithSavedCard(CheckoutTest.kt:48)",
                    ),
                ),
                duration = 342.milliseconds,
            ),
        ),
        modifier = Modifier.width(560.dp),
        duration = 1_284.milliseconds,
    )
}
