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

package com.davils.kiro.application.addon.navigation.state

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.window.WindowGeometry
import com.davils.kiro.application.addon.navigation.window.WindowMode
import com.davils.kore.core.outcome.Outcome
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.types.shouldBeInstanceOf

private const val NEWLINE: String = "\n"

private const val SERVER: String = "link /servers/3"

private const val SERVERS_TEXT: String = "servers"

private fun textOf(vararg lines: String): String = lines.joinToString(separator = NEWLINE)

private const val HEADER: String = "kiro-navigation 3"

private const val FIRST_HEADER: String = "kiro-navigation 1"

private const val SECOND_HEADER: String = "kiro-navigation 2"

private const val PLACE: String = "place settings floating 200 140 900 640"

private const val GEOMETRY: String = "geometry maximized -120 40 1280 860"

private const val FOCUS: String = "focus 0"

private const val FOCUS_SECOND: String = "focus 1"

private const val MAIN: String = "window main"

private const val ROOT: String = "link /"

private fun refusalOf(vararg lines: String): SnapshotRefusal? = refusalIn(lines.toList())

private fun refusalIn(lines: List<String>): SnapshotRefusal? =
    (NavigationSnapshot.parse(lines.joinToString(separator = NEWLINE)) as? Outcome.Failure)?.failure

