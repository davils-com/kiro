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

import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.exists
import com.davils.katalog.core.file.getOrNull
import com.davils.katalog.core.file.getOrThrow
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.path.Scheme
import com.davils.katalog.core.readText
import com.davils.kiro.application.addon.config.ConfigDeclaration

private const val EXTENSION: String = ".yaml"

internal class Places(private val files: FileSystem, private val hasProfiles: Boolean, private val log: ConfigLog) {
    private val mounted: List<String>
        get() = listOf(SYSTEM, POLICY).filter { scheme -> files.mount(Scheme.of(scheme)) != null }

    val shared: List<Path> get() = mounted.map { scheme -> Path.parse("$scheme://") }

    val hasSystem: Boolean get() = SYSTEM in mounted

    val hasPolicy: Boolean get() = POLICY in mounted

    fun of(declaration: ConfigDeclaration<*>): String {
        val id = declaration.definition.id
        val isFoldered = hasProfiles && declaration.isProfiled
        return folded(id).takeIf { isFoldered } ?: flat(id)
    }

    fun otherOf(declaration: ConfigDeclaration<*>): String {
        val id = declaration.definition.id
        return listOf(flat(id), folded(id)).single { candidate -> candidate != of(declaration) }
    }

    fun elsewhereOf(declaration: ConfigDeclaration<*>): List<String> {
        val former = declaration.formerIds.flatMap { id -> listOf(flat(id), folded(id)) }
        return former + otherOf(declaration)
    }

    fun namesOf(declaration: ConfigDeclaration<*>, profiles: List<String>): TextNames {
        val endings = endingsOf(declaration, profiles)
        val places = elsewhereOf(declaration) + of(declaration)
        val shared = mounted.flatMap { scheme -> places.map { place -> "$scheme://$place" } }
        return TextNames(
            ofUser = endings.map { ending -> of(declaration).named(ending) }.toSet(),
            shared = shared.flatMap { place -> endings.map { ending -> place.named(ending) } }.toSet(),
        )
    }

    suspend fun compare(declaration: ConfigDeclaration<*>, profiles: List<String>) {
        val names = endingsOf(declaration, profiles)
        mounted.forEach { scheme ->
            val place = "$scheme://${of(declaration)}"
            val other = "$scheme://${otherOf(declaration)}"
            names.forEach { name ->
                val isDifferent = isDifferent(place = place.named(name), other = other.named(name))
                check(!isDifferent) {
                    "The configuration ${declaration.definition.id} has different texts at $place and $other"
                }
            }
        }
    }

    suspend fun settle(declaration: ConfigDeclaration<*>) {
        val id = declaration.definition.id
        val place = of(declaration)
        val former = otherOf(declaration)
        val target = userPath(place)
        val source = userPath(former)
        if (!files.exists(source).getOrThrow()) return
        check(!files.exists(target).getOrThrow()) {
            "The configuration $id has a text at $place and one at its former place $former"
        }
        move(source = source, target = target)
        log.moved(id)
    }

    suspend fun rename(declaration: ConfigDeclaration<*>, profiles: List<String>) {
        val id = declaration.definition.id
        val former = elsewhereOf(declaration) - otherOf(declaration)
        endingsOf(declaration, profiles).forEach { ending ->
            val target = userPath(of(declaration).named(ending))
            val sources = former.asReversed().map { place -> userPath(place.named(ending)) }
            val source = sources.firstOrNull { place -> files.exists(place).getOrThrow() }
            val isTaken = source != null && files.exists(target).getOrThrow()
            if (isTaken) log.kept(id)
            if (source != null && !isTaken) {
                move(source = source, target = target)
                log.moved(id)
            }
        }
    }

    private suspend fun move(source: Path, target: Path) {
        target.parent?.let { directory -> val _ = files.createDirectory(directory) }
        val _ = files.move(source = source, target = target).getOrThrow()
    }

    private fun endingsOf(declaration: ConfigDeclaration<*>, profiles: List<String>): List<String> {
        val active = profiles.takeIf { declaration.isProfiled }.orEmpty()
        return listOf(EXTENSION) + active.map { profile -> ".$profile$EXTENSION" }
    }

    private suspend fun isDifferent(place: String, other: String): Boolean {
        val texts = listOf(place, other).mapNotNull { path -> files.readText(Path.parse(path)).getOrNull() }
        return texts.distinct().size > 1
    }

    private fun String.named(name: String): String = removeSuffix(EXTENSION) + name

    private fun userPath(resource: String): Path = Path.parse("$CONFIG://$resource")

    private fun flat(id: String): String = "$id$EXTENSION"

    private fun folded(id: String): String = "$id/$id$EXTENSION"

    companion object {
        const val CONFIG: String = "config"

        const val SYSTEM: String = "system"

        const val POLICY: String = "policy"
    }
}
