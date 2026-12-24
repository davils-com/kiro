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

import com.davils.kiro.platform.web.drive.internal.linux.GtkView
import com.davils.kiro.platform.web.drive.internal.remote.RemoteEvent
import com.davils.kiro.platform.web.drive.internal.remote.RemoteMessage
import com.davils.kiro.platform.web.drive.internal.remote.RemoteReader

internal class WatchedGtk(source: FakePixels? = FakePixels()) {
    val sent: MutableList<String> = mutableListOf()

    val view: GtkView = GtkView(
        opener = { _, _ -> source },
        send = { message -> sent += message.sealed().toHexString() },
    )

    fun hears(event: RemoteEvent, fill: RemoteMessage.() -> Unit = {}) {
        val reader = RemoteReader(told(event = event, fill = fill))
        val _ = reader.byte()
        view.handlers.getValue(event)(reader)
    }

    fun shares() {
        hears(RemoteEvent.Shared) { val _ = number(1).decimal(0.0) }
    }

    fun paints(width: Int, height: Int, stride: Int) {
        hears(RemoteEvent.Painted) {
            val _ = number(width).number(height)
            val _ = number(stride)
        }
    }
}
