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

package com.davils.kiro.ui.code.schema

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private fun shown(path: String): String =
    pathSegmentsOf(path).joinToString(separator = "|") { segment -> "${segment.text}:${segment.isParameter}" }

class PathSegmentTest : FunSpec({
    test("marks the path parameters in braces") {
        shown("/orders/{id}/items/{item}") shouldBe "/orders/:false|{id}:true|/items/:false|{item}:true"
    }

    test("keeps a path without parameters as one segment") {
        shown("/health") shouldBe "/health:false"
    }

    test("keeps the text after the last parameter and leaves unclosed braces alone") {
        shown("{tenant}/orders/{open") shouldBe "{tenant}:true|/orders/{open:false"
        shown("") shouldBe ""
    }
})
