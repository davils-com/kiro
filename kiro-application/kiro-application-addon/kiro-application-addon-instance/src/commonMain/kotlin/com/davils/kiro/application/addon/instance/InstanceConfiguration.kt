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

import com.davils.kiro.application.addon.instance.internal.InstancePlatform
import com.davils.kiro.application.addon.instance.internal.isScheme
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope
import kotlin.time.Duration

/**
 * The validated description of the addon [Instance], made by [InstanceBuilder].
 *
 * Immutable and safe to share between threads.
 *
 * @property mode whether the application runs once or as often as it is started.
 * @property schemes the schemes of the links the application takes, in lower case.
 * @property arguments the arguments the application declares.
 * @property handoff what the running instance does with its windows when a later start hands over.
 * @property handoffTimeout how long a later start tries to reach the running instance.
 * @param platform the way to the operating system, or `null` for the one of the system.
 * @since 1.0.0
 */
public class InstanceConfiguration internal constructor(
    public val mode: InstanceMode,
    public val schemes: Set<String>,
    public val arguments: InstanceArguments,
    public val handoff: Handoff,
    public val handoffTimeout: Duration,
    platform: InstancePlatform?,
) : Validatable {
    internal val platform: InstancePlatform? = platform

    override fun ValidationScope.validate() {
        if (schemes.size > Limits.MAX_SCHEMES) {
            fail(::schemes, "must be at most ${Limits.MAX_SCHEMES}", ViolationCodes.TOO_MANY_SCHEMES)
        }
        if (schemes.any { scheme -> !isScheme(scheme) }) {
            val message = "must be schemes of RFC 3986 in lower case of at most ${Limits.MAX_SCHEME_LENGTH} characters"
            fail(::schemes, message, ViolationCodes.INVALID_SCHEME)
        }
        if (handoffTimeout !in Limits.MIN_HANDOFF_TIMEOUT..Limits.MAX_HANDOFF_TIMEOUT) {
            val message = "must be from ${Limits.MIN_HANDOFF_TIMEOUT} to ${Limits.MAX_HANDOFF_TIMEOUT}"
            fail(::handoffTimeout, message, ViolationCodes.INVALID_HANDOFF_TIMEOUT)
        }
    }

    /**
     * Shows the mode, the handoff, its timeout and how many schemes and arguments are declared.
     *
     * @return the configuration as text.
     * @since 1.0.0
     */
    override fun toString(): String =
        "InstanceConfiguration(mode=$mode, schemes=${schemes.size}, arguments=$arguments, handoff=$handoff, " +
            "handoffTimeout=$handoffTimeout)"
}
