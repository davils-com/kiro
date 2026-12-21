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

package com.davils.kiro.application.addon.system

private val Code: Regex = Regex("[a-z][a-z0-9]*([.-][a-z0-9]+)*")

/**
 * Why an inhibitor is held, as a code such as `backup.upload`, never a free text. The code is what the system shows
 * and what the audit records.
 *
 * Immutable and thread-safe.
 *
 * @property code the code: lower-case letters and digits, parts separated by dots or hyphens, at most
 * [Limits.MAX_REASON_LENGTH] characters.
 * @constructor Takes the code.
 * @throws IllegalArgumentException if the code breaks that form.
 * @since 1.0.0
 */
public class InhibitReason(public val code: String) {
    init {
        require(isValid(code)) { "A reason of an inhibitor must be a code" }
    }

    override fun equals(other: Any?): Boolean = other is InhibitReason && other.code == code

    override fun hashCode(): Int = code.hashCode()

    override fun toString(): String = "InhibitReason($code)"

    /**
     * Checks codes.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * Tells whether a text is a valid code.
         *
         * @param code the text.
         * @return whether it is one.
         * @since 1.0.0
         */
        public fun isValid(code: String): Boolean = code.length <= Limits.MAX_REASON_LENGTH && Code.matches(code)
    }
}
