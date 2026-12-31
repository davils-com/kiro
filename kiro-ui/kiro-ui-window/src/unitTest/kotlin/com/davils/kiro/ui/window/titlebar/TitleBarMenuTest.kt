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

package com.davils.kiro.ui.window.titlebar

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.menubar.DesktopPlatform
import com.davils.kiro.ui.window.fixture.RecordingActions
import com.davils.kiro.ui.window.fixture.Themed
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val MENU: String = "menu"
private const val START: String = "start"
private const val TITLE: String = "title"
private const val END: String = "end"

private val barHeight: Dp = 16.dp
private val barWidth: Dp = 600.dp
private val sideWidth: Dp = 100.dp
private val titleMinWidth: Dp = 80.dp
private val gap: Dp = 4.dp
private val menuGap: Dp = 12.dp

private fun TitleBarScope.fill(hasTitle: Boolean) {
    val wide = Modifier.fillMaxWidth().height(barHeight)
    menu { Box(wide.testTag(MENU)) }
    start { Box(Modifier.width(sideWidth).height(barHeight).testTag(START)) }
    if (hasTitle) center { Box(wide.testTag(TITLE)) }
    end { Box(Modifier.width(sideWidth).height(barHeight).testTag(END)) }
}

@OptIn(ExperimentalTestApi::class)
private fun boundsOf(hasTitle: Boolean, direction: LayoutDirection = LayoutDirection.Ltr): Map<String, DpRect> {
    val bounds = mutableMapOf<String, DpRect>()
    runComposeUiTest {
        setContent {
            Themed {
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    TitleBarLayout(
                        slots = TitleBarScopeImpl().apply { fill(hasTitle) }.slots,
                        actions = RecordingActions(),
                        style = titleBarStyle(DesktopPlatform.Linux).copy(
                            titleMinWidth = titleMinWidth,
                            gap = gap,
                            menuGap = menuGap,
                        ),
                        modifier = Modifier.width(barWidth),
                    )
                }
            }
        }
        listOfNotNull(MENU, START, TITLE.takeIf { hasTitle }, END).forEach { tag ->
            bounds[tag] = onNodeWithTag(tag).getBoundsInRoot()
        }
    }
    return bounds
}

private val DpRect.width: Dp get() = right - left

class TitleBarMenuTest : FunSpec({
    context("the menu slot of a title bar") {
        test("lies before the start slot and gets what the others leave") {
            val bounds = boundsOf(hasTitle = false)
            bounds.getValue(MENU).right + menuGap shouldBe bounds.getValue(START).left
            bounds.getValue(START).right + gap shouldBe bounds.getValue(END).left
            bounds.getValue(START).width shouldBe sideWidth
            bounds.getValue(END).width shouldBe sideWidth
        }

        test("leaves the title the room its style names") {
            val bounds = boundsOf(hasTitle = true)
            bounds.getValue(TITLE).width shouldBe titleMinWidth
            bounds.getValue(TITLE).left shouldBe bounds.getValue(START).right + gap
            bounds.getValue(TITLE).right shouldBe bounds.getValue(END).left - gap
        }

        test("follows the direction of the language") {
            val bounds = boundsOf(hasTitle = true, direction = LayoutDirection.Rtl)
            bounds.getValue(START).right + menuGap shouldBe bounds.getValue(MENU).left
            bounds.getValue(END).right + gap shouldBe bounds.getValue(TITLE).left
            bounds.getValue(TITLE).right + gap shouldBe bounds.getValue(START).left
        }
    }
})
