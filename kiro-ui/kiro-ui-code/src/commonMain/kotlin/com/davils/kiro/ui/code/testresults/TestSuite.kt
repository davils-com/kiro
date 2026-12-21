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

import androidx.compose.runtime.Immutable
import kotlin.time.Duration

/**
 * A group of tests, such as the tests of one class, as [TestResults] list it.
 *
 * @property name the name of the suite; it is also the key of the suite in the disclosure keys.
 * @property tests the tests of the suite, in the order in which they are listed.
 * @property duration how long the suite ran, or `null` if it is not known.
 * @since 1.0.0
 */
@Immutable
public class TestSuite(
    public val name: String,
    public val tests: List<TestCase>,
    public val duration: Duration? = null,
) {
    /**
     * Returns a copy of this [TestSuite] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        name: String = this.name,
        tests: List<TestCase> = this.tests,
        duration: Duration? = this.duration,
    ): TestSuite = TestSuite(
        name = name,
        tests = tests,
        duration = duration,
    )

    override fun equals(other: Any?): Boolean = other is TestSuite && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "TestSuite(" +
        "name=$name, " +
        "tests=$tests, " +
        "duration=${duration ?: "null"})"

    private fun values(): List<Any?> = listOf(
        name,
        tests,
        duration,
    )
}
