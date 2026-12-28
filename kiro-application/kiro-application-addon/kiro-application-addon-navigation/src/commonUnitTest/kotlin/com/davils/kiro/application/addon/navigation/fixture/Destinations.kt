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

package com.davils.kiro.application.addon.navigation.fixture

import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.route.ParameterTypes
import com.davils.kiro.application.addon.navigation.route.destination
import com.davils.kiro.application.core.controller.NoController

internal val Home: Destination<HomeRoute, NoController> = destination(id = "home", path = "") {
    content { _ -> }
    decode { HomeRoute }
}

internal val ServerPage: Destination<ServerRoute, NoController> =
    destination(id = "servers.detail", path = "servers/{id}") {
        content { _ -> }
        val id = parameter(name = "id", type = ParameterTypes.Long)
        encode { server -> set(id, server.id) }
        decode { ServerRoute(id = get(id)) }
        title { server -> "Server ${server.id}" }
    }

internal val Search: Destination<SearchRoute, NoController> = destination(id = "search", path = "search/{text}") {
    content { _ -> }
    val text = parameter(name = "text", type = ParameterTypes.Text)
    val page = query(name = "page", type = ParameterTypes.Int)
    encode { search ->
        set(text, search.text)
        search.page?.let { value -> set(page, value) }
    }
    decode { SearchRoute(text = get(text), page = getOrNull(page)) }
}

internal val Modes: Destination<ModeRoute, NoController> = destination(id = "modes", path = "modes/{mode}") {
    content { _ -> }
    val mode = parameter(name = "mode", type = ParameterTypes.enum<Mode>())
    encode { route -> set(mode, route.mode) }
    decode { ModeRoute(mode = get(mode)) }
}
