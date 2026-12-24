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

package com.davils.kiro.gallery.accessibility

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runSkikoComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.demo.demos
import com.davils.kiro.gallery.page.DemoSection
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.ThemeProvider
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val SETTLE: Long = 700L

private const val STEPS: Int = 12

private const val MISSES: Int = 2

private const val AROUND: Float = 6f

private const val VISIBLE: Int = 12

private const val SILENT: String = "an element that does not say it has the focus"

private val moving: Set<String> = setOf("Motion Playground")

private val light: Theme = Theme.light()

private val still: Theme = light.copy(motion = light.motion.copy(isReduced = true))

private fun ComposeUiTest.pixels(): PixelMap {
    val page = onAllNodes(isRoot())[0]
    return page.captureToImage().toPixelMap()
}

private fun ComposeUiTest.focused(): SemanticsNode? {
    val matcher = SemanticsMatcher.expectValue(SemanticsProperties.Focused, true)
    val nodes = onAllNodes(matcher).fetchSemanticsNodes()
    return nodes.lastOrNull()
}

private fun changesIn(area: Rect, before: PixelMap, after: PixelMap): Int {
    val rows = area.top.toInt().coerceAtLeast(0) until area.bottom.toInt().coerceAtMost(after.height)
    val columns = area.left.toInt().coerceAtLeast(0) until area.right.toInt().coerceAtMost(after.width)
    return rows.sumOf { y -> columns.count { x -> before[x, y] != after[x, y] } }
}

private fun nameOf(node: SemanticsNode): String =
    "${node.config.getOrNull(SemanticsProperties.ContentDescription) ?: node.config}"

private fun hiddenFocusOf(section: DemoSection): List<String> {
    val hidden = mutableListOf<String>()
    var isInside = false
    runSkikoComposeUiTest(size = Size(width = 1_200f, height = 1_400f)) {
        mainClock.autoAdvance = false
        setContent {
            ThemeProvider(theme = still) {
                val canvas = still.colors.surface.canvas
                val place = Modifier.onFocusChanged { state -> isInside = state.hasFocus }.fillMaxSize()
                Column(place.background(canvas).padding(20.dp)) { section.content() }
            }
        }
        mainClock.advanceTimeBy(SETTLE)
        val seen = mutableSetOf<Int>()
        var before = pixels()
        var missed = 0
        while (seen.size < STEPS && missed < MISSES) {
            onAllNodes(isRoot())[0].performKeyInput { pressKey(Key.Tab) }
            mainClock.advanceTimeBy(SETTLE)
            val found = focused()
            if (found == null && isInside) hidden += SILENT
            val node = found?.takeIf { stop -> seen.add(stop.id) }
            if (node == null) missed++
            node?.let { stop ->
                val after = pixels()
                if (changesIn(stop.boundsInRoot.inflate(AROUND), before, after) < VISIBLE) hidden += nameOf(stop)
                before = after
            }
        }
    }
    return hidden
}

class FocusVisibilityTest : FunSpec({
    val sections = demos.flatMap { demo -> demo.sections }
    sections.filter { section -> section.name !in moving }.forEach { section ->
        test("${section.name} shows where the keyboard is") { hiddenFocusOf(section) shouldBe emptyList() }
    }
})
