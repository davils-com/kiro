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

package com.davils.kiro.ui.markdown.parser.internal

import com.davils.kiro.ui.markdown.extension.InlineSyntax
import com.davils.kiro.ui.markdown.parser.MarkdownDialect
import com.davils.kiro.ui.markdown.parser.internal.block.BlockNode
import com.davils.kiro.ui.markdown.parser.internal.block.Definitions
import com.davils.kiro.ui.markdown.parser.internal.inline.InlineRules

internal class Section(
    private val node: BlockNode,
    private val syntaxes: List<InlineSyntax>,
    private val dialect: MarkdownDialect,
) {
    private val first: BuiltSection = built(Definitions())
    private var known: Definitions = Definitions()
    private var latest: BuiltSection = first

    fun build(definitions: Definitions): BuiltSection {
        val needed = definitions.within(first.missing)
        if (needed != known) latest = built(needed)
        known = needed
        return latest
    }

    private fun built(definitions: Definitions): BuiltSection {
        val rules = InlineRules(definitions = definitions, syntaxes = syntaxes, dialect = dialect)
        val builder = BlockBuilder(rules)
        val blocks = builder.build(listOf(node))
        return BuiltSection(
            blocks = blocks,
            footnotes = builder.footnotes,
            missing = rules.missing,
            references = rules.references,
        )
    }
}
