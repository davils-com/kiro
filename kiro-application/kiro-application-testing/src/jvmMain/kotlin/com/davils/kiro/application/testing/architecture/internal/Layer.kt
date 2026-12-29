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

internal enum class Layer(val path: String) {
    Dto(path = "data.dto"),
    Source(path = "data.source"),
    Service(path = "data.service"),
    Mock(path = "data.mock"),
    Mapper(path = "data.mapper"),
    Repository(path = "data.repository"),
    Model(path = "domain.model"),
    UseCase(path = "domain.usecase"),
    Infrastructure(path = "infrastructure"),
    Presentation(path = "presentation"),
    App(path = "app"),
    ;

    fun mayKnow(other: Layer): Boolean = other == this || other in known()

    private fun known(): Set<Layer> = when (this) {
        Dto, Model, Infrastructure -> emptySet()
        Source -> setOf(Dto)
        Service -> setOf(Source, Dto, Infrastructure)
        Mock -> setOf(Source, Dto)
        Mapper -> setOf(Dto, Model)
        Repository -> setOf(Source, Mapper, Dto, Model)
        UseCase -> setOf(Repository, Model)
        Presentation -> setOf(Model, UseCase, Infrastructure)
        App -> entries.toSet() - Mock
    }

    companion object {
        fun of(place: String): Layer? =
            entries.firstOrNull { layer -> place == layer.path || place.startsWith("${layer.path}.") }
    }
}
