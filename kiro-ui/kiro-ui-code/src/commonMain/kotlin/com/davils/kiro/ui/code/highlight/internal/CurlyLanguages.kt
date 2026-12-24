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
import com.davils.kiro.ui.code.highlight.CodeLanguageBuilder
import com.davils.kiro.ui.code.highlight.RegionStart
import com.davils.kiro.ui.code.highlight.TokenKind
import com.davils.kiro.ui.code.highlight.codeLanguage

internal val KotlinLanguage: CodeLanguage = codeLanguage("kotlin") {
    aliases("kt", "kts")
    annotationMark = '@'
    lineComment("//")
    blockComment(open = "/*", close = "*/", isNested = true)
    text(mark = "\"\"\"", escape = null, isMultiline = true)
    text("\"")
    text("'")
    keywords("abstract actual annotation as break by catch class companion const constructor continue crossinline data")
    keywords("do dynamic else enum expect external false final finally for fun if import in infix init inline inner")
    keywords("interface internal is it lateinit noinline null object open operator out override package private")
    keywords("protected public reified return sealed super suspend tailrec this throw true try typealias val value")
    keywords("var vararg when where while")
}

internal val JavaLanguage: CodeLanguage = codeLanguage("java") {
    annotationMark = '@'
    lineComment("//")
    blockComment(open = "/*", close = "*/")
    text(mark = "\"\"\"", isMultiline = true)
    text("\"")
    text("'")
    keywords("abstract assert break case catch class continue default do else enum exports extends false final finally")
    keywords("for if implements import instanceof interface module native new non-sealed null package permits private")
    keywords("protected public record requires return sealed static strictfp super switch synchronized this throw")
    keywords("throws transient true try var volatile while yield")
    types("boolean byte char double float int long short void")
}

internal val JavaScriptLanguage: CodeLanguage = codeLanguage("javascript") {
    aliases("js", "jsx", "mjs", "cjs", "ecmascript")
    scriptSyntax()
}

internal val TypeScriptLanguage: CodeLanguage = codeLanguage("typescript") {
    aliases("ts", "tsx", "mts", "cts")
    scriptSyntax()
    keywords("abstract as asserts declare enum implements infer interface is keyof module namespace override private")
    keywords("protected public readonly satisfies type unique")
    types("any bigint boolean never number object string symbol unknown void")
}

internal val CLanguage: CodeLanguage = codeLanguage("c") {
    aliases("h")
    nativeSyntax()
}

internal val CppLanguage: CodeLanguage = codeLanguage("cpp") {
    aliases("c++", "cc", "cxx", "hpp", "hxx", "hh")
    nativeSyntax()
    keywords("alignas catch class concept co_await co_return co_yield consteval constinit const_cast decltype delete")
    keywords("dynamic_cast explicit export final friend import module mutable namespace new noexcept operator override")
    keywords("private protected public reinterpret_cast requires static_assert static_cast template this throw try")
    keywords("typeid typename using virtual")
    types("char8_t char16_t char32_t wchar_t")
}

internal val RustLanguage: CodeLanguage = codeLanguage("rust") {
    aliases("rs")
    region(kind = TokenKind.Annotation, open = "#[", close = "]")
    region(kind = TokenKind.Annotation, open = "#![", close = "]")
    lineComment("//")
    blockComment(open = "/*", close = "*/", isNested = true)
    text(mark = "\"", isMultiline = true)
    region(kind = TokenKind.Text, open = "'\"", close = "'")
    region(kind = TokenKind.Text, open = "'\\", close = "'")
    keywords("as async await break const continue crate dyn else enum extern false fn for if impl in let loop match")
    keywords("mod move mut pub ref return self static struct super trait true type union unsafe use where while")
    types("bool char f32 f64 i8 i16 i32 i64 i128 isize str u8 u16 u32 u64 u128 usize")
}

internal val GoLanguage: CodeLanguage = codeLanguage("go") {
    aliases("golang")
    lineComment("//")
    blockComment(open = "/*", close = "*/")
    text(mark = "`", escape = null, isMultiline = true)
    text("\"")
    text("'")
    keywords("break case chan const continue default defer else fallthrough false for func go goto if import interface")
    keywords("iota map nil package range return select struct switch true type var")
    types("any bool byte comparable complex64 complex128 error float32 float64 int int8 int16 int32 int64 rune")
    types("string uint uint8 uint16 uint32 uint64 uintptr")
}

private fun CodeLanguageBuilder.scriptSyntax() {
    annotationMark = '@'
    wordCharacters("$")
    lineComment("//")
    blockComment(open = "/*", close = "*/")
    text(mark = "`", isMultiline = true)
    text("\"")
    text("'")
    keywords(SCRIPT_WORDS)
}

private fun CodeLanguageBuilder.nativeSyntax() {
    region(kind = TokenKind.Annotation, open = "#", start = RegionStart.LineStart)
    lineComment("//")
    blockComment(open = "/*", close = "*/")
    text("\"")
    text("'")
    keywords(C_WORDS)
    types(C_TYPES)
}

private const val SCRIPT_WORDS: String = "async await break case catch class const continue debugger default delete " +
    "do else export extends false finally for from function get if import in instanceof let new null of return set " +
    "static super switch this throw true try typeof undefined var void while with yield"

private const val C_WORDS: String = "auto break case const constexpr continue default do else enum extern false for " +
    "goto if inline nullptr register restrict return sizeof static struct switch thread_local true typedef union " +
    "volatile while"

private const val C_TYPES: String = "bool char double float int int8_t int16_t int32_t int64_t long short signed " +
    "size_t ssize_t uint8_t uint16_t uint32_t uint64_t unsigned void"
