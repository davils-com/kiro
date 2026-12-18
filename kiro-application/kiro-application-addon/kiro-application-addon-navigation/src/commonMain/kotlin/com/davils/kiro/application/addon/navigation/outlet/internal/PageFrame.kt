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

package com.davils.kiro.application.addon.navigation.outlet.internal

import com.davils.kiro.application.addon.navigation.route.Presentation
import com.davils.kiro.application.addon.navigation.stack.BackStack
import com.davils.kiro.application.addon.navigation.stack.Entry
import com.davils.kiro.application.addon.navigation.stack.EntryId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.runningFold

internal class PageFrame private constructor(
    val entry: Entry?,
    val operation: StackOperation,
    private val pages: List<EntryId>,
) {
    fun next(stack: BackStack): PageFrame {
        val next = idsOf(stack)
        return PageFrame(entry = stack.page, operation = StackOperation.of(previous = pages, next = next), pages = next)
    }

    override fun toString(): String = "PageFrame(${entry?.run { destination.id }.orEmpty()}, $operation)"

    companion object {
        val EMPTY: PageFrame = PageFrame(entry = null, operation = StackOperation.None, pages = emptyList())

        fun of(stack: BackStack): PageFrame = EMPTY.next(stack)

        private fun idsOf(stack: BackStack): List<EntryId> {
            val pages = stack.entries.filter { entry -> entry.destination.presentation == Presentation.Page }
            return pages.map { entry -> entry.id }
        }
    }
}

internal fun framesOf(stacks: Flow<BackStack>): Flow<PageFrame> {
    val frames = stacks.runningFold(PageFrame.EMPTY) { frame, stack -> frame.next(stack) }
    return frames.drop(1)
}
