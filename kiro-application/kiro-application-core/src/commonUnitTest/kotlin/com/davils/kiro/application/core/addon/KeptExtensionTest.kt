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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.application.core.addon

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.AddonId
import com.davils.kaddon.core.addon.Unconfigured
import com.davils.kaddon.core.addon.UnconfiguredBuilder
import com.davils.kaddon.core.addon.createAddon
import com.davils.kaddon.core.extension.ExtensionPoint
import com.davils.kaddon.core.extension.extensionPoint
import com.davils.kiro.application.core.fixture.virtualStudio
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest

private const val OWN: String = "own"

private const val ENFORCED: String = "enforced"

private const val CHANGED: String = "changed"

private val Rules: ExtensionPoint<String> = extensionPoint("com.acme.rules")

private val Settings: AddonId = AddonId("com.acme.settings")

private fun settings(rule: String): Addon<UnconfiguredBuilder, Unconfigured, Unit> = createAddon(id = Settings.value) {
    extend(Rules, rule)
    start {}
}

class KeptExtensionTest : FunSpec({
    test("what was enforced holds on while its addon is gone, until another value comes") {
        runTest {
            val rules = MutableStateFlow<KeptExtension<String>?>(null)
            val heard = MutableStateFlow<List<String>>(emptyList())
            val holder = createAddon(id = "com.acme.holder") {
                val declared = declare(Rules)
                start {
                    val kept = KeptExtension(extensions = declared, own = OWN)
                    rules.value = kept
                    val _ = scope.launch { kept.values.collect { rule -> heard.update { all -> all + rule } } }
                }
            }
            val application = virtualStudio { kaddon { install(holder) } }
            application.start().failureOrNull() shouldBe null
            testScheduler.runCurrent()
            val kept = rules.value.shouldNotBeNull()
            kept.current shouldBe OWN

            application.host.load(settings(ENFORCED)).failureOrNull() shouldBe null
            testScheduler.runCurrent()
            kept.current shouldBe ENFORCED

            application.host.unload(Settings).failureOrNull() shouldBe null
            testScheduler.runCurrent()
            kept.current shouldBe ENFORCED
            "$kept" shouldBe "KeptExtension($ENFORCED)"

            application.host.load(settings(CHANGED)).failureOrNull() shouldBe null
            testScheduler.runCurrent()
            kept.current shouldBe CHANGED
            heard.value shouldContainExactly listOf(OWN, ENFORCED, CHANGED)
            application.stop().isClean shouldBe true
        }
    }
})
