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

package com.davils.kiro.ui.window.tray.linux.internal

import com.davils.kiro.platform.foreign.dbus.DbusMessage
import com.davils.kore.core.annotation.DavilsInternal

internal class BusMethod(
    private val path: String?,
    private val interfaceName: String,
    private val member: String,
    val signature: String = "",
    val answer: suspend (DbusMessage) -> Unit,
) {
    fun isCalledBy(call: DbusMessage): Boolean {
        val isInterface = call.interfaceName == null || call.interfaceName == interfaceName
        return isInterface && call.member == member && (path == null || call.path == path)
    }

    override fun toString(): String = "BusMethod($interfaceName.$member)"
}
