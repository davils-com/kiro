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

package com.davils.kiro.ui.components.prose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.runCountingComposeUiTest
import com.davils.kiro.ui.core.Theme
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val LONG: String = "Every length of a component is a step of the spacing of the theme, never a literal."
private const val HEADING: String = "heading"
private const val LINK: String = "the guide"
private const val RULE: String = "rule"
private const val TOO_DEEP: Int = 5
private const val SECOND: Int = 2

@OptIn(ExperimentalTestApi::class)
class ProseTest : FunSpec({
    val light = Theme.light()

    context("styles") {
        test("take the headings from the type scale and the distances from the spacing") {
            val style = ProseStyles.Default.resolve(light)
            val scale = light.typography.scale

            style.maxWidth shouldBe 672.dp
            style.blockGap shouldBe 16.dp
            style.headingGap shouldBe 16.dp
            style.heading1Style.fontSize shouldBe scale.xl3.fontSize
            style.heading2Style.fontSize shouldBe scale.xl2.fontSize
            style.heading3Style.fontSize shouldBe scale.xl.fontSize
            style.heading4Style.fontSize shouldBe scale.lg.fontSize
            style.heading1Style.fontFamily shouldBe light.typography.families.heading
            style.paragraphStyle.fontSize shouldBe scale.base.fontSize
            style.paragraphStyle.lineHeight shouldBe light.typography.leading.relaxed
            style.strongWeight shouldBe FontWeight.SemiBold
            style.contentColor shouldBe light.colors.content.default
            style.headingColor shouldBe light.colors.content.strong
            style.markerColor shouldBe light.colors.content.subtle
            style.codeFamily shouldBe light.typography.families.mono
            style.ruleColor shouldBe light.colors.stroke.default
        }
    }

    context("prose") {
        test("announces a heading as one and refuses a level it does not have") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Prose {
                            Heading(text = "Spacing", level = SECOND)
                            Paragraph(text = LONG)
                        }
                    }
                }

                onNodeWithText("Spacing").assert(isHeading())
                onNodeWithText(LONG).assert(!isHeading())
            }
            shouldThrow<IllegalArgumentException> {
                runComposeUiTest {
                    setContent { Themed { Prose { Heading(text = "Too deep", level = TOO_DEEP) } } }
                }
            }
        }

        test("keeps the lines short and sets more space above a heading, as a changed style says") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val changed = proseStyle().copy(maxWidth = 200.dp, blockGap = 10.dp, headingGap = 30.dp)
                        Box(modifier = Modifier.width(600.dp)) {
                            Prose(modifier = Modifier.testTag(TAG), style = changed) {
                                Heading(text = "Title")
                                Paragraph(text = LONG, modifier = Modifier.testTag(LONG))
                                Heading(text = "Next", modifier = Modifier.testTag(HEADING), level = SECOND)
                                Rule(modifier = Modifier.testTag(RULE))
                            }
                        }
                    }
                }

                onNodeWithTag(TAG).assertWidthIsEqualTo(200.dp)
                val paragraph = onNodeWithTag(LONG).getUnclippedBoundsInRoot()
                val heading = onNodeWithTag(HEADING).getUnclippedBoundsInRoot()
                val rule = onNodeWithTag(RULE).getUnclippedBoundsInRoot()
                onNodeWithText("Title").getUnclippedBoundsInRoot().top shouldBe 0.dp
                heading.top - paragraph.bottom shouldBe 40.dp
                rule.top - heading.bottom shouldBe 10.dp
                rule.width shouldBe 200.dp
            }
        }

        test("numbers the items of a numbered list and tells the size of a list") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Prose {
                            NumberedList(modifier = Modifier.testTag(TAG)) {
                                item("Install the plugin")
                                item { strong("Run") }
                            }
                            BulletList {
                                item("A bullet")
                            }
                        }
                    }
                }

                onNodeWithText("1.").assertExists()
                onNodeWithText("2.").assertExists()
                onNodeWithText("Run").assertExists()
                onNodeWithText("A bullet").assertExists()
                val list = onNodeWithTag(TAG).fetchSemanticsNode().config[SemanticsProperties.CollectionInfo]
                list.rowCount shouldBe 2
            }
        }

        test("makes a link a button of its own that the pointer and the keys activate") {
            val clicks = runCountingComposeUiTest { count ->
                setContent {
                    Themed {
                        Prose {
                            Paragraph {
                                text("Read ")
                                link(text = LINK, onClick = count)
                                text(" before you start.")
                            }
                        }
                    }
                }

                waitForIdle()
                onNodeWithText("Read the guide before you start.").assertExists()
                val link = onNodeWithContentDescription(LINK)
                link.assertHasClickAction()
                link.assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
                link.performClick()
                link.requestFocus()
                link.performKeyInput { pressKey(Key.Enter) }
            }

            clicks shouldBe 2
        }

        test("sets off a block quote with a bar in the color of a changed style and shows code and any block") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val changed = proseStyle().copy(quoteBarColor = Color.Red, quoteBarWidth = 4.dp)
                        Prose(style = changed) {
                            Quote(text = "Nothing visible is a constant.", modifier = Modifier.testTag(TAG))
                            Code(code = "theme.spacing(4f)")
                            Box(modifier = Modifier.size(20.dp).testTag(HEADING))
                        }
                    }
                }

                val quote = onNodeWithTag(TAG)
                val pixels = quote.captureToImage().toPixelMap()
                pixels[1, 1] shouldBe Color.Red
                onNodeWithText("theme.spacing(4f)").assertExists()
                onNodeWithTag(HEADING).assertExists()
            }
        }
    }
})
