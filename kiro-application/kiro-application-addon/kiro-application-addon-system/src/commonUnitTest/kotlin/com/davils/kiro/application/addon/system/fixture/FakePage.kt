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
import com.davils.kiro.application.addon.system.internal.BrowserPage
import com.davils.kiro.application.addon.system.internal.PageTarget

internal const val SCREEN: String = "screen"

internal class FakePage(
    override val isPresent: Boolean = true,
    override val hasLifecycle: Boolean = true,
    override val hasNetwork: Boolean = true,
    override val hasWakeLock: Boolean = true,
) : BrowserPage {
    val listeners: MutableMap<Pair<PageTarget, String>, (Boolean) -> Unit> = mutableMapOf()
    var isReachable: Boolean? = true
    var type: String? = "wifi"
    var zone: String? = "Europe/Paris"
    var isBroken: Boolean = false

    fun fire(target: PageTarget, event: String, isKept: Boolean = false) {
        listeners[target to event]?.invoke(isKept)
    }

    override fun listen(target: PageTarget, event: String, listener: (isKept: Boolean) -> Unit): AutoCloseable? {
        if (isBroken && target == PageTarget.Connection) return null
        listeners[target to event] = listener
        return AutoCloseable { val _ = listeners.remove(target to event) }
    }

    override fun isOnline(): Boolean? = isReachable

    override fun connectionType(): String? = type

    override fun languages(): List<String> = listOf("fr-FR")

    override fun timeZone(): String? = zone

    @Suppress("MissingUseCall")
    override suspend fun wakeLock(): AutoCloseable = FakeHold(Inhibition.Display, InhibitReason(SCREEN))
}
