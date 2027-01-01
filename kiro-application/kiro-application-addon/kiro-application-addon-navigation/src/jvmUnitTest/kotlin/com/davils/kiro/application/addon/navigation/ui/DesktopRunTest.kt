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

package com.davils.kiro.application.addon.navigation.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import com.davils.kaddon.core.HostState
import com.davils.kaddon.core.addon.AddonId
import com.davils.kaddon.core.addon.AddonState
import com.davils.kiro.application.addon.navigation.appearance.ColorMode
import com.davils.kiro.application.addon.navigation.bench.WAIT
import com.davils.kiro.application.addon.navigation.bench.waitFor
import com.davils.kiro.application.addon.navigation.bench.waitForGone
import com.davils.kiro.application.addon.navigation.host.WindowRecovery
import com.davils.kiro.application.addon.navigation.ui.fixture.BROKEN
import com.davils.kiro.application.addon.navigation.ui.fixture.GATE_ID
import com.davils.kiro.application.addon.navigation.ui.fixture.KeptMode
import com.davils.kiro.application.addon.navigation.ui.fixture.SPLASH
import com.davils.kiro.application.addon.navigation.ui.fixture.Splash
import com.davils.kiro.application.addon.navigation.ui.fixture.appearanceAddon
import com.davils.kiro.application.addon.navigation.ui.fixture.gateAddon
import com.davils.kiro.application.addon.navigation.ui.fixture.handoffAddon
import com.davils.kiro.application.addon.navigation.ui.fixture.splashAddon
import com.davils.kiro.application.addon.navigation.ui.fixture.stageUiTest
import com.davils.kiro.ui.window.WindowOptions
import com.davils.knot.shutdown.exit.ExitCode
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.shouldBeLessThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldStartWith
import kotlinx.coroutines.CompletableDeferred
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val HOME: String = "Home"

private const val CAUSE: String = "broken"

private const val SECOND: Long = 1_000L

private val SHORTEST: Duration = 30.seconds

