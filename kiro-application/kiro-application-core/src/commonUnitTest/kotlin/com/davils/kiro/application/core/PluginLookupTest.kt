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

package com.davils.kiro.application.core

import com.davils.kiro.application.core.fixture.Seen
import com.davils.kiro.application.core.fixture.testApplication
import com.davils.kiro.application.core.fixture.withScope
import com.davils.kiro.application.core.plugin.Plugin
import com.davils.kiro.application.core.plugin.PluginLookup
import com.davils.kiro.application.core.plugin.createPlugin
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.MutableStateFlow

private const val EARLY: String = "early"
private const val LATE: String = "late"
private const val WATCHER: String = "watcher"
private const val SPY: String = "spy"

private val Early = createPlugin<String>(name = EARLY) { start { EARLY } }

private val Late = createPlugin<String>(name = LATE) { start { LATE } }

private val Stranger = createPlugin<String>(name = "stranger") { start { "stranger" } }

private fun watcher(afterStart: MutableStateFlow<List<String?>>): Plugin<*, *, Seen> =
    createPlugin<Seen>(name = WATCHER) {
        start {
            Seen(atStart = plugins.started, laterAtStart = plugins.find(Late), earlierAtStart = plugins.find(Early))
        }
        started { afterStart.value = listOf(plugins.find(Early), plugins.find(Late), plugins.find(Stranger)) }
    }

private fun spy(seen: MutableStateFlow<PluginLookup?>): Plugin<*, *, String> = createPlugin<String>(name = SPY) {
    start {
        seen.value = plugins
        SPY
    }
}

class PluginLookupTest : FunSpec({
    context("the lookup of a plugin") {
        test("sees the plugins that started before it while it starts and every plugin afterwards") {
            withScope { scope ->
                val afterStart = MutableStateFlow(emptyList<String?>())
                val watching = watcher(afterStart)
                val described = testApplication(scope) {
                    install(Early)
                    install(watching)
                    install(Late)
                }
                described.start()
                val seen = checkNotNull(described.plugin(watching))
                seen.atStart shouldBe listOf(EARLY)
                seen.earlierAtStart shouldBe EARLY
                seen.laterAtStart shouldBe null
                afterStart.value shouldBe listOf(EARLY, LATE, null)
                described.stop()
            }
        }

        test("knows which plugins are installed and which have started") {
            withScope { scope ->
                val seen = MutableStateFlow<PluginLookup?>(null)
                val described = testApplication(scope) {
                    install(Early)
                    install(spy(seen))
                    install(Late)
                }
                described.start()
                val lookup = checkNotNull(seen.value)
                lookup.installed shouldBe listOf(EARLY, SPY, LATE)
                lookup.started shouldBe listOf(EARLY, SPY, LATE)
                lookup.isInstalled(Late) shouldBe true
                lookup.isInstalled(Stranger) shouldBe false
                lookup.find(Stranger) shouldBe null
                lookup.toString() shouldBe "PluginLookup(installed=[early, spy, late])"
                described.stop()
            }
        }

        test("hands out nothing once a start failed") {
            withScope { scope ->
                val seen = MutableStateFlow<PluginLookup?>(null)
                val failing = createPlugin<String>(name = "failing") { start { error("cannot start") } }
                val described = testApplication(scope) {
                    install(Early)
                    install(spy(seen))
                    install(failing)
                }
                described.start()
                described.plugin(Early) shouldBe null
                checkNotNull(seen.value).started shouldBe emptyList()
                described.stop()
            }
        }
    }
})
