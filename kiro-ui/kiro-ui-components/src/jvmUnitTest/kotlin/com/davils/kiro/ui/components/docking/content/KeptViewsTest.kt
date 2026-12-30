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
package com.davils.kiro.ui.components.docking.content

import com.davils.kiro.ui.components.docking.content.fixture.Drawn
import com.davils.kiro.ui.components.docking.content.fixture.Screen
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest

private const val WINDOW: String = "window"
private const val MAIN: String = "main"
private const val START: Int = 7

class KeptViewsTest : FunSpec({
    test("a view waits until the window that draws it lets go of it") {
        runTest(StandardTestDispatcher()) {
            val views = KeptViews()
            val old = Drawn(views = views, owner = WINDOW, start = START)
            val fresh = Drawn(views = views, owner = MAIN, start = 0)
            val window = Screen(scope = this) { old.Area() }
            val main = Screen(scope = this) { fresh.Area() }
            main.settle()
            fresh.counts.shouldBeEmpty()
            window.close()
            main.settle()
            fresh.counts shouldContainExactly listOf(START)
            main.close()
        }
    }

    test("a view moves on with what it saved although its window closes before it is cleaned up") {
        runTest(StandardTestDispatcher()) {
            val views = KeptViews()
            val old = Drawn(views = views, owner = WINDOW, start = START)
            val fresh = Drawn(views = views, owner = MAIN, start = 0)
            val window = Screen(scope = this) { old.Area() }
            old.shown.value = false
            window.draw()
            window.close()
            val main = Screen(scope = this) { fresh.Area() }
            main.settle()
            fresh.counts shouldContainExactly listOf(START)
            main.close()
        }
    }
})
