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

@file:OptIn(ExperimentalTestApi::class)

package com.davils.kiro.ui.core.accessibility

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.InspectableValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.ThemeProvider
import com.davils.kiro.ui.core.testing.AnnouncerMock
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val TAG: String = "pane"

private const val TITLE: String = "Delete"

private const val WISH: Float = 1.5f

private fun detailsOf(modifier: Modifier): Map<String, Any?> {
    val shown = modifier as InspectableValue
    return shown.inspectableElements.associate { element -> element.name to element.value }
}

class PanesTest : FunSpec({
    context("a pane") {
        test("says its title and its description and is a dialog while it is modal") {
            val announcer = AnnouncerMock()
            var title by mutableStateOf<String?>(null)
            var isModal by mutableStateOf(false)
            runComposeUiTest {
                setContent {
                    CompositionLocalProvider(LocalAnnouncer provides announcer) {
                        val description = "For good".takeIf { isModal }
                        val tagged = Modifier.size(10.dp).testTag(TAG)
                        Box(tagged.pane(title = title, description = description, isModal = isModal))
                    }
                }
                waitForIdle()
                announcer.announcements shouldBe emptyList()
                title = TITLE
                waitForIdle()
                val plain = onNodeWithTag(TAG).fetchSemanticsNode().config
                plain.getOrNull(SemanticsProperties.PaneTitle) shouldBe TITLE
                (SemanticsProperties.IsDialog in plain) shouldBe false
                isModal = true
                waitForIdle()
                (SemanticsProperties.IsDialog in onNodeWithTag(TAG).fetchSemanticsNode().config) shouldBe true
            }
            announcer.announcements shouldBe listOf(TITLE to Urgency.Polite, "Delete. For good" to Urgency.Polite)
        }

        test("shows what it holds to the tools of a developer") {
            val pane = detailsOf(Modifier.pane(title = TITLE, isModal = true))
            pane shouldBe mapOf("title" to TITLE, "isModal" to true)
            val announced = detailsOf(Modifier.announced(text = "Saved"))
            announced shouldBe mapOf("text" to "Saved", "urgency" to Urgency.Polite)
        }
    }

    context("what is enlarged with the texts") {
        test("grows as a whole up to a limit, and its lines with it") {
            val found = mutableListOf<Density>()
            val lines = mutableListOf<Int>()
            runComposeUiTest {
                setContent {
                    CompositionLocalProvider(LocalDensity provides Density(density = 2f, fontScale = 3f)) {
                        lines += 1.linesScaledWithText()
                        ZoomedWithText(maximum = 2f) { found += LocalDensity.current }
                    }
                }
                waitForIdle()
            }
            found.map { density -> density.density / 2f to density.fontScale } shouldBe listOf(2f to 1f)
            lines.map { count -> count > 2 } shouldBe listOf(true)
        }

        test("leaves the content at its size when the scale may not even reach one") {
            val found = mutableListOf<Density>()
            runComposeUiTest {
                setContent {
                    CompositionLocalProvider(LocalDensity provides Density(density = 1f, fontScale = 2f)) {
                        ZoomedWithText(maximum = 0f) { found += LocalDensity.current }
                    }
                }
                waitForIdle()
            }
            found.map(Density::density) shouldBe listOf(1f)
        }

        test("follows the wish of the person once, at the root") {
            val found = mutableListOf<Density>()
            val wish = AccessibilityPreferences(textScale = WISH, interfaceScale = 2f)
            runComposeUiTest {
                setContent {
                    CompositionLocalProvider(
                        LocalAccessibilityPreferences provides wish,
                        LocalDensity provides Density(density = 1f),
                    ) {
                        ThemeProvider(theme = Theme.light()) {
                            ThemeProvider(theme = Theme.dark()) {
                                found += LocalDensity.current
                                BasicText("text")
                            }
                        }
                    }
                }
                waitForIdle()
            }
            val scales = found.map { density -> density.density to density.fontScale }
            scales.distinct() shouldBe listOf(2f to WISH)
        }
    }
})
