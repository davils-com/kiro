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

package com.davils.kiro.ui.web.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.platform.web.engine.WebCapabilities
import com.davils.kiro.platform.web.page.WebContent
import com.davils.kiro.platform.web.page.WebDialog
import com.davils.kiro.platform.web.page.WebDialogKind
import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.platform.web.page.WebFailureReason
import com.davils.kiro.platform.web.page.WebPageState
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.lucide.GlobeX
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.web.fixture.FakeEngine
import com.davils.kiro.ui.web.fixture.FakePage
import com.davils.kiro.ui.web.fixture.FakeView
import com.davils.kiro.ui.web.fixture.TAG
import com.davils.kiro.ui.web.fixture.Themed
import com.davils.kiro.ui.web.fixture.reducedMotion
import com.davils.kore.core.outcome.Outcome
import io.kotest.core.spec.style.FunSpec
import io.kotest.extensions.system.withSystemProperty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val BLENDING: String = "compose.interop.blending"
private const val BEFORE: String = "Before"
private const val AFTER: String = "After"
private const val TITLE: String = "Weather"
private const val PAGE: String = "Web page"
private const val EDGE: Int = 2
private const val HALF: Float = 0.5f

private val content = WebContent.Resource("index.html")

@Composable
private fun Shown(engine: FakeEngine, isCovered: Boolean = false, theme: Theme = reducedMotion) {
    Themed(theme) {
        Column {
            Button(onClick = {}) { Text(BEFORE) }
            Box(Modifier.testTag(TAG)) {
                WebView(
                    state = rememberWebViewState(content = content, engine = engine),
                    modifier = Modifier.size(200.dp),
                    isCovered = isCovered,
                )
            }
            Button(onClick = {}) { Text(AFTER) }
        }
    }
}

@Composable
private fun Scrolled(engine: FakeEngine) {
    Themed(reducedMotion) {
        Column(Modifier.height(200.dp).verticalScroll(rememberScrollState())) {
            WebView(
                state = rememberWebViewState(content = content, engine = engine),
                modifier = Modifier.size(200.dp),
            )
            Spacer(Modifier.height(400.dp))
            Button(onClick = {}) { Text(AFTER) }
        }
    }
}

private fun sizeOf(view: FakeView): Double {
    val [_, clip] = view.places.last()
    return clip.width * clip.height
}

private fun showing(page: FakePage, test: suspend ComposeUiTest.() -> Unit) {
    runComposeUiTest {
        setContent { Shown(FakeEngine(page)) }
        test()
    }
}

