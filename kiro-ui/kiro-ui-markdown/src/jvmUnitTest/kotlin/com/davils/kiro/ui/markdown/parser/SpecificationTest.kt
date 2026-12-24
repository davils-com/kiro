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

package com.davils.kiro.ui.markdown.parser

import com.davils.kiro.ui.markdown.document.MarkdownDocument
import com.davils.kiro.ui.markdown.fixture.HtmlOutput
import com.davils.kiro.ui.markdown.fixture.specExamples
import com.davils.kore.core.outcome.getOrElse
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private fun MarkdownParser.read(text: String): MarkdownDocument = parse(text).getOrElse { failure -> error(failure) }

class SpecificationTest : FunSpec({
    context("CommonMark 0.31.2") {
        val parser = MarkdownParser(dialect = MarkdownDialect.CommonMark)
        specExamples("commonmark").forEach { example ->
            test("example ${example.number} of ${example.section}") {
                HtmlOutput().of(parser.read(example.markdown)) shouldBe example.html
            }
        }
    }

    context("GitHub Flavored Markdown") {
        val parser = MarkdownParser()
        specExamples("github").forEach { example ->
            test("example ${example.number} of ${example.section}") {
                HtmlOutput().of(parser.read(example.markdown)) shouldBe example.html
            }
        }
    }
})
