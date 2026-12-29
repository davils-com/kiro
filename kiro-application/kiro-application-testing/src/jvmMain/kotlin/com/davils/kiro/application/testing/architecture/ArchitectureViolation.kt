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

package com.davils.kiro.application.testing.architecture

/**
 * One place that breaks the rules of the layers, as [ArchitectureCheck] finds it.
 *
 * Immutable and thread-safe.
 *
 * @property place the class, with its package below the root of the module.
 * @property problem what is wrong with it and what the rule is.
 * @since 1.0.0
 */
public class ArchitectureViolation internal constructor(public val place: String, public val problem: String) {
    /**
     * Compares the place and the problem.
     *
     * @param other the object to compare with.
     * @return whether [other] is the same violation.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean =
        other is ArchitectureViolation && other.place == place && other.problem == problem

    /**
     * Hashes the place and the problem.
     *
     * @return the hash code.
     * @since 1.0.0
     */
    override fun hashCode(): Int = listOf(place, problem).hashCode()

    /**
     * Shows the violation as a line for the report of a test.
     *
     * @return the violation as text.
     * @since 1.0.0
     */
    override fun toString(): String = "$place $problem"
}
