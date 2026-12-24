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

package com.davils.kiro.ui.code.highlight.internal

import com.davils.kiro.ui.code.highlight.CodeLanguage
import com.davils.kiro.ui.code.highlight.codeLanguage

internal val CssLanguage: CodeLanguage = codeLanguage("css") {
    aliases("scss", "less")
    areCapitalsTypes = false
    annotationMark = '@'
    keySeparator = ':'
    wordCharacters("-")
    blockComment(open = "/*", close = "*/")
    text("\"")
    text("'")
    keywords("auto important inherit initial none revert unset")
}

internal val XmlLanguage: CodeLanguage = MarkupLanguage(name = "xml", aliases = setOf("svg", "xsd", "xsl", "plist"))

internal val HtmlLanguage: CodeLanguage = MarkupLanguage(
    name = "html",
    aliases = setOf("htm", "xhtml", "vue"),
    embedded = mapOf("script" to JavaScriptLanguage, "style" to CssLanguage),
)
