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

import com.davils.kiro.application.addon.navigation.guard.Denial
import com.davils.kiro.application.addon.navigation.guard.NavigationKind
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.stack.Entry
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.fold
import com.davils.kore.core.outcome.getOrNull

internal val HELD: NavigationResult = NavigationResult.Denied(Denial.CONDITION_ACTIVE)

internal class Admissions(
    private val environment: RouterEnvironment,
    private val entries: Entries,
    private val pages: PageRouterImpl,
) {
    private val routeGuards: RouteGuards = RouteGuards(environment)

    suspend fun admit(wish: Wish, kind: NavigationKind, from: Entry?): Outcome<Admitted, NavigationResult> =
        routeGuards.admit(wish = wish, kind = kind, from = from)

    suspend fun admittedOf(
        wishes: List<Wish>,
        from: Entry?,
        kind: NavigationKind,
    ): Outcome<List<Admitted>, NavigationResult> = when (kind == NavigationKind.Restore) {
        true -> routeGuards.admitPrefix(wishes = wishes, from = from, kind = kind)
        false -> routeGuards.admitAll(wishes = wishes, from = from, kind = kind)
    }

    suspend fun createdOf(admission: Admission): Outcome<List<Entry>, NavigationResult> =
        when (val renewed = renewedOf(admission)) {
            is Outcome.Failure -> renewed
            is Outcome.Success -> openedOf(renewed.value)
        }

    suspend fun openedOf(admitted: List<Admitted>): Outcome<List<Entry>, NavigationResult> {
        val refusal = admitted.firstNotNullOfOrNull(::refusalOf)
        if (refusal != null) return Outcome.Failure(refusal)
        val opened = entries.openedAll(admitted = admitted, pages = pages)
        val late = admitted.firstNotNullOfOrNull(::refusalOf)
        if (late != null) entries.abandon(opened.getOrNull().orEmpty())
        return late?.let { found -> Outcome.Failure(found) } ?: opened
    }

    fun heldOf(destination: Destination<*, *>, isExempt: Boolean): NavigationResult? {
        val hold = environment.holding.current.takeUnless { isExempt } ?: return null
        return HELD.takeUnless { hold.allows(destination) }
    }

    override fun toString(): String = "Admissions(${environment.holding})"

    private suspend fun renewedOf(admission: Admission): Outcome<List<Admitted>, NavigationResult> {
        val person = environment.principal.value
        if (admission.person.isSamePersonAs(person)) return Outcome.Success(admission.admitted)
        val wishes = admission.admitted.map { found -> Wish(target = found.target, isExempt = found.isExempt) }
        val renewed = routeGuards.admitAll(wishes = wishes, from = admission.from, kind = admission.kind)
        val isUnmoved = renewed.fold(
            onSuccess = { found -> found.zip(wishes).all { [now, before] -> now.target.isSameAs(before.target) } },
            onFailure = { _ -> true },
        )
        val isSame = person.isSamePersonAs(environment.principal.value)
        return renewed.takeIf { isSame && isUnmoved } ?: Outcome.Failure(NavigationResult.Cancelled)
    }

    private fun refusalOf(admitted: Admitted): NavigationResult? {
        val destination = admitted.target.destination
        val isKnown = environment.destinations.isKnown(destination)
        val held = heldOf(destination = destination, isExempt = admitted.isExempt)
        return NavigationResult.NotFound.takeUnless { isKnown } ?: held
    }
}