class WebViewTest : FunSpec({
    test("the default style takes its colors, lengths and icon from the theme") {
        val theme = Theme.light()
        val style = WebViewStyles.Default.resolve(theme)

        style.container shouldBe theme.colors.surface.raised
        style.border shouldBe Border(width = theme.borders.thin, color = theme.colors.stroke.strong)
        style.focusBorder shouldBe Border(width = theme.borders.thick, color = theme.colors.stroke.focus)
        style.failureIcon shouldBe Lucide.GlobeX
    }

    test("a theme can give it another style") {
        val theme = reducedMotion.copy(
            components = reducedMotion.components.with(WebViewStyleKey) { _, styles ->
                WebViewStyles { given -> styles.resolve(given).copy(border = Border(width = 8.dp, color = Color.Red)) }
            },
        )

        runComposeUiTest {
            setContent { Shown(engine = FakeEngine(FakePage(FakeView())), theme = theme) }
            val image = onNodeWithTag(TAG).captureToImage()
            image.toPixelMap()[EDGE, EDGE] shouldBe Color.Red
        }
    }

    test("opens its content and lets the page go with the view") {
        val view = FakeView()
        val page = FakePage(view)

        showing(page) { waitForIdle() }

        page.calls shouldContainExactly listOf("load $content", "close")
        view.calls.last() shouldBe "detach"
    }

    test("says the title of the page, or that it is one") {
        val page = FakePage(FakeView())

        showing(page) {
            onNodeWithContentDescription(PAGE).assertExists()
            page.state.value = WebPageState(title = TITLE)
            waitForIdle()
            onNodeWithContentDescription(TITLE).assertExists()
        }
    }

    test("lets the pointer through to the page while it is over it") {
        val view = FakeView()

        showing(FakePage(view)) {
            onNodeWithTag(TAG).performMouseInput {
                moveTo(center)
                press()
                release()
                exit()
            }
        }

        val reached = view.calls.filter { call -> call.startsWith("reach") || call == "replay" }
        reached.first() shouldBe "reach true"
        reached shouldContain "replay"
        reached.last() shouldBe "reach false"
    }

    test("the keyboard goes into the page and out again on either side") {
        val view = FakeView()

        showing(FakePage(view)) {
            onNodeWithText(BEFORE).requestFocus()
            view.focus.value = true
            waitForIdle()
            view.calls.last() shouldBe "focus true"

            view.exits.emit(false)
            waitForIdle()
            onNode(isFocused()).assertExists()
            view.calls.last() shouldBe "focus false"

            view.focus.value = false
            waitForIdle()
            view.focus.value = true
            waitForIdle()
            view.exits.emit(true)
            waitForIdle()
            view.calls.last() shouldBe "focus false"
        }
    }

    test("steps back while something lies over it, unless the application can draw over it") {
        fun isShown(isCovered: Boolean, isLayered: Boolean): Boolean {
            val view = FakeView()
            val engine = FakeEngine(
                pages = mutableListOf(Outcome.Success(FakePage(view))),
                capabilities = WebCapabilities(isAvailable = true, isLayered = isLayered),
            )
            runComposeUiTest {
                setContent { Shown(engine = engine, isCovered = isCovered) }
                waitForIdle()
            }
            return sizeOf(view) > 0.0
        }

        withSystemProperty(key = BLENDING, value = "true") {
            isShown(isCovered = true, isLayered = true) shouldBe true
            isShown(isCovered = true, isLayered = false) shouldBe false
            isShown(isCovered = false, isLayered = false) shouldBe true
        }
    }

    test("a page that was scrolled away is gone and comes back") {
        val view = FakeView()

        runComposeUiTest {
            setContent { Scrolled(FakeEngine(FakePage(view))) }
            waitForIdle()
            val size = sizeOf(view)
            size shouldBeGreaterThan 0.0

            onNodeWithText(AFTER).performScrollTo()
            waitForIdle()
            sizeOf(view) shouldBe 0.0

            onNodeWithContentDescription(PAGE).performScrollTo()
            waitForIdle()
            sizeOf(view) shouldBe size
        }
    }

    test("leaves a hole for the page and shows its progress where it can draw over it") {
        val page = FakePage(FakeView())
        val progress = hasProgressBarRangeInfo(
            ProgressBarRangeInfo(current = HALF, range = 0f..1f),
        )

        withSystemProperty(key = BLENDING, value = "true") {
            showing(page) {
                page.state.value = WebPageState(isLoading = true, progress = HALF)
                waitForIdle()
                onNode(progress).assertExists()
                page.state.value = WebPageState()
                waitForIdle()
                onNode(progress).assertDoesNotExist()
            }
        }
    }

    test("shows why there is no page and tries again") {
        val page = FakePage(FakeView())

        showing(page) {
            page.state.value = WebPageState(failure = WebFailure(WebFailureReason.Crashed))
            waitForIdle()
            val retry = onNodeWithText("Try again").performScrollTo()
            retry.performClick()
        }

        page.calls shouldContain "reload"
    }

    test("goes back and comes forward again while the page goes on") {
        val view = FakeView()
        val page = FakePage(view)
        val engine = FakeEngine(page)
        var isCovered by mutableStateOf(false)

        withSystemProperty(key = BLENDING, value = null) {
            runComposeUiTest {
                setContent { Shown(engine = engine, isCovered = isCovered) }
                isCovered = true
                waitForIdle()
                sizeOf(view) shouldBe 0.0
                isCovered = false
                waitForIdle()
                sizeOf(view) shouldNotBe 0.0
            }
        }

        page.calls shouldContainExactly listOf("load $content", "close")
    }

    test("an application can name the view and show questions and failures in its own way") {
        val page = FakePage(FakeView())
        val asked = WebDialog(kind = WebDialogKind.Message, origin = null, text = "Hello", suggestion = "") {}

        runComposeUiTest {
            setContent {
                Themed {
                    WebView(
                        state = rememberWebViewState(engine = FakeEngine(page)),
                        label = "Help",
                        style = webViewStyle().copy(border = null),
                        dialog = { dialog -> Text("Asked: ${dialog.text}") },
                        failure = { failure -> Text("Failed: ${failure.reason}") },
                    )
                }
            }
            page.state.value = WebPageState(
                title = TITLE,
                dialog = asked,
                failure = WebFailure(WebFailureReason.TooLarge),
            )
            waitForIdle()
            onNodeWithContentDescription("Help").assertExists()
            onNodeWithText("Asked: Hello").assertExists()
            onNodeWithText("Failed: TooLarge").assertExists()
        }
    }

    test("shows nothing for a page it has no view for") {
        showing(FakePage()) { onNodeWithContentDescription(PAGE).assertExists() }
    }
})
