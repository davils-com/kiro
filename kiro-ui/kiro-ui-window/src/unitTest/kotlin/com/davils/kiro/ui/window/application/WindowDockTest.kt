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

package com.davils.kiro.ui.window.application

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.maps.shouldBeEmpty
import io.kotest.matchers.shouldBe

private const val MAIN: String = "main"

private const val LATER: String = "later"

private const val PERCENT: Int = 42

class WindowDockTest : FunSpec({
    context("a taskbar that knows only windows") {
        test("shows the progress on every window, also on one that opens later, until it is taken away") {
            val taskbar = FakeTaskbar()
            val dock = WindowDock(taskbar)
            taskbar.open(MAIN)

            dock.setProgress(PERCENT)
            taskbar.open(LATER)
            taskbar.progress shouldBe mapOf(MAIN to PERCENT, LATER to PERCENT)

            dock.setProgress(null)
            taskbar.progress shouldBe mapOf(MAIN to null, LATER to null)
            taskbar.isWatched shouldBe false
        }

        test("asks for attention through its first window") {
            val taskbar = FakeTaskbar()
            val dock = WindowDock(taskbar)

            dock.requestAttention()
            taskbar.flashed.shouldBeEmpty()
            listOf(MAIN, LATER).forEach(taskbar::open)
            dock.requestAttention()

            taskbar.flashed shouldContainExactly listOf(MAIN)
        }
    }

    test("a taskbar that knows no windows is left alone") {
        val taskbar = FakeTaskbar(isOffering = false)
        val dock = WindowDock(taskbar)
        taskbar.open(MAIN)

        dock.setProgress(PERCENT)
        dock.requestAttention()

        taskbar.progress.shouldBeEmpty()
        taskbar.flashed.shouldBeEmpty()
        taskbar.isWatched shouldBe false
    }
})
