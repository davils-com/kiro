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

package com.davils.kiro.application.addon.navigation.internal

import com.davils.kiro.application.addon.navigation.NavigationConfiguration
import com.davils.kiro.application.addon.navigation.link.internal.LinkResolver
import com.davils.kiro.application.addon.navigation.menu.Menu
import com.davils.kiro.application.addon.navigation.menu.internal.MenuEntry
import com.davils.kiro.application.addon.navigation.menu.internal.MenuShortcuts
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.route.RouteLink
import com.davils.kiro.application.addon.navigation.stack.internal.DestinationIndex
import com.davils.kiro.application.addon.navigation.stack.internal.DestinationLookup
import com.davils.kiro.application.addon.navigation.stack.internal.Target
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.internal.KindLookup
import com.davils.kiro.application.addon.navigation.workspace.internal.DestinationDirectory
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@OptIn(DavilsInternal::class)
internal class Catalog(private val configuration: NavigationConfiguration) :
    DestinationLookup, KindLookup, DestinationDirectory {
    private val contents: MutableStateFlow<Contents> =
        MutableStateFlow(Contents(destinations = configuration.destinations, kinds = configuration.kinds))
    private val menuList: MutableStateFlow<List<Menu>> = MutableStateFlow(configuration.menus)
    private val known: MutableStateFlow<List<Destination<*, *>>> = MutableStateFlow(configuration.destinations)

    private val keyed: MutableStateFlow<MenuShortcuts> =
        MutableStateFlow(MenuShortcuts(menus = configuration.menus, destinations = contents.value.index))

    val destinations: StateFlow<List<Destination<*, *>>> = known.asStateFlow()

    val menus: StateFlow<List<Menu>> = menuList.asStateFlow()

    val shortcuts: StateFlow<MenuShortcuts> = keyed.asStateFlow()

    val kinds: List<WindowKind<*>> get() = contents.value.kinds

    val resolver: LinkResolver get() = contents.value.resolver

    override val all: List<Destination<*, *>> get() = contents.value.destinations

    fun update(destinations: List<Destination<*, *>>, kinds: List<WindowKind<*>>, menus: List<Menu>) {
        val ids = configuration.destinations.map { destination -> destination.id }.toSet()
        val kindIds = configuration.kinds.map { kind -> kind.id }.toSet()
        val added = destinations.filterNot { destination -> destination.id in ids }
        val addedKinds = kinds.filterNot { kind -> kind.id in kindIds }
        val updated = Contents(
            destinations = added + configuration.destinations,
            linked = configuration.destinations + added,
            kinds = configuration.kinds + addedKinds,
        )
        contents.value = updated
        known.value = updated.destinations.immutableList()
        val described = configuration.menus + menus
        menuList.value = described
        keyed.value = MenuShortcuts(menus = described, destinations = updated.index)
    }

    override fun destinationOf(route: Route): Destination<*, *>? = contents.value.index.destinationOf(route)

    override fun targetOf(link: RouteLink): Target? = resolver.targetOf(link)

    override fun isKnown(destination: Destination<*, *>): Boolean = contents.value.index.isKnown(destination)

    override fun isKnown(kind: WindowKind<*>): Boolean = contents.value.kinds.any { found -> found === kind }

    fun isComplete(): Boolean {
        val found = contents.value
        val entries = Menu.flattened(menuList.value.flatMap { menu -> menu.entries })
        val items = entries.filterIsInstance<MenuEntry.Item>()
        val referenced = buildList {
            found.kinds.flatMapTo(this) { kind -> kind.destinations + kind.start }
            addAll(listOfNotNull(this@Catalog.configuration.fallback?.destination))
            items.mapNotNullTo(this) { item -> item.destination }
        }
        return referenced.all { destination -> found.index.isKnown(destination) }
    }

    override fun toString(): String =
        "Catalog(destinations=${contents.value.destinations.size}, kinds=${contents.value.kinds.size})"

    private class Contents(
        val destinations: List<Destination<*, *>>,
        val kinds: List<WindowKind<*>>,
        linked: List<Destination<*, *>> = destinations,
    ) {
        val index: DestinationIndex = DestinationIndex(destinations)

        val resolver: LinkResolver = LinkResolver(linked)
    }
}
