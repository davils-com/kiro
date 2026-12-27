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

package com.davils.kiro.ui.markdown.parser.internal.inline

import com.davils.kiro.ui.markdown.extension.InlineSyntax
import com.davils.kiro.ui.markdown.internal.NameMap
import com.davils.kiro.ui.markdown.parser.MarkdownDialect
import com.davils.kiro.ui.markdown.parser.internal.block.Definitions

internal class InlineRules(
    val definitions: Definitions,
    val syntaxes: List<InlineSyntax>,
    val dialect: MarkdownDialect,
) {
    val triggers: Set<Char> = syntaxes.flatMapTo(mutableSetOf()) { syntax -> syntax.triggers }

    private val unknown: NameMap<Unit> = NameMap()

    val missing: List<String> get() = unknown.names

    val references: List<String>
        field = mutableListOf()

    val isGitHub: Boolean = dialect == MarkdownDialect.GitHub

    fun link(label: String): LinkTarget? {
        val name = normalized(label)
        val target = definitions.link(name)
        if (target == null) unknown[name] = Unit
        return target
    }

    fun footnote(label: String): String? {
        val isLabel = isGitHub && label.length > 1 && label.startsWith('^') && label.none(Char::isWhitespace)
        val name = label.takeIf { isLabel }?.let(::normalized) ?: return null
        val isKnown = definitions.hasFootnote(name)
        if (isKnown) references += name
        if (!isKnown) unknown[name] = Unit
        return name.takeIf { isKnown }
    }
}
