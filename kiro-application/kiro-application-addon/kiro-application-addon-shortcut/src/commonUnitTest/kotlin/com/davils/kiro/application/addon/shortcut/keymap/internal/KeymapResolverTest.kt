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

package com.davils.kiro.application.addon.shortcut.keymap.internal

import com.davils.kiro.application.addon.shortcut.Limits
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.fixture.Editor
import com.davils.kiro.application.addon.shortcut.fixture.Listing
import com.davils.kiro.application.addon.shortcut.fixture.actionOf
import com.davils.kiro.application.addon.shortcut.fixture.keys
import com.davils.kiro.application.addon.shortcut.key.KeyPlatform
import com.davils.kiro.application.addon.shortcut.key.internal.Stroke
import com.davils.kiro.application.addon.shortcut.keymap.BindingSource
import com.davils.kiro.application.addon.shortcut.keymap.FindingKind
import com.davils.kiro.application.addon.shortcut.keymap.FindingSeverity
import com.davils.kiro.application.addon.shortcut.keymap.KeymapFinding
import com.davils.kiro.application.addon.shortcut.keymap.ShortcutOverrides
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe

private const val CONTROL_SAVE: String = "Control+S"

private const val SAVE_ALL: String = "save.all"

private const val EDITOR_SAVE: String = "editor.save"

private const val SAVE: String = "save"

private const val SEARCH: String = "search"

private const val STOP: String = "stop"

private const val SAVE_KEYS: String = "Primary+S"

private const val STOP_KEYS: String = "F12"

private const val SEARCH_KEYS: String = "Primary+F"

private const val ONE: String = "one"

private const val TWO: String = "two"

private const val FIRST_KEY: String = "F1"

private const val REMOVE_KEYS: String = "Delete"

private const val FREE: String = "F2"

private const val PREFIX: String = "Primary+K"

private const val LONG: String = "Primary+K S"

private fun changed(kind: FindingKind, action: String, rival: String? = null, binding: String? = null): KeymapFinding =
    KeymapFinding(
        kind = kind,
        action = action,
        rival = rival,
        binding = binding?.let(::keys),
        source = BindingSource.Changed,
    )

private fun resolved(
    vararg actions: ShortcutAction,
    changes: Map<String, List<String>> = emptyMap(),
    enforced: Set<String> = emptySet(),
    platform: KeyPlatform = KeyPlatform.Desktop,
): ResolvedKeymap = KeymapResolver(platform).resolve(
    actions = actions.toList(),
    overrides = ShortcutOverrides(bindings = changes, enforced = enforced),
)

private fun ResolvedKeymap.startedBy(
    text: String,
    context: String? = null,
    platform: KeyPlatform = KeyPlatform.Desktop,
): String? {
    val match = matchOf(context = context, strokes = Stroke.of(keys(text), platform))
    return (match as? KeyMatch.Found)?.run { action.id }
}

private val ResolvedKeymap.kinds: List<FindingKind> get() = findings.map { finding -> finding.kind }

private val save: ShortcutAction = actionOf(SAVE, SAVE_KEYS)

private val search: ShortcutAction = actionOf(SEARCH, SEARCH_KEYS)

