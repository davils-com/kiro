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

import com.davils.kiro.application.addon.navigation.guard.NavigationKind
import com.davils.kiro.application.addon.navigation.guard.NavigationRequest
import com.davils.kiro.application.addon.navigation.route.Presentation
import com.davils.kiro.application.addon.navigation.stack.BackStack
import com.davils.kiro.application.addon.navigation.stack.Entry
import com.davils.kiro.application.addon.navigation.stack.Launch
import com.davils.kiro.application.addon.navigation.stack.NavigationOptions
import com.davils.kiro.application.addon.navigation.stack.PopUpTo

internal fun remainingOf(entries: List<Entry>, options: NavigationOptions): List<Entry> {
    val popped = poppedOf(entries = entries, popUpTo = options.popUpTo)
    return when (options.launch) {
        Launch.Reset -> emptyList()
        Launch.Replace -> popped.dropLast(1)
        Launch.Push, Launch.SingleTop, Launch.BringToFront -> popped
    }
}

internal fun reachedOf(entries: List<Entry>, step: Step): Entry? = when (step.options.launch) {
    Launch.SingleTop -> entries.lastOrNull()?.takeIf { entry -> entry.target.isSameAs(step.target) }
    Launch.BringToFront -> entries.lastOrNull { entry -> entry.target.isSameAs(step.target) }
    Launch.Push, Launch.Replace, Launch.Reset -> null
}

internal fun shownWith(entries: List<Entry>, entry: Entry): List<Entry> {
    val above = entries.drop(entries.indexOf(entry) + 1)
    val overlays = above.takeWhile { found -> found.destination.presentation != Presentation.Page }
    val isPage = entry.destination.presentation == Presentation.Page
    return listOf(entry) + overlays.takeIf { isPage }.orEmpty()
}

internal fun requestOf(current: BackStack, target: Target, kind: NavigationKind): NavigationRequest =
    NavigationRequest(from = current.top, to = target.route, destination = target.destination, kind = kind)

private fun poppedOf(entries: List<Entry>, popUpTo: PopUpTo?): List<Entry> {
    val index = popUpTo?.let { pop -> entries.indexOfLast { entry -> entry.destination === pop.destination } } ?: -1
    val removedToo = 1.takeIf { popUpTo?.isInclusive == true } ?: 0
    return entries.takeIf { index < 0 } ?: entries.take(index + 1 - removedToo)
}
