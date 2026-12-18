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

package com.davils.kiro.application.addon.navigation.outlet.internal

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import com.davils.kiro.application.addon.navigation.outlet.OutletStyle
import com.davils.kiro.application.addon.navigation.outlet.OutletStyles
import com.davils.kiro.application.addon.navigation.route.SheetSide
import com.davils.kiro.ui.components.primitive.overlay.Side
import com.davils.kiro.ui.core.Theme
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private val style: OutletStyle = OutletStyles.Default.resolve(Theme.light())

class TransitionsTest : FunSpec({
    context("the transition of an operation") {
        test("is still for no operation and with reduced motion") {
            val none = StackOperation.None
            val still = transitionOf(operation = none, style = style, isReduced = false, isReversed = false)
            still.targetContentEnter shouldBe EnterTransition.None
            still.initialContentExit shouldBe ExitTransition.None
            StackOperation.entries.forEach { operation ->
                val reduced = transitionOf(operation = operation, style = style, isReduced = true, isReversed = false)
                reduced.targetContentEnter shouldBe EnterTransition.None
            }
        }

        test("moves for every change of the stack, in both directions") {
            val changes = StackOperation.entries.filterNot { operation -> operation == StackOperation.None }
            changes.forEach { operation ->
                listOf(false, true).forEach { isReversed ->
                    val moved = transitionOf(
                        operation = operation,
                        style = style,
                        isReduced = false,
                        isReversed = isReversed,
                    )
                    moved.targetContentEnter shouldNotBe EnterTransition.None
                    moved.initialContentExit shouldNotBe ExitTransition.None
                }
            }
        }
    }

    context("the side of a sheet") {
        test("follows the side of its destination") {
            SheetSide.entries.map(::sideOf) shouldBe listOf(Side.Start, Side.End, Side.Top, Side.Bottom)
        }
    }
})
