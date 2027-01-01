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

package com.davils.kiro.application.testing.architecture

import com.davils.kiro.application.testing.architecture.clean.presentation.note.controller.NoteController
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlin.io.path.Path

private const val PLACE: String = "com.davils.kiro.application.testing.architecture"

private const val CLEAN: String = "clean"

private const val TEXTS: String = "texts"

private const val NAMED_REPOSITORY: String = "must be a Repository exactly if its name ends with Repository"

private const val PAGE_CONTROLLER: String = "presentation.PageController"

private const val SHOP: String = "app.Shop"

private const val WRONG: String = "is wrong"

private fun checkOf(part: String, outside: Set<String> = emptySet()): ArchitectureCheck = ArchitectureCheck(
    root = "$PLACE.$part",
    anchor = NoteController::class,
    sources = listOf(Path("src/jvmUnitTest/kotlin")),
    outside = outside,
)

private fun writersOf(writers: Set<String>): List<String> {
    val check = ArchitectureCheck(
        root = "$PLACE.writing",
        anchor = NoteController::class,
        sources = listOf(Path("src/jvmUnitTest/kotlin")),
        outside = setOf(""),
        writers = writers,
    )
    return check.violations().map { violation -> violation.place }
}

private fun lineOf(violation: ArchitectureViolation): String = "$violation".substringBefore(" has only")

private fun linesOf(vararg lines: Pair<String, String>): List<String> =
    lines.map { (place, problem) -> "$place $problem" }

class ArchitectureCheckTest : FunSpec({
    context("a module that keeps its layers") {
        test("has no violation") {
            checkOf(part = CLEAN, outside = setOf(TEXTS)).violations() shouldBe emptyList()
        }

        test("names what is outside of them") {
            val found = checkOf(CLEAN).violations()
            found.map(ArchitectureViolation::place) shouldBe listOf("texts.Labels")
        }
    }

    context("a class that writes a file by itself") {
        test("is reported unless it is named, and so is a name without one") {
            val writers = setOf("Notebook", "Printer")
            writersOf(emptySet()) shouldBe writers.toList()
            writersOf(writers) shouldBe emptyList()
            writersOf(writers + "Reader") shouldBe listOf("Reader")
        }
    }

    context("a module that breaks its layers") {
        test("is told every place and its rule") {
            val found = checkOf("broken").violations()
            found.map(::lineOf) shouldContainExactlyInAnyOrder linesOf(
                "app.PageRecord" to "is a DataTransferObject, which belongs into data.dto",
                "app.WiringKt" to "knows data.mock.Fake, which app must not know",
                "data.dto.PlainRecord" to "must be a DataTransferObject",
                "data.mapper.Mapping" to "must be a ToDomainMapper, a ToDtoMapper or both",
                "data.mapper.NoteMappingKt" to
                    "has functions outside of a class, and data.mapper holds classes only",
                "data.mock.Fake" to "must be a Mock",
                "data.repository.PageRepository" to "must be a Repository",
                "data.repository.PageRepository" to NAMED_REPOSITORY,
                "data.repository.Pages" to "knows data.mock.Fake, which data.repository must not know",
                "data.repository.Pages" to NAMED_REPOSITORY,
                "data.service.Files" to "must be a Service, because it is a DataSource",
                "data.source.OpenSource" to "must be an interface that is a DataSource",
                "domain.model.Page" to "must be a DomainModel",
                "domain.usecase.TurnPage" to "must be a UseCase, a WatchUseCase or the Input of one",
                "helper.Tool" to "is in no layer: $PLACE.broken",
                PAGE_CONTROLLER to "has an init block. The work of a controller begins in onStart",
                PAGE_CONTROLLER to
                    "knows data.repository.Pages, which presentation must not know",
                PAGE_CONTROLLER to
                    "takes a CoroutineScope. A controller launches with its own launch",
            )
        }
    }

    context("a check that sees nothing") {
        test("fails instead of passing") {
            shouldThrow<IllegalStateException> { checkOf("nowhere").violations() }
            val blind = ArchitectureCheck(root = "$PLACE.$CLEAN", anchor = NoteController::class)
            shouldThrow<IllegalStateException> { blind.violations() }
            shouldThrow<IllegalStateException> {
                ArchitectureCheck(root = PLACE, anchor = String::class).violations()
            }
        }
    }

    context("a violation") {
        test("is a value") {
            val first = ArchitectureViolation(place = SHOP, problem = WRONG)
            first shouldBe ArchitectureViolation(place = SHOP, problem = WRONG)
            first.hashCode() shouldBe ArchitectureViolation(place = SHOP, problem = WRONG).hashCode()
            first shouldNotBe ArchitectureViolation(place = SHOP, problem = "is odd")
            "${checkOf(CLEAN)}" shouldBe "ArchitectureCheck($PLACE.$CLEAN)"
        }
    }
})
