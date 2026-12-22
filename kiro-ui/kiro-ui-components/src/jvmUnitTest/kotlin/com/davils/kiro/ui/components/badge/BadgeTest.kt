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

package com.davils.kiro.ui.components.badge

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.Unknown
import com.davils.kiro.ui.components.fixture.findings
import com.davils.kiro.ui.components.fixture.pixelsOf
import com.davils.kiro.ui.components.fixture.runCountingComposeUiTest
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.icons.lucide.Check
import com.davils.kiro.ui.icons.lucide.Lucide
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val INSIDE: Int = 3
private const val LABEL: String = "New"

@OptIn(ExperimentalTestApi::class)
class BadgeTest : FunSpec({
    val light = Theme.light()
    val dark = Theme.dark()

    fun style(variant: BadgeVariant, theme: Theme = light): BadgeStyle =
        BadgeStyles.Default.resolve(theme = theme, variant = variant)

    context("styles") {
        test("take their sizes, radius and text from the theme") {
            val badge = style(BadgeVariant.Default)

            badge.height shouldBe light.spacing(steps = 5f)
            badge.horizontalPadding shouldBe light.spacing(steps = 2f)
            badge.iconEdgePadding shouldBe light.spacing(steps = 1.5f)
            badge.shape shouldBe RoundedCornerShape(light.radii.xl4)
            badge.textStyle.fontSize shouldBe light.typography.scale.xs.fontSize
            badge.iconSize shouldBe light.sizes.xs.icon
        }

        test("follow the colors of each variant") {
            style(BadgeVariant.Default).colors.container.default shouldBe light.colors.accent.solid
            style(BadgeVariant.Secondary).colors.container.default shouldBe light.colors.fill.soft
            style(BadgeVariant.Destructive).colors.container.default shouldBe
                light.colors.status.critical.content
                    .copy(alpha = 0.1f)
            style(BadgeVariant.Destructive, dark).colors.container.default shouldBe
                dark.colors.status.critical.content
                    .copy(alpha = 0.2f)
            style(BadgeVariant.Outline).colors.border.default shouldBe light.colors.stroke.default
            style(BadgeVariant.Ghost).colors.container.default shouldBe Color.Transparent
            style(BadgeVariant.Ghost, dark).colors.container.hovered shouldBe dark.colors.fill.soft
                .copy(alpha = 0.5f)
            style(BadgeVariant.Link).isUnderlinedOnHover shouldBe true
        }

        test("need a style of their own for custom variants") {
            shouldThrow<IllegalArgumentException> { style(Unknown) }
        }
    }

    context("badge") {
        test("is as high as its style and no button without onClick") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Badge(modifier = Modifier.testTag(TAG)) {
                            Icon(icon = Lucide.Check, placement = IconPlacement.Leading)
                            Text(LABEL)
                        }
                    }
                }

                val node = onNodeWithTag(TAG).assertHeightIsEqualTo(light.spacing(steps = 5f))
                node.fetchSemanticsNode().config.contains(SemanticsProperties.Role) shouldBe false
            }
        }

        test("is a large enough target with onClick while its container keeps its height") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Badge(modifier = Modifier.testTag(TAG), onClick = {}) { Text("1") }
                    }
                }

                onNodeWithTag(TAG).assertHeightIsEqualTo(24.dp)
                findings() shouldBe emptyList()
                val pixels = pixelsOf(TAG)
                val middle = pixels.width / 2
                pixels[middle, 1] shouldNotBe light.colors.accent.solid
                pixels[middle, INSIDE] shouldBe light.colors.accent.solid
            }
        }

        test("acts like a link with onClick and reacts to hover") {
            val clicks = runCountingComposeUiTest { count ->
                setContent {
                    Themed {
                        Badge(
                            modifier = Modifier.testTag(TAG),
                            variant = BadgeVariant.Link,
                            onClick = { count() },
                        ) {
                            Text(LABEL)
                        }
                    }
                }

                val node = onNodeWithTag(TAG)
                node.performMouseInput { moveTo(center) }
                node.performClick()
            }

            clicks shouldBe 1
        }
    }
})
