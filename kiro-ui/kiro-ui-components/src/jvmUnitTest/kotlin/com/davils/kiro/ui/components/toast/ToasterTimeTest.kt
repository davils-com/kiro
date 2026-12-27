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

package com.davils.kiro.ui.components.toast

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.announcing
import com.davils.kiro.ui.components.fixture.reducedMotion
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.maps.shouldHaveSize
import io.kotest.matchers.shouldBe
import kotlin.concurrent.thread
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val FIRST: String = "Night backup"
private const val SHORT_MILLIS: Long = 4500
private const val TOASTS: Int = 5
private const val THREADS: Int = 2
private const val EACH: Int = 20_000
private const val UNDO: String = "Undo"
private const val FRAMES: Int = 3
private const val HEIGHT: Int = 64

private fun titles(toaster: ToasterState): List<String> = toaster.toasts.map { toast -> toast.title }

private fun ToasterState.fill(duration: Duration?) {
    repeat(TOASTS) { index -> val _ = show(title = "Backup ${index + 1}", duration = duration) }
}

private fun together(work: (Int) -> Unit) {
    val threads = List(THREADS) { index -> thread { work(index) } }
    threads.forEach(Thread::join)
}

@OptIn(ExperimentalTestApi::class)
class ToasterTimeTest : FunSpec({
    context("toasts from several threads") {
        test("all arrive with ids of their own") {
            val toaster = ToasterState()

            together { index -> repeat(EACH) { val _ = toaster.show(title = "Batch $index") } }

            toaster.toasts shouldHaveSize THREADS * EACH
            toaster.toasts.map { toast -> toast.id }.toSet() shouldHaveSize THREADS * EACH
        }

        test("stay while the progress of another one changes") {
            val toaster = ToasterState()
            val upload = toaster.show(title = FIRST)

            together { index ->
                repeat(EACH / TOASTS) { step ->
                    if (index == 0) toaster.update(upload) { copy(title = "$FIRST: $step") }
                    if (index != 0) toaster.show(title = "Batch $step")
                }
            }

            toaster.toasts shouldHaveSize EACH / TOASTS + 1
            toaster.toasts.first().title shouldBe "$FIRST: ${EACH / TOASTS - 1}"
        }
    }

    context("the height of a toast") {
        test("is forgotten when the toast is no longer shown") {
            var isShown by mutableStateOf(true)
            val heights = mutableMapOf(ToastId(1) to HEIGHT, ToastId(2) to HEIGHT)
            runComposeUiTest {
                setContent { if (isShown) ToastHeight(id = ToastId(1), heights = heights) }
                waitForIdle()
                heights shouldHaveSize 2

                isShown = false
                waitForIdle()
            }

            heights shouldBe mapOf(ToastId(2) to HEIGHT)
        }
    }

    context("toasts behind the shown ones") {
        test("leave when their time is over") {
            runComposeUiTest {
                val toaster = ToasterState()
                setContent { Themed(reducedMotion) { Toaster(toaster) } }
                toaster.fill(duration = 4.seconds)
                waitForIdle()

                mainClock.advanceTimeBy(SHORT_MILLIS)
                waitForIdle()

                titles(toaster).shouldBeEmpty()
            }
        }

        test("come back without a duration, and are said once") {
            val toaster = ToasterState()
            announcing(content = { Toaster(toaster) }) { announcer ->
                val oldest = toaster.show(title = FIRST, duration = null)
                waitForIdle()
                toaster.fill(duration = 4.seconds)
                waitForIdle()
                mainClock.advanceTimeBy(SHORT_MILLIS)
                waitForIdle()

                toaster.toasts.map { toast -> toast.id } shouldBe listOf(oldest)
                onNodeWithText(FIRST).assertExists()
                announcer.announcements.count { [text, _] -> text == FIRST } shouldBe 1
            }
        }

        test("leave together with the others when all are dismissed") {
            runComposeUiTest {
                val toaster = ToasterState()
                setContent { Themed { Toaster(toaster) } }
                toaster.fill(duration = null)
                waitForIdle()

                toaster.dismissAll()
                waitForIdle()

                titles(toaster).shouldBeEmpty()
            }
        }
    }

    context("the action of a toast") {
        test("runs once for a double click") {
            var undone by mutableIntStateOf(0)
            runComposeUiTest {
                val toaster = ToasterState()
                setContent { Themed { Toaster(toaster) } }
                val _ = toaster.show(title = FIRST, action = ToastAction(label = UNDO, onClick = { undone += 1 }))
                waitForIdle()
                val action = onNodeWithText(UNDO).fetchSemanticsNode()
                val place = action.boundsInRoot.center
                val press: () -> Unit = {
                    val roots = onAllNodes(isRoot())
                    roots.onLast().performMouseInput { click(place) }
                }

                mainClock.autoAdvance = false
                press()
                repeat(FRAMES) { mainClock.advanceTimeByFrame() }
                press()
                mainClock.autoAdvance = true
                waitForIdle()
            }

            undone shouldBe 1
        }
    }
})
