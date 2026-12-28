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

package com.davils.kiro.application.addon.navigation.window

import com.davils.kiro.application.core.controller.Controller
import kotlin.reflect.KClass

/**
 * Describes a [WindowKind], a top-level value.
 *
 * ```kotlin
 * val MainWindow: WindowKind<MainWindowController> = windowKind(id = "main") {
 *     start(Home)
 *     controller { context -> MainWindowController(window = context.window, scope = context.scope) }
 * }
 * ```
 *
 * @param C the class of the controller of a window; [com.davils.kiro.application.core.controller.NoController] for a
 *   kind without one.
 * @param id the id of the kind, a dotted name in lower case of at most
 *   [com.davils.kiro.application.addon.navigation.Limits.MAX_ID_LENGTH] characters.
 * @param block describes the kind.
 * @return the kind.
 * @throws com.davils.kore.core.validation.report.ValidationException if the description breaks a rule; each violation
 *   names its code of [com.davils.kiro.application.addon.navigation.ViolationCodes].
 * @since 1.0.0
 */
public inline fun <reified C : Controller<*>> windowKind(
    id: String,
    noinline block: WindowKindBuilder<C>.() -> Unit,
): WindowKind<C> = windowKindOf(id = id, controllerClass = C::class, block = block)

@PublishedApi
internal fun <C : Controller<*>> windowKindOf(
    id: String,
    controllerClass: KClass<C>,
    block: WindowKindBuilder<C>.() -> Unit,
): WindowKind<C> {
    val builder = WindowKindBuilder(id = id, controllerClass = controllerClass)
    builder.block()
    return builder.build()
}
