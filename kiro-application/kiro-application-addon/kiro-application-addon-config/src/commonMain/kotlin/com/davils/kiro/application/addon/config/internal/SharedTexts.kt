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

package com.davils.kiro.application.addon.config.internal

import com.davils.konfig.core.origin.ConfigScope
import com.davils.konfig.store.Config
import com.davils.konfig.store.InspectedResource

private const val OTHER: String = "-elsewhere"

internal object SharedTexts {
    private val schemes: List<String> = listOf(Places.SYSTEM, Places.POLICY)

    fun otherOf(scheme: String): ConfigScope = ConfigScope("$scheme$OTHER")

    fun isEnforced(config: Config<*>): Boolean =
        presentOf(config).any { resource -> resource.scope.name.removeSuffix(OTHER) == Places.POLICY }

    fun isMisplaced(config: Config<*>): Boolean = misplacedOf(config).isNotEmpty()

    fun misplacedOf(config: Config<*>): List<String> {
        val present = presentOf(config).groupBy(InspectedResource::scope, InspectedResource::profile)
        return schemes.filter { scheme ->
            val placed = present[ConfigScope(scheme)].orEmpty()
            val other = present[otherOf(scheme)].orEmpty()
            (other - placed.toSet()).isNotEmpty()
        }
    }

    private fun presentOf(config: Config<*>): List<InspectedResource> {
        val inspection = config.inspect()
        return inspection.resources.filter(InspectedResource::isPresent)
    }
}
