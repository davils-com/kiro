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
import com.davils.kiro.application.addon.config.ConfigDeclaration

private const val EXTENSION: String = ".yaml"

internal class Places(private val files: FileSystem, private val hasProfiles: Boolean, private val log: ConfigLog) {
    val shared: List<Path>
        get() {
            val mounted = listOf(SYSTEM, POLICY).filter { scheme -> files.mount(Scheme.of(scheme)) != null }
            return mounted.map { scheme -> Path.parse("$scheme://") }
        }

    val hasSystem: Boolean get() = files.mount(Scheme.of(SYSTEM)) != null

    val hasPolicy: Boolean get() = files.mount(Scheme.of(POLICY)) != null

    suspend fun isEnforcing(): Boolean {
        val isFound = files.exists(Path.parse("$POLICY://")).getOrNull()
        return hasPolicy && isFound == true
    }

    fun of(declaration: ConfigDeclaration<*>): String {
        val id = declaration.definition.id
        val isFoldered = hasProfiles && declaration.isProfiled
        return folded(id).takeIf { isFoldered } ?: flat(id)
    }

    suspend fun settle(declaration: ConfigDeclaration<*>) {
        val id = declaration.definition.id
        val place = of(declaration)
        val former = listOf(flat(id), folded(id)).single { candidate -> candidate != place }
        val target = userPath(place)
        val source = userPath(former)
        if (!files.exists(source).getOrThrow()) return
        check(!files.exists(target).getOrThrow()) {
            "The configuration $id has a text at $place and one at its former place $former"
        }
        target.parent?.let { directory -> val _ = files.createDirectory(directory) }
        val _ = files.move(source = source, target = target).getOrThrow()
        log.moved(id)
    }

    private fun userPath(resource: String): Path = Path.parse("$CONFIG://$resource")

    private fun flat(id: String): String = "$id$EXTENSION"

    private fun folded(id: String): String = "$id/$id$EXTENSION"

    companion object {
        const val CONFIG: String = "config"

        const val SYSTEM: String = "system"

        const val POLICY: String = "policy"
    }
}
