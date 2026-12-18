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

package com.davils.kiro.application.addon.navigation.stack.internal

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.ViolationCodes
import com.davils.kiro.application.addon.navigation.guard.internal.RedirectCondition
import com.davils.kiro.application.addon.navigation.route.Presentation
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope

internal class ConditionTargets(
    private val global: List<RedirectCondition>,
    private val scoped: List<RedirectCondition>,
    private val lookup: DestinationLookup,
) : Validatable {
    override fun ValidationScope.validate() {
        val hasTooMany = global.size > Limits.MAX_CONDITIONS
        if (hasTooMany) fail("must redirect at most ${Limits.MAX_CONDITIONS} times", ViolationCodes.TOO_MANY_CONDITIONS)
        val destinations = (global + scoped).map { condition -> lookup.targetOf(condition.to)?.destination }
        val isEveryKnown = destinations.all { destination -> destination != null }
        if (!isEveryKnown) {
            fail("must redirect to a known destination", ViolationCodes.CONDITION_TARGET_UNKNOWN)
        }
        val known = destinations.filterNotNull()
        val isEveryPage = known.all { destination -> destination.presentation == Presentation.Page }
        if (!isEveryPage) fail("must redirect to a page", ViolationCodes.CONDITION_TARGET_NOT_A_PAGE)
        val isEveryPublic = known.all { destination -> destination.roles.isEmpty() }
        if (!isEveryPublic) {
            fail("must redirect to a page that needs no role", ViolationCodes.CONDITION_TARGET_REQUIRES_ROLE)
        }
    }

    override fun toString(): String = "ConditionTargets(global=${global.size}, scoped=${scoped.size})"
}
