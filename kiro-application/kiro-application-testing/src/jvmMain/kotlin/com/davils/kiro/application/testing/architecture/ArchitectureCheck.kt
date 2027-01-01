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

import com.davils.kiro.application.testing.architecture.internal.CompiledClasses
import com.davils.kiro.application.testing.architecture.internal.ControllerRules
import com.davils.kiro.application.testing.architecture.internal.DependencyRules
import com.davils.kiro.application.testing.architecture.internal.TypeRules
import com.davils.kiro.application.testing.architecture.internal.WritingRules
import java.nio.file.Path
import kotlin.io.path.Path
import kotlin.reflect.KClass

/**
 * Checks in a test that a module keeps to the layers of an application of Kiro, which the compiler cannot do.
 *
 * ```kotlin
 * class ArchitectureTest : FunSpec({
 *     test("the layers are kept") {
 *         val check = ArchitectureCheck(root = "com.acme.shop", anchor = Shop::class, outside = setOf("texts"))
 *         check.violations() shouldBe emptyList()
 *     }
 * })
 * ```
 *
 * It reads the compiled classes below [root] and knows these packages, each with everything below it:
 *
 * | Package | Holds | May know |
 * |---|---|---|
 * | `data.dto` | `DataTransferObject` | nothing else |
 * | `data.source` | interfaces that are a `DataSource` | `data.dto` |
 * | `data.service` | `Service` and its helpers | `data.source`, `data.dto`, `infrastructure` |
 * | `data.mock` | `Mock` | `data.source`, `data.dto` |
 * | `data.mapper` | `Mapper`, `ToDomainMapper`, `ToDtoMapper` | `data.dto`, `domain.model` |
 * | `data.repository` | `Repository` | `data.source`, `data.mapper`, `data.dto`, `domain.model` |
 * | `domain.model` | `DomainModel` | nothing else |
 * | `domain.usecase` | `UseCase`, `WatchUseCase` and classes named `…Input` | `data.repository`, `domain.model` |
 * | `infrastructure` | code without a topic of its own | nothing else |
 * | `presentation` | pages, `Controller` and `ControllerState` | `domain`, `infrastructure` |
 * | `app` | the wiring | everything but `data.mock`, which only `app.module` knows |
 *
 * It reports a class in none of them, a class of the wrong type for its package, a type of a layer that lives
 * elsewhere, a layer that knows another it must not know, and a
 * [com.davils.kiro.application.core.controller.Controller] that takes a scope or has an `init` block. The last one is
 * read from the source, because the compiled class no longer tells.
 *
 * With [writers] it reports a class that writes a file by itself, too. What an application keeps goes through konfig,
 * which gives every file a version, a migration and a place for a text that is broken, so only a class that writes
 * something else, such as the files of a new project, is named there.
 *
 * @param root the package the layers are in, such as `com.acme.shop`.
 * @param anchor any class of the main code of the module; it tells where the compiled classes are.
 * @param sources the directories with the source of the main code, relative to the directory the test runs in.
 * @param outside the packages below [root] that are no layer and that everyone may know, such as generated texts; the
 *   empty name stands for [root] itself.
 * @param writers the classes below [root] that write files of their own, such as `data.service.ProjectWriter`, or
 *   `null` to leave open who does.
 * @constructor Reads nothing yet.
 * @since 1.0.0
 */
public class ArchitectureCheck(
    private val root: String,
    private val anchor: KClass<*>,
    private val sources: List<Path> = listOf(Path("src/main/kotlin")),
    private val outside: Set<String> = emptySet(),
    writers: Set<String>? = null,
) {
    private val writing: WritingRules? = writers?.let(::WritingRules)

    /**
     * Reads the classes and names everything that breaks a rule.
     *
     * @return the violations, sorted by their place; empty if every rule is kept.
     * @throws IllegalStateException if there is no class below the root or the source of a controller is not found, so
     *   that a check that sees nothing never passes.
     * @since 1.0.0
     */
    public fun violations(): List<ArchitectureViolation> {
        val classes = CompiledClasses(root = root, outside = outside)
        val found = classes.of(anchor)
        check(found.isNotEmpty()) { "There is no class below $root next to $anchor" }
        val rules = listOf(TypeRules(), DependencyRules(root), ControllerRules(sources)) + listOfNotNull(writing)
        val violations = rules.flatMap { rule -> found.flatMap(rule::check) } + writing?.unused(found).orEmpty()
        return violations.distinct().sortedBy(ArchitectureViolation::toString)
    }

    /**
     * Shows the package that is checked.
     *
     * @return the check as text.
     * @since 1.0.0
     */
    override fun toString(): String = "ArchitectureCheck($root)"
}
