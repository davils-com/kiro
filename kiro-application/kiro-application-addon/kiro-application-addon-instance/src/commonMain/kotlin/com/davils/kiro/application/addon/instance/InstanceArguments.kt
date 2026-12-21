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

package com.davils.kiro.application.addon.instance

import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope

private val NAME: Regex = Regex("--[a-z0-9]+(-[a-z0-9]+)*")

/**
 * The arguments an application declares, made by [ArgumentsBuilder]: the only ones a later start may hand over, and
 * the only ones the start of the application keeps for its activation.
 *
 * Immutable and safe to share between threads.
 *
 * @since 1.0.0
 */
public class InstanceArguments internal constructor(
    declaredFlags: List<String>,
    declaredOptions: List<String>,
) : Validatable {
    private val declared: List<String> = declaredFlags + declaredOptions

    /**
     * The flags, such as `--minimized`, which stand alone.
     *
     * @since 1.0.0
     */
    public val flags: Set<String> = declaredFlags.toSet()

    /**
     * The options, such as `--profile`, which take a value as `--profile=work` or `--profile work`.
     *
     * @since 1.0.0
     */
    public val options: Set<String> = declaredOptions.toSet()

    override fun ValidationScope.validate() {
        if (declared.size > Limits.MAX_DECLARED_ARGUMENTS) {
            val message = "must declare at most ${Limits.MAX_DECLARED_ARGUMENTS} flags and options"
            fail(::flags, message, ViolationCodes.TOO_MANY_ARGUMENTS)
        }
        if (declared.any { name -> !isName(name) }) {
            val message = "must be two dashes followed by lower-case letters, digits and single dashes"
            fail(::flags, message, ViolationCodes.INVALID_ARGUMENT)
        }
        if (declared.size != declared.toSet().size) {
            fail(::flags, "must declare every flag and option once", ViolationCodes.DUPLICATE_ARGUMENT)
        }
        if (Limits.AUTOSTART_ARGUMENT in declared) {
            fail(::flags, "must not declare ${Limits.AUTOSTART_ARGUMENT}", ViolationCodes.RESERVED_ARGUMENT)
        }
    }

    /**
     * Compares the declarations.
     *
     * @param other the other value.
     * @return whether [other] declares the same flags and options.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean =
        other is InstanceArguments && other.flags == flags && other.options == options

    /**
     * Hashes the declarations.
     *
     * @return the hash.
     * @since 1.0.0
     */
    override fun hashCode(): Int = listOf(flags, options).hashCode()

    /**
     * Shows how many flags and options are declared.
     *
     * @return the declarations as text.
     * @since 1.0.0
     */
    override fun toString(): String = "InstanceArguments(flags=${flags.size}, options=${options.size})"

    private fun isName(name: String): Boolean = name.length <= Limits.MAX_ARGUMENT_NAME_LENGTH && NAME.matches(name)
}
