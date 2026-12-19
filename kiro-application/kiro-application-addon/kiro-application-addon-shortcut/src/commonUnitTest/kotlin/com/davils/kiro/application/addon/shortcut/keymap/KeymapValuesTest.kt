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

import com.davils.kiro.application.addon.shortcut.ShortcutEvent
import com.davils.kiro.application.addon.shortcut.dispatch.KeyClaims
import com.davils.kiro.application.addon.shortcut.fixture.Editor
import com.davils.kiro.application.addon.shortcut.fixture.actionOf
import com.davils.kiro.application.addon.shortcut.fixture.keys
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlin.time.Duration

private const val SAVE: String = "save"

class KeymapValuesTest : FunSpec({
    test("a finding shows ids and the keys, and leaves out what it does not have") {
        val finding = KeymapFinding(kind = FindingKind.Ambiguous, action = SAVE, rival = "open", binding = keys("F2"))
        "$finding" shouldBe "KeymapFinding(Ambiguous, action=save, rival=open, binding=F2, source=Default)"
        val unknown = KeymapFinding(kind = FindingKind.UnknownAction, action = null)
        "$unknown" shouldBe "KeymapFinding(UnknownAction, , source=Default)"
        finding.hashCode() shouldBe
            KeymapFinding(kind = FindingKind.Ambiguous, action = SAVE, rival = "open", binding = keys("F2")).hashCode()
        finding shouldNotBe unknown
    }

    test("events compare their kind and what they hold") {
        ShortcutEvent.Started(SAVE) shouldBe ShortcutEvent.Started(SAVE)
        ShortcutEvent.Started(SAVE).hashCode() shouldBe ShortcutEvent.Started(SAVE).hashCode()
        ShortcutEvent.Started(SAVE) shouldNotBe ShortcutEvent.Denied(SAVE)
        "${ShortcutEvent.Denied(SAVE)}" shouldBe "Denied(save)"
        val finding = KeymapFinding(kind = FindingKind.Reserved, action = SAVE)
        ShortcutEvent.Found(finding) shouldBe ShortcutEvent.Found(finding)
    }

    test("overrides and results show counts and names, never a text") {
        val overrides = ShortcutOverrides(bindings = mapOf(SAVE to listOf("hunter2")), enforced = setOf(SAVE))
        "$overrides" shouldBe "ShortcutOverrides(bindings=1, enforced=1)"
        overrides.hashCode() shouldBe
            ShortcutOverrides(bindings = mapOf(SAVE to listOf("hunter2")), enforced = setOf(SAVE)).hashCode()
        overrides shouldNotBe ShortcutOverrides(sequenceTimeout = Duration.ZERO)
        val results = listOf(
            RebindResult.Applied,
            RebindResult.Refused(emptyList()),
            RebindResult.Enforced,
            RebindResult.UnknownAction,
            RebindResult.NotStored,
        )
        results.map { result -> "$result" } shouldBe
            listOf("Applied", "Refused(findings=0)", "Enforced", "UnknownAction", "NotStored")
    }

    test("claims are kept by their owner") {
        val claims = KeyClaims()
        claims.claim(owner = claims, bindings = setOf(keys("F2")))
        "$claims" shouldBe "KeyClaims(owners=1)"
        claims.release(claims)
        "$claims" shouldBe "KeyClaims(owners=0)"
    }

    test("an action tells its options") {
        val action = actionOf("editor.zoom", "F8", context = Editor) { isRepeatable = true }
        action.isRepeatable shouldBe true
        val others = listOf(action.isProtected, action.isPreemptive, action.isAvailableInDialogs)
        others.distinct() shouldBe listOf(false)
    }
})
