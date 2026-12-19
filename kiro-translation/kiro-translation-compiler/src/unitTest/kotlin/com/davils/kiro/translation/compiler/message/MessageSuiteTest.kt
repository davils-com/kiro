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

package com.davils.kiro.translation.compiler.message

import com.davils.kiro.translation.compiler.diagnostic.DiagnosticCode
import com.davils.kiro.translation.compiler.fixture.SuiteTest
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty

private val FILES: List<String> = listOf(
    "syntax",
    "syntax-errors",
    "data-model-errors",
    "bidi",
    "fallback",
    "pattern-selection",
    "u-options",
    "functions/currency",
    "functions/date",
    "functions/datetime",
    "functions/integer",
    "functions/number",
    "functions/offset",
    "functions/percent",
    "functions/string",
    "functions/time",
)

private val CODES: Map<String, DiagnosticCode> = mapOf(
    "syntax-error" to DiagnosticCode.MessageSyntax,
    "variant-key-mismatch" to DiagnosticCode.VariantKeys,
    "missing-fallback-variant" to DiagnosticCode.FallbackVariantMissing,
    "missing-selector-annotation" to DiagnosticCode.SelectorWithoutFunction,
    "duplicate-declaration" to DiagnosticCode.DuplicateDeclaration,
    "duplicate-option-name" to DiagnosticCode.DuplicateOption,
    "duplicate-variant" to DiagnosticCode.DuplicateVariant,
)

class MessageSuiteTest : FunSpec({
    test("every message of the official suite is read or refused as it says") {
        val tests = FILES.flatMap(SuiteTest::load)
        val wrong = tests.mapNotNull { test ->
            val expected = test.errors.mapNotNull(CODES::get).toSet()
            val problems = MessageReader.read(test.source).problems
            val found = problems.map(MessageProblem::code).toSet()
            "$test -> $found instead of $expected".takeIf { found != expected }
        }
        wrong.shouldBeEmpty()
    }
})