class SnapshotFormatTest : FunSpec({
    context("the text of a snapshot") {
        test("is read as it was written") {
            val text = listOf(HEADER, FOCUS_SECOND, MAIN, ROOT, SERVER, "window editors", ROOT)
                .joinToString(separator = NEWLINE)
            val snapshot = NavigationSnapshot
                .parse(text)
                .shouldBeInstanceOf<Outcome.Success<NavigationSnapshot>>()
                .value
            snapshot.focus shouldBe 1
            snapshot.windows.map { window -> window.kind } shouldBe listOf("main", "editors")
            snapshot.windows
                .first()
                .links
                .map { link -> link.text } shouldBe listOf("/", "/servers/3")
            snapshot.text shouldBe text
            snapshot.toString() shouldBe "NavigationSnapshot(windows=2, links=3)"
            snapshot.windows.first().toString() shouldBe "WindowSnapshot(main, links=2, geometry=none)"
            snapshot.toString() shouldNotContain SERVERS_TEXT
            val empty = NavigationSnapshot.parse(textOf(HEADER, FOCUS))
            empty.shouldBeInstanceOf<Outcome.Success<NavigationSnapshot>>().value.windows shouldBe emptyList()
        }

        test("keeps the geometry of a window") {
            val text = textOf(HEADER, FOCUS, MAIN, GEOMETRY, ROOT, "window editors", "geometry floating 0 0 1 1", ROOT)
            val snapshot = NavigationSnapshot
                .parse(text)
                .shouldBeInstanceOf<Outcome.Success<NavigationSnapshot>>()
                .value
            snapshot.windows.map { window -> window.geometry } shouldBe listOf(
                WindowGeometry(x = -120, y = 40, width = 1280, height = 860, mode = WindowMode.Maximized),
                WindowGeometry(x = 0, y = 0, width = 1, height = 1),
            )
            snapshot.text shouldBe text
            snapshot.windows.first().toString() shouldBe
                "WindowSnapshot(main, links=1, geometry=WindowGeometry(x=-120, y=40, width=1280, height=860, " +
                "mode=Maximized))"
            val extent = Limits.MAX_WINDOW_EXTENT
            val farthest = "geometry fullscreen -$extent $extent $extent $extent"
            val far = NavigationSnapshot
                .parse(textOf(HEADER, FOCUS, MAIN, farthest, ROOT))
                .shouldBeInstanceOf<Outcome.Success<NavigationSnapshot>>()
                .value
            far.windows.single().geometry shouldBe
                WindowGeometry(x = -extent, y = extent, width = extent, height = extent, mode = WindowMode.Fullscreen)
        }

        test("reads the first version and writes the current one") {
            val snapshot = NavigationSnapshot
                .parse(textOf(FIRST_HEADER, FOCUS, MAIN, ROOT, SERVER))
                .shouldBeInstanceOf<Outcome.Success<NavigationSnapshot>>()
                .value
            snapshot.windows.single().geometry shouldBe null
            snapshot.windows.single().toString() shouldBe "WindowSnapshot(main, links=2, geometry=none)"
            snapshot.text shouldBe textOf(HEADER, FOCUS, MAIN, ROOT, SERVER)
            HEADER shouldBe "kiro-navigation ${NavigationSnapshot.VERSION}"
            refusalOf(FIRST_HEADER, FOCUS, MAIN, GEOMETRY, ROOT) shouldBe SnapshotRefusal.Malformed
        }

        test("keeps the places of kinds, also of those without a window") {
            val text = textOf(HEADER, FOCUS, PLACE, "place main maximized 0 0 10 20", MAIN, ROOT)
            val snapshot = NavigationSnapshot
                .parse(text)
                .shouldBeInstanceOf<Outcome.Success<NavigationSnapshot>>()
                .value
            snapshot.places shouldBe mapOf(
                "settings" to WindowGeometry(x = 200, y = 140, width = 900, height = 640),
                "main" to WindowGeometry(x = 0, y = 0, width = 10, height = 20, mode = WindowMode.Maximized),
            )
            snapshot.text shouldBe text
            val second = NavigationSnapshot.parse(textOf(SECOND_HEADER, FOCUS, MAIN, GEOMETRY, ROOT))
            second.shouldBeInstanceOf<Outcome.Success<NavigationSnapshot>>().value.places shouldBe emptyMap()
        }

        test("refuses a place that breaks the format") {
            refusalOf(SECOND_HEADER, FOCUS, PLACE, MAIN, ROOT) shouldBe SnapshotRefusal.Malformed
            refusalOf(HEADER, FOCUS, PLACE, PLACE) shouldBe SnapshotRefusal.Malformed
            refusalOf(HEADER, FOCUS, MAIN, ROOT, PLACE) shouldBe SnapshotRefusal.Malformed
            refusalOf(HEADER, FOCUS, "place Main floating 1 2 3 4") shouldBe SnapshotRefusal.InvalidKind
            refusalOf(HEADER, FOCUS, "place main") shouldBe SnapshotRefusal.InvalidGeometry
            refusalOf(HEADER, FOCUS, "place main floating 1 2 3") shouldBe SnapshotRefusal.InvalidGeometry
            val places = List(Limits.MAX_PLACES + 1) { index -> "place kind$index floating 1 2 3 4" }
            refusalIn(listOf(HEADER, FOCUS) + places) shouldBe SnapshotRefusal.TooManyPlaces
        }

        test("refuses a geometry that breaks the format") {
            val extent = Limits.MAX_WINDOW_EXTENT
            val broken = listOf(
                "geometry floating 1 2 3",
                "geometry floating 1 2 3 4 5",
                "geometry minimized 1 2 3 4",
                "geometry Floating 1 2 3 4",
                "geometry floating 01 2 3 4",
                "geometry floating +1 2 3 4",
                "geometry floating -0 2 3 4",
                "geometry floating 1 2 0 4",
                "geometry floating 1 2 3 -4",
                "geometry floating ${extent + 1} 2 3 4",
                "geometry floating 1 -${extent + 1} 3 4",
                "geometry floating 1 2 ${extent + 1} 4",
                "geometry floating 1 2 3 99999999999",
                "geometry floating 1  2 3 4",
                "geometry floating 1 2 3 4 ",
                "geometry ",
            )
            broken.forEach { line ->
                refusalOf(HEADER, FOCUS, MAIN, line, ROOT) shouldBe SnapshotRefusal.InvalidGeometry
            }
            refusalOf(HEADER, FOCUS, MAIN, ROOT, GEOMETRY) shouldBe SnapshotRefusal.Malformed
            refusalOf(HEADER, FOCUS, MAIN, GEOMETRY, GEOMETRY, ROOT) shouldBe SnapshotRefusal.Malformed
            refusalOf(HEADER, FOCUS, MAIN, GEOMETRY) shouldBe SnapshotRefusal.Malformed
            refusalOf(HEADER, FOCUS, GEOMETRY, MAIN, ROOT) shouldBe SnapshotRefusal.Malformed
        }

        test("is refused when it breaks the format") {
            refusalOf(HEADER, FOCUS, MAIN, "link /é") shouldBe SnapshotRefusal.Malformed
            refusalOf(HEADER, FOCUS, MAIN, ROOT, "") shouldBe SnapshotRefusal.Malformed
            refusalOf(HEADER, FOCUS, ROOT) shouldBe SnapshotRefusal.Malformed
            refusalOf(HEADER, FOCUS, MAIN) shouldBe SnapshotRefusal.Malformed
            refusalOf(HEADER, FOCUS, MAIN, "page /") shouldBe SnapshotRefusal.Malformed
            refusalOf(HEADER, MAIN, ROOT) shouldBe SnapshotRefusal.Malformed
            refusalOf(HEADER, "focus x", MAIN, ROOT) shouldBe SnapshotRefusal.Malformed
            refusalOf(HEADER, "focus 100", MAIN, ROOT) shouldBe SnapshotRefusal.Malformed
            refusalOf(HEADER) shouldBe SnapshotRefusal.Malformed
            refusalOf("") shouldBe SnapshotRefusal.Malformed
            refusalOf("kiro-navigation", FOCUS) shouldBe SnapshotRefusal.Malformed
            refusalOf("kiro-navigation 4", FOCUS) shouldBe SnapshotRefusal.UnsupportedVersion
            refusalOf("kiro-navigation 0", FOCUS) shouldBe SnapshotRefusal.UnsupportedVersion
            refusalOf("kiro-navigation 02", FOCUS) shouldBe SnapshotRefusal.UnsupportedVersion
            refusalOf(HEADER, FOCUS, "window Main", ROOT) shouldBe SnapshotRefusal.InvalidKind
            refusalOf(HEADER, FOCUS, MAIN, "link /a%2a") shouldBe SnapshotRefusal.InvalidLink
            refusalOf(HEADER, FOCUS, MAIN, "link servers") shouldBe SnapshotRefusal.InvalidLink
            refusalOf(HEADER, FOCUS, MAIN, "link /a/../b") shouldBe SnapshotRefusal.InvalidLink
            refusalOf(HEADER, FOCUS_SECOND, MAIN, ROOT) shouldBe SnapshotRefusal.InvalidFocus
            refusalOf(HEADER, FOCUS_SECOND) shouldBe SnapshotRefusal.InvalidFocus
        }

        test("is refused by its length alone, before any line of it is read") {
            val garbled = "\u0000\n".repeat(Limits.MAX_SNAPSHOT_BYTES)
            (NavigationSnapshot.parse(garbled) as Outcome.Failure).failure shouldBe SnapshotRefusal.TooLarge
        }

        test("is bounded") {
            val tooLarge = textOf(HEADER, FOCUS, "x".repeat(Limits.MAX_SNAPSHOT_BYTES))
            (NavigationSnapshot.parse(tooLarge) as Outcome.Failure).failure shouldBe SnapshotRefusal.TooLarge
            val pairs = List(Limits.MAX_WINDOWS + 1) { listOf(MAIN, ROOT) }
            refusalIn(listOf(HEADER, FOCUS) + pairs.flatten()) shouldBe SnapshotRefusal.TooManyWindows
            val links = List(Limits.MAX_STACK_DEPTH + 1) { ROOT }
            refusalIn(listOf(HEADER, FOCUS, MAIN) + links) shouldBe SnapshotRefusal.TooManyLinks
        }

        test("never throws on garbage") {
            val garbage = listOf(
                NEWLINE.repeat(3),
                HEADER + NEWLINE,
                Char(0).toString(),
                textOf(HEADER, FOCUS, "window ", ROOT),
            )
            garbage.forEach { text ->
                NavigationSnapshot
                    .parse(text)
                    .shouldBeInstanceOf<Outcome.Failure<SnapshotRefusal>>()
            }
        }
    }
})
