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

package com.davils.kiro.gradle.lucide.writer

import com.davils.kiro.gradle.lucide.LucideIcon
import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeName
import com.squareup.kotlinpoet.joinToCode

internal const val LOOKUP_FILE: String = "LucideLookup"

private const val ICONS_PER_CHUNK: Int = 100

private const val NAME: String = "name"

private const val LOOKUP_INPUT: String = "icons/*.svg"

private const val FIND_KDOC: String = "Finds an icon of %L by its Lucide name, such as `arrow-up-right`, and reads " +
    "no other icon for it.\n\n@param name the name of the icon.\n@return the icon, or `null` when no icon that is " +
    "not deprecated has the name.\n@since %L"

internal object LookupWriter {
    private val found: TypeName = IconModel.icon.copy(nullable = true)

    fun write(icons: List<LucideIcon>, packageName: String, provenance: Provenance): FileSpec {
        val lucide = IconModel.lucide(packageName)
        val groups = icons.chunked(ICONS_PER_CHUNK)
        val chunks = groups.mapIndexed { index, group -> chunkOf(index = index, icons = group, lucide = lucide) }
        val generated = provenance.annotation(LOOKUP_INPUT)
        val file = FileSpec.builder(packageName, LOOKUP_FILE)
        file.indent(INDENT)
        file.addFunction(findOf(lucide = lucide, chunks = chunks, provenance = provenance, generated = generated))
        chunks.forEach { chunk -> file.addFunction(chunk.toBuilder().addAnnotation(generated).build()) }
        return file.build()
    }

    private fun findOf(
        lucide: ClassName,
        chunks: List<FunSpec>,
        provenance: Provenance,
        generated: AnnotationSpec,
    ): FunSpec {
        val function = FunSpec.builder("find")
        function.addModifiers(KModifier.PUBLIC)
        function.receiver(lucide)
        function.addParameter(NAME, STRING)
        function.returns(found)
        function.addKdoc(FIND_KDOC, provenance.release, provenance.since)
        function.addAnnotation(generated)
        function.addStatement("return %L", combined(chunks))
        return function.build()
    }

    private fun combined(chunks: List<FunSpec>): CodeBlock {
        if (chunks.isEmpty()) return CodeBlock.of("null")
        val calls = chunks.map { chunk -> CodeBlock.of("%N(%N)", chunk, NAME) }
        return calls.joinToCode(separator = "\n?: ", prefix = "⇥", suffix = "⇤")
    }

    private fun chunkOf(index: Int, icons: List<LucideIcon>, lucide: ClassName): FunSpec {
        val branches = icons.map { icon -> CodeBlock.of("%S·->·%T.%L", icon.name, lucide, icon.propertyName) }
        val choice = branches.joinToCode(separator = "\n", prefix = "when ($NAME) {\n⇥", suffix = "\nelse -> null\n⇤}")
        val function = FunSpec.builder("find$index")
        function.addModifiers(KModifier.PRIVATE)
        function.addParameter(NAME, STRING)
        function.returns(found)
        function.addStatement("return %L", choice)
        return function.build()
    }
}
