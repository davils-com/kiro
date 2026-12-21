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
 * One test of a [TestSuite], as [TestResults] list it.
 *
 * @property name the name of the test.
 * @property status how the test ended.
 * @property duration how long the test ran, or `null` if it is not known.
 * @property message the message of the failure of the test, or `null` for none.
 * @property stackTrace the stack trace of the failure of the test, or `null` for none.
 * @since 1.0.0
 */
@Immutable
public class TestCase(
    public val name: String,
    public val status: TestStatus,
    public val duration: Duration? = null,
    public val message: String? = null,
    public val stackTrace: String? = null,
) {
    /**
     * Returns a copy of this [TestCase] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        name: String = this.name,
        status: TestStatus = this.status,
        duration: Duration? = this.duration,
        message: String? = this.message,
        stackTrace: String? = this.stackTrace,
    ): TestCase = TestCase(
        name = name,
        status = status,
        duration = duration,
        message = message,
        stackTrace = stackTrace,
    )

    override fun equals(other: Any?): Boolean = other is TestCase && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "TestCase(" +
        "name=$name, " +
        "status=$status, " +
        "duration=${duration ?: "null"}, " +
        "message=${message ?: "null"}, " +
        "stackTrace=${stackTrace ?: "null"})"

    private fun values(): List<Any?> = listOf(
        name,
        status,
        duration,
        message,
        stackTrace,
    )
}
