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

package com.davils.kiro.application.addon.desktop.tray

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import com.davils.kaddon.core.addon.AddonId
import com.davils.kiro.application.addon.desktop.fixture.ENTRIES_ID
import com.davils.kiro.application.addon.desktop.fixture.RecordingLogging
import com.davils.kiro.application.addon.desktop.fixture.TrayStage
import com.davils.kiro.application.addon.desktop.fixture.WAIT
import com.davils.kiro.application.addon.desktop.fixture.entriesAddon
import com.davils.kiro.application.addon.desktop.fixture.mark
import com.davils.kiro.application.addon.desktop.fixture.trayUiTest
import com.davils.kiro.application.addon.desktop.notification.NotificationRoute
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.menubar.native.NativeMenuEntry
import com.davils.kiro.ui.window.notification.NotificationSpec
import com.davils.kiro.ui.window.notification.NotificationUrgency
import com.davils.kiro.ui.window.tray.TrayNotificationType
import com.davils.knot.failure.FailureOrigin
import com.davils.knot.failure.UnexpectedFailure
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import java.util.concurrent.CopyOnWriteArrayList

private const val BROKEN: String = "broken"
private const val KEYED: Int = 3
private const val SHOW: String = "Show"

private const val QUIT: String = "Quit"

private const val SYNC: String = "Sync now"

private const val SECRET: String = "s3cr3t"

private const val RULE: String = "-"

private fun labelOf(entry: NativeMenuEntry): String = when (entry) {
    is NativeMenuEntry.Item -> entry.label
    is NativeMenuEntry.Checkbox -> entry.label
    is NativeMenuEntry.Radio -> entry.label
    is NativeMenuEntry.Menu -> entry.label
    NativeMenuEntry.Separator -> RULE
}

private fun specOf(urgency: NotificationUrgency): NotificationSpec = NotificationSpec(
    id = urgency.name,
    title = "Done",
    message = "The export is ready.",
    urgency = urgency,
    isSilent = false,
    buttons = emptyList(),
)

private val TrayStage.labels: List<String> get() = entries.map(::labelOf)

private fun TrayStage.click(label: String) {
    val items = entries.filterIsInstance<NativeMenuEntry.Item>()
    items.single { item -> item.label == label }.onClick()
}

