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

package com.davils.kiro.ui.data.treeview

import androidx.compose.ui.state.ToggleableState
import com.davils.kiro.ui.data.TreeNode
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val TEAM: String = "team"
private const val DESIGN: String = "design"
private const val ANNA: String = "anna"
private const val BEN: String = "ben"
private const val CARLA: String = "carla"

private val design: TreeNode = TreeNode(
    id = DESIGN,
    label = "Design",
    children = listOf(TreeNode(id = ANNA, label = "Anna"), TreeNode(id = BEN, label = "Ben")),
)

private val team: TreeNode = TreeNode(
    id = TEAM,
    label = "Team",
    children = listOf(design, TreeNode(id = CARLA, label = "Carla")),
)

private val nodes: List<TreeNode> = listOf(team)

class TreeChecksTest : FunSpec({
    context("cascade") {
        val checks = TreeChecks(TreeCheckStrategy.Cascade)

        test("checks and unchecks a branch with everything below it") {
            val checked = checks.toggle(nodes = nodes, node = design, checked = emptySet())

            checked shouldBe setOf(DESIGN, ANNA, BEN)
            checks.toggle(nodes = nodes, node = design, checked = checked) shouldBe emptySet()
        }

        test("checks a branch once all its children are, and unchecks it with one of them") {
            val some = checks.toggle(nodes = nodes, node = team.children.last(), checked = setOf(DESIGN, ANNA, BEN))

            some shouldBe setOf(TEAM, DESIGN, ANNA, BEN, CARLA)
            checks.toggle(nodes = nodes, node = design.children.first(), checked = some) shouldBe setOf(BEN, CARLA)
        }

        test("says that a branch is checked, partly checked or not checked from its children") {
            checks.stateOf(node = team, checked = setOf(ANNA, BEN)) shouldBe ToggleableState.Indeterminate
            checks.stateOf(node = design, checked = setOf(ANNA, BEN)) shouldBe ToggleableState.On
            checks.stateOf(node = design, checked = setOf(DESIGN)) shouldBe ToggleableState.Off
            checks.stateOf(node = team.children.last(), checked = setOf(CARLA)) shouldBe ToggleableState.On
        }

        test("checks a partly checked branch completely") {
            val checked = checks.toggle(nodes = nodes, node = team, checked = setOf(ANNA))

            checked shouldBe setOf(TEAM, DESIGN, ANNA, BEN, CARLA)
        }
    }

    context("independent") {
        val checks = TreeChecks(TreeCheckStrategy.Independent)

        test("checks every node on its own") {
            val checked = checks.toggle(nodes = nodes, node = design, checked = setOf(ANNA))

            checked shouldBe setOf(ANNA, DESIGN)
            checks.stateOf(node = design, checked = checked) shouldBe ToggleableState.On
            checks.stateOf(node = team, checked = checked) shouldBe ToggleableState.Off
            checks.toggle(nodes = nodes, node = design, checked = checked) shouldBe setOf(ANNA)
        }
    }
})
