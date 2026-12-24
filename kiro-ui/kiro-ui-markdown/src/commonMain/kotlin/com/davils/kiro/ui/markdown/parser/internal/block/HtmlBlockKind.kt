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

package com.davils.kiro.ui.markdown.parser.internal.block

import com.davils.kiro.ui.markdown.parser.internal.inline.HtmlScanner

private val Verbatim: List<String> = listOf("script", "pre", "style", "textarea")

private val Structural: Set<String> = setOf(
    "address", "article", "aside", "base", "basefont", "blockquote", "body", "caption", "center", "col", "colgroup",
    "dd", "details", "dialog", "dir", "div", "dl", "dt", "fieldset", "figcaption", "figure", "footer", "form", "frame",
    "frameset", "h1", "h2", "h3", "h4", "h5", "h6", "head", "header", "hr", "html", "iframe", "legend", "li", "link",
    "main", "menu", "menuitem", "nav", "noframes", "ol", "optgroup", "option", "p", "param", "search", "section",
    "summary", "table", "tbody", "td", "tfoot", "th", "thead", "title", "tr", "track", "ul",
)

internal enum class HtmlBlockKind(val ends: List<String>) {
    Script(ends = Verbatim.map { name -> "</$name>" }),
    Comment(ends = listOf("-->")),
    Instruction(ends = listOf("?>")),
    Data(ends = listOf("]]>")),
    Declaration(ends = listOf(">")),
    Structure(ends = emptyList()),
    Tag(ends = emptyList()),
    ;

    companion object {
        fun of(line: String, isInParagraph: Boolean): HtmlBlockKind? {
            val name = nameIn(line)
            val isClosing = line.startsWith("</")
            return entries.firstOrNull { kind ->
                when (kind) {
                    Script -> !isClosing && name in Verbatim && isNameEnded(line = line, name = name, isSlashed = false)
                    Comment -> line.startsWith("<!--")
                    Instruction -> line.startsWith("<?")
                    Data -> line.startsWith("<![CDATA[")
                    Declaration -> line.startsWith("<!") && line.getOrNull(2)?.let(::isLetter) == true
                    Structure -> name in Structural && isNameEnded(line = line, name = name, isSlashed = true)
                    Tag -> !isInParagraph && isTagAlone(line)
                }
            }
        }

        private fun nameIn(line: String): String {
            val start = 2.takeIf { line.startsWith("</") } ?: 1
            val name = line.drop(start).takeWhile { character -> character.isLetterOrDigit() }
            return name.lowercase()
        }

        private fun isNameEnded(line: String, name: String, isSlashed: Boolean): Boolean {
            val start = 2.takeIf { line.startsWith("</") } ?: 1
            val rest = line.substring(start + name.length)
            val isTag = rest.isEmpty() || isSpace(rest.first()) || rest.first() == '>'
            val isEmpty = isSlashed && rest.startsWith("/>")
            return isTag || isEmpty
        }

        private fun isTagAlone(line: String): Boolean {
            val end = HtmlScanner(line).tagEnd(0) ?: return false
            return line.substring(end).isBlank()
        }

        private fun isLetter(character: Char): Boolean = character in 'a'..'z' || character in 'A'..'Z'
    }
}
