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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.testing.AnnouncerMock
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val TAG: String = "region"

private const val SMALL: Float = 0.5f

class AnnouncementsTest : FunSpec({
    context("an element that is announced") {
        test("is said when it appears and when its text changes, and is a live region") {
            val announcer = AnnouncerMock()
            var text by mutableStateOf("3 results")
            var urgency by mutableStateOf(Urgency.Polite)
            runComposeUiTest {
                setContent {
                    CompositionLocalProvider(LocalAnnouncer provides announcer) {
                        Box(Modifier.size(10.dp).testTag(TAG).announced(text = text, urgency = urgency))
                    }
                }
                waitForIdle()
                val polite = onNodeWithTag(TAG).fetchSemanticsNode()
                polite.config[SemanticsProperties.LiveRegion] shouldBe LiveRegionMode.Polite
                urgency = Urgency.Assertive
                waitForIdle()
                announcer.announcements shouldBe listOf("3 results" to Urgency.Polite)
                text = "No results"
                waitForIdle()
                val assertive = onNodeWithTag(TAG).fetchSemanticsNode()
                assertive.config[SemanticsProperties.LiveRegion] shouldBe LiveRegionMode.Assertive
            }
            announcer.announcements.last() shouldBe ("No results" to Urgency.Assertive)
        }
    }

    context("a size that grows with the texts") {
        test("grows with large texts and stays with small ones") {
            val sizes = mutableListOf<Dp>()
            runComposeUiTest {
                setContent {
                    listOf(SMALL, 1f, 2f).forEach { scale ->
                        CompositionLocalProvider(LocalDensity provides Density(density = 1f, fontScale = scale)) {
                            sizes += 24.dp.scaledWithText()
                        }
                    }
                }
                waitForIdle()
            }
            sizes shouldBe listOf(24.dp, 24.dp, 48.dp)
        }
    }
})
