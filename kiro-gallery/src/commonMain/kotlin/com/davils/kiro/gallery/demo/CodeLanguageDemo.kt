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

package com.davils.kiro.gallery.demo

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.code.highlight.CodeLanguage
import com.davils.kiro.ui.code.highlight.CodeLanguages
import com.davils.kiro.ui.code.highlight.codeLanguage
import com.davils.kiro.ui.code.highlight.rememberCodeHighlighter
import com.davils.kiro.ui.components.codeblock.CodeBlock
import com.davils.kiro.ui.components.codeblock.CodeBlockContent

private val rules: CodeLanguage = codeLanguage("rules") {
    lineComment("#")
    text("\"")
    keywords("allow deny from to when")
    annotationMark = '$'
}

private val languages: CodeLanguages = CodeLanguages.Default + rules

private val code: String = listOf(
    "# Who may open the valves",
    $$"allow Operator to open(\"valve-7\") when $pressure < 40",
    "deny Guest from open(\"valve-7\")",
).joinToString(separator = "\n")

@Composable
internal fun CodeLanguageDemo() {
    CodeBlock(modifier = Modifier.width(480.dp)) {
        CodeBlockContent(
            code = code,
            highlighter = rememberCodeHighlighter(language = "rules", languages = languages),
        )
    }
}
