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

package com.davils.kiro.application.addon.shortcut.action.internal

import com.davils.kiro.application.addon.shortcut.Limits
import com.davils.kiro.application.addon.shortcut.ViolationCodes
import com.davils.kiro.application.addon.shortcut.internal.Names
import com.davils.kore.core.validation.ValidationScope

internal class ActionTraits(
    val roles: Set<String>,
    val isPreemptive: Boolean,
    val isRepeatable: Boolean,
    val isProtected: Boolean,
    val isAvailableInDialogs: Boolean,
) {
    fun ValidationScope.validate(isGlobal: Boolean) {
        val isGlobalOnly = isPreemptive || isAvailableInDialogs
        if (isGlobalOnly && !isGlobal) {
            fail("must apply in the whole application to go first or into dialogs", ViolationCodes.INVALID_OPTION)
        }
        if (roles.size > Limits.MAX_ROLES) {
            fail("must require at most ${Limits.MAX_ROLES} roles", ViolationCodes.TOO_MANY)
        }
        val areRolesValid = roles.all { role -> Names.isRole(role) }
        if (!areRolesValid) fail("must require roles without whitespace", ViolationCodes.INVALID_ROLE)
    }

    override fun equals(other: Any?): Boolean = other is ActionTraits && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ActionTraits(roles=${roles.size})"

    private fun values(): List<Any> = listOf(roles, isPreemptive, isRepeatable, isProtected, isAvailableInDialogs)
}
