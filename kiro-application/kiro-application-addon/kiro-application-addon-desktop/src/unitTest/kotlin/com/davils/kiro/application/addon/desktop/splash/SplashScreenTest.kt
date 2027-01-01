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

package com.davils.kiro.application.addon.desktop.splash

import androidx.compose.foundation.clickable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.davils.kaddon.core.HostIdentity
import com.davils.kaddon.core.StartFailure
import com.davils.kaddon.core.addon.AddonId
import com.davils.kaddon.core.addon.AddonState
import com.davils.kaddon.testing.TestHosts
import com.davils.kaddon.testing.testHost
import com.davils.kiro.application.addon.desktop.fixture.NoExit
import com.davils.kiro.application.addon.desktop.fixture.StartController
import com.davils.kiro.application.addon.desktop.fixture.scoped
import com.davils.kiro.application.addon.desktop.internal.SplashScreen
import com.davils.kiro.application.addon.navigation.ui.ApplicationStart
import com.davils.kiro.application.addon.navigation.ui.StartLook
import com.davils.kiro.application.core.controller.ControllerLifecycle
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.locale.Language
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.ApplicationThemeProvider
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.window.host.LocalWindowHost
import com.davils.kiro.ui.window.splash.SplashScaling
import com.davils.kiro.ui.window.splash.SplashStepStatus
import com.davils.kiro.ui.window.splash.splashWindowStyle
import com.davils.kiro.ui.window.testing.DetachedWindowHost
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val LEDGER: String = "Opening the ledger"

private const val REPORTS: String = "Reading the reports"

private const val STUDIO: String = "Studio"

private const val FAILED: String = "The application could not start."

private val Ledger: AddonId = AddonId("com.acme.ledger")

private val Reports: AddonId = AddonId("com.acme.reports")

private val Hidden: AddonId = AddonId("com.acme.hidden")

