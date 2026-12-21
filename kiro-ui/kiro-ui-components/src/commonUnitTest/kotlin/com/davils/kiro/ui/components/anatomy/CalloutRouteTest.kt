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

package com.davils.kiro.ui.components.anatomy

import androidx.compose.ui.geometry.Offset
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val BEND: Float = 60f

private fun shown(points: List<Offset>): String =
    points.joinToString(separator = " ") { point -> "${point.x},${point.y}" }

class CalloutRouteTest : FunSpec({
    val from = Offset(x = 10f, y = 20f)
    val to = Offset(x = 100f, y = 50f)

    test("runs in right angles through the bend") {
        val points = CalloutRoute(isElbowed = true).points(from = from, to = to, bend = BEND)

        shown(points) shouldBe "10.0,20.0 60.0,20.0 60.0,50.0 100.0,50.0"
    }

    test("runs straight when it is not elbowed or when both ends are at one height") {
        shown(CalloutRoute(isElbowed = false).points(from = from, to = to, bend = BEND)) shouldBe "10.0,20.0 100.0,50.0"
        val level = CalloutRoute(isElbowed = true).points(from = from, to = to.copy(y = from.y), bend = BEND)
        shown(level) shouldBe "10.0,20.0 100.0,20.0"
    }

    test("gives every line a bend of its own in the lane") {
        val route = CalloutRoute(isElbowed = true)
        val bends = List(size = 3) { index -> route.bendOf(index = index, count = 3, lane = 100f..140f) }

        bends.joinToString(separator = " ") shouldBe "110.0 120.0 130.0"
    }
})
