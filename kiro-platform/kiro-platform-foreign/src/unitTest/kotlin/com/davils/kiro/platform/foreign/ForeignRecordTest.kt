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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.foreign

import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.lang.foreign.ValueLayout

class ForeignRecordTest : FunSpec({
    test("words lie one after the other") {
        val words = listOf(1L, -2L, Long.MAX_VALUE)
        val record = ForeignRecord.ofWords(words)
        record.toString() shouldBe "ForeignRecord(size=24)"
        record.content.toArray(ValueLayout.JAVA_LONG).toList() shouldBe words
    }

    test("numbers lie one after the other") {
        val numbers = listOf(0.5, -1.0)
        val record = ForeignRecord(numbers)
        record.toString() shouldBe "ForeignRecord(size=16)"
        record.content.toArray(ValueLayout.JAVA_DOUBLE).toList() shouldBe numbers
    }
})
