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

package com.davils.kiro.application.addon.instance.config.internal

import com.davils.kiro.application.addon.instance.Limits
import com.davils.kiro.application.addon.instance.ViolationCodes
import com.davils.kiro.application.addon.instance.internal.Policy
import com.davils.kiro.application.addon.instance.internal.isScheme
import com.davils.konfig.core.restart.RequiresRestart
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope
import kotlinx.serialization.Serializable

private const val NONE: String = "none"

@Serializable
internal class InstanceSettings(
    @RequiresRestart
    val mode: ModeSetting? = null,
    @RequiresRestart
    val forwarding: ForwardingSetting? = null,
    @RequiresRestart
    val schemes: List<String>? = null,
    @RequiresRestart
    val limits: LimitSettings = LimitSettings(),
) : Validatable {
    private val facts: List<Any?> get() = listOf(mode, forwarding, schemes, limits)

    override fun ValidationScope.validate() {
        val named = schemes.orEmpty()
        if (named.size > Limits.MAX_SCHEMES) {
            fail(::schemes, "must name at most ${Limits.MAX_SCHEMES} schemes", ViolationCodes.TOO_MANY_SCHEMES)
        }
        if (named.any { scheme -> !isScheme(scheme) }) {
            fail(::schemes, "must name schemes of RFC 3986 in lower case", ViolationCodes.INVALID_SCHEME)
        }
        within(::limits) { with(limits) { validate() } }
    }

    fun toPolicy(): Policy = Policy(
        mode = mode?.mode,
        isForwarding = forwarding?.isEnabled,
        schemes = schemes?.toSet(),
        bounds = limits.toBounds(),
    )

    override fun equals(other: Any?): Boolean = other is InstanceSettings && other.facts == facts

    override fun hashCode(): Int = facts.hashCode()

    override fun toString(): String =
        "InstanceSettings(mode=${mode ?: NONE}, forwarding=${forwarding ?: NONE}, schemes=${schemes?.size ?: NONE}, " +
            "limits=$limits)"
}
