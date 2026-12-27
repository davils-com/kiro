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

package com.davils.kiro.translation.compiler.check

import com.davils.kiro.translation.compiler.diagnostic.DiagnosticCode
import com.davils.kiro.translation.compiler.diagnostic.Diagnostics
import com.davils.kiro.translation.compiler.diagnostic.Place
import com.davils.kiro.translation.compiler.emit.BundleNames
import com.davils.kiro.translation.compiler.source.SourceText
import com.davils.kiro.translation.compiler.type.KotlinNames
import com.davils.kiro.translation.compiler.type.ParameterType
import com.davils.kiro.translation.compiler.type.TypedMessage

private const val LIST: String = "listOf"

internal class NameCheck(private val diagnostics: Diagnostics) {
    fun checkMembers(texts: List<SourceText>) {
        val members = texts.flatMap { text ->
            text.path.indices.map { depth ->
                val name = KotlinNames.camel(text.path[depth])
                nameOf(path = text.path.take(depth + 1), name = name, place = text.keyPlace)
            }
        }
        report(members)
    }

    fun checkTypes(names: BundleNames, messages: List<TypedMessage>) {
        val groups = messages.flatMap { message ->
            val path = message.source.path
            path.indices.drop(1).map { depth ->
                val name = names.groupName(path[depth - 1])
                nameOf(path = path.take(depth), name = name, place = message.source.keyPlace)
            }
        }
        val choices = messages.flatMap { message -> choicesOf(names, message) }
        val used = choices.map(Name::identity).toSet()
        report(choices + groups.filter { group -> group.identity in used })
    }

    fun checkReserved(names: BundleNames, messages: List<TypedMessage>) {
        val reserved = messages.flatMap { message ->
            val variables = message.parameters.filter { parameter -> parameter.kotlinName in names.reserved }
            val keys = hidingOf(names, message).map { path -> path.joinToString(".") }
            (keys + variables.map { parameter -> "${message.source.key}: \$${parameter.name}" }).map { key ->
                key to message.source.keyPlace
            }
        }
        reserved.distinctBy { (key, _) -> key }.forEach { (key, place) ->
            diagnostics.report(DiagnosticCode.KeyReserved, place, key)
        }
    }

    private fun hidingOf(names: BundleNames, message: TypedMessage): List<List<String>> {
        val path = message.source.path
        val isFunction = message.parameters.isNotEmpty()
        val properties = path.indices.toList().dropLast(1.takeIf { isFunction } ?: 0)
        val hiding = properties.filter { index -> KotlinNames.camel(path[index]) == names.catalogs }
        val isList = isFunction && KotlinNames.camel(path.last()) == LIST
        return hiding.map { index -> path.take(index + 1) } + listOf(path).filter { isList }
    }

    private fun choicesOf(names: BundleNames, message: TypedMessage): List<Name> {
        val source = message.source
        val chosen = message.parameters.filter { parameter -> parameter.type is ParameterType.Choice }
        return chosen.map { parameter ->
            Name(
                scope = source.path.dropLast(1),
                name = names.choiceName(message = source.path.last(), parameter = parameter),
                key = "${source.key} ${parameter.name}",
                place = source.keyPlace,
            )
        }
    }

    private fun nameOf(path: List<String>, name: String, place: Place): Name =
        Name(scope = path.dropLast(1), name = name, key = path.joinToString("."), place = place)

    private fun report(names: List<Name>) {
        val same = names.distinctBy(Name::key).groupBy(Name::identity)
        same.values.filter { group -> group.size > 1 }.forEach { group ->
            val keys = group.joinToString { name -> name.key }
            diagnostics.report(DiagnosticCode.KeyCollision, group.last().place, keys)
        }
    }

    private class Name(
        scope: List<String>,
        name: String,
        val key: String,
        val place: Place,
    ) {
        val identity: String = (scope + name).joinToString(".").lowercase()
    }
}
