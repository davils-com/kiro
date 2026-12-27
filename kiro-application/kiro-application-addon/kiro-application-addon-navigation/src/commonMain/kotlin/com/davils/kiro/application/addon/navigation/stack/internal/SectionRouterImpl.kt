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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.application.addon.navigation.stack.internal

import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.route.Section
import com.davils.kiro.application.addon.navigation.stack.Entry
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.navigation.stack.SectionRouter
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class SectionRouterImpl(private val routers: List<Pair<Section, PageRouterImpl>>) : SectionRouter {
    private val chosen: MutableStateFlow<Section> = MutableStateFlow(routers.first().first)

    val nested: List<PageRouterImpl> get() = routers.map { [_, router] -> router }

    override val sections: List<Section> = routers.map { [section, _] -> section }.immutableList()

    override val selected: StateFlow<Section> = chosen.asStateFlow()

    override fun pages(section: Section): PageRouter = routerOf(section)

    override fun select(section: Section) {
        routerOf(section)
        chosen.value = section
    }

    fun entriesTopDown(): List<Entry> = routers.flatMap { [_, router] ->
        val entries = router.stack.value.entries
        entries.asReversed()
    }

    suspend fun close(reason: LeaveReason) {
        routers.forEach { [_, router] -> router.closeAll(reason) }
    }

    override fun toString(): String = "SectionRouter(sections=${sections.size})"

    private fun routerOf(section: Section): PageRouterImpl {
        val router = routers.firstOrNull { [found, _] -> found === section }?.second
        return requireNotNull(router) { "The section belongs to another entry" }
    }
}