private suspend fun screenOf(describe: SplashBuilder.() -> Unit): SplashScreen {
    val builder = SplashBuilder()
    builder.describe()
    val identity: HostIdentity = scoped { scope -> testHost(scope) {}.identity }
    return SplashScreen(splash = builder.build(), identity = identity)
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.show(screen: SplashScreen, start: ApplicationStart, host: DetachedWindowHost) {
    setContent {
        ApplicationThemeProvider(theme = Theme.light()) {
            CompositionLocalProvider(LocalWindowHost provides host) { with(screen) { NoExit.Content(start) } }
        }
    }
}

private fun spokenOf(id: String): Message =
    Message.translated(id = id, arguments = emptyList()) { formats -> "$id in ${formats.language}" }

@OptIn(ExperimentalTestApi::class)
class SplashScreenTest : FunSpec({
    context("the steps of the splash screen") {
        test("are the addons with a label in the order they are named, and every addon counts for the progress") {
            val screen = screenOf {
                step(Reports, REPORTS)
                step(Ledger, LEDGER)
            }
            val states = mapOf(
                Hidden to AddonState.Running,
                Ledger to AddonState.Starting,
                Reports to AddonState.Installed,
            )
            val splash = screen.splashOf(ApplicationStart(addons = states), Formats(Language.Root))
            splash.steps.map { step -> step.label } shouldBe listOf(REPORTS, LEDGER)
            splash.steps.map { step -> step.status } shouldBe
                listOf(SplashStepStatus.Pending, SplashStepStatus.Running)
            splash.fraction shouldBe 1f / states.size
            screen.addons shouldBe setOf(Reports, Ledger)
        }

        test("stay done while the addons stop again after a failed start, and an unknown one is skipped") {
            val screen = screenOf {
                step(Ledger, LEDGER)
                step(Reports, REPORTS)
                step(Hidden, "Hidden")
            }
            val states = mapOf(Ledger to AddonState.Stopped, Reports to AddonState.Failed)
            val splash = screen.splashOf(
                ApplicationStart(addons = states, failure = StartFailure.ShuttingDown),
                Formats(Language.Root),
            )
            splash.steps.map { step -> step.status } shouldBe
                listOf(SplashStepStatus.Done, SplashStepStatus.Failed, SplashStepStatus.Skipped)
            splash.failure shouldBe FAILED
            screen.splashOf(ApplicationStart(addons = emptyMap()), Formats(Language.Root)).fraction shouldBe 0f
        }
    }

    context("the texts of the splash screen") {
        test("are those of the identity unless they are set") {
            val plain = screenOf {}.splashOf(ApplicationStart(addons = emptyMap()), Formats(Language.Root))
            plain.name shouldBe TestHosts.NAME
            plain.version shouldBe TestHosts.VERSION.toString()
            plain.failure shouldBe null
            plain.vendor shouldBe null
            val screen = screenOf {
                name = STUDIO
                version = "2026.1"
                subtitle = "Everything at hand"
                edition = "Community"
                vendor = "Davils"
                copyright = "© 2026 Davils"
                failure { failure -> "Why: $failure" }
            }
            val start = ApplicationStart(addons = emptyMap(), failure = StartFailure.ShuttingDown)
            val splash = screen.splashOf(start, Formats(Language.Root))
            splash.name shouldBe STUDIO
            splash.version shouldBe "2026.1"
            splash.subtitle shouldBe "Everything at hand"
            splash.edition shouldBe "Community"
            splash.vendor shouldBe "Davils"
            splash.copyright shouldBe "© 2026 Davils"
            splash.failure shouldBe "Why: ShuttingDown"
        }
    }

    context("the language of the splash screen") {
        test("is the one of the application, for every text that is translated") {
            val screen = screenOf {
                subtitle(spokenOf("line"))
                step(Ledger, spokenOf("ledger"))
                failure { _ -> spokenOf("failure") }
            }
            val start = ApplicationStart(
                addons = mapOf(Ledger to AddonState.Failed),
                failure = StartFailure.ShuttingDown,
            )
            val splash = screen.splashOf(start, Formats(Language.Root))
            splash.subtitle shouldBe "line in und"
            splash.steps.map { step -> step.label } shouldBe listOf("ledger in und")
            splash.failure shouldBe "failure in und"
        }
    }

    context("the window of the splash screen") {
        test("stays above other windows only when the description says so") {
            val shown = listOf(false, true).map { wish ->
                val screen = screenOf { isAlwaysOnTop = wish }
                val host = DetachedWindowHost()
                runComposeUiTest {
                    show(screen = screen, start = ApplicationStart(addons = emptyMap()), host = host)
                    waitForIdle()
                }
                val options = host.opened.first().options
                options.isAlwaysOnTop
            }
            shown shouldBe listOf(false, true)
            SplashBuilder().isAlwaysOnTop shouldBe false
        }

        test("follows the appearance and the scale unless the description says otherwise") {
            val plain = screenOf {}
            plain.look shouldBe StartLook.Live
            val builder = SplashBuilder().apply {
                scaling = SplashScaling.Fixed
                look = StartLook.Settled()
            }
            val settled = builder.build()
            settled.scaling shouldBe SplashScaling.Fixed
            settled.startLook shouldBe StartLook.Settled()
        }

        test("shows a centered splash that closes the application when the start failed") {
            val screen = screenOf { name = STUDIO }
            val host = DetachedWindowHost()
            val closes = mutableListOf<String>()
            runComposeUiTest {
                val start = ApplicationStart(
                    addons = emptyMap(),
                    failure = StartFailure.ShuttingDown,
                    onClose = { closes += "closed" },
                )
                show(screen = screen, start = start, host = host)
                onNodeWithText(FAILED).assertExists()
                onNodeWithText("Close").performClick()
                waitForIdle()
            }
            closes.size shouldBe 1
            host.opened.single().title shouldBe STUDIO
            host.opened.single().onCloseRequest()
            closes.size shouldBe 2
        }

        test("shows its controller, which follows the start and ends with the splash screen") {
            val made = mutableListOf<StartController>()
            val screen = screenOf {
                step(Ledger, LEDGER)
                content(controller = { context -> StartController(context).also(made::add) }) { controller ->
                    val state by controller.state.collectAsState()
                    Text(text = "${state.steps} steps", modifier = Modifier.clickable(onClick = controller::close))
                }
            }
            val closes = mutableListOf<String>()
            val start = mutableStateOf(ApplicationStart(addons = emptyMap()))
            runComposeUiTest {
                setContent {
                    ApplicationThemeProvider(theme = Theme.light()) {
                        CompositionLocalProvider(LocalWindowHost provides DetachedWindowHost()) {
                            with(screen) { NoExit.Content(start.value) }
                        }
                    }
                }
                onNodeWithText("1 steps").assertExists()
                start.value = ApplicationStart(
                    addons = mapOf(Ledger to AddonState.Running),
                    onClose = { closes += "closed" },
                )
                waitForIdle()
                val context = made.single().context
                val shown = context.start.value
                shown.splash.fraction shouldBe 1f
                context.toString() shouldBe "SplashContext(SplashStart(steps=1, isFailed=false))"
                onNodeWithText("1 steps").performClick()
                waitForIdle()
            }
            closes.size shouldBe 1
            made.single().lifecycle.value shouldBe ControllerLifecycle.Stopped
        }

        test("takes its icon, its style, its content and its shortest time") {
            val icon = ColorPainter(Color.Red)
            val size = DpSize(width = 320.dp, height = 200.dp)
            val screen = screenOf {
                minimumDuration = 3.seconds
                settleDuration = 2.seconds
                icon { icon }
                style { splashWindowStyle().copy(size = size) }
                content { start -> Text(text = "$start") }
            }
            screen.minimumDuration shouldBe 3.seconds
            screen.settleDuration shouldBe 2.seconds
            val host = DetachedWindowHost()
            runComposeUiTest {
                show(screen = screen, start = ApplicationStart(addons = emptyMap()), host = host)
                onNodeWithText("SplashStart(steps=0, isFailed=false)").assertExists()
            }
            val spec = host.opened.single()
            spec.options.icon shouldBe icon
            spec.state.size shouldBe size
            screenOf { minimumDuration = Duration.ZERO }.minimumDuration shouldBe Duration.ZERO
            screenOf {}.settleDuration shouldBe Duration.ZERO
        }
    }
})