@OptIn(ExperimentalTestApi::class)
class TrayTest : FunSpec({
    context("the tray") {
        test("shows its icon with the name of the application and tells the desktop") {
            trayUiTest(tray = { icon { mark } }) { stage ->
                stage.spec.tooltip shouldBe "studio"
                stage.entries shouldBe emptyList()
                stage.presence.visibility.value shouldBe true
                runOnIdle { stage.spec.onAction() }
                stage.session.calls shouldBe listOf("show")
            }
        }

        test("shows the tooltip and runs the action it is given") {
            trayUiTest(
                tray = {
                    icon { mark }
                    tooltip = "Studio"
                    action { quit() }
                },
            ) { stage ->
                stage.spec.tooltip shouldBe "Studio"
                runOnIdle { stage.spec.onAction() }
                stage.session.calls shouldBe listOf("quit")
            }
        }

        test("shows the notifications that the system cannot show") {
            trayUiTest(tray = { icon { mark } }) { stage ->
                stage.presence.bubbles.route shouldBe NotificationRoute.Tray
                NotificationUrgency.entries.forEach { urgency -> stage.presence.bubbles.show(specOf(urgency)) }
                waitUntil(timeoutMillis = WAIT) { stage.host.notifications.size == NotificationUrgency.entries.size }
                stage.host.notifications.map { bubble -> bubble.type } shouldBe
                    listOf(TrayNotificationType.None, TrayNotificationType.Info, TrayNotificationType.Warning)
            }
        }

        test("offers another way and sends nothing on a desktop without a tray") {
            val calls = CopyOnWriteArrayList<String>()
            trayUiTest(
                tray = {
                    icon { mark }
                    unsupported { calls += "unsupported" }
                },
                isSupported = false,
            ) { stage ->
                waitUntil(timeoutMillis = WAIT) { calls.size == 1 }
                stage.host.shown shouldBe emptyList()
                stage.presence.visibility.value shouldBe false
                stage.presence.bubbles.isOffered shouldBe false
                stage.presence.bubbles.route shouldBe NotificationRoute.None
            }
        }

        test("tells the desktop when its tray goes and comes back") {
            trayUiTest(tray = { icon { mark } }) { stage ->
                stage.host.offer(isSupported = false)
                waitUntil(timeoutMillis = WAIT) { !stage.presence.visibility.value }
                stage.presence.bubbles.route shouldBe NotificationRoute.None

                stage.host.offer(isSupported = true)
                waitUntil(timeoutMillis = WAIT) { stage.presence.visibility.value }
                stage.presence.bubbles.route shouldBe NotificationRoute.Tray
            }
        }
    }

    context("the menu of the tray") {
        test("takes translated labels") {
            trayUiTest(
                tray = {
                    icon { mark }
                    menu {
                        show(Message.of(SHOW))
                        item(label = Message.of(SYNC).text(), onClick = {})
                        quit(Message.of(QUIT))
                    }
                },
            ) { stage ->
                stage.labels shouldBe listOf(SHOW, SYNC, QUIT)
                runOnIdle { stage.click(SHOW) }
                runOnIdle { stage.click(QUIT) }
                stage.session.calls shouldBe listOf("show", "quit")
            }
        }

        test("shows and quits the application and follows the state it reads") {
            var isChosen by mutableStateOf(false)
            trayUiTest(
                tray = {
                    icon { mark }
                    menu {
                        show(SHOW)
                        checkbox(
                            label = "Dark $isChosen $isDark",
                            checked = isChosen,
                            onCheckedChange = { dark -> isChosen = dark },
                        )
                        radio(label = "Large", value = 2, selected = 1, onSelect = { _ -> session.show() })
                        sub(label = "More") { item(label = "About", onClick = { session.show() }) }
                        separator()
                        quit(QUIT)
                    }
                },
            ) { stage ->
                stage.labels shouldBe listOf(SHOW, "Dark false false", "Large", "More", RULE, QUIT)
                runOnIdle {
                    stage.click(SHOW)
                    stage.click(QUIT)
                }
                stage.session.calls shouldBe listOf("show", "quit")
                val boxes = stage.entries.filterIsInstance<NativeMenuEntry.Checkbox>()
                runOnIdle { boxes.single().onCheckedChange(true) }
                waitUntil(timeoutMillis = WAIT) { "Dark true false" in stage.labels }
                val radios = stage.entries.filterIsInstance<NativeMenuEntry.Radio>()
                runOnIdle { radios.single().onSelect() }
                val subs = stage.entries.filterIsInstance<NativeMenuEntry.Menu>()
                val inner = subs.single().entries.filterIsInstance<NativeMenuEntry.Item>()
                runOnIdle { inner.single().onClick() }
                stage.session.calls.last() shouldBe "show"
            }
        }

        test("reports what an entry or the menu itself throws, logs it without its message and goes on") {
            val failures = CopyOnWriteArrayList<UnexpectedFailure>()
            val logging = RecordingLogging()
            trayUiTest(
                tray = {
                    icon { mark }
                    menu {
                        item(label = SYNC, onClick = { error(BROKEN) })
                        error(SECRET)
                    }
                },
                application = {
                    failure { sinks { sink(name = "crashes", sink = { report -> failures += report.failure }) } }
                },
                logging = logging,
            ) { stage ->
                stage.labels shouldBe listOf(SYNC)
                runOnIdle { stage.click(SYNC) }
                val parts = listOf("tray-menu", "tray-entry")
                val origins = parts.map { part -> FailureOrigin.Component(kind = "desktop", name = part) }
                waitUntil(timeoutMillis = WAIT) { failures.map { failure -> failure.origin }.containsAll(origins) }
                val records = logging.logger.records
                val contained = records.filter { record -> "was contained" in record.message }
                contained.map { record -> "${record.fields["call"]}" } shouldContain "\"tray-menu\""
                records.none { record -> SECRET in "$record" } shouldBe true
            }
        }
    }

    context("an entry with a key of its own") {
        test("is contained like every other one") {
            val failures = CopyOnWriteArrayList<UnexpectedFailure>()
            trayUiTest(
                tray = {
                    icon { mark }
                    menu {
                        item(label = SYNC, onClick = { error(BROKEN) }, key = 1)
                        checkbox(label = SHOW, checked = false, onCheckedChange = { error(BROKEN) }, key = 2)
                        sub(label = QUIT, key = 3) { item(label = SYNC, onClick = { error(BROKEN) }, key = 4) }
                    }
                },
                application = {
                    failure { sinks { sink(name = "crashes", sink = { report -> failures += report.failure }) } }
                },
            ) { stage ->
                runOnIdle { stage.click(SYNC) }
                val boxes = stage.entries.filterIsInstance<NativeMenuEntry.Checkbox>()
                runOnIdle { boxes.single().onCheckedChange(true) }
                val subs = stage.entries.filterIsInstance<NativeMenuEntry.Menu>()
                val inner = subs.single().entries.filterIsInstance<NativeMenuEntry.Item>()
                runOnIdle { inner.single().onClick() }
                waitUntil(timeoutMillis = WAIT) { failures.size == KEYED }
            }
        }
    }

    context("the entries of other addons") {
        suspend fun ComposeUiTest.loaded(stage: TrayStage, labels: List<String>) {
            val entry = TrayEntry { item(label = SYNC, onClick = { session.show() }) }
            stage.load(entriesAddon(entry))
            waitUntil(timeoutMillis = WAIT) { stage.labels == labels }
            runOnIdle { stage.click(SYNC) }
            stage.session.calls shouldBe listOf("show")
        }

        test("follow the menu while their addon is loaded") {
            trayUiTest(
                tray = {
                    icon { mark }
                    menu { quit(QUIT) }
                },
            ) { stage ->
                loaded(stage = stage, labels = listOf(QUIT, RULE, SYNC))
                stage.unload(AddonId(ENTRIES_ID))
                waitUntil(timeoutMillis = WAIT) { stage.labels == listOf(QUIT) }
            }
        }

        test("show where the menu places them") {
            trayUiTest(
                tray = {
                    icon { mark }
                    menu {
                        contributions()
                        contributions()
                        quit(QUIT)
                    }
                },
            ) { stage -> loaded(stage = stage, labels = listOf(SYNC, QUIT)) }
        }
    }
})
