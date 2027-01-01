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

package com.davils.kiro.application.testing.architecture.internal

import com.davils.kiro.application.testing.architecture.ArchitectureViolation

internal class DependencyRules(root: String) : ArchitectureRule {
    private val homeless: String =
        "is in no layer: $root has only ${Layer.entries.joinToString { layer -> layer.path }}"

    override fun check(found: CompiledClass): List<ArchitectureViolation> {
        if (found.isOutside) return emptyList()
        return found.layer?.let { layer -> forbidden(found, layer) } ?: listOf(found.violation(homeless))
    }

    private fun forbidden(found: CompiledClass, layer: Layer): List<ArchitectureViolation> {
        val places = found.references.filterNot { place -> isKnown(place = place, to = layer, from = found.place) }
        return places.map { place -> found.violation("knows $place, which ${layer.path} must not know") }
    }

    private fun isKnown(place: String, to: Layer, from: String): Boolean {
        val other = Layer.of(place.substringBeforeLast(delimiter = '.', missingDelimiterValue = ""))
        val isWired = other == Layer.Mock && from.startsWith(MODULES)
        return other == null || isWired || to.mayKnow(other)
    }

    private companion object {
        val MODULES: String = "${Layer.App.path}.module."
    }
}