class KeymapResolverTest : FunSpec({
    context("bindings") {
        test("start their action with the modifier of the platform") {
            resolved(save).startedBy(CONTROL_SAVE) shouldBe SAVE
            resolved(save).startedBy("Meta+S") shouldBe null
            val apple = resolved(save, platform = KeyPlatform.MacOs)
            apple.startedBy("Meta+S", platform = KeyPlatform.MacOs) shouldBe SAVE
            apple.startedBy(CONTROL_SAVE, platform = KeyPlatform.MacOs) shouldBe null
        }

        test("of the store replace all defaults, and none takes the action off the keyboard") {
            val changed = resolved(save, changes = mapOf(SAVE to listOf(FREE, "Primary+Shift+S")))
            changed.startedBy(SAVE_KEYS) shouldBe null
            changed.startedBy(FREE) shouldBe SAVE
            changed.bindingsOf(SAVE) shouldBe listOf(keys(FREE), keys("Primary+Shift+S"))
            changed.sources[SAVE] shouldBe BindingSource.Changed
            val off = resolved(save, changes = mapOf(SAVE to emptyList()))
            off.bindingsOf(SAVE).shouldBeEmpty()
            off.findings.shouldBeEmpty()
        }

        test("of a sequence begin and then start") {
            val map = resolved(actionOf(SAVE_ALL, LONG))
            val begun = map.matchOf(null, Stroke.of(keys(PREFIX), KeyPlatform.Desktop))
            (begun as KeyMatch.Begun).actions.map { action -> action.id } shouldBe listOf(SAVE_ALL)
            map.startedBy(LONG) shouldBe SAVE_ALL
            map.startedBy("S") shouldBe null
        }

        test("of two contexts do not know each other") {
            val map = resolved(
                actionOf("editor.remove", REMOVE_KEYS, context = Editor),
                actionOf("listing.remove", REMOVE_KEYS, context = Listing),
            )
            map.startedBy(REMOVE_KEYS, context = "editor") shouldBe "editor.remove"
            map.startedBy(REMOVE_KEYS, context = "listing") shouldBe "listing.remove"
            map.startedBy(REMOVE_KEYS) shouldBe null
            map.findings.shouldBeEmpty()
        }
    }

    context("a conflict") {
        test("of equal weight starts neither action") {
            val map = resolved(save, search, changes = mapOf(SAVE to listOf(FREE), SEARCH to listOf(FREE)))
            map.startedBy(FREE) shouldBe null
            map.findings shouldContainExactlyInAnyOrder listOf(
                changed(kind = FindingKind.Ambiguous, action = SAVE, rival = SEARCH, binding = FREE),
                changed(kind = FindingKind.Ambiguous, action = SEARCH, rival = SAVE, binding = FREE),
            )
            map.findings.all { finding -> finding.kind.severity == FindingSeverity.Error } shouldBe true
        }

        test("is won by the changed binding over the default") {
            val map = resolved(save, search, changes = mapOf(SEARCH to listOf(SAVE_KEYS)))
            map.startedBy(SAVE_KEYS) shouldBe SEARCH
            map.bindingsOf(SAVE).shouldBeEmpty()
            map.findings shouldBe listOf(
                KeymapFinding(
                    kind = FindingKind.Overridden,
                    action = SAVE,
                    rival = SEARCH,
                    binding = keys(SAVE_KEYS),
                ),
            )
        }

        test("is won by the policy over the user") {
            val map = resolved(
                save,
                search,
                changes = mapOf(SAVE to listOf(FREE), SEARCH to listOf(FREE)),
                enforced = setOf(SAVE),
            )
            map.startedBy(FREE) shouldBe SAVE
            map.sources[SAVE] shouldBe BindingSource.Enforced
            map.kinds shouldBe listOf(FindingKind.Overridden)
        }

        test("exists between a shortcut and a sequence that begins with it") {
            val all = actionOf(SAVE_ALL, LONG)
            val map = resolved(save, all, changes = mapOf(SAVE to listOf(PREFIX)))
            map.startedBy(PREFIX) shouldBe SAVE
            map.startedBy(LONG) shouldBe null
            map.kinds shouldBe listOf(FindingKind.Overridden)
            val equal = resolved(actionOf(ONE, PREFIX), actionOf(TWO, LONG))
            equal.startedBy(PREFIX) shouldBe null
            equal.startedBy(LONG) shouldBe null
            equal.kinds shouldBe listOf(FindingKind.Ambiguous, FindingKind.Ambiguous)
        }

        test("does not exist once both actions changed places") {
            val map = resolved(
                save,
                search,
                changes = mapOf(SAVE to listOf(SEARCH_KEYS), SEARCH to listOf(SAVE_KEYS)),
            )
            map.startedBy(SEARCH_KEYS) shouldBe SAVE
            map.startedBy(SAVE_KEYS) shouldBe SEARCH
            map.findings.shouldBeEmpty()
        }

        test("of three is found for each of them") {
            val one = actionOf(ONE, FREE)
            val two = actionOf(TWO, FREE)
            resolved(one, two, save, changes = mapOf(SAVE to listOf(FREE))).startedBy(FREE) shouldBe SAVE
            val kinds = resolved(one, two, actionOf("three", FREE)).kinds
            kinds.distinct() shouldBe listOf(FindingKind.Ambiguous)
        }

        test("is told with the strongest other action, in whatever order they are described") {
            val one = actionOf(ONE, FREE)
            val two = actionOf(TWO, FREE)
            val stop = actionOf(STOP, FREE) { isProtected = true }
            listOf(listOf(stop, one, two), listOf(one, stop, two), listOf(one, two, stop)).forEach { actions ->
                val overrides = ShortcutOverrides(bindings = mapOf(TWO to listOf(FREE)))
                val map = KeymapResolver(KeyPlatform.Desktop).resolve(actions = actions, overrides = overrides)
                map.startedBy(FREE) shouldBe STOP
                map.findings.map { finding -> finding.rival }.distinct() shouldBe listOf(STOP)
            }
        }

        test("is found only where the platform makes the keys the same") {
            val one = actionOf(ONE, SAVE_KEYS)
            val two = actionOf(TWO, CONTROL_SAVE)
            resolved(one, two).kinds shouldBe listOf(FindingKind.Ambiguous, FindingKind.Ambiguous)
            resolved(one, two, platform = KeyPlatform.MacOs).findings.shouldBeEmpty()
        }
    }

    context("a protected action") {
        val stop = actionOf(STOP, STOP_KEYS) { isProtected = true }

        test("cannot be taken off the keyboard") {
            val map = resolved(stop, changes = mapOf(STOP to emptyList()))
            map.startedBy(STOP_KEYS) shouldBe STOP
            map.kinds shouldBe listOf(FindingKind.Protected)
        }

        test("keeps its keys against the binding of a user, but not against a policy") {
            val kept = resolved(stop, save, changes = mapOf(SAVE to listOf(STOP_KEYS)))
            kept.startedBy(STOP_KEYS) shouldBe STOP
            kept.findings.single().action shouldBe SAVE
            val enforced = resolved(
                stop,
                save,
                changes = mapOf(SAVE to listOf(STOP_KEYS)),
                enforced = setOf(SAVE),
            )
            enforced.startedBy(STOP_KEYS) shouldBe SAVE
        }

        test("keeps its keys inside a context too, also when the context is described with them") {
            val local = actionOf(EDITOR_SAVE, FREE, context = Editor)
            val changed = resolved(stop, local, changes = mapOf(EDITOR_SAVE to listOf(STOP_KEYS)))
            changed.startedBy(STOP_KEYS, context = Editor.id) shouldBe null
            changed.startedBy(STOP_KEYS) shouldBe STOP
            changed.findings.single().kind shouldBe FindingKind.Overridden
            changed.findings.single().rival shouldBe STOP
            val described = resolved(stop, actionOf(EDITOR_SAVE, STOP_KEYS, context = Editor))
            described.startedBy(STOP_KEYS, context = Editor.id) shouldBe null
            described.kinds shouldBe listOf(FindingKind.Overridden)
        }

        test("gives way inside a context to a policy and to another protected action") {
            val policy = resolved(
                stop,
                actionOf(EDITOR_SAVE, FREE, context = Editor),
                changes = mapOf(EDITOR_SAVE to listOf(STOP_KEYS)),
                enforced = setOf(EDITOR_SAVE),
            )
            policy.startedBy(STOP_KEYS, context = Editor.id) shouldBe EDITOR_SAVE
            val local = actionOf(EDITOR_SAVE, STOP_KEYS, context = Editor) { isProtected = true }
            val both = resolved(stop, local)
            both.startedBy(STOP_KEYS, context = Editor.id) shouldBe EDITOR_SAVE
            both.startedBy(STOP_KEYS) shouldBe STOP
            both.kinds shouldBe listOf(FindingKind.Shadowed)
        }

        test("keeps its defaults against another protected action that is changed to them") {
            val pump = actionOf(ONE, FREE) { isProtected = true }
            val map = resolved(stop, pump, changes = mapOf(ONE to listOf(STOP_KEYS)))
            map.startedBy(STOP_KEYS) shouldBe STOP
            map.startedBy(FREE) shouldBe ONE
            map.sources[ONE] shouldBe BindingSource.Default
            map.kinds shouldContainExactlyInAnyOrder listOf(FindingKind.Overridden, FindingKind.Protected)
        }

        test("falls back to its defaults when two of them are changed to the same keys") {
            val pump = actionOf(ONE, FREE) { isProtected = true }
            val changes = mapOf(ONE to listOf(FIRST_KEY), STOP to listOf(FIRST_KEY), SAVE to listOf(FREE))
            val map = resolved(stop, pump, save, changes = changes)
            map.startedBy(FIRST_KEY) shouldBe null
            map.startedBy(STOP_KEYS) shouldBe STOP
            map.startedBy(FREE) shouldBe ONE
            map.bindingsOf(SAVE).shouldBeEmpty()
        }

        test("can be bound to other keys") {
            resolved(stop, changes = mapOf(STOP to listOf("F9"))).startedBy("F9") shouldBe STOP
        }
    }

    test("keys of a policy start their action in every context") {
        val local = actionOf(EDITOR_SAVE, SAVE_KEYS, context = Editor)
        val changes = mapOf(SAVE to listOf(FREE), EDITOR_SAVE to listOf(FREE))
        val map = resolved(save, local, changes = changes, enforced = setOf(SAVE))
        map.startedBy(FREE, context = Editor.id) shouldBe null
        map.startedBy(FREE) shouldBe SAVE
        map.findings.single() shouldBe KeymapFinding(
            kind = FindingKind.Overridden,
            action = EDITOR_SAVE,
            rival = SAVE,
            context = Editor.id,
            binding = keys(FREE),
            source = BindingSource.Changed,
        )
    }

    context("what the store holds") {
        test("is left out where it cannot be read or is not allowed") {
            val map = resolved(save, changes = mapOf(SAVE to listOf(FREE, "Hyper+X", "S")))
            map.bindingsOf(SAVE) shouldBe listOf(keys(FREE))
            map.findings shouldBe listOf(changed(kind = FindingKind.Invalid, action = SAVE))
        }

        test("leaves the defaults when nothing of it can be used") {
            val map = resolved(save, changes = mapOf(SAVE to listOf("Hyper+X")))
            map.startedBy(SAVE_KEYS) shouldBe SAVE
            map.kinds shouldBe listOf(FindingKind.Invalid)
        }

        test("may hold at most so many bindings of an action") {
            val texts = (1..Limits.MAX_BINDINGS + 1).map { number -> "F$number" }
            val map = resolved(save, changes = mapOf(SAVE to texts))
            map.bindingsOf(SAVE).size shouldBe Limits.MAX_BINDINGS
            map.kinds shouldBe listOf(FindingKind.Invalid)
        }

        test("may name an action that is not there, and an invalid name never shows") {
            val map = resolved(save, changes = mapOf("gone" to listOf(FREE), "\u202Eevil" to listOf(FREE)))
            map.findings.map { finding -> finding.action } shouldContainExactlyInAnyOrder listOf("gone", null)
            map.kinds shouldBe List(2) { FindingKind.UnknownAction }
        }
    }

    context("remarks") {
        test("tell keys the system or the browser keeps, which is no conflict") {
            val close = actionOf("close", "Primary+W")
            resolved(close).findings.shouldBeEmpty()
            val browser = resolved(close, platform = KeyPlatform.Browser)
            browser.kinds shouldBe listOf(FindingKind.Reserved)
            browser.startedBy("Primary+W") shouldBe "close"
            val quit = actionOf("quit", "Primary+Q")
            resolved(quit, platform = KeyPlatform.MacOs).kinds shouldBe listOf(FindingKind.Reserved)
            resolved(quit).findings.shouldBeEmpty()
            resolved(actionOf("windows", "Meta+L")).kinds shouldBe listOf(FindingKind.Reserved)
        }

        test("tell keys a browser does not deliver") {
            resolved(actionOf("far", "F13"), platform = KeyPlatform.Browser).kinds shouldBe
                listOf(FindingKind.Unavailable)
            resolved(actionOf("far", "F13")).findings.shouldBeEmpty()
        }

        test("tell keys that type a character on some keyboards") {
            val at = actionOf("at", "Control+Alt+Q")
            resolved(at).kinds shouldBe listOf(FindingKind.TypesCharacter)
            resolved(at, platform = KeyPlatform.MacOs).findings.shouldBeEmpty()
            resolved(actionOf("option", "Alt+L"), platform = KeyPlatform.MacOs).kinds shouldBe
                listOf(FindingKind.TypesCharacter)
        }

        test("tell that a context takes keys of the whole application") {
            val map = resolved(save, actionOf(EDITOR_SAVE, SAVE_KEYS, context = Editor))
            map.startedBy(SAVE_KEYS) shouldBe SAVE
            map.startedBy(SAVE_KEYS, context = "editor") shouldBe EDITOR_SAVE
            map.findings shouldBe listOf(
                KeymapFinding(
                    kind = FindingKind.Shadowed,
                    action = EDITOR_SAVE,
                    rival = SAVE,
                    context = Editor.id,
                    binding = keys(SAVE_KEYS),
                ),
            )
        }
    }

    test("the later of two actions with one id is left out and found") {
        val map = resolved(actionOf(ONE, FIRST_KEY), actionOf(ONE, FREE))
        map.startedBy(FIRST_KEY) shouldBe ONE
        map.startedBy(FREE) shouldBe null
        map.kinds shouldBe listOf(FindingKind.DuplicateAction)
    }

    test("actions beyond the limit are left out and found") {
        val others = (1..Limits.MAX_ACTIONS).map { index -> actionOf("action-$index") }
        val actions = listOf(actionOf("action-0", FIRST_KEY)) + others
        val map = KeymapResolver(KeyPlatform.Desktop).resolve(actions = actions, overrides = ShortcutOverrides())
        map.actions.size shouldBe Limits.MAX_ACTIONS
        map.startedBy(FIRST_KEY) shouldBe "action-0"
        map.findings.first() shouldBe KeymapFinding(kind = FindingKind.TooMany, action = "action-${Limits.MAX_ACTIONS}")
    }

    test("a full keymap with every binding on the same key is resolved without trouble") {
        val actions = (1..Limits.MAX_ACTIONS).map { index -> actionOf("action-$index") }
        val texts = listOf(FIRST_KEY, "Primary+K F1", "Primary+K F2")
        val changes = actions.associate { action -> action.id to texts }
        val overrides = ShortcutOverrides(bindings = changes)
        val map = KeymapResolver(KeyPlatform.Desktop).resolve(actions = actions, overrides = overrides)
        map.startedBy(FIRST_KEY) shouldBe null
        map.findings.size shouldBe Limits.MAX_ACTIONS * texts.size
    }
})
