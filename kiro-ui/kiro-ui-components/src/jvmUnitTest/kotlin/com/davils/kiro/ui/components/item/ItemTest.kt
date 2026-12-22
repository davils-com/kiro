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

package com.davils.kiro.ui.components.item

import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.Unknown
import com.davils.kiro.ui.components.fixture.findings
import com.davils.kiro.ui.components.fixture.runCountingComposeUiTest
import com.davils.kiro.ui.components.spinner.Spinner
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.User
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.comparables.shouldBeGreaterThan
import io.kotest.matchers.comparables.shouldBeLessThan
import io.kotest.matchers.shouldBe

private const val GAP: Float = 2.5f
private const val WIDTH: Int = 420
private const val TITLE: String = "Two-factor authentication"
private const val ACTIONS: String = "actions"

@OptIn(ExperimentalTestApi::class)
class ItemTest : FunSpec({
    val light = Theme.light()

    fun style(variant: ItemVariant = ItemVariant.Default, size: ItemSize = ItemSize.Default) =
        ItemStyles.Default.resolve(theme = light, variant = variant, size = size)

    context("styles") {
        test("take the large radius and three and two and a half steps of the spacing by default") {
            val default = style()

            default.shape shouldBe RoundedCornerShape(light.radii.lg)
            default.horizontalPadding shouldBe light.spacing(steps = 3f)
            default.verticalPadding shouldBe light.spacing(GAP)
            default.gap shouldBe light.spacing(GAP)
            default.imageSize shouldBe light.spacing(steps = 10f)
            default.iconSize shouldBe light.sizes.md.icon
            default.mediaGap shouldBe light.spacing(2f)
            default.actionsGap shouldBe light.spacing(2f)
            default.borderWidth shouldBe light.borders.thin
        }

        test("shrink for the small sizes") {
            style(size = ItemSize.Sm).imageSize shouldBe light.spacing(steps = 8f)
            style(size = ItemSize.Sm).gap shouldBe light.spacing(GAP)
            style(size = ItemSize.Xs).imageSize shouldBe light.spacing(steps = 6f)
            style(size = ItemSize.Xs).gap shouldBe light.spacing(2f)
            style(size = ItemSize.Xs).horizontalPadding shouldBe light.spacing(GAP)
            style(size = ItemSize.Xs).descriptionStyle.fontSize shouldBe light.typography.scale.xs.fontSize
            style(size = ItemSize.Xs).contentGap shouldBe 0.dp
        }

        test("draw outline and muted variants") {
            style(variant = ItemVariant.Outline).colors.border.default shouldBe light.colors.stroke.default
            style(
                variant = ItemVariant.Muted,
            ).colors.container.default shouldBe light.colors.fill.soft
                .copy(alpha = 0.5f)
            style().colors.container.default shouldBe Color.Transparent
            style().colors.container.hovered shouldBe light.colors.fill.soft
        }

        test("need a style of their own for custom variants and sizes") {
            shouldThrow<IllegalArgumentException> { style(variant = Unknown) }
            shouldThrow<IllegalArgumentException> { style(size = Unknown) }
        }
    }

    context("item") {
        test("lays out media, content and actions between header and footer") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Item(
                            variant = ItemVariant.Outline,
                            header = { Text("Header") },
                            footer = { Text("Footer") },
                        ) {
                            ItemMedia(
                                variant = ItemMediaVariant.Icon,
                            ) { Icon(icon = Lucide.User, contentDescription = null) }
                            ItemMedia(variant = ItemMediaVariant.Image) { Text("image") }
                            ItemMedia { Text("plain") }
                            ItemContent {
                                ItemTitle(text = "Nils")
                                ItemDescription(text = "Maintainer")
                            }
                            ItemActions { Text("Edit") }
                        }
                    }
                }

                onNodeWithText("Header").assertExists()
                onNodeWithText("Footer").assertExists()
                onNodeWithText("Maintainer").assertExists()
            }
        }

        test("acts like a link with onClick and reacts to hover") {
            val clicks = runCountingComposeUiTest { count ->
                setContent {
                    Themed {
                        Item(modifier = Modifier.testTag(TAG), onClick = { count() }) {
                            ItemContent { ItemTitle(text = "Open") }
                        }
                    }
                }

                val node = onNodeWithTag(TAG)
                node.performMouseInput { moveTo(center) }
                node.performClick()
            }

            clicks shouldBe 1
        }

        test("keeps its actions beside its content, padded as the style says") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Item(modifier = Modifier.width(WIDTH.dp).testTag(TAG)) {
                            ItemContent { ItemTitle(text = TITLE) }
                            ItemActions(modifier = Modifier.testTag(ACTIONS)) {
                                Button(onClick = {}) { Text("Enable") }
                            }
                        }
                    }
                }

                val item = onNodeWithTag(TAG).getUnclippedBoundsInRoot()
                val title = onNodeWithText(TITLE).getUnclippedBoundsInRoot()
                val actions = onNodeWithTag(ACTIONS).getUnclippedBoundsInRoot()
                title.left - item.left shouldBe 12.dp
                item.right - actions.right shouldBe 12.dp
                actions.left shouldBeGreaterThan title.left
                actions.top shouldBeLessThan title.bottom
                item.bottom - item.top shouldBe 52.dp
            }
        }

        test("keeps its title whole beside a spinner when the text of its actions is long and enlarged") {
            runComposeUiTest {
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalDensity provides Density(density = 1f, fontScale = 2f)) {
                            Item(modifier = Modifier.width(WIDTH.dp), variant = ItemVariant.Muted) {
                                ItemMedia { Spinner() }
                                ItemContent { ItemTitle(text = TITLE) }
                                ItemActions { Text("This takes a few seconds and a bit more") }
                            }
                        }
                    }
                }

                findings() shouldBe emptyList()
            }
        }

        test("moves its actions below its content when the texts are enlarged, so that no title is cut") {
            runComposeUiTest {
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalDensity provides Density(density = 1f, fontScale = 2f)) {
                            Item(modifier = Modifier.width(WIDTH.dp), variant = ItemVariant.Outline) {
                                ItemContent {
                                    ItemTitle(text = TITLE)
                                    ItemDescription(text = "Verify via email or phone number.")
                                }
                                ItemActions(modifier = Modifier.testTag(ACTIONS)) {
                                    Button(onClick = {}) { Text("Enable") }
                                    Button(onClick = {}, variant = ButtonVariant.Outline) { Text("Learn more") }
                                }
                            }
                        }
                    }
                }

                val title = onNodeWithText(TITLE).getUnclippedBoundsInRoot()
                val actions = onNodeWithTag(ACTIONS).getUnclippedBoundsInRoot()
                findings() shouldBe emptyList()
                actions.top shouldBeGreaterThan title.bottom
                actions.left shouldBe title.left
            }
        }
    }
})
