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

package com.davils.kiro.ui.data

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

private const val SRC: String = "src"
private const val MAIN: String = "main"
private const val APP: String = "app"
private const val README: String = "readme"
private const val DOCS: String = "docs"
private const val GUIDE: String = "guide"
private const val LOCKED: String = "locked"

private val nodes: List<TreeNode> = listOf(
    TreeNode(
        id = SRC,
        label = SRC,
        children = listOf(
            TreeNode(id = MAIN, label = "Main.kt"),
            TreeNode(id = APP, label = "App.kt"),
            TreeNode(id = LOCKED, label = "Secrets.kt", isDisabled = true),
        ),
    ),
    TreeNode(id = DOCS, label = "docs", children = listOf(TreeNode(id = GUIDE, label = "Guide.md"))),
    TreeNode(id = README, label = "README.md"),
)

private fun TreeCommand?.target(): String? = this?.id

class TreeRowsTest : FunSpec({
    context("rows") {
        test("lists the open branches with their children and depth") {
            val rows = TreeRows(nodes = nodes, expanded = setOf(SRC)).rows

            rows.joinToString(separator = " ") { row -> "${row.id}:${row.depth}" } shouldBe
                "src:0 main:1 app:1 locked:1 docs:0 readme:0"
            val app = rows[2]
            rows[1].parent shouldBe SRC
            app.position shouldBe 2
            app.count shouldBe nodes.first().children.size
            rows.first().isExpanded shouldBe true
            rows.last().isExpanded shouldBe false
        }

        test("leave the children of a closed branch out, also when its children are open") {
            val rows = TreeRows(nodes = nodes, expanded = setOf(GUIDE)).rows

            rows.joinToString(separator = " ") { row -> row.id } shouldBe "src docs readme"
        }

        test("say that an open branch without children is loading") {
            val lazy = listOf(TreeNode(id = SRC, label = SRC, isBranch = true))

            TreeRows(nodes = lazy, expanded = setOf(SRC)).rows.single().isLoading shouldBe true
            TreeRows(nodes = lazy, expanded = emptySet()).rows.single().isLoading shouldBe false
            TreeRows(nodes = nodes, expanded = setOf(SRC)).rows.first().isLoading shouldBe false
        }
    }

    context("keys") {
        val rows = TreeRows(nodes = nodes, expanded = setOf(SRC))

        test("move up and down past disabled rows, and to the first and the last row") {
            rows.command(key = TreeKey.Next, id = SRC).target() shouldBe MAIN
            rows.command(key = TreeKey.Next, id = APP).target() shouldBe DOCS
            rows.command(key = TreeKey.Previous, id = DOCS).target() shouldBe APP
            rows.command(key = TreeKey.Previous, id = SRC).shouldBeNull()
            rows.command(key = TreeKey.Next, id = README).shouldBeNull()
            rows.command(key = TreeKey.First, id = DOCS).target() shouldBe SRC
            rows.command(key = TreeKey.Last, id = SRC).target() shouldBe README
            rows.command(key = TreeKey.Next, id = SRC).shouldBeInstanceOf<TreeCommand.Focus>()
        }

        test("open a closed branch, enter an open one and do nothing on a leaf") {
            rows.command(key = TreeKey.Open, id = DOCS).shouldBeInstanceOf<TreeCommand.Expand>().id shouldBe DOCS
            rows.command(key = TreeKey.Open, id = SRC).shouldBeInstanceOf<TreeCommand.Focus>().id shouldBe MAIN
            rows.command(key = TreeKey.Open, id = README).shouldBeNull()
        }

        test("close an open branch and move from a child or a closed branch to the parent") {
            rows.command(key = TreeKey.Close, id = SRC).shouldBeInstanceOf<TreeCommand.Collapse>().id shouldBe SRC
            rows.command(key = TreeKey.Close, id = APP).shouldBeInstanceOf<TreeCommand.Focus>().id shouldBe SRC
            rows.command(key = TreeKey.Close, id = DOCS).shouldBeNull()
        }

        test("hand the other keys to the tree") {
            rows.command(key = TreeKey.Activate, id = MAIN).shouldBeInstanceOf<TreeCommand.Activate>().id shouldBe MAIN
            rows.command(key = TreeKey.Toggle, id = MAIN).shouldBeInstanceOf<TreeCommand.Toggle>()
            rows.command(key = TreeKey.Rename, id = MAIN).shouldBeInstanceOf<TreeCommand.Rename>()
            rows.command(key = TreeKey.All, id = MAIN).shouldBeInstanceOf<TreeCommand.All>()
            rows.command(key = TreeKey.Next, id = "missing").shouldBeNull()
        }

        test("an open branch whose children are all disabled is not entered") {
            val locked = listOf(TreeNode(id = MAIN, label = MAIN, isDisabled = true))
            val closed = listOf(TreeNode(id = SRC, label = SRC, children = locked))

            val guarded = TreeRows(nodes = closed, expanded = setOf(SRC))
            guarded.command(key = TreeKey.Open, id = SRC).shouldBeNull()
        }
    }

    context("typeahead") {
        val rows = TreeRows(nodes = nodes, expanded = setOf(SRC))

        test("moves to the next row whose label starts with the letter, around the end") {
            rows.typeahead(id = SRC, char = 'a') shouldBe APP
            rows.typeahead(id = APP, char = 'r') shouldBe README
            rows.typeahead(id = README, char = 'S') shouldBe SRC
            rows.typeahead(id = null, char = 'm') shouldBe MAIN
            rows.typeahead(id = SRC, char = 'z').shouldBeNull()
            rows.typeahead(id = SRC, char = 's') shouldBe SRC
        }
    }

    context("tab stop") {
        val rows = TreeRows(nodes = nodes, expanded = setOf(SRC))

        test("is the focused row, else the first chosen one, else the first row") {
            rows.tabStop(focused = APP, selected = setOf(README)) shouldBe APP
            rows.tabStop(focused = GUIDE, selected = setOf(README)) shouldBe README
            rows.tabStop(focused = LOCKED, selected = setOf(LOCKED)) shouldBe SRC
            rows.tabStop(focused = null, selected = emptySet()) shouldBe SRC
            val empty = TreeRows(nodes = emptyList(), expanded = emptySet())
            empty.tabStop(focused = null, selected = emptySet()).shouldBeNull()
            rows.contains(GUIDE) shouldBe false
            rows.contains(MAIN) shouldBe true
        }
    }

    context("state") {
        test("opens and closes a branch and describes itself by counts") {
            val state = TreeState(selected = setOf(MAIN))

            state.toggle(SRC)
            state.expanded shouldBe setOf(SRC)
            state.toggle(SRC)
            state.expanded shouldBe emptySet()
            state.checked = setOf(MAIN, APP)
            state.toString() shouldBe "TreeState(expanded=0, selected=1, checked=2)"
        }
    }
})
