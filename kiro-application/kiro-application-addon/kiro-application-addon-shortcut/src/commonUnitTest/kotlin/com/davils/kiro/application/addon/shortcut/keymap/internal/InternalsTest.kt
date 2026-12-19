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

import com.davils.kiro.application.addon.shortcut.dispatch.internal.ActionRun
import com.davils.kiro.application.addon.shortcut.dispatch.internal.LevelMatch
import com.davils.kiro.application.addon.shortcut.dispatch.internal.PendingKeys
import com.davils.kiro.application.addon.shortcut.dispatch.internal.ShortcutLevel
import com.davils.kiro.application.addon.shortcut.fixture.Editor
import com.davils.kiro.application.addon.shortcut.fixture.actionOf
import com.davils.kiro.application.addon.shortcut.key.KeyPlatform
import com.davils.kiro.application.addon.shortcut.keymap.BindingSource
import com.davils.kiro.application.addon.shortcut.keymap.ShortcutOverrides
import com.davils.kiro.ui.core.focus.FocusScopeState
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class InternalsTest : FunSpec({
    test("what may reach a log shows ids and counts, never a key") {
        val action = actionOf("save", "Primary+S")
        val level = ShortcutLevel(context = Editor, parent = null, layer = Unit, focus = FocusScopeState())
        val resolved = KeymapResolver(KeyPlatform.Desktop).resolve(listOf(action), ShortcutOverrides())
        val inputs = KeymapInputs(
            own = listOf(action),
            contributed = emptyList(),
            registered = emptyMap(),
            overrides = ShortcutOverrides(),
        )
        val shown = listOf(
            "Found(save)" to KeyMatch.Found(action),
            "Begun(1)" to KeyMatch.Begun(listOf(action)),
            "None" to KeyMatch.None,
            "LevelMatch(None)" to LevelMatch(level = level, match = KeyMatch.None),
            "ShortcutLevel(editor, handlers=0)" to level,
            "PendingKeys(strokes=0, actions=1)" to
                PendingKeys(strokes = emptyList(), level = level, actions = listOf(action)),
            "ActionRun(save)" to ActionRun(action = action, owner = action) {},
            "ResolvedKeymap(actions=1, findings=0)" to resolved,
            "KeymapState(ResolvedKeymap(actions=1, findings=0), revision=0)" to
                KeymapState(inputs = inputs, resolved = resolved, revision = 0L),
            "BoundAction(bindings=0, Default)" to
                BoundAction(bindings = emptyList(), source = BindingSource.Default),
            "RivalIndex(bindings=0)" to RivalIndex(emptyList()),
            "Rivals(0)" to Rivals(),
            "KeyTable(bindings=0)" to KeyTable(emptyList()),
        )
        shown.forEach { [text, value] -> "$value" shouldBe text }
    }
})
