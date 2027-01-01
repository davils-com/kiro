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

package com.davils.kiro.application.addon.shortcut.keymap

import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.fixture.Editor
import com.davils.kiro.application.addon.shortcut.fixture.actionOf
import com.davils.kiro.application.addon.shortcut.fixture.keys
import com.davils.kiro.application.addon.shortcut.key.KeyPlatform
import com.davils.kiro.application.addon.shortcut.keymap
import com.davils.kiro.application.addon.shortcut.keymap.internal.VolatileStore
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

private const val MENU_OPEN: String = "menu.open"

private const val SAVE_KEYS: String = "Primary+S"

private const val STOP_KEYS: String = "F12"

private const val OPEN_KEYS: String = "Primary+O"

private const val ADDED: Int = 50

private const val FREE: String = "F2"

private const val SEARCH_KEYS: String = "Primary+F"

private val save: ShortcutAction = actionOf("save", SAVE_KEYS)

private val search: ShortcutAction = actionOf("search", SEARCH_KEYS)

private val stop: ShortcutAction = actionOf("stop", STOP_KEYS) { isProtected = true }

private val Keymap.kinds: List<FindingKind> get() = findings.value.map { finding -> finding.kind }

private fun shown(dispatcher: CoroutineDispatcher = Dispatchers.Default): Keymap =
    keymap(scope = CoroutineScope(dispatcher), platform = KeyPlatform.Desktop) { actions(save, search, stop) }

private suspend fun Keymap.registerMany(dispatcher: CoroutineDispatcher = Dispatchers.Default) {
    val registrations = withContext(dispatcher) {
        val added = (1..ADDED).map { index -> async { register(listOf(actionOf("added-$index"))) } }
        added.awaitAll()
    }
    registrations.forEach { registration -> registration.close() }
}

