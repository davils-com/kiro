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

package com.davils.kiro.ui.map

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performCustomAccessibilityActionWithLabel
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pinch
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.map.fixture.TAG
import com.davils.kiro.ui.map.fixture.Themed
import com.davils.kiro.ui.map.fixture.animated
import com.davils.kiro.ui.map.fixture.countOf
import com.davils.kiro.ui.map.fixture.reducedMotion
import com.davils.kiro.ui.map.fixture.runCountingComposeUiTest
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.doubles.shouldBeGreaterThan
import io.kotest.matchers.doubles.shouldBeLessThan
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldBe

private const val WIDTH: Int = 400
private const val HEIGHT: Int = 300
private const val TILE: Int = 100
private const val LEVEL: Int = 3
private const val ZOOM: Double = 2.0
private const val DRAG: Float = 100f
private const val SETTLE: Long = 1_000L
private const val TOLERANCE: Double = 1e-6
private const val FAR: Double = 1e22
private const val TILE_STEPS: Float = 64f
private const val HARBOUR: String = "Harbour"
private const val PIER: String = "Pier 4, open until six"
private const val ZOOM_IN: String = "Zoom in"
private const val ZOOM_OUT: String = "Zoom out"
private const val LOCATE: String = "Show my location"
private const val CREDIT: String = "Tiles by the city"

private val tokens: Theme = Theme.light()

private val middle: GeoPoint = GeoPoint(latitude = 0.0, longitude = 0.0)

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.showMap(
    state: MapState = MapState(center = middle, zoom = ZOOM),
    theme: Theme = reducedMotion,
    tiles: MapTileSource = MapTileSource.None,
    onLocate: (() -> Unit)? = null,
    content: @Composable MapScope.() -> Unit = {},
) {
    mainClock.autoAdvance = false
    setContent {
        Themed(theme = theme) {
            Map(
                state = state,
                modifier = Modifier.testTag(TAG).size(width = WIDTH.dp, height = HEIGHT.dp),
                tiles = tiles,
                style = mapStyle().copy(tileSize = TILE.dp, gridColor = Color.Green, gridWidth = 2.dp),
                onLocate = onLocate,
                attribution = { Text(CREDIT) },
                content = content,
            )
        }
    }
    mainClock.advanceTimeBy(SETTLE)
}

