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

package com.davils.kiro.ui.window.notification.linux.internal

internal class DbusCall(
    val destination: String,
    val path: String,
    val interfaceName: String,
    val member: String,
    val signature: String = "",
    val write: DbusWriter.() -> Unit = {},
) {
    fun message(serial: Int): DbusMessage {
        val fields = buildMap {
            put(DbusMessage.PATH, path)
            put(DbusMessage.INTERFACE, interfaceName)
            put(DbusMessage.MEMBER, member)
            put(DbusMessage.DESTINATION, destination)
            if (signature.isNotEmpty()) put(DbusMessage.SIGNATURE, signature)
        }
        val body = DbusWriter().apply(write)
        return DbusMessage(type = DbusMessage.CALL, serial = serial, fields = fields, body = body.toByteArray())
    }
}
