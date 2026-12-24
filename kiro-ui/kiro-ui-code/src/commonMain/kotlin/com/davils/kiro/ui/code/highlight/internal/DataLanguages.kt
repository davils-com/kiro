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
import com.davils.kiro.ui.code.highlight.RegionStart
import com.davils.kiro.ui.code.highlight.TokenKind
import com.davils.kiro.ui.code.highlight.codeLanguage

internal val JsonLanguage: CodeLanguage = codeLanguage("json") {
    aliases("jsonc", "json5", "webmanifest")
    areCapitalsTypes = false
    keySeparator = ':'
    lineComment("//")
    blockComment(open = "/*", close = "*/")
    text("\"")
    keywords("true false null")
}

internal val YamlLanguage: CodeLanguage = codeLanguage("yaml") {
    aliases("yml")
    areCapitalsTypes = false
    keySeparator = ':'
    wordCharacters("-./")
    region(kind = TokenKind.Annotation, open = "---", start = RegionStart.LineStart)
    lineComment(open = "#", isAfterSpace = true)
    text(mark = "\"", isMultiline = true)
    region(kind = TokenKind.Text, open = "'", close = "'", start = RegionStart.AfterSpace)
    region(kind = TokenKind.Annotation, open = "&", close = " ", start = RegionStart.AfterSpace)
    region(kind = TokenKind.Annotation, open = "*", close = " ", start = RegionStart.AfterSpace)
    keywords("true false null yes no on off")
}

internal val TomlLanguage: CodeLanguage = codeLanguage("toml") {
    areCapitalsTypes = false
    keySeparator = '='
    wordCharacters("-.")
    region(kind = TokenKind.Heading, open = "[", close = "]", start = RegionStart.LineStart)
    region(kind = TokenKind.Heading, open = "[[", close = "]]", start = RegionStart.LineStart)
    lineComment("#")
    text(mark = "\"\"\"", isMultiline = true)
    text(mark = "'''", escape = null, isMultiline = true)
    text("\"")
    text(mark = "'", escape = null)
    keywords("true false inf nan")
}

internal val SqlLanguage: CodeLanguage = codeLanguage("sql") {
    aliases("postgres", "postgresql", "mysql", "sqlite")
    isCaseSensitive = false
    areCapitalsTypes = false
    lineComment("--")
    blockComment(open = "/*", close = "*/")
    text(mark = "'", escape = null, isMultiline = true)
    text(mark = "\"", escape = null)
    keywords("add all alter and any as asc begin between by cascade case check column commit constraint create cross")
    keywords("database default delete desc distinct drop else end except exists explain false fetch for foreign from")
    keywords("full function grant group having if in index inner insert intersect into is join key left like limit")
    keywords("natural not null offset on or order outer partition primary recursive references returning revoke right")
    keywords("rollback row rows schema select set table then transaction trigger true truncate union unique update")
    keywords("using values view when where window with")
    types("bigint binary blob boolean bytea char date decimal double float int integer interval json jsonb numeric")
    types("real serial smallint text time timestamp timestamptz tinyint uuid varchar")
}
