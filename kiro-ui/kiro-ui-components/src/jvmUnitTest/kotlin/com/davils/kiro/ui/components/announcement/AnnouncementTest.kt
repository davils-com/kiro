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

package com.davils.kiro.ui.components.announcement

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.Unknown
import com.davils.kiro.ui.components.fixture.announcing
import com.davils.kiro.ui.components.fixture.runCountingComposeUiTest
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.Urgency
import com.davils.kiro.ui.core.state.StateValue
import com.davils.kiro.ui.icons.lucide.ChevronRight
import com.davils.kiro.ui.icons.lucide.Lucide
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

private const val TITLE: String = "Kiro 1.0 is out"
private const val TAG_TEXT: String = "New"
private const val ICON: String = "icon"
private const val LINK: String = "link"
private const val TAG_X: Int = 12
private const val TITLE_END: Int = 6
private const val MIDDLE: Int = 17

@OptIn(ExperimentalTestApi::class)
class AnnouncementTest : FunSpec({
    val light = Theme.light()
    val styles = AnnouncementStyles.Default

    context("styles") {
        test("take their sizes from the control sizes and their colors from the roles") {
            val style = styles.resolve(light, AnnouncementVariant.Default)

            style.height shouldBe light.sizes.md.height
            style.padding shouldBe light.sizes.md.padding
            style.tagHeight shouldBe light.sizes.xs.height
            style.tagInset shouldBe 4.dp
            style.borderWidth shouldBe light.borders.thin
            style.colors.container.default shouldBe light.colors.fill.soft
            style.colors.container.hovered shouldBe light.colors.fill.hover
            style.colors.container.pressed shouldBe light.colors.fill.pressed
            style.colors.content.default shouldBe light.colors.content.strong
            style.tagColor shouldBe light.colors.accent.solid
            style.tagContentColor shouldBe light.colors.accent.onSolid
            style.icon shouldBe Lucide.ChevronRight
            style.iconColor shouldBe light.colors.content.subtle
        }

        test("draw the outline variant with a border and no fill") {
            val style = styles.resolve(light, AnnouncementVariant.Outline)

            style.colors.container.default shouldBe Color.Transparent
            style.colors.border.default shouldBe light.colors.stroke.default
            style.colors.container.hovered shouldBe light.colors.fill.hover
        }

        test("refuse a variant without a default") {
            shouldThrow<IllegalArgumentException> { styles.resolve(light, Unknown) }
        }
    }

    context("announcement") {
        test("shows its tag and its title and is no control without a click") {
            runComposeUiTest {
                setContent {
                    Themed { Announcement(title = TITLE, modifier = Modifier.testTag(TAG), tag = TAG_TEXT) }
                }

                onNodeWithText(TAG_TEXT).assertExists()
                onNodeWithText(TITLE).assertExists()
                val node = onNodeWithTag(TAG)
                node.assertHasNoClickAction()
                node.assertHeightIsEqualTo(light.sizes.md.height)
            }
        }

        test("is one button named by its tag and its title when it can be clicked") {
            val clicks = runCountingComposeUiTest { count ->
                setContent {
                    Themed {
                        Announcement(title = TITLE, modifier = Modifier.testTag(TAG), tag = TAG_TEXT, onClick = count)
                    }
                }

                val node = onNodeWithTag(TAG)
                node.assertHasClickAction()
                node.assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
                val texts = node.fetchSemanticsNode().config[SemanticsProperties.Text]
                texts.joinToString(separator = " ") { text -> text.text } shouldBe "$TAG_TEXT $TITLE"
                node.performClick()
                node.requestFocus()
                node.performKeyInput { pressKey(Key.Enter) }
            }

            clicks shouldBe 2
        }

        test("says its texts when it appears, unless it is told not to") {
            announcing(content = { Announcement(title = TITLE, tag = TAG_TEXT) }) { announcer ->
                announcer.announcements shouldContain ("$TAG_TEXT $TITLE" to Urgency.Polite)
            }
            announcing(content = { Announcement(title = TITLE, isAnnounced = false) }) { announcer ->
                announcer.announcements.shouldBeEmpty()
            }
        }

        test("draws a changed style: the colors of the pill and of the tag") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val base = announcementStyle(AnnouncementVariant.Default)
                        val changed = base.copy(
                            colors = base.colors.copy(container = StateValue(default = Color.Red)),
                            tagColor = Color.Blue,
                        )
                        Announcement(title = "", modifier = Modifier.testTag(TAG), tag = "", style = changed)
                    }
                }

                val node = onNodeWithTag(TAG)
                val pixels = node.captureToImage().toPixelMap()
                pixels[TAG_X, MIDDLE] shouldBe Color.Blue
                pixels[pixels.width - TITLE_END, MIDDLE] shouldBe Color.Red
            }
        }

        test("shows the icon of the style only when it can be clicked") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Column {
                            Announcement(title = TITLE, modifier = Modifier.testTag(TAG))
                            Announcement(title = TITLE, modifier = Modifier.testTag(LINK), onClick = {})
                        }
                    }
                }

                val plain = onNodeWithTag(TAG).getUnclippedBoundsInRoot()
                val link = onNodeWithTag(LINK).getUnclippedBoundsInRoot()
                link.width - plain.width shouldBe 22.dp
            }
        }

        test("takes another icon") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Announcement(title = TITLE, icon = { Box(modifier = Modifier.size(12.dp).testTag(ICON)) })
                    }
                }

                onNodeWithTag(ICON).assertExists()
            }
        }
    }
})
