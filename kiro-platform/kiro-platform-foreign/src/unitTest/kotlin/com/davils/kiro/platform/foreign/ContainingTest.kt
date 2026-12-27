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

package com.davils.kiro.platform.foreign

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

private const val REFUSED: Int = -1

class ContainingTest : FunSpec({
    test("what an action answers arrives, and what it throws becomes the refusal") {
        contained(REFUSED) { 2 } shouldBe 2
        contained(REFUSED) { error("Broken") } shouldBe REFUSED
    }

    test("an interruption stays for whoever comes next") {
        contained(REFUSED) { throw InterruptedException("Leave") } shouldBe REFUSED
        Thread.interrupted() shouldBe true
    }

    test("an error of the machine is told to the handler of the thread") {
        val lack = OutOfMemoryError("Too much")
        val told = mutableListOf<Throwable>()
        val answers = mutableListOf<Int>()
        val thread = Thread { answers += contained(REFUSED) { throw lack } }
        thread.setUncaughtExceptionHandler { _, failure -> told += failure }
        thread.start()
        thread.join()
        answers shouldContainExactly listOf(REFUSED)
        told shouldContainExactly listOf(lack)
    }

    test("a failure of the action itself is told to nobody") {
        val told = mutableListOf<Throwable>()
        val thread = Thread { contained(Unit) { error("Broken") } }
        thread.setUncaughtExceptionHandler { _, failure -> told += failure }
        thread.start()
        thread.join()
        told.shouldBeEmpty()
    }
})
