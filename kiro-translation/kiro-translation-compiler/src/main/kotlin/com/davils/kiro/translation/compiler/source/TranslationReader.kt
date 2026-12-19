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

package com.davils.kiro.translation.compiler.source

import com.davils.kaml.core.diagnostic.YamlDiagnostic
import com.davils.kaml.core.model.YamlScalarStyle
import com.davils.kaml.core.syntax.YamlSyntaxTree
import com.davils.kaml.core.syntax.ast.YamlEntrySyntax
import com.davils.kaml.core.syntax.ast.YamlValueSyntax
import com.davils.kiro.translation.compiler.Limits
import com.davils.kiro.translation.compiler.diagnostic.DiagnosticCode
import com.davils.kiro.translation.compiler.diagnostic.Diagnostics
import com.davils.kiro.translation.compiler.diagnostic.Place

internal class TranslationReader(private val file: String, text: String, private val diagnostics: Diagnostics) {
    private val tree: YamlSyntaxTree = YamlSyntaxTree.parse(text)

    private val lines: List<String> = text.lines()

    fun read(): List<SourceText> {
        val problems = (tree.diagnostics + tree.compose().diagnostics).distinctBy(YamlDiagnostic::range)
        problems.forEach { problem ->
            report(code = DiagnosticCode.FileSyntax, offset = problem.range.start, detail = problem.message)
        }
        val document = tree.documents.singleOrNull()
        if (document == null) report(DiagnosticCode.FileStructure, 0, "a file has exactly one document")
        if (document == null || problems.isNotEmpty()) return emptyList()
        return textsOf(value = document.root, path = emptyList())
    }

    private fun textsOf(value: YamlValueSyntax, path: List<String>): List<SourceText> = when (value) {
        is YamlValueSyntax.Mapping -> value.entries.flatMap { entry -> textsOf(entry = entry, path = path) }
        is YamlValueSyntax.Empty -> emptyList()
        is YamlValueSyntax.Scalar, is YamlValueSyntax.Sequence, is YamlValueSyntax.Alias -> unexpected(value)
    }

    private fun textsOf(entry: YamlEntrySyntax, path: List<String>): List<SourceText> {
        val start = entry.node.range.start
        val key = entry.keyText
        val value = entry.value
        val inner = path + key.orEmpty()
        val isDeep = inner.size > Limits.MAX_DEPTH
        if (isDeep) report(DiagnosticCode.FileLimit, start, "groups lie at most ${Limits.MAX_DEPTH} deep")
        if (key == null) report(DiagnosticCode.FileStructure, start, "a key is a plain word")
        val isGroup = value is YamlValueSyntax.Mapping
        val isRead = key != null && !isDeep
        val group = (value as? YamlValueSyntax.Mapping)?.takeIf { isRead }?.let { found -> textsOf(found, inner) }
        return group ?: listOfNotNull(entry.takeIf { isRead && !isGroup }?.let { found -> textOf(found, inner) })
    }

    private fun textOf(entry: YamlEntrySyntax, path: List<String>): SourceText? {
        val value = entry.value
        val start = entry.node.range.start
        val scalar = value as? YamlValueSyntax.Scalar
        val isDecorated = scalar?.anchor != null || scalar?.tag != null
        val isEmpty = value == null || value is YamlValueSyntax.Empty
        val text = scalar?.run { this.value.trimEnd('\n') }.orEmpty()
        val isHollow = scalar != null && text.isBlank()
        val isBlank = isEmpty || isHollow
        val isLong = text.length > Limits.MAX_TEXT_LENGTH
        val isCollection = scalar == null && !isEmpty
        val isForeign = isDecorated || isCollection
        if (isForeign) reportUnexpected(value)
        if (isBlank) report(DiagnosticCode.TextEmpty, start, path.joinToString("."))
        if (isLong) report(DiagnosticCode.FileLimit, start, "a text has at most ${Limits.MAX_TEXT_LENGTH} characters")
        return scalar?.takeUnless { isForeign || isBlank || isLong }?.let { found ->
            SourceText(
                path = path,
                text = text,
                comment = entry.leadingComments,
                keyPlace = placeOf(start),
                lines = linesOf(scalar = found, text = text),
            )
        }
    }

    private fun linesOf(scalar: YamlValueSyntax.Scalar, text: String): List<Place> {
        val start = placeOf(scalar.node.range.start)
        val isBlock = scalar.style == YamlScalarStyle.Literal || scalar.style == YamlScalarStyle.Folded
        val isQuoted = scalar.style == YamlScalarStyle.DoubleQuoted || scalar.style == YamlScalarStyle.SingleQuoted
        val inline = start.copy(column = start.column + 1).takeIf { isQuoted } ?: start
        if (!isBlock) return listOf(inline)
        return text.lines().mapIndexed { index, _ ->
            val line = start.line + index + 1
            val shown = lines.getOrNull(line - 1).orEmpty()
            start.copy(line = line, column = shown.length - shown.trimStart(' ').length + 1)
        }
    }

    private fun unexpected(value: YamlValueSyntax): List<SourceText> {
        reportUnexpected(value)
        return emptyList()
    }

    private fun reportUnexpected(value: YamlValueSyntax?) {
        val offset = value?.run { node.range.start } ?: 0
        report(DiagnosticCode.FileStructure, offset, "a list, an anchor, an alias or a tag is none of them")
    }

    private fun report(code: DiagnosticCode, offset: Int, detail: String) {
        diagnostics.report(code = code, place = placeOf(offset), detail = detail)
    }

    private fun placeOf(offset: Int): Place {
        val position = tree.lines.positionOf(offset)
        return Place(file = file, line = position.line + 1, column = position.column + 1)
    }
}
