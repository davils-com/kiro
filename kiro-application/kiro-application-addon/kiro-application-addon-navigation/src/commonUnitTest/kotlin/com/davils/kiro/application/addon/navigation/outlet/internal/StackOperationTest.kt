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

package com.davils.kiro.application.addon.navigation.outlet.internal

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class StackOperationTest : FunSpec({
    context("the operation between two stacks") {
        test("is none while the top stays") {
            StackOperation.of(previous = listOf("a", "b"), next = listOf("a", "b")) shouldBe StackOperation.None
            StackOperation.of(previous = listOf("a"), next = emptyList()) shouldBe StackOperation.None
            StackOperation.of(previous = emptyList(), next = listOf("a")) shouldBe StackOperation.None
        }

        test("is a push when the old top stays below the new one") {
            StackOperation.of(previous = listOf("a"), next = listOf("a", "b")) shouldBe StackOperation.Push
        }

        test("is a pop when the new top was below the old one") {
            StackOperation.of(previous = listOf("a", "b", "c"), next = listOf("a")) shouldBe StackOperation.Pop
        }

        test("is a replace when only the top changed") {
            StackOperation.of(previous = listOf("a", "b"), next = listOf("a", "c")) shouldBe StackOperation.Replace
        }

        test("is a reset when the stack is another") {
            StackOperation.of(previous = listOf("a", "b"), next = listOf("c", "d")) shouldBe StackOperation.Reset
        }
    }
})
