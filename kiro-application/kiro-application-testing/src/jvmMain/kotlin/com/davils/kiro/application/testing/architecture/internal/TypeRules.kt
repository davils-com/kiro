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

import com.davils.kiro.application.core.controller.Controller
import com.davils.kiro.application.core.controller.ControllerState
import com.davils.kiro.application.core.data.DataSource
import com.davils.kiro.application.core.data.DataTransferObject
import com.davils.kiro.application.core.data.Mock
import com.davils.kiro.application.core.data.Repository
import com.davils.kiro.application.core.data.Service
import com.davils.kiro.application.core.data.ToDomainMapper
import com.davils.kiro.application.core.data.ToDtoMapper
import com.davils.kiro.application.core.domain.DomainModel
import com.davils.kiro.application.core.domain.UseCase
import com.davils.kiro.application.core.domain.WatchUseCase
import com.davils.kiro.application.testing.architecture.ArchitectureViolation
import java.lang.reflect.Method
import java.lang.reflect.Modifier

private const val INPUT: String = "Input"

private val HOMES: Map<Class<*>, Layer> = mapOf(
    DataTransferObject::class.java to Layer.Dto,
    Service::class.java to Layer.Service,
    Mock::class.java to Layer.Mock,
    ToDomainMapper::class.java to Layer.Mapper,
    ToDtoMapper::class.java to Layer.Mapper,
    Repository::class.java to Layer.Repository,
    DomainModel::class.java to Layer.Model,
    UseCase::class.java to Layer.UseCase,
    WatchUseCase::class.java to Layer.UseCase,
    Controller::class.java to Layer.Presentation,
    ControllerState::class.java to Layer.Presentation,
)

private val NAMES: Map<String, Class<*>> = mapOf(
    "Service" to Service::class.java,
    "Mock" to Mock::class.java,
    "Repository" to Repository::class.java,
    "Controller" to Controller::class.java,
)

private val CLASSES_ONLY: Set<Layer> = setOf(Layer.Mapper, Layer.Repository, Layer.UseCase)

internal class TypeRules : ArchitectureRule {
    override fun check(found: CompiledClass): List<ArchitectureViolation> {
        if (found.isOutside) return emptyList()
        val typed = listOf(misplaced(found), misnamed(found), missing(found)).takeIf { found.isOwn }
        val problems = typed ?: listOf(loose(found).takeIf { found.isFacade })
        return problems.filterNotNull().map(found::violation)
    }

    private fun misplaced(found: CompiledClass): String? {
        val home = HOMES.entries.firstOrNull { (marker, layer) -> found.isA(marker) && layer != found.layer }
        return home?.let { (marker, layer) -> "is a ${marker.simpleName}, which belongs into ${layer.path}" }
    }

    private fun misnamed(found: CompiledClass): String? {
        val name = NAMES.entries.firstOrNull { (ending, type) -> found.name.endsWith(ending) != found.isA(type) }
        return name?.let { (ending, type) -> "must be a ${type.simpleName} exactly if its name ends with $ending" }
    }

    private fun missing(found: CompiledClass): String? {
        val expected = when (found.layer) {
            Layer.Dto -> "a DataTransferObject".unless(found.isA(DataTransferObject::class.java))
            Layer.Source -> "an interface that is a DataSource".unless(isSource(found))
            Layer.Service -> "a Service, because it is a DataSource".unless(isServed(found))
            Layer.Mock -> "a Mock".unless(found.isA(Mock::class.java))
            Layer.Mapper -> "a ToDomainMapper, a ToDtoMapper or both".unless(isMapper(found))
            Layer.Repository -> "a Repository".unless(found.isA(Repository::class.java))
            Layer.Model -> "a DomainModel".unless(found.isA(DomainModel::class.java))
            Layer.UseCase -> "a UseCase, a WatchUseCase or the Input of one".unless(isUseCase(found))
            Layer.Presentation, Layer.Infrastructure, Layer.App, null -> null
        }
        return expected?.let { text -> "must be $text" }
    }

    private fun loose(found: CompiledClass): String? {
        val layer = found.layer?.takeIf { place -> place in CLASSES_ONLY } ?: return null
        val hasFunctions = found.type.declaredMethods.any(::isOpen)
        return "has functions outside of a class, and ${layer.path} holds classes only".takeIf { hasFunctions }
    }

    private fun isOpen(method: Method): Boolean = !method.isSynthetic && !Modifier.isPrivate(method.modifiers)

    private fun isSource(found: CompiledClass): Boolean = found.type.isInterface && found.isA(DataSource::class.java)

    private fun isServed(found: CompiledClass): Boolean =
        found.isA(Service::class.java) || !found.isA(DataSource::class.java)

    private fun isMapper(found: CompiledClass): Boolean =
        found.isA(ToDomainMapper::class.java) || found.isA(ToDtoMapper::class.java)

    private fun isUseCase(found: CompiledClass): Boolean =
        found.isA(UseCase::class.java) || found.isA(WatchUseCase::class.java) || found.name.endsWith(INPUT)

    private fun String.unless(isKept: Boolean): String? = takeUnless { isKept }
}
