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

package com.davils.kiro.application.core.navigation.route.internal

import com.davils.kiro.application.core.navigation.route.Parameter
import com.davils.kiro.application.core.navigation.route.ParameterReader
import com.davils.kiro.application.core.navigation.route.ParameterWriter
import com.davils.kiro.application.core.navigation.route.Presentation
import com.davils.kiro.application.core.navigation.route.Route
import kotlin.reflect.KClass

internal class DestinationSpec<R : Route, C : Any>(
    val id: String,
    val path: String,
    val routeClass: KClass<R>,
    val controllerClass: KClass<C>,
    val presentation: Presentation,
    val parameters: List<Parameter<*>>,
    val encoder: (ParameterWriter.(R) -> Unit)?,
    val decoder: (ParameterReader.() -> R)?,
    val title: ((R) -> String)?,
)
