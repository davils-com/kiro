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

package com.davils.kiro.application.addon.navigation.host.internal

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.application.addon.navigation.host.WindowRecovery
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.util.concurrent.atomic.AtomicInteger
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TestTimeSource

private fun WindowRebuilds.fail(recovery: () -> WindowRecovery): Boolean =
    isTaken(generation = generation, recovery = recovery)

@OptIn(ExperimentalTestApi::class)
class WindowRebuildsTest : FunSpec({
    context("a window that failed") {
        test("ends as Compose does it unless the application says otherwise") {
            val rebuilds = WindowRebuilds(time = TestTimeSource())
            rebuilds.fail { WindowRecovery.Fail } shouldBe false
            rebuilds.fail { error("The answer fails too") } shouldBe false
            rebuilds.generation shouldBe 0
        }

        test("is built anew once, however often its old content still fails") {
            val rebuilds = WindowRebuilds(time = TestTimeSource())
            val answers = List(size = 5) { rebuilds.isTaken(generation = 0) { WindowRecovery.Rebuild } }
            answers.distinct() shouldBe listOf(true)
            rebuilds.generation shouldBe 1
        }

        test("ends when building it anew does not help, and may fail again later") {
            val time = TestTimeSource()
            val rebuilds = WindowRebuilds(time = time)
            List(size = 4) { rebuilds.fail { WindowRecovery.Rebuild } } shouldBe listOf(true, true, true, false)
            time += 11.seconds
            rebuilds.fail { WindowRecovery.Rebuild } shouldBe true
        }

        test("is built anew as often as the application allows") {
            val rebuilds = WindowRebuilds(most = 5, time = TestTimeSource())
            List(size = 6) { rebuilds.fail { WindowRecovery.Rebuild } } shouldBe List(size = 5) { true } + false
            WindowRebuilds(most = 0).fail { WindowRecovery.Rebuild } shouldBe false
        }

        test("shows its content from the beginning") {
            val rebuilds = WindowRebuilds(time = TestTimeSource())
            val built = AtomicInteger()
            runComposeUiTest {
                setContent {
                    rebuilds.Rebuilt(onFailure = { WindowRecovery.Rebuild }) {
                        LaunchedEffect(Unit) { val _ = built.incrementAndGet() }
                    }
                }
                waitUntil { built.get() == 1 }
                runOnIdle { rebuilds.fail { WindowRecovery.Rebuild } } shouldBe true
                waitUntil { built.get() == 2 }
            }
        }
    }
})