@OptIn(ExperimentalTestApi::class)
class MapTest : FunSpec({
    test("the default style takes its tiles, its colors and its texts from the theme") {
        val style = defaultMapStyle(tokens)
        style.tileSize shouldBe tokens.spacing(steps = TILE_STEPS)
        style.background shouldBe tokens.colors.surface.sunken
        style.gridColor shouldBe tokens.colors.stroke.default
        style.markerColor shouldBe tokens.colors.accent.solid
        style.markerTarget shouldBe tokens.sizes.md.height
        style.label shouldBe "Map"
        style.zoomState(LEVEL) shouldBe "Zoom level $LEVEL"
        defaultMapStyle(tokens) shouldBe style
    }

    test("shows a grid without tiles and the tiles of its source at the whole zoom level") {
        runComposeUiTest {
            showMap()
            onNodeWithTag(TAG).countOf(Color.Green) shouldBeGreaterThan 0
        }
        runComposeUiTest {
            val levels = mutableSetOf<Int>()
            showMap(tiles = { _, _, zoom -> ColorPainter(Color.Blue).also { levels += zoom } })
            onNodeWithTag(TAG).countOf(Color.Blue) shouldBeGreaterThan 0
            onNodeWithTag(TAG).countOf(Color.Green) shouldBe 0
            levels shouldBe setOf(2)
        }
    }

    test("moves with a drag and zooms with the wheel and a pinch") {
        runComposeUiTest {
            val state = MapState(center = middle, zoom = ZOOM)
            showMap(state = state)
            onNodeWithTag(TAG).performTouchInput { swipe(start = center, end = center + Offset(x = DRAG, y = 0f)) }
            mainClock.advanceTimeBy(SETTLE)
            state.center.longitude shouldBeLessThan 0.0
            onNodeWithTag(TAG).performMouseInput { scroll(delta = -1f) }
            mainClock.advanceTimeBy(SETTLE)
            state.zoom shouldBeGreaterThan ZOOM
            val wheeled = state.zoom
            onNodeWithTag(TAG).performTouchInput {
                pinch(
                    start0 = center - Offset(x = DRAG / 4, y = 0f),
                    end0 = center - Offset(x = DRAG, y = 0f),
                    start1 = center + Offset(x = DRAG / 4, y = 0f),
                    end1 = center + Offset(x = DRAG, y = 0f),
                )
            }
            mainClock.advanceTimeBy(SETTLE)
            state.zoom shouldBeGreaterThan wheeled
        }
    }

    test("moves with the arrow keys and zooms with plus and minus") {
        runComposeUiTest {
            val state = MapState(center = middle, zoom = ZOOM)
            showMap(state = state)
            val map = onNodeWithTag(TAG)
            map.requestFocus()
            listOf(Key.CtrlLeft, Key.AltLeft, Key.MetaLeft).forEach { held ->
                map.performKeyInput { withKeyDown(held) { pressKey(Key.DirectionLeft) } }
            }
            state.center.longitude shouldBe (0.0 plusOrMinus TOLERANCE)
            map.performKeyInput { pressKey(Key.DirectionLeft) }
            state.center.longitude shouldBeLessThan 0.0
            map.performKeyInput { pressKey(Key.DirectionRight) }
            state.center.longitude shouldBe (0.0 plusOrMinus TOLERANCE)
            map.performKeyInput { pressKey(Key.DirectionUp) }
            state.center.latitude shouldBeGreaterThan 0.0
            map.performKeyInput { pressKey(Key.DirectionDown) }
            map.performKeyInput { pressKey(Key.Equals) }
            mainClock.advanceTimeBy(SETTLE)
            state.zoom shouldBe ZOOM + 1
            map.performKeyInput { pressKey(Key.Minus) }
            mainClock.advanceTimeBy(SETTLE)
            state.zoom shouldBe ZOOM
            map.performKeyInput { pressKey(Key.A) }
            state.zoom shouldBe ZOOM
        }
    }

    test("zooms by its buttons over the motion of its style and locates by its own") {
        val located = runCountingComposeUiTest { count ->
            val state = MapState(center = middle, zoom = ZOOM)
            showMap(state = state, theme = animated, onLocate = count)
            onNodeWithContentDescription(ZOOM_IN).performClick()
            mainClock.advanceTimeBy(SETTLE / 10)
            state.zoom shouldBeLessThan ZOOM + 1
            mainClock.advanceTimeBy(SETTLE)
            state.zoom shouldBe ZOOM + 1
            onNodeWithContentDescription(ZOOM_OUT).performClick()
            mainClock.advanceTimeBy(SETTLE)
            state.zoom shouldBe ZOOM
            onNodeWithContentDescription(LOCATE).performClick()
        }
        located shouldBe 1
        runComposeUiTest {
            showMap()
            onAllNodesWithContentDescription(LOCATE).fetchSemanticsNodes().size shouldBe 0
        }
    }

    test("is named with its zoom level, zooms by the actions of a screen reader and credits its tiles") {
        runComposeUiTest {
            val state = MapState(center = middle, zoom = ZOOM)
            showMap(state = state)
            val map = onNodeWithTag(TAG)
            map.assertContentDescriptionEquals("Map")
            map.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Zoom level 2"))
            map.performCustomAccessibilityActionWithLabel(ZOOM_IN)
            mainClock.advanceTimeBy(SETTLE)
            state.zoom shouldBe ZOOM + 1
            map.performCustomAccessibilityActionWithLabel(ZOOM_OUT)
            mainClock.advanceTimeBy(SETTLE)
            state.zoom shouldBe ZOOM
            onNodeWithText(CREDIT).assertIsDisplayed()
        }
    }

    test("stands a marker with its tip on its place and opens its popup by a click until Escape") {
        runComposeUiTest {
            showMap { Marker(point = middle, contentDescription = HARBOUR, popup = { Text(PIER) }) }
            val marker = onNodeWithContentDescription(HARBOUR)
            val bounds = marker.getBoundsInRoot()
            (bounds.left + bounds.right) / 2 shouldBe (WIDTH / 2).dp
            bounds.bottom shouldBe (HEIGHT / 2).dp
            onAllNodesWithText(PIER).fetchSemanticsNodes().size shouldBe 0
            marker.performClick()
            mainClock.advanceTimeBy(SETTLE)
            onNodeWithText(PIER).assertIsDisplayed()
            marker.requestFocus()
            marker.performKeyInput { pressKey(Key.Escape) }
            mainClock.advanceTimeBy(SETTLE)
            onAllNodesWithText(PIER).fetchSemanticsNodes().size shouldBe 0
        }
    }

    test("closes a popup by Escape from an element in it and gives the marker the focus back") {
        runComposeUiTest {
            showMap {
                Marker(
                    point = middle,
                    contentDescription = HARBOUR,
                    popup = { Box(modifier = Modifier.testTag(PIER).size(8.dp).focusable()) },
                )
            }
            val marker = onNodeWithContentDescription(HARBOUR)
            marker.performClick()
            mainClock.advanceTimeBy(SETTLE)
            onNodeWithTag(PIER).requestFocus()
            onNodeWithTag(PIER).performKeyInput { pressKey(Key.Escape) }
            mainClock.advanceTimeBy(SETTLE)
            onNodeWithTag(PIER).assertDoesNotExist()
            marker.assertIsFocused()
        }
    }

    test("calls back from a marker with an action and leaves a marker without one still") {
        val clicked = runCountingComposeUiTest { count ->
            showMap {
                Marker(point = middle, contentDescription = HARBOUR, onClick = count)
                Marker(point = GeoPoint(latitude = 1.0, longitude = 1.0), contentDescription = PIER) {
                    Box(modifier = Modifier.size(TILE.dp / 4))
                }
            }
            onNodeWithContentDescription(HARBOUR).performClick()
            onNodeWithContentDescription(PIER).assert(SemanticsMatcher.keyNotDefined(SemanticsActions.OnClick))
        }
        clicked shouldBe 1
    }

    test("remembers its state, and a marker or a route outside a map keeps the default style") {
        runComposeUiTest {
            setContent {
                Themed {
                    val state = rememberMapState(center = middle, zoom = ZOOM)
                    Map(state = state, modifier = Modifier.testTag(TAG).size(width = WIDTH.dp, height = HEIGHT.dp))
                    MapScopeImpl.Marker(point = middle, contentDescription = HARBOUR)
                    MapScopeImpl.Route(points = listOf(middle))
                }
            }
            onNodeWithTag(TAG).assertContentDescriptionEquals("Map")
            onNodeWithContentDescription(HARBOUR).assertIsDisplayed()
        }
    }

    listOf(Double.NaN, Double.POSITIVE_INFINITY, FAR).forEach { odd ->
        test("draws a route past a place at a longitude or a latitude of $odd") {
            runComposeUiTest {
                val west = GeoPoint(latitude = 0.0, longitude = -DRAG.toDouble() / 2)
                val east = GeoPoint(latitude = 0.0, longitude = DRAG.toDouble() / 2)
                showMap {
                    Route(points = listOf(west, middle.copy(longitude = odd), east), color = Color.Red)
                    Route(points = listOf(west, middle.copy(latitude = odd), east), color = Color.Blue)
                }

                onNodeWithTag(TAG).countOf(Color.Blue) shouldBeGreaterThan 0
            }
        }

        test("stands its markers beside one at a longitude or a latitude of $odd") {
            runComposeUiTest {
                showMap {
                    Marker(point = middle.copy(longitude = odd), contentDescription = PIER)
                    Marker(point = middle.copy(latitude = odd), contentDescription = PIER)
                    Marker(point = middle, contentDescription = HARBOUR)
                }

                val bounds = onNodeWithContentDescription(HARBOUR).getBoundsInRoot()
                (bounds.left + bounds.right) / 2 shouldBe (WIDTH / 2).dp
                bounds.bottom shouldBe (HEIGHT / 2).dp
            }
        }
    }

    test("draws a route in its color or in that of the style") {
        runComposeUiTest {
            val west = GeoPoint(latitude = 0.0, longitude = -DRAG.toDouble() / 2)
            val east = GeoPoint(latitude = 0.0, longitude = DRAG.toDouble() / 2)
            showMap {
                Route(points = listOf(west, east), color = Color.Red)
                Route(points = listOf(GeoPoint(latitude = 1.0, longitude = 0.0)))
            }
            onNodeWithTag(TAG).countOf(Color.Red) shouldBeGreaterThan 0
        }
    }
})
