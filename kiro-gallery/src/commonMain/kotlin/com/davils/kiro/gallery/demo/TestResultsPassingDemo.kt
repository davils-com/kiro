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
import com.davils.kiro.ui.code.disclosure.rememberDisclosureKeys
import com.davils.kiro.ui.code.testresults.TestCase
import com.davils.kiro.ui.code.testresults.TestResults
import com.davils.kiro.ui.code.testresults.TestStatus
import com.davils.kiro.ui.code.testresults.TestSuite
import kotlin.time.Duration.Companion.milliseconds

@Composable
internal fun TestResultsPassingDemo() {
    TestResults(
        suites = listOf(
            TestSuite(
                name = "InvoiceTest",
                tests = listOf(
                    TestCase(name = "rounds the tax per line", status = TestStatus.Passed, duration = 4.milliseconds),
                    TestCase(name = "adds the shipping", status = TestStatus.Passed, duration = 3.milliseconds),
                    TestCase(name = "writes the PDF", status = TestStatus.Passed, duration = 612.milliseconds),
                ),
            ),
        ),
        modifier = Modifier.width(560.dp),
        duration = 640.milliseconds,
        keys = rememberDisclosureKeys(initial = setOf("InvoiceTest")),
    )
}
