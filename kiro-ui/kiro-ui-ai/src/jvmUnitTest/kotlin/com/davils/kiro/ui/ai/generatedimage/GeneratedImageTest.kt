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

package com.davils.kiro.ui.ai.generatedimage

import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import com.davils.kiro.ui.ai.artifact.ArtifactDownloadAction
import com.davils.kiro.ui.ai.fixture.TAG
import com.davils.kiro.ui.ai.fixture.Themed
import com.davils.kiro.ui.ai.fixture.meterTheme
import com.davils.kiro.ui.ai.fixture.runRecordingComposeUiTest
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val ALT: String = "A lighthouse at dusk"
private const val LOADING: String = "Generating image…"
private const val WIDE: Int = 200
private const val TALL: Int = 100
private const val RATIO: Float = 2f
private const val PICTURE: String = "Picture"

@OptIn(ExperimentalTestApi::class)
class GeneratedImageTest : FunSpec({
    val light = Theme.light()

    context("styles") {
        test("take their measures and colors from the theme") {
            val style = GeneratedImageStyles.Default.resolve(light)

            style.placeholderColor shouldBe light.colors.fill.soft
            style.border shouldBe Border(width = light.borders.thin, color = light.colors.stroke.hairline)
            style.loadingIconSize shouldBe light.sizes.lg.icon
            style.loadingGap shouldBe light.sizes.sm.gap
            style.actionsSpacing shouldBe light.spacing(steps = 2f)
            style.loadingColor shouldBe light.colors.content.subtle
            style.aspectRatio shouldBe 1f
        }

        test("say that the picture is generated in the language of the theme") {
            GeneratedImageStyles.Default.resolve(light).loadingText shouldBe LOADING
            GeneratedImageStyles.Default.resolve(meterTheme(tag = "de")).loadingText shouldBe "Bild wird erzeugt…"
        }
    }

    context("generated image") {
        test("shows the placeholder while there is no picture") {
            runComposeUiTest {
                setContent { Themed { GeneratedImage(painter = null, description = ALT) } }

                onNodeWithText(LOADING).assertExists()
                onNodeWithContentDescription(ALT).assertDoesNotExist()
            }
        }

        test("shows a picture as an image with its description and proportions") {
            runComposeUiTest {
                setContent {
                    Themed {
                        GeneratedImage(
                            painter = BitmapPainter(ImageBitmap(width = WIDE, height = TALL)),
                            description = ALT,
                            modifier = Modifier.width(400.dp).testTag(TAG),
                        )
                    }
                }

                onNodeWithText(LOADING).assertDoesNotExist()
                val image = SemanticsMatcher.expectValue(key = SemanticsProperties.Role, expectedValue = Role.Image)
                onNodeWithContentDescription(ALT).assert(image)
                onNodeWithTag(TAG).getBoundsInRoot().height shouldBe 200.dp
            }
        }

        test("fills its frame with the slot once the picture is there") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val wide = generatedImageStyle().copy(aspectRatio = RATIO)
                        GeneratedImage(
                            description = ALT,
                            isLoading = false,
                            modifier = Modifier.width(300.dp).testTag(TAG),
                            style = wide,
                        ) { Text(PICTURE) }
                    }
                }

                onNodeWithContentDescription(ALT).assertExists()
                onNodeWithTag(TAG).getBoundsInRoot().height shouldBe 150.dp
            }
        }

        test("keeps the slot back while the picture is generated") {
            runComposeUiTest {
                setContent {
                    Themed {
                        GeneratedImage(description = ALT, isLoading = true) { Text(PICTURE) }
                    }
                }

                onNodeWithText(LOADING).assertExists()
                onNodeWithText(PICTURE).assertDoesNotExist()
            }
        }

        test("hands its actions over") {
            val isDownloaded = runRecordingComposeUiTest(initial = false) { record ->
                setContent {
                    Themed {
                        GeneratedImage(
                            painter = null,
                            description = ALT,
                            modifier = Modifier.width(200.dp),
                            actions = { ArtifactDownloadAction(onClick = { record(true) }) },
                        )
                    }
                }

                onNodeWithContentDescription("Download").performClick()
            }

            isDownloaded shouldBe true
        }

        test("shows a changed loading text") {
            runComposeUiTest {
                setContent {
                    Themed {
                        GeneratedImage(
                            painter = null,
                            description = ALT,
                            style = generatedImageStyle().copy(loadingText = "Painting"),
                        )
                    }
                }

                onNodeWithText("Painting").assertExists()
            }
        }
    }
})
