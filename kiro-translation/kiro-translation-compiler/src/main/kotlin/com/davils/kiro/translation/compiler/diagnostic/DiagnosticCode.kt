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

package com.davils.kiro.translation.compiler.diagnostic

internal enum class DiagnosticCode(val id: String, val description: String) {
    FileMissing("file.missing", "There is no file for this language"),
    FileUnknown("file.unknown", "The build declares no language of this name"),
    FileSyntax("file.syntax", "The file is no valid YAML"),
    FileStructure("file.structure", "A translation file holds texts and groups of texts only"),
    FileLimit("file.limit", "The file is larger than the compiler reads"),
    LanguageInvalid("language.invalid", "This is no language tag of BCP 47"),
    LanguageUnknown("language.unknown", "The registry of IANA does not know this part of the language tag"),
    LanguageDeprecated("language.deprecated", "The language tag was replaced by another one"),
    LanguageFallback("language.fallback", "A dialect needs a language it takes its other texts from"),
    LanguageName("language.name", "The name of a language is short and has no invisible characters"),
    KeyInvalid("key.invalid", "A key starts with a letter and has letters, digits, hyphens and underscores"),
    KeyCollision("key.collision", "Two keys become the same name in Kotlin"),
    KeyReserved("key.reserved", "The generated code uses this name itself"),
    BundleCollision("bundle.collision", "Two bundles, or a bundle and the languages, become the same file"),
    NameInvalid("name.invalid", "The build names a package or languages that Kotlin cannot name so"),
    TextMissing("text.missing", "The message has no text in this language"),
    TextUnknown("text.unknown", "The source language has no message of this key"),
    TextEmpty("text.empty", "The text is empty"),
    TextControl("text.control", "The text has an invisible character that changes its meaning or direction"),
    TextOutdated("text.outdated", "The translation was not reviewed against the current source text"),
    MessageSyntax("message.syntax", "The text is no valid MessageFormat 2"),
    MessageMarkup("message.markup", "Kiro does not support markup in messages"),
    DuplicateDeclaration("message.duplicate-declaration", "The variable is declared twice"),
    DuplicateOption("message.duplicate-option", "The option is given twice"),
    DuplicateVariant("message.duplicate-variant", "Two variants have the same keys"),
    VariantKeys("message.variant-keys", "A variant needs a key for every selector"),
    FallbackVariantMissing("message.fallback-variant", "A .match needs a variant with * for every selector"),
    SelectorWithoutFunction("message.selector", "A selector needs a function, such as :integer"),
    FunctionUnknown("message.function", "Kiro does not know this function"),
    FunctionOperand("message.operand", "The function cannot take this value"),
    OptionUnknown("message.option", "The function has no such option"),
    OptionInvalid("message.option-value", "The option cannot have this value"),
    PlaceholderUnknown("placeholder.unknown", "The message of the source language has no such variable"),
    PlaceholderMissing("placeholder.missing", "The translation does not mention a variable of the source language"),
    PlaceholderType("placeholder.type", "The variable has another type in the source language"),
    VariantUnreachable("plural.unreachable", "No value reaches this variant in this language"),
    PluralMissing("plural.missing", "The language needs a variant for this plural category"),
}
