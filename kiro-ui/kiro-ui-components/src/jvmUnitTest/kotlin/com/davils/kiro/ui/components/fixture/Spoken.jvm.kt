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

package com.davils.kiro.ui.components.fixture

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.LocalAnnouncer
import com.davils.kiro.ui.core.testing.AccessibilityFinding
import com.davils.kiro.ui.core.testing.AnnouncerMock
import com.davils.kiro.ui.core.testing.accessibilityFindingsOf

internal val SemanticsNode.spoken: String?
    get() = config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString(separator = " ")

internal fun ComposeUiTest.findings(): List<AccessibilityFinding> {
    waitForIdle()
    return accessibilityFindingsOf(onAllNodes(isRoot()).fetchSemanticsNodes())
}

internal fun announcing(
    theme: Theme = reducedMotion,
    textScale: Float = 1f,
    content: @Composable () -> Unit,
    steps: ComposeUiTest.(AnnouncerMock) -> Unit,
) {
    val announcer = AnnouncerMock()
    runComposeUiTest {
        setContent {
            Themed(theme) {
                CompositionLocalProvider(
                    LocalAnnouncer provides announcer,
                    LocalDensity provides Density(density = 1f, fontScale = textScale),
                    content = content,
                )
            }
        }
        waitForIdle()
        steps(announcer)
    }
}
