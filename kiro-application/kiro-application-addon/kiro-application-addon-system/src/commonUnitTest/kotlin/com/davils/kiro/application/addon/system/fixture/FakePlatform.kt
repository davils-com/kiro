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

package com.davils.kiro.application.addon.system.fixture

import com.davils.kiro.application.addon.system.InhibitReason
import com.davils.kiro.application.addon.system.Inhibition
import com.davils.kiro.application.addon.system.SystemCapability
import com.davils.kiro.application.addon.system.internal.LocaleReading
import com.davils.kiro.application.addon.system.internal.PlatformSource
import com.davils.kiro.application.addon.system.internal.SystemPlatform
import com.davils.kiro.application.addon.system.internal.SystemSink
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withTimeout

internal val ALL_NATIVE: Set<SystemCapability> = SystemCapability.entries.toSet() - SystemCapability.Detector

internal class FakePlatform(
    var capabilities: Set<SystemCapability> = ALL_NATIVE,
    var zone: String? = "Europe/Berlin",
    var locale: LocaleReading? = LocaleReading(languages = listOf("en-US"), region = "US"),
) : SystemPlatform {
    private val opened: MutableStateFlow<SystemSink?> = MutableStateFlow(null)
    private val holds: MutableStateFlow<List<FakeHold>> = MutableStateFlow(emptyList())

    var isRefusing: Boolean = false

    var isFailing: Boolean = false

    var onInhibit: suspend () -> Unit = {}

    var onOpen: suspend () -> Unit = {}

    var isClosed: Boolean = false
        private set

    var holder: String? = null
        private set

    val held: List<FakeHold> get() = holds.value

    suspend fun sink(): SystemSink = withTimeout(WAIT) { opened.first { found -> found != null } } ?: error("none")

    override suspend fun open(sink: SystemSink, scope: CoroutineScope, holder: String): PlatformSource {
        check(!isFailing) { "The fake platform fails" }
        this.holder = holder
        opened.value = sink
        onOpen()
        return Source()
    }

    override fun toString(): String = "FakePlatform"

    private inner class Source : PlatformSource {
        override val capabilities: Set<SystemCapability> get() = this@FakePlatform.capabilities

        override val zone: String? get() = this@FakePlatform.zone

        override val locale: LocaleReading? get() = this@FakePlatform.locale

        @Suppress("MissingUseCall")
        override suspend fun inhibit(kind: Inhibition, reason: InhibitReason): AutoCloseable? {
            onInhibit()
            if (isRefusing) return null
            val hold = FakeHold(kind, reason)
            holds.update { current -> current + hold }
            return hold
        }

        override fun close() {
            isClosed = true
        }
    }
}
