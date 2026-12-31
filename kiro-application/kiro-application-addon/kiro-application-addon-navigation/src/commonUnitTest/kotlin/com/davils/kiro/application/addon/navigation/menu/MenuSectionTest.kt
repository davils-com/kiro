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

package com.davils.kiro.application.addon.navigation.menu

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.ViolationCodes
import com.davils.kiro.application.addon.navigation.fixture.codesOf
import com.davils.kiro.application.addon.navigation.fixture.desk
import com.davils.kiro.application.addon.navigation.fixture.kindOf
import com.davils.kiro.application.addon.navigation.fixture.treeOf
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult
import io.kotest.assertions.throwables.shouldNotThrowAny
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

private const val TOOLS: String = "view.tools"

private const val PLUGINS: String = "plugins"

private val Bar: MenuKey = menuKey("bar")

private fun outlined(nodes: List<MenuNode>): String = nodes.joinToString(separator = " ") { node ->
    when (node) {
        is MenuNode.Action -> node.name
        is MenuNode.Group -> "${node.label.literal.orEmpty()}(${outlined(node.children)})"
        is MenuNode.Separator -> "|"
        is MenuNode.Item, is MenuNode.Command -> ""
    }
}

private fun MenuBuilder.plain(id: String) {
    action(id = id, label = id) { _ -> }
}

private fun MenuBuilder.nested(depth: Int) {
    if (depth == 0) plain("leaf")
    if (depth > 0) section(id = "level$depth") { group(label = "g$depth") { nested(depth - 1) } }
}

class MenuSectionTest : FunSpec({
    coroutineTestScope = true

    context("the sections of a menu") {
        test("stand between separators and show nothing while they are empty") {
            val bar = menu(Bar) {
                section(id = "first") { plain("a") }
                section(id = "empty")
                plain("b")
                section(id = "second") { plain("c") }
                section(id = "third") { plain("d") }
                section(id = "last")
            }
            desk {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                outlined(treeOf(window, bar).nodes.value) shouldBe "a | b | c | d"
            }
        }

        test("are joined by their id at the place of the first, also from other menus and inside a group") {
            val own = menu(Bar) {
                group(label = "View", id = "view") {
                    section(id = TOOLS) { plain("a") }
                    plain("b")
                }
                section(id = PLUGINS)
                group(label = "Help", id = "help") { plain("c") }
            }
            val other = menu(Bar) {
                group(label = "View", id = "view") { section(id = TOOLS) { plain("d") } }
                section(id = PLUGINS) { group(label = "Git", id = "git") { plain("e") } }
            }
            desk {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                outlined(treeOf(window, own, other).nodes.value) shouldBe "View(a d | b) | Git(e) | Help(c)"
            }
        }

        test("are kept apart from a group with the same id") {
            val bar = menu(Bar) {
                group(label = "Tools", id = TOOLS) { plain("a") }
                section(id = TOOLS) { plain("b") }
            }
            desk {
                val window = router.open(kindOf()).shouldBeInstanceOf<WindowOpenResult.Opened>().window
                outlined(treeOf(window, bar).nodes.value) shouldBe "Tools(a) | b"
            }
        }

        test("need a valid id and do not count as a level") {
            codesOf { menu(Bar) { section(id = "No Id") { plain("a") } } } shouldBe setOf(ViolationCodes.INVALID_ID)
            shouldNotThrowAny { menu(Bar) { nested(Limits.MAX_MENU_DEPTH - 1) } }
            codesOf { menu(Bar) { nested(Limits.MAX_MENU_DEPTH) } } shouldBe setOf(ViolationCodes.MENU_TOO_DEEP)
        }
    }
})
