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

@file:OptIn(ExperimentalCoroutinesApi::class)

package com.davils.kiro.platform.web.drive.internal

import com.davils.kiro.platform.web.fixture.Questions
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.time.Duration.Companion.milliseconds

private const val PAGE: String = "https://a.com"
private const val OTHER: String = "https://b.com"
private val pause = 200.milliseconds

class PageDialogsTest : FunSpec({
    test("a question waits for one answer") {
        runTest {
            val questions = Questions(backgroundScope)

            questions.ask("A\u0000B\nC")
            val dialog = questions.dialog.shouldNotBeNull()
            dialog.text shouldBe "AB\nC"
            dialog.accept()
            dialog.dismiss()

            questions.dialog.shouldBeNull()
            questions.answers shouldContainExactly listOf(Questions.SUGGESTED)
        }
    }

    test("the next question refuses the one before") {
        runTest {
            val questions = Questions(backgroundScope)

            questions.ask("one")
            questions.ask("two")

            questions.dialog?.text shouldBe "two"
            questions.answers shouldContainExactly listOf(null)
        }
    }

    test("a page that asks again and again can be silenced, until another one opens") {
        runTest {
            val questions = Questions(backgroundScope)

            questions.ask()
            questions.dialog?.isRepeated shouldBe false
            questions.dialog?.accept()
            questions.ask()
            questions.dialog?.isRepeated shouldBe true
            questions.dialog?.silence()
            questions.ask()
            questions.dialog.shouldBeNull()
            questions.answers shouldContainExactly listOf(Questions.SUGGESTED, null)
            advanceTimeBy(pause)
            questions.answers shouldContainExactly listOf(Questions.SUGGESTED, null, null)
            questions.dialogs.renew()
            questions.ask()

            questions.dialog?.isRepeated shouldBe false
        }
    }

    test("a page that comes back is the same page, until the application opens one") {
        runTest {
            val questions = Questions(backgroundScope)
            questions.dialogs.arrive(PAGE)
            questions.ask()
            questions.dialog?.isRepeated shouldBe false
            questions.dialogs.arrive(PAGE)
            questions.ask()
            questions.dialog?.isRepeated shouldBe true
            questions.dialog?.silence()
            questions.dialogs.arrive(OTHER)
            questions.ask()
            questions.dialog?.isRepeated shouldBe false
            questions.dialogs.arrive(PAGE)
            questions.ask()
            questions.dialog.shouldBeNull()
            questions.dialogs.leave()
            questions.dialogs.arrive(PAGE)
            questions.ask()
            questions.dialog?.isRepeated shouldBe false
        }
    }

    test("a page that stays after all is still silenced") {
        runTest {
            val questions = Questions(backgroundScope)
            questions.dialogs.arrive(PAGE)
            questions.ask()
            questions.dialog?.silence()
            questions.dialogs.leave()
            questions.dialogs.stay()
            questions.dialogs.arrive(PAGE)
            questions.ask()
            questions.dialog.shouldBeNull()
        }
    }

    test("a dialog that is over silences nobody") {
        runTest {
            val questions = Questions(backgroundScope)

            questions.ask()
            val old = questions.dialog.shouldNotBeNull()
            old.accept()
            old.silence()
            questions.ask()

            questions.dialog.shouldNotBeNull()
        }
    }

    test("a page that is left asks nothing more, and one that stays does") {
        runTest {
            val questions = Questions(backgroundScope)

            questions.ask()
            questions.dialogs.leave()
            questions.ask()
            questions.dialog.shouldBeNull()
            questions.dialogs.stay()
            questions.ask()

            questions.dialog.shouldNotBeNull()
        }
    }

    test("a refusal comes late, so that a page which asks without end cannot run hot") {
        runTest {
            val questions = Questions(backgroundScope)

            questions.dialogs.leave()
            questions.ask()
            runCurrent()

            questions.answers.shouldBeEmpty()
        }
    }

    test("a closed page is refused at once") {
        val closed = Job()
        closed.cancel()
        val questions = Questions(CoroutineScope(closed + UnconfinedTestDispatcher()))

        questions.ask()

        questions.dialog.shouldBeNull()
        questions.answers shouldContainExactly listOf(null)
    }
})