@OptIn(ExperimentalTestApi::class)
class DesktopRunTest : FunSpec({
    context("an application that starts") {
        test("shows its start screen while the addons start and its windows once they run") {
            val gate = CompletableDeferred<Unit>()
            val splash = Splash()
            stageUiTest(
                describe = {
                    addons = {
                        install(gateAddon(gate))
                        install(splashAddon(splash))
                    }
                },
            ) { stage ->
                waitFor(SPLASH)
                waitUntil(timeoutMillis = WAIT) {
                    val states = splash.start?.addons.orEmpty()
                    states[AddonId(GATE_ID)] == AddonState.Starting
                }
                checkNotNull(splash.start).progress.shouldBeLessThan(1f)
                stage.windows.titles shouldBe emptyList()
                gate.complete(Unit) shouldBe true
                waitUntil(timeoutMillis = WAIT) { stage.windows.titles == listOf(HOME) }
                waitForGone(SPLASH)
                checkNotNull(splash.start).progress shouldBe 1f
            }
        }

        test("shows its start screen in the kept appearance before the navigation started") {
            val gate = CompletableDeferred<Unit>()
            val splash = Splash()
            val kept = KeptMode()
            stageUiTest(
                describe = {
                    addons = {
                        install(gateAddon(gate))
                        install(appearanceAddon(kept))
                        install(splashAddon(splash))
                    }
                },
            ) {
                waitFor(SPLASH)
                val _ = kept.change { shown -> shown.copy(mode = ColorMode.Light) }
                waitUntil(timeoutMillis = WAIT) { splash.isDark == false }
                val _ = kept.change { shown -> shown.copy(mode = ColorMode.Dark) }
                waitUntil(timeoutMillis = WAIT) { splash.isDark == true }
                gate.complete(Unit) shouldBe true
                waitForGone(SPLASH)
            }
        }

        test("opens a settled start screen once the kept appearance is read and keeps that look") {
            val gate = CompletableDeferred<Unit>()
            val splash = Splash(look = StartLook.Settled(patience = SHORTEST))
            val kept = KeptMode(isRead = false)
            stageUiTest(
                describe = {
                    addons = {
                        install(gateAddon(gate))
                        install(appearanceAddon(kept))
                        install(splashAddon(splash))
                    }
                },
            ) {
                val _ = kept.change { shown -> shown.copy(mode = ColorMode.Light) }
                waitForIdle()
                splash.start shouldBe null
                kept.read(ColorMode.Dark)
                waitFor(SPLASH)
                val _ = kept.change { shown -> shown.copy(mode = ColorMode.Light) }
                waitForIdle()
                gate.complete(Unit) shouldBe true
                waitForGone(SPLASH)
                splash.shown.distinct() shouldBe listOf(true)
            }
        }

        test("opens a settled start screen when its patience ends before the appearance is read") {
            val gate = CompletableDeferred<Unit>()
            val splash = Splash(look = StartLook.Settled(patience = 1.seconds))
            val kept = KeptMode(isRead = false)
            stageUiTest(
                describe = {
                    addons = {
                        install(gateAddon(gate))
                        install(appearanceAddon(kept))
                        install(splashAddon(splash))
                    }
                },
            ) {
                val _ = kept.change { shown -> shown.copy(mode = ColorMode.Light) }
                waitForIdle()
                splash.start shouldBe null
                mainClock.advanceTimeBy(SECOND)
                waitFor(SPLASH)
                kept.read(ColorMode.Dark)
                waitForIdle()
                splash.shown.distinct() shouldBe listOf(false)
                gate.complete(Unit) shouldBe true
                waitForGone(SPLASH)
            }
        }

        test("prepares its windows hidden behind the start screen and shows them once they are ready") {
            val splash = Splash()
            stageUiTest(describe = { addons = { install(splashAddon(splash)) } }) { stage ->
                waitUntil(timeoutMillis = WAIT) { stage.windows.titles == listOf(HOME) }
                waitForGone(SPLASH)
                stage.windows.visibilities.first() shouldBe false
                stage.windows.visibilities.last() shouldBe true
            }
        }

        test("leaves its start screen at once when its window starts hidden") {
            val splash = Splash()
            stageUiTest(
                describe = {
                    addons = { install(splashAddon(splash)) }
                    desktop = { options { _ -> WindowOptions(isVisible = false) } }
                },
            ) { stage ->
                waitUntil(timeoutMillis = WAIT) { stage.windows.titles == listOf(HOME) }
                waitForGone(SPLASH)
                stage.windows.visibilities.distinct() shouldBe listOf(false)
            }
        }

        test("shows a window again at its place when its content failed and the application says so") {
            val failures = mutableListOf<String?>()
            stageUiTest(
                describe = {
                    desktop = {
                        failure { _, failure ->
                            failures += failure.message
                            WindowRecovery.Rebuild
                        }
                    }
                },
            ) { stage ->
                waitUntil(timeoutMillis = WAIT) { stage.windows.titles == listOf(HOME) }
                val shown = stage.windows.visibilities.size
                val place = stage.windows.stateTitled(HOME)
                runOnIdle { stage.windows.fail(state = place, failure = IllegalStateException(CAUSE)) }
                waitUntil(timeoutMillis = WAIT) { stage.windows.visibilities.size > shown }
                stage.windows.stateTitled(HOME) shouldBe place
                failures shouldBe listOf(CAUSE)
            }
        }

        test("leaves a window that failed to Compose unless the application says otherwise") {
            stageUiTest { stage ->
                waitUntil(timeoutMillis = WAIT) { stage.windows.titles == listOf(HOME) }
                val shown = stage.windows.visibilities.size
                val failure = IllegalStateException(CAUSE)
                val thrown = runOnIdle {
                    runCatching { stage.windows.fail(state = stage.windows.stateTitled(HOME), failure = failure) }
                }
                thrown.isFailure shouldBe true
                stage.uncaught.failures shouldBe listOf(failure)
                waitForIdle()
                stage.windows.visibilities.size shouldBe shown
            }
        }

        test("shows its windows without a start screen") {
            stageUiTest { stage ->
                waitUntil(timeoutMillis = WAIT) { stage.windows.titles == listOf(HOME) }
                val _ = stage.application.stop()
                waitUntil(timeoutMillis = WAIT) { stage.hasExited }
                stage.outcome shouldStartWith "Success("
            }
        }

        test("keeps its start screen for the shortest time it asks for") {
            val splash = Splash(minimumDuration = SHORTEST)
            stageUiTest(describe = { addons = { install(splashAddon(splash)) } }) { stage ->
                mainClock.autoAdvance = false
                waitUntil(timeoutMillis = WAIT) { stage.isRunning }
                mainClock.advanceTimeBy(SECOND)
                onNodeWithText(SPLASH).assertExists()
                stage.windows.visibilities.none { isVisible -> isVisible } shouldBe true
                mainClock.advanceTimeBy(SHORTEST.inWholeMilliseconds)
                mainClock.autoAdvance = true
                waitUntil(timeoutMillis = WAIT) { stage.windows.titles == listOf(HOME) }
                waitForGone(SPLASH)
            }
        }

        test("builds its windows only once its start screen had the time it asks for") {
            val splash = Splash(settleDuration = SHORTEST)
            stageUiTest(describe = { addons = { install(splashAddon(splash)) } }) { stage ->
                mainClock.autoAdvance = false
                waitUntil(timeoutMillis = WAIT) { stage.isRunning }
                mainClock.advanceTimeBy(SECOND)
                onNodeWithText(SPLASH).assertExists()
                stage.windows.visibilities shouldBe emptyList()
                waitUntil(timeoutMillis = WAIT) {
                    mainClock.advanceTimeBy(SECOND)
                    stage.windows.titles == listOf(HOME)
                }
                mainClock.autoAdvance = true
                waitForGone(SPLASH)
            }
        }

        test("never builds its windows when the user closes the start screen before") {
            val splash = Splash(settleDuration = SHORTEST)
            stageUiTest(describe = { addons = { install(splashAddon(splash)) } }) { stage ->
                mainClock.autoAdvance = false
                waitUntil(timeoutMillis = WAIT) { stage.isRunning }
                mainClock.advanceTimeBy(SECOND)
                runOnIdle { checkNotNull(splash.start).onClose() }
                mainClock.autoAdvance = true
                waitUntil(timeoutMillis = WAIT) { stage.hasExited }
                stage.windows.visibilities shouldBe emptyList()
            }
        }

        test("never shows its windows when the user closes the start screen while they wait behind it") {
            val splash = Splash(minimumDuration = SHORTEST)
            stageUiTest(describe = { addons = { install(splashAddon(splash)) } }) { stage ->
                mainClock.autoAdvance = false
                waitUntil(timeoutMillis = WAIT) { stage.isRunning }
                mainClock.advanceTimeBy(SECOND)
                runOnIdle { checkNotNull(splash.start).onClose() }
                mainClock.autoAdvance = true
                waitUntil(timeoutMillis = WAIT) { stage.hasExited }
                stage.windows.visibilities.none { isVisible -> isVisible } shouldBe true
            }
        }
    }

    context("an application that does not start") {
        test("shows why on its start screen until the user closes it") {
            val gate = CompletableDeferred<Unit>()
            val splash = Splash()
            stageUiTest(
                describe = {
                    addons = {
                        install(gateAddon(gate))
                        install(splashAddon(splash))
                    }
                },
            ) { stage ->
                waitFor(SPLASH)
                gate.completeExceptionally(IllegalStateException(CAUSE)) shouldBe true
                waitFor(BROKEN)
                stage.application.host.state.value shouldBe HostState.Failed
                stage.hasExited shouldBe false
                checkNotNull(splash.start).toString() shouldContain "isFailed=true"
                runOnIdle { checkNotNull(splash.start).onClose() }
                waitUntil(timeoutMillis = WAIT) { stage.hasExited }
                waitForGone(BROKEN)
                stage.outcome shouldContain "AddonFailed"
                stage.windows.titles shouldBe emptyList()
            }
        }

        test("leaves its start screen and ends without a window when another instance takes over") {
            val splash = Splash()
            stageUiTest(
                describe = {
                    addons = {
                        install(handoffAddon())
                        install(splashAddon(splash))
                    }
                },
            ) { stage ->
                waitUntil(timeoutMillis = WAIT) { stage.hasExited }
                waitForGone(SPLASH)
                stage.outcome shouldStartWith "Success("
                stage.windows.titles shouldBe emptyList()
            }
        }

        test("ends at once without a start screen") {
            val gate = CompletableDeferred<Unit>()
            gate.completeExceptionally(IllegalStateException(CAUSE)) shouldBe true
            stageUiTest(describe = { addons = { install(gateAddon(gate)) } }) { stage ->
                waitUntil(timeoutMillis = WAIT) { stage.hasExited }
                stage.outcome shouldContain "AddonFailed"
                stage.application.stop().exitCode shouldBe ExitCode.FAILURE
            }
        }

        test("shuts down when the user closes the start screen before the addons started") {
            val gate = CompletableDeferred<Unit>()
            val splash = Splash()
            stageUiTest(
                describe = {
                    addons = {
                        install(gateAddon(gate))
                        install(splashAddon(splash))
                    }
                },
            ) { stage ->
                waitFor(SPLASH)
                waitUntil(timeoutMillis = WAIT) { splash.start != null }
                runOnIdle { checkNotNull(splash.start).onClose() }
                waitForGone(SPLASH)
                waitUntil(timeoutMillis = WAIT) { stage.application.shutdown.isStarted }
                gate.complete(Unit) shouldBe true
                waitUntil(timeoutMillis = WAIT) { stage.hasExited }
                stage.windows.titles shouldBe emptyList()
            }
        }
    }
})
