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

package com.davils.kiro.ui.window.splash

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.WindowPosition
import com.davils.kiro.ui.components.menubar.DesktopPlatform
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.AccessibilityPreferences
import com.davils.kiro.ui.core.accessibility.LocalAccessibilityPreferences
import com.davils.kiro.ui.window.ChromeWindow
import com.davils.kiro.ui.window.fixture.Themed
import com.davils.kiro.ui.window.fixture.runCountingComposeUiTest
import com.davils.kiro.ui.window.host.LocalWindowHost
import com.davils.kiro.ui.window.host.WindowSpec
import com.davils.kiro.ui.window.testing.DetachedWindowHost
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.comparables.shouldBeGreaterThan
import io.kotest.matchers.comparables.shouldBeLessThan
import io.kotest.matchers.shouldBe

private const val TITLE: String = "kiro"
private const val LOADING: String = "Loading"
private const val LARGE: Float = 1.5f

private val silent: NativeSplash = NativeSplash {}

@OptIn(ExperimentalTestApi::class)
private fun runClosingComposeUiTest(test: ComposeUiTest.(close: () -> Unit, closed: () -> Int) -> Unit): Int {
    var closes = 0
    runComposeUiTest { test({ closes += 1 }) { closes } }
    return closes
}

private const val FRAMES: Int = 40
private const val BETWEEN: Int = 6
private const val STEP: Float = 0.05f

