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

package com.davils.kiro.ui.effects.fixture

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.effects.reveal.Reveal
import com.davils.kiro.ui.effects.reveal.RevealOrigin

internal const val REVEAL_SIDE: Int = 200

private val colors: List<Color> = listOf(Color.Red, Color.Blue, Color.Green)

@OptIn(ExperimentalTestApi::class)
internal class RevealSubject(private val test: ComposeUiTest) {
    var step: Int by mutableStateOf(0)

    fun colorAt(place: Int): Color = test.onNodeWithTag(TAG).colorAt(x = place, y = place)

    fun show(theme: Theme = animated, origin: RevealOrigin = RevealOrigin.LastPress) {
        test.mainClock.autoAdvance = false
        test.setContent {
            Themed(theme = theme) {
                Reveal(key = step, modifier = Modifier.testTag(TAG).size(REVEAL_SIDE.dp), origin = origin) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(alpha = 1f)
                            .background(colors[step])
                            .clickable(interactionSource = null, indication = null) { step++ },
                    )
                }
            }
        }
        test.mainClock.advanceTimeByFrame()
    }
}