class KeymapTest : FunSpec({
    context("changing a binding") {
        test("applies and can be taken back") {
            val map = shown()
            map.rebind(save, listOf(keys(FREE))) shouldBe RebindResult.Applied
            map.bindingsOf(save) shouldBe listOf(keys(FREE))
            map.sourceOf(save) shouldBe BindingSource.Changed
            map.revision.value shouldBe 1L
            map.reset(save) shouldBe RebindResult.Applied
            map.bindingsOf(save) shouldBe listOf(keys(SAVE_KEYS))
            map.sourceOf(save) shouldBe BindingSource.Default
        }

        test("tells a conflict before it happens and changes nothing") {
            val map = shown()
            val found = map.check(save, listOf(keys(SEARCH_KEYS))).single()
            found.kind shouldBe FindingKind.Overridden
            found.action shouldBe search.id
            found.rival shouldBe save.id
            val refused = map.rebind(save, listOf(keys(SEARCH_KEYS)))
            refused.shouldBeInstanceOf<RebindResult.Refused>()
            refused.findings shouldBe listOf(found)
            map.bindingsOf(save) shouldBe listOf(keys(SAVE_KEYS))
            map.findings.value.shouldBeEmpty()
        }

        test("takes the keys of another action only when it is forced") {
            val map = shown()
            map.rebind(save, listOf(keys(SEARCH_KEYS)), isForced = true) shouldBe RebindResult.Applied
            map.bindingsOf(save) shouldBe listOf(keys(SEARCH_KEYS))
            map.bindingsOf(search).shouldBeEmpty()
            map.kinds.single() shouldBe FindingKind.Overridden
        }

        test("never takes a protected action off the keyboard, not even by force") {
            val map = shown()
            map.rebind(stop, emptyList()).shouldBeInstanceOf<RebindResult.Refused>()
            map.rebind(stop, emptyList(), isForced = true) shouldBe RebindResult.Applied
            map.bindingsOf(stop) shouldBe listOf(keys(STOP_KEYS))
            map.rebind(save, listOf(keys(STOP_KEYS)), isForced = true) shouldBe RebindResult.Applied
            map.bindingsOf(stop) shouldBe listOf(keys(STOP_KEYS))
        }

        test("does not give the keys of a protected action to one of a context") {
            val map = shown()
            val local = actionOf("editor.save", FREE, context = Editor)
            map.register(listOf(local))
            map.check(local, listOf(keys(STOP_KEYS))).single().kind shouldBe FindingKind.Overridden
            map.rebind(local, listOf(keys(STOP_KEYS))).shouldBeInstanceOf<RebindResult.Refused>()
            map.bindingsOf(local) shouldBe listOf(keys(FREE))
        }

        test("does not give the keys of a protected action to another one, not even by force") {
            val map = shown()
            val pump = actionOf("pump", FREE) { isProtected = true }
            map.register(listOf(pump))
            val refused = map.rebind(pump, listOf(keys(STOP_KEYS)), isForced = true)
            refused.shouldBeInstanceOf<RebindResult.Refused>()
            map.bindingsOf(pump) shouldBe listOf(keys(FREE))
            map.bindingsOf(stop) shouldBe listOf(keys(STOP_KEYS))
            map.sourceOf(pump) shouldBe BindingSource.Default
            map.rebind(pump, listOf(keys(SEARCH_KEYS)), isForced = true) shouldBe RebindResult.Applied
            map.bindingsOf(pump) shouldBe listOf(keys(SEARCH_KEYS))
        }

        test("is told when the store fails or refuses") {
            val failing = object : ShortcutStore {
                override val overrides: StateFlow<ShortcutOverrides> = MutableStateFlow(ShortcutOverrides())

                override suspend fun change(action: String, bindings: List<String>?): Boolean = error("broken")
            }
            val map = shown()
            map.impl.keepIn { failing }
            map.rebind(save, listOf(keys(FREE))) shouldBe RebindResult.NotStored
            map.bindingsOf(save) shouldBe listOf(keys(SAVE_KEYS))
        }

        test("counts in the store that is there now, whichever a late round refreshes for") {
            val former = VolatileStore()
            val present = VolatileStore()
            val kept = MutableStateFlow<ShortcutStore>(former)
            val map = shown()
            map.impl.keepIn(kept::value)
            present.change(action = save.id, bindings = listOf(FREE)) shouldBe true
            kept.value = present
            map.impl.refresh()
            map.bindingsOf(save) shouldBe listOf(keys(FREE))
            former.change(action = save.id, bindings = listOf(OPEN_KEYS)) shouldBe true
            map.impl.refresh()
            map.bindingsOf(save) shouldBe listOf(keys(FREE))
        }

        test("needs an action of the keymap") {
            val map = shown()
            map.rebind(actionOf("other"), listOf(keys(FREE))) shouldBe RebindResult.UnknownAction
            map.reset(actionOf("other")) shouldBe RebindResult.UnknownAction
        }
    }

    context("registered actions") {
        test("are there while one of their registrations is open") {
            val map = shown()
            val menu = actionOf(MENU_OPEN, OPEN_KEYS)
            val first = map.register(listOf(menu))
            val second = map.register(listOf(menu))
            map.findings.value.shouldBeEmpty()
            map.bindingsOf(menu) shouldBe listOf(keys(OPEN_KEYS))
            first.close()
            first.close()
            map.bindingsOf(menu) shouldBe listOf(keys(OPEN_KEYS))
            second.close()
            map.bindingsOf(menu).shouldBeEmpty()
        }

        test("described alike twice are one action, such as while a menu is described again") {
            val map = shown()
            val first = map.register(listOf(actionOf(MENU_OPEN, OPEN_KEYS)))
            val second = map.register(listOf(actionOf(MENU_OPEN, OPEN_KEYS)))
            map.findings.value.shouldBeEmpty()
            first.close()
            map.bindingsOf(actionOf(MENU_OPEN)) shouldBe listOf(keys(OPEN_KEYS))
            second.close()
            map.bindingsOf(actionOf(MENU_OPEN)).shouldBeEmpty()
        }

        test("described differently under one id are found") {
            val map = shown()
            val own = map.register(listOf(actionOf(MENU_OPEN, OPEN_KEYS)))
            listOf(
                actionOf(MENU_OPEN, FREE),
                actionOf(MENU_OPEN, OPEN_KEYS) { isRepeatable = true },
            ).forEach { other ->
                val registration = map.register(listOf(other))
                map.kinds shouldBe listOf(FindingKind.DuplicateAction)
                registration.close()
                map.findings.value.shouldBeEmpty()
            }
            own.close()
        }

        test("that collide start nothing and are found") {
            val map = shown()
            val registration = map.register(listOf(actionOf("menu.save", SAVE_KEYS)))
            map.bindingsOf(save).shouldBeEmpty()
            map.kinds.distinct() shouldBe listOf(FindingKind.Ambiguous)
            registration.close()
            map.bindingsOf(save) shouldBe listOf(keys(SAVE_KEYS))
            map.findings.value.shouldBeEmpty()
        }

        test("of many at once all arrive") {
            val map = shown()
            map.registerMany()
            map.actions.value shouldBe listOf(save, search, stop)
        }
    }
})
