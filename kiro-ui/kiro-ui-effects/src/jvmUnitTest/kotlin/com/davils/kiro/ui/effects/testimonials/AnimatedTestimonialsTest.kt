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

package com.davils.kiro.ui.effects.testimonials

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.LocalAnnouncer
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.testing.AnnouncerMock
import com.davils.kiro.ui.effects.EffectPlayback
import com.davils.kiro.ui.effects.fixture.TAG
import com.davils.kiro.ui.effects.fixture.Themed
import com.davils.kiro.ui.effects.fixture.animated
import com.davils.kiro.ui.effects.fixture.countOf
import com.davils.kiro.ui.effects.fixture.reducedMotion
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlin.time.Duration.Companion.milliseconds

private const val FIRST: String = "Ada Lovelace"
private const val SECOND: String = "Grace Hopper"
private const val INTERVAL: Long = 1_000L
private const val WORD: Long = 100L
private const val WORDS: Int = 8
private const val PREVIOUS: String = "Previous testimonial"
private const val PICTURE_STEPS: Float = 48f
private const val INTERVAL_DURATIONS: Int = 15

private val tokens: Theme = Theme.light()

private val testimonials: List<Testimonial> = listOf(
    Testimonial(quote = "The reports finally load in a second.", name = FIRST, role = "Head of finance"),
    Testimonial(quote = "Our team ships twice as often.", name = SECOND, role = "Engineering lead"),
)

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.showTestimonials(
    theme: Theme = animated,
    playback: EffectPlayback = EffectPlayback(),
    announcer: AnnouncerMock = AnnouncerMock(),
    isSquare: Boolean = false,
    style: (AnimatedTestimonialsStyle) -> AnimatedTestimonialsStyle = { current -> current },
) {
    mainClock.autoAdvance = false
    setContent {
        Themed(theme = theme) {
            CompositionLocalProvider(LocalAnnouncer provides announcer) {
                val looks = style(animatedTestimonialsStyle().copy(interval = INTERVAL.milliseconds))
                val modifier = Modifier.testTag(TAG)
                if (isSquare) {
                    AnimatedTestimonials(
                        testimonials = testimonials,
                        modifier = modifier,
                        playback = playback,
                        style = looks,
                    ) { Box(modifier = Modifier.fillMaxSize().background(Color.Red)) }
                }
                if (!isSquare) {
                    AnimatedTestimonials(
                        testimonials = testimonials,
                        modifier = modifier,
                        playback = playback,
                        style = looks,
                    )
                }
            }
        }
    }
    mainClock.advanceTimeBy(WORD)
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.isShown(name: String): Boolean {
    val nodes = onAllNodesWithText(name).fetchSemanticsNodes()
    return nodes.isNotEmpty()
}

@OptIn(ExperimentalTestApi::class)
class AnimatedTestimonialsTest : FunSpec({
    test("the default style takes its sizes, its colors, its motion and its texts from the theme") {
        val style = defaultTestimonialsStyle(tokens)
        style.pictureSize shouldBe tokens.spacing(steps = PICTURE_STEPS)
        style.nameColor shouldBe tokens.colors.content.strong
        style.roleColor shouldBe tokens.colors.content.subtle
        style.wordStep shouldBe tokens.motion.stagger.step
        style.interval shouldBe tokens.motion.durations.long * INTERVAL_DURATIONS
        style.label shouldBe "Testimonials"
        style.previousLabel shouldBe PREVIOUS
        style.position(1, 2) shouldBe "Testimonial 1 of 2"
        defaultTestimonialsStyle(tokens) shouldBe style
    }

    test("shows the next testimonial after its interval and starts over after the last") {
        runComposeUiTest {
            showTestimonials()
            isShown(FIRST) shouldBe true
            mainClock.advanceTimeBy(INTERVAL + WORD)
            isShown(SECOND) shouldBe true
            mainClock.advanceTimeBy(INTERVAL + WORD)
            isShown(FIRST) shouldBe true
        }
    }

    test("rests while the pointer is over it, the motion is reduced or the playback is paused") {
        runComposeUiTest {
            showTestimonials()
            onNodeWithTag(TAG).performMouseInput { moveTo(center) }
            mainClock.advanceTimeBy(INTERVAL * 2)
            isShown(FIRST) shouldBe true
        }
        runComposeUiTest {
            showTestimonials(theme = reducedMotion)
            mainClock.advanceTimeBy(INTERVAL * 2)
            isShown(FIRST) shouldBe true
        }
        runComposeUiTest {
            showTestimonials(playback = EffectPlayback(isPlaying = false))
            mainClock.advanceTimeBy(INTERVAL * 2)
            isShown(FIRST) shouldBe true
        }
    }

    test("changes by its buttons and says where it is") {
        runComposeUiTest {
            val announcer = AnnouncerMock()
            showTestimonials(theme = reducedMotion, announcer = announcer)
            onNodeWithContentDescription("Next testimonial").performClick()
            mainClock.advanceTimeBy(WORD)
            isShown(SECOND) shouldBe true
            onNodeWithContentDescription(PREVIOUS).performClick()
            onNodeWithContentDescription(PREVIOUS).performClick()
            mainClock.advanceTimeBy(WORD)
            isShown(SECOND) shouldBe true
            announcer.announcements.map { said -> said.first }.first() shouldBe "Testimonial 2 of 2"
        }
    }

    test("lets the words of the quote appear one after another while a screen reader finds them all") {
        runComposeUiTest {
            showTestimonials(style = { current -> current.copy(wordStep = WORD.milliseconds, quoteColor = Color.Red) })
            onNodeWithText(testimonials.first().quote).assertIsDisplayed()
            val early = onNodeWithTag(TAG).countOf(Color.Red)
            mainClock.advanceTimeBy(WORD * WORDS)
            val late = onNodeWithTag(TAG).countOf(Color.Red)
            late shouldBeGreaterThan early
            early shouldNotBe 0
        }
    }

    test("takes pictures of its own and names its region") {
        runComposeUiTest {
            showTestimonials(isSquare = true)
            onNodeWithTag(TAG).countOf(Color.Red) shouldBeGreaterThan 0
            onNodeWithContentDescription("Testimonials").assertIsDisplayed()
        }
    }
})
