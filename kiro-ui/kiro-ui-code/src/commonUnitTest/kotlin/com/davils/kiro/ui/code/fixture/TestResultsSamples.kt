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

package com.davils.kiro.ui.code.fixture

import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.code.testresults.TestCase
import com.davils.kiro.ui.code.testresults.TestResultsStyles
import com.davils.kiro.ui.code.testresults.TestStatus
import com.davils.kiro.ui.code.testresults.TestSuite
import com.davils.kiro.ui.core.Theme

internal fun testResultsSamples(theme: Theme): List<ValueSample> {
    val style = TestResultsStyles.Default.resolve(theme)
    val case = TestCase(name = "adds", status = TestStatus.Passed)
    val suite = TestSuite(name = "CartTest", tests = listOf(case))
    return listOf(
        ValueSample(name = "TestResultsStyle", value = style, copy = style.copy(), changed = style.copy(gap = 1.dp)),
        ValueSample(name = "TestCase", value = case, copy = case.copy(), changed = case.copy(message = "failed")),
        ValueSample(name = "TestSuite", value = suite, copy = suite.copy(), changed = suite.copy(tests = emptyList())),
    )
}
