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

internal val PythonLanguage: CodeLanguage = codeLanguage("python") {
    aliases("py", "pyi", "python3")
    annotationMark = '@'
    lineComment("#")
    text(mark = "\"\"\"", isMultiline = true)
    text(mark = "'''", isMultiline = true)
    text("\"")
    text("'")
    keywords("False None True and as assert async await break case class continue def del elif else except finally")
    keywords("for from global if import in is lambda match nonlocal not or pass raise return self try type while with")
    keywords("yield")
    types("bool bytes dict float frozenset int list object set str tuple")
}

internal val ShellLanguage: CodeLanguage = codeLanguage("shell") {
    aliases("sh", "bash", "zsh", "console")
    areCapitalsTypes = false
    annotationMark = '$'
    keySeparator = '='
    lineComment(open = "#", isAfterSpace = true)
    text(mark = "\"", isMultiline = true)
    text(mark = "'", escape = null, isMultiline = true)
    keywords("alias break case continue do done elif else esac eval exec exit export false fi for function if in")
    keywords("local readonly return select set shift source test then trap true unset until while")
}
