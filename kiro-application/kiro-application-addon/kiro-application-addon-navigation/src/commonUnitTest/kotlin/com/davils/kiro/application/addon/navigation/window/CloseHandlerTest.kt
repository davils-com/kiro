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

package com.davils.kiro.application.addon.navigation.window

import com.davils.kiro.application.addon.navigation.fixture.Access
import com.davils.kiro.application.addon.navigation.fixture.Desk
import com.davils.kiro.application.addon.navigation.fixture.DeskOptions
import com.davils.kiro.application.addon.navigation.fixture.FilesRoute
import com.davils.kiro.application.addon.navigation.fixture.HomeRoute
import com.davils.kiro.application.addon.navigation.fixture.Lock
import com.davils.kiro.application.addon.navigation.fixture.PROJECT
import com.davils.kiro.application.addon.navigation.fixture.conditionOf
import com.davils.kiro.application.addon.navigation.fixture.desk
import com.davils.kiro.application.addon.navigation.fixture.kindOf
import com.davils.kiro.application.addon.navigation.stack.Launch
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kore.core.principal.principal
import io.kotest.core.spec.style.FunSpec
import io.kotest.core.test.testCoroutineScheduler
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow

private const val ALICE: String = "alice"

private suspend fun Desk.shown(answers: Answers): WindowHandle {
    val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
    window.pages.navigate(answers.pages, PROJECT).isSuccess shouldBe true
    return window
}

private fun WindowHandle.top(): Any? = pages.stack.value.top
    ?.route

@OptIn(ExperimentalCoroutinesApi::class)
class CloseHandlerTest : FunSpec({
    coroutineTestScope = true

    context("a close handler that navigates is answered at once and holds nothing up") {
        test("when a role is taken away") {
            val answers = Answers()
            val access = Access(principal(ALICE, HANDLER_ROLE))
            desk(answers.pages, options = DeskOptions(access = access)) {
                val window = shown(answers)
                val before = testCoroutineScheduler.currentTime
                access.principal.value = principal(ALICE)
                testCoroutineScheduler.runCurrent()
                answers.all.value shouldBe listOf(NavigationResult.Busy)
                window.top() shouldBe HomeRoute
                testCoroutineScheduler.currentTime shouldBe before
            }
        }

        test("when the window closes") {
            val answers = Answers()
            desk(answers.pages, options = DeskOptions(access = Access(principal(ALICE, HANDLER_ROLE)))) {
                val window = shown(answers)
                val before = testCoroutineScheduler.currentTime
                router.close(window) shouldBe WindowCloseResult.Closed
                answers.all.value shouldBe listOf(NavigationResult.Busy)
                testCoroutineScheduler.currentTime shouldBe before
            }
        }

        test("when a condition replaces its page by force") {
            val answers = Answers()
            val locked = MutableStateFlow(false)
            val condition = conditionOf(locked) {
                isForced = true
                launch = Launch.Reset
            }
            val options = DeskOptions(conditions = listOf(condition), access = Access(principal(ALICE, HANDLER_ROLE)))
            desk(Lock, answers.pages, options = options) {
                val window = shown(answers)
                val before = testCoroutineScheduler.currentTime
                locked.value = true
                testCoroutineScheduler.runCurrent()
                answers.all.value shouldBe listOf(NavigationResult.Busy)
                window.top() shouldBe FilesRoute
                testCoroutineScheduler.currentTime shouldBe before
            }
        }
    }
})
