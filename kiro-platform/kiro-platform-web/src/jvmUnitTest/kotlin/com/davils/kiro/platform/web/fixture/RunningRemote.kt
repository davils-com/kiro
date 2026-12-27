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

package com.davils.kiro.platform.web.fixture

import com.davils.kiro.platform.web.drive.internal.linux.GtkDialect
import com.davils.kiro.platform.web.drive.internal.linux.GtkView
import com.davils.kiro.platform.web.drive.internal.remote.RemoteDialect
import com.davils.kiro.platform.web.drive.internal.remote.RemoteDriver
import com.davils.kiro.platform.web.drive.internal.remote.RemoteEvent
import com.davils.kiro.platform.web.drive.internal.remote.RemoteSetup
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.matchers.collections.shouldContain
import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.time.Duration.Companion.seconds

internal class RunningRemote(
    val host: FakeHost = FakeHost(),
    dialect: RemoteDialect = GtkDialect,
    private val isSlowAgain: Boolean = false,
) {
    @Volatile
    var problem: String? = null

    val links: ConcurrentLinkedQueue<FakeLink> = ConcurrentLinkedQueue()

    val setup: RemoteSetup = RemoteSetup(options = host.options, dialect = dialect) { profile ->
        "/data/${profile.name}"
    }

    val driver: RemoteDriver = RemoteDriver(
        host = host,
        setup = setup,
        starter = {
            problem?.let(::error)
            val link = FakeLink()
            if (!isSlowAgain || links.isEmpty()) ready(link)
            links += link
            link
        },
        viewOf = { send -> GtkView(opener = { _, _ -> null }, send = send) },
        patience = 5.seconds,
    )

    val link: FakeLink get() = links.last()

    fun ready(link: FakeLink) {
        link.says(RemoteEvent.Ready) { val _ = text("2.54") }
    }

    suspend fun sends(expected: String) {
        eventually(5.seconds) { link.sent.toList() shouldContain expected }
    }

    suspend inline fun <reified T> hears(crossinline test: (T) -> Boolean = { true }): T =
        eventually(5.seconds) { host.events.filterIsInstance<T>().first { event -> test(event) } }
}

internal suspend fun startedRemote(
    host: FakeHost = FakeHost(),
    dialect: RemoteDialect = GtkDialect,
    isSlowAgain: Boolean = false,
): RunningRemote {
    val running = RunningRemote(host = host, dialect = dialect, isSlowAgain = isSlowAgain)
    val failure = running.driver.start()
    check(failure == null) { "The driver did not start" }
    return running
}