@OptIn(ExperimentalTestApi::class)
class SplashWindowTest : FunSpec({
    context("spec") {
        test("opens an undecorated, fixed, transparent and centered window with the title and the icon") {
            val host = DetachedWindowHost()
            val icon = ColorPainter(Color.Black)

            runComposeUiTest {
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalWindowHost provides host, LocalNativeSplash provides silent) {
                            SplashWindow(onCloseRequest = {}, title = TITLE, icon = icon) { Text(LOADING) }
                        }
                    }
                }

                onNodeWithText(LOADING).assertIsDisplayed()
                onRoot().captureToImage()
            }

            val spec: WindowSpec = host.opened.single()
            spec.title shouldBe TITLE
            spec.isUndecorated shouldBe true
            spec.isResizable shouldBe false
            spec.isTransparent shouldBe true
            spec.options.icon shouldBe icon
            spec.options.isAlwaysOnTop shouldBe false
            spec.state.position shouldBe WindowPosition(Alignment.Center)
            spec.state.size shouldBe DpSize(width = 880.dp, height = 520.dp)
        }

        test("stays above other windows when it is asked to") {
            val host = DetachedWindowHost()

            runComposeUiTest {
                setContent {
                    Themed(theme = Theme.dark()) {
                        CompositionLocalProvider(LocalWindowHost provides host, LocalNativeSplash provides silent) {
                            SplashWindow(onCloseRequest = {}, title = TITLE, isAlwaysOnTop = true) { Text(LOADING) }
                        }
                    }
                }
                waitForIdle()
            }

            val options = host.opened.single().options
            options.isAlwaysOnTop shouldBe true
        }

        test("stays opaque without rounded corners and opens with a changed size") {
            val host = DetachedWindowHost()
            val size = DpSize(width = 320.dp, height = 240.dp)

            runComposeUiTest {
                setContent {
                    Themed(theme = Theme.dark()) {
                        CompositionLocalProvider(LocalWindowHost provides host, LocalNativeSplash provides silent) {
                            val style = splashWindowStyle().copy(cornerRadius = 0.dp)
                            SplashWindow(onCloseRequest = {}, title = TITLE, style = style, size = size) {
                                Text(LOADING)
                            }
                        }
                    }
                }
                waitForIdle()
            }

            val spec = host.opened.single()
            spec.isTransparent shouldBe false
            spec.state.size shouldBe size
        }

        test("is opaque with square corners where no window can be transparent, and so is a window with a frame") {
            val host = DetachedWindowHost(isTransparencySupported = false)

            runComposeUiTest {
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalWindowHost provides host, LocalNativeSplash provides silent) {
                            SplashWindow(onCloseRequest = {}, title = TITLE) { Text(LOADING) }
                            ChromeWindow(onCloseRequest = {}, title = TITLE, platform = DesktopPlatform.Linux) {}
                        }
                    }
                }
                waitForIdle()
            }

            host.opened.map { spec -> spec.isTransparent } shouldBe listOf(false, false)
        }

        test("grows with its content when the texts are scaled while it is open") {
            val host = DetachedWindowHost()
            var scale by mutableFloatStateOf(1f)

            runComposeUiTest {
                setContent {
                    Themed {
                        CompositionLocalProvider(
                            LocalWindowHost provides host,
                            LocalNativeSplash provides silent,
                            LocalDensity provides Density(density = 1f, fontScale = scale),
                        ) { SplashWindow(onCloseRequest = {}, title = TITLE) { Text(LOADING) } }
                    }
                }
                waitForIdle()
                scale = LARGE
                waitForIdle()
            }

            val state = host.opened.last().state
            state.size shouldBe DpSize(width = 1_320.dp, height = 780.dp)
            state.position shouldBe WindowPosition(Alignment.Center)
        }

        test("grows with the scale of the interface, on top of that of the texts") {
            val host = DetachedWindowHost()
            val wish = AccessibilityPreferences(textScale = LARGE, interfaceScale = 2f)

            runComposeUiTest {
                setContent {
                    Themed {
                        CompositionLocalProvider(
                            LocalWindowHost provides host,
                            LocalNativeSplash provides silent,
                            LocalAccessibilityPreferences provides wish,
                        ) { SplashWindow(onCloseRequest = {}, title = TITLE) { Text(LOADING) } }
                    }
                }
                waitForIdle()
            }

            val state = host.opened.last().state
            state.size shouldBe DpSize(width = 2_640.dp, height = 1_560.dp)
        }

        test("keeps its size and that of its content when its scaling is fixed") {
            val host = DetachedWindowHost()
            val seen = mutableListOf<Float>()
            var wish by mutableStateOf(AccessibilityPreferences())

            runComposeUiTest {
                setContent {
                    Themed {
                        CompositionLocalProvider(
                            LocalWindowHost provides host,
                            LocalNativeSplash provides silent,
                            LocalAccessibilityPreferences provides wish,
                            LocalDensity provides Density(density = 1f, fontScale = LARGE),
                        ) {
                            SplashWindow(onCloseRequest = {}, title = TITLE, scaling = SplashScaling.Fixed) {
                                val density = LocalDensity.current
                                SideEffect { seen += listOf(density.density, density.fontScale) }
                                Text(LOADING)
                            }
                        }
                    }
                }
                waitForIdle()
                wish = AccessibilityPreferences(textScale = LARGE, interfaceScale = 2f)
                waitForIdle()
            }

            host.opened.map { spec -> spec.state.size }.distinct() shouldBe
                listOf(DpSize(width = 880.dp, height = 520.dp))
            seen.distinct() shouldBe listOf(1f)
        }

        test("fades into the colors of another theme instead of jumping") {
            val host = DetachedWindowHost()
            var shown by mutableStateOf(Theme.light())
            val seen = mutableListOf<Float>()

            runComposeUiTest {
                setContent {
                    Themed(theme = shown) {
                        CompositionLocalProvider(LocalWindowHost provides host, LocalNativeSplash provides silent) {
                            SplashWindow(onCloseRequest = {}, title = TITLE) {}
                        }
                    }
                }
                waitForIdle()
                mainClock.autoAdvance = false
                shown = Theme.dark()
                repeat(FRAMES) {
                    mainClock.advanceTimeByFrame()
                    val image = onAllNodes(isRoot())[0].captureToImage()
                    val pixels = image.toPixelMap()
                    seen += pixels[pixels.width / 2, pixels.height / 2].luminance()
                }
            }

            val canvas = shown.colors.surface.canvas
            val dark = canvas.luminance()
            seen.zipWithNext().all { [before, after] -> after <= before } shouldBe true
            seen.count { shade -> shade > dark + STEP && shade < 1f - STEP } shouldBeGreaterThan BETWEEN
            seen.last() shouldBeLessThan dark + STEP
        }

        test("hands the close request to the window") {
            val host = DetachedWindowHost()
            val closed = runCountingComposeUiTest { count ->
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalWindowHost provides host, LocalNativeSplash provides silent) {
                            SplashWindow(onCloseRequest = { count() }, title = TITLE) { Text(LOADING) }
                        }
                    }
                }
                waitForIdle()
                host.opened.single().onCloseRequest()
            }

            closed shouldBe 1
        }
    }

    context("native splash") {
        test("closes the splash image of the runtime once after the first frame") {
            var count by mutableIntStateOf(0)

            val closes = runClosingComposeUiTest { close, closed ->
                setContent {
                    Themed {
                        CompositionLocalProvider(
                            LocalWindowHost provides DetachedWindowHost(),
                            LocalNativeSplash provides NativeSplash { close() },
                        ) {
                            SplashWindow(onCloseRequest = {}, title = TITLE) { Text("$LOADING $count") }
                        }
                    }
                }
                waitForIdle()
                closed() shouldBe 1

                count = 1
                waitForIdle()
                count = 2
                waitForIdle()

                onNodeWithText("$LOADING 2").assertIsDisplayed()
            }

            closes shouldBe 1
        }
    }
})
