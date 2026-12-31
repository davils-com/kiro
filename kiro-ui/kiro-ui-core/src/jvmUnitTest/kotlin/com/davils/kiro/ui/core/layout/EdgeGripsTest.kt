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

package com.davils.kiro.ui.core.layout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly

private val shown: Rect = Rect(left = 10f, top = 20f, right = 40f, bottom = 50f)

private fun EdgeGrips.seenFrom(area: LayoutCoordinates?): List<Rect> = area?.let(::within).orEmpty()

@OptIn(ExperimentalTestApi::class)
class EdgeGripsTest : FunSpec({
    test("know the visible part of a grip from the corner of the area for as long as it is there") {
        val grips = EdgeGrips()
        var area by mutableStateOf<LayoutCoordinates?>(null)
        var isThere by mutableStateOf(true)

        runComposeUiTest {
            setContent {
                CompositionLocalProvider(LocalEdgeGrips provides grips) {
                    Box(Modifier.padding(5.dp).size(width = 40.dp, height = 80.dp).clipToBounds()) {
                        Box(Modifier.onGloballyPositioned { place -> area = place }.size(80.dp)) {
                            if (isThere) Box(Modifier.offset(x = 10.dp, y = 20.dp).size(30.dp).edgeGrip())
                        }
                    }
                }
            }
            waitForIdle()
            grips.seenFrom(area) shouldContainExactly listOf(shown)
            isThere = false
            waitForIdle()
            grips.seenFrom(area).shouldBeEmpty()
        }
    }

    test("follow a grip into another window") {
        val first = EdgeGrips()
        val second = EdgeGrips()
        var area by mutableStateOf<LayoutCoordinates?>(null)
        var current by mutableStateOf(first)

        runComposeUiTest {
            setContent {
                CompositionLocalProvider(LocalEdgeGrips provides current) {
                    Box(Modifier.onGloballyPositioned { place -> area = place }.size(80.dp)) {
                        Box(Modifier.offset(x = 10.dp, y = 20.dp).size(30.dp).edgeGrip())
                    }
                }
            }
            waitForIdle()
            current = second
            waitForIdle()
            first.seenFrom(area).shouldBeEmpty()
            second.seenFrom(area) shouldContainExactly listOf(shown)
        }
    }

    test("leave out what lies in a layer above the area") {
        val grips = EdgeGrips()
        var area by mutableStateOf<LayoutCoordinates?>(null)

        runComposeUiTest {
            setContent {
                CompositionLocalProvider(LocalEdgeGrips provides grips) {
                    Box(Modifier.onGloballyPositioned { place -> area = place }.size(80.dp))
                    Popup { Box(Modifier.size(30.dp).edgeGrip()) }
                }
            }
            waitForIdle()
            grips.seenFrom(area).shouldBeEmpty()
        }
    }
})
