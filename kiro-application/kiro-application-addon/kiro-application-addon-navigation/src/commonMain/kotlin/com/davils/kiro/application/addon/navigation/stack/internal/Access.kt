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

import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.stack.Entry
import com.davils.kore.core.principal.Principal

internal fun Destination<*, *>.isPermittedFor(principal: Principal?): Boolean =
    roles.isEmpty() || principal?.hasAllRoles(roles) == true

internal fun Entry.isWithdrawnFrom(lookup: DestinationLookup): Boolean {
    val sections = state.sections.value
    val nested = sections?.entriesTopDown().orEmpty()
    return !lookup.isKnown(destination) || nested.any { entry -> entry.isWithdrawnFrom(lookup) }
}

internal fun Entry.isRevokedFor(principal: Principal?): Boolean {
    val sections = state.sections.value
    val nested = sections?.entriesTopDown().orEmpty()
    return !destination.isPermittedFor(principal) || nested.any { entry -> entry.isRevokedFor(principal) }
}

internal fun Principal?.isSamePersonAs(other: Principal?): Boolean = personOf(this) == personOf(other)

internal fun Principal?.isReplacedBy(other: Principal?): Boolean = this != null && !isSamePersonAs(other)

private fun personOf(principal: Principal?): List<Any?> =
    principal?.chain.orEmpty().flatMap { found -> listOf(found.kind, found.tenant, found.id) }
