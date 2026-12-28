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

package com.davils.kiro.application.addon.navigation.route

import com.davils.kiro.application.core.controller.Controller
import kotlin.reflect.KClass

/**
 * Describes a destination for the routes of the class [R], as a top-level value such as
 *
 * ```kotlin
 * val ServerPage: Destination<Server, ServerController> = destination(id = "servers.detail", path = "servers/{id}") {
 *     val id = parameter(name = "id", type = ParameterTypes.Long)
 *     encode { server -> set(id, server.id) }
 *     decode { Server(id = get(id)) }
 *     controller { context -> ServerController(id = context.route.id, scope = context.scope) }
 *     content { controller -> ServerPage(controller) }
 * }
 * ```
 *
 * The block runs once, at once, on the calling thread.
 *
 * @param R the class of the routes of the destination; a route is looked up by its exact class.
 * @param C the class of the controller of an entry; [com.davils.kiro.application.core.controller.NoController] for a
 *   destination without one.
 * @param id the id, a dotted name in lower case such as `servers.detail`; the stable key in links and snapshots.
 * @param path the path template, such as `servers/{id}`, as [PathTemplate] describes it.
 * @param block describes the destination.
 * @return the destination.
 * @throws com.davils.kore.core.validation.report.ValidationException if the description breaks a rule; its report
 *   names every problem with a code of [com.davils.kiro.application.addon.navigation.ViolationCodes].
 * @since 1.0.0
 */
public inline fun <reified R : Route, reified C : Controller<*>> destination(
    id: String,
    path: String,
    noinline block: DestinationBuilder<R, C>.() -> Unit,
): Destination<R, C> = destinationOf(
    id = id,
    path = path,
    routeClass = R::class,
    controllerClass = C::class,
    block = block,
)

@PublishedApi
internal fun <R : Route, C : Controller<*>> destinationOf(
    id: String,
    path: String,
    routeClass: KClass<R>,
    controllerClass: KClass<C>,
    block: DestinationBuilder<R, C>.() -> Unit,
): Destination<R, C> {
    val builder = DestinationBuilder(id = id, path = path, routeClass = routeClass, controllerClass = controllerClass)
    builder.block()
    return builder.build()
}
