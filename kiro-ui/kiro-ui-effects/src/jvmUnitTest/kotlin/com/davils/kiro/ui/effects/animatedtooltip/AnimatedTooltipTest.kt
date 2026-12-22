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

package com.davils.kiro.ui.effects.animatedtooltip

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.motion.springOf
import com.davils.kiro.ui.effects.fixture.TAG
import com.davils.kiro.ui.effects.fixture.Themed
import com.davils.kiro.ui.effects.fixture.countOf
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val FIRST: String = "Mara Lindqvist, Design"
private const val SECOND: String = "Jonas Weber, Engineering"
private const val EDGE: Float = 1f

private val tokens: Theme = Theme.light()

private val people: List<TooltipPerson> = listOf(
    TooltipPerson(name = "Mara Lindqvist", description = "Design"),
    TooltipPerson(name = "Jonas Weber", description = "Engineering"),
)

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.showPeople(isSquare: Boolean = false) {
    setContent {
        Themed {
            val looks = animatedTooltipStyle().copy(tagColor = Color.Red)
            Box(modifier = Modifier.size(300.dp).testTag(TAG).padding(top = 100.dp, start = 100.dp)) {
                if (isSquare) {
                    AnimatedTooltip(people = people, style = looks) {
                        Box(modifier = Modifier.size(40.dp).background(Color.Blue))
                    }
                }
                if (!isSquare) AnimatedTooltip(people = people, style = looks)
            }
        }
    }
}

@OptIn(ExperimentalTestApi::class)
private fun SemanticsNodeInteraction.hoverAt(x: Float) {
    performMouseInput { moveTo(Offset(x = x, y = center.y)) }
}

@OptIn(ExperimentalTestApi::class)
class AnimatedTooltipTest : FunSpec({
    test("the default style takes the colors of the tooltip and the motion of morphing and overlays") {
        val style = defaultAnimatedTooltipStyle(tokens)
        style.tagColor shouldBe tokens.colors.content.strong
        style.tagContentColor shouldBe tokens.colors.surface.canvas
        style.initialScale shouldBe tokens.motion.morph.initialScale
        style.rise shouldBe tokens.motion.overlay.slideDistance
        style.entrance shouldBe tokens.motion.springOf(tokens.motion.morph.spring)
        defaultAnimatedTooltipStyle(tokens) shouldBe style
    }

    test("names every avatar with its person and shows no tag at rest") {
        runComposeUiTest {
            showPeople()
            onNodeWithContentDescription(FIRST).assertContentDescriptionEquals(FIRST)
            onNodeWithContentDescription(SECOND).assertContentDescriptionEquals(SECOND)
            onNodeWithTag(TAG).countOf(Color.Red) shouldBe 0
        }
    }

    test("shows the tag of the avatar under the pointer and hides it when the pointer leaves") {
        runComposeUiTest {
            showPeople()
            onNodeWithContentDescription(SECOND).hoverAt(x = 20f)
            waitForIdle()
            onNodeWithTag(TAG).countOf(Color.Red) shouldBeGreaterThan 0
            onAllNodesWithText("Jonas Weber").fetchSemanticsNodes().size shouldBe 0
            onNodeWithContentDescription(SECOND).performMouseInput { exit() }
            waitForIdle()
            onNodeWithTag(TAG).countOf(Color.Red) shouldBe 0
        }
    }

    test("leans the tag towards the pointer") {
        runComposeUiTest {
            showPeople()
            val avatar = onNodeWithContentDescription(FIRST)
            avatar.hoverAt(x = EDGE)
            waitForIdle()
            val leftImage = onNodeWithTag(TAG).captureToImage()
            val left = leftImage.toPixelMap()
            val width = avatar.fetchSemanticsNode().size.width
            avatar.hoverAt(x = width - EDGE)
            waitForIdle()
            val rightImage = onNodeWithTag(TAG).captureToImage()
            val right = rightImage.toPixelMap()
            val changed = (0 until left.width).count { x -> left[x, left.height / 4] != right[x, left.height / 4] }
            changed shouldNotBe 0
        }
    }

    test("shows the tag of the avatar with the focus") {
        runComposeUiTest {
            showPeople()
            onNodeWithContentDescription(FIRST).requestFocus()
            waitForIdle()
            onNodeWithTag(TAG).countOf(Color.Red) shouldBeGreaterThan 0
        }
    }

    test("takes avatars of its own") {
        runComposeUiTest {
            showPeople(isSquare = true)
            onNodeWithTag(TAG).countOf(Color.Blue) shouldBeGreaterThan 0
        }
    }
})
