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

package com.davils.kiro.gallery.accessibility.fixture

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.v2.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.page.DemoSection
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.ThemeProvider
import com.davils.kiro.ui.core.testing.accessibilityFindingsOf

private const val SIDE: Float = 2_400f

private const val SETTLE: Long = 1_000L

private const val DENSITY: Float = 2f

internal class DemoAudit(theme: Theme, private val textScale: Float = 1f) {
    private val still: Theme = theme.copy(motion = theme.motion.copy(isReduced = true))

    fun findingsOf(section: DemoSection): List<String> {
        var found = emptyList<String>()
        runSkikoComposeUiTest(size = Size(SIDE, SIDE), density = Density(DENSITY)) {
            mainClock.autoAdvance = false
            setContent {
                ThemeProvider(theme = still) {
                    val page = Modifier.fillMaxSize().background(still.colors.surface.canvas)
                    val scrolled = page.verticalScroll(rememberScrollState()).padding(40.dp)
                    CompositionLocalProvider(LocalDensity provides Density(density = DENSITY, fontScale = textScale)) {
                        Column(modifier = scrolled) { section.content() }
                    }
                }
            }
            mainClock.advanceTimeBy(SETTLE)
            val roots = onAllNodes(isRoot()).fetchSemanticsNodes()
            val page = onAllNodes(isRoot())[0]
            val pixels = page.captureToImage().toPixelMap()
            val broken = accessibilityFindingsOf(roots).map { finding -> "$finding" }
            found = broken + TextContrast(pixels).weakTextsOf(roots.first())
        }
        return found
    }
}
