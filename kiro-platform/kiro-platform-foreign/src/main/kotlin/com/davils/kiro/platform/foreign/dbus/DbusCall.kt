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

package com.davils.kiro.platform.foreign.dbus

import com.davils.kore.core.annotation.DavilsInternal

/**
 * A call of a method on the bus.
 *
 * @property destination the name of the service.
 * @property path the path of the object.
 * @property interfaceName the interface of the method.
 * @property member the name of the method.
 * @property signature the types of the arguments, empty for none.
 * @property fds the descriptors the arguments of the type `h` name by their index; the caller still owns them.
 * @property write writes the arguments.
 * @constructor Describes the call.
 * @since 1.0.0
 */
@DavilsInternal
public class DbusCall(
    public val destination: String,
    public val path: String,
    public val interfaceName: String,
    public val member: String,
    public val signature: String = "",
    public val fds: List<UnixFd> = emptyList(),
    public val write: DbusWriter.() -> Unit = {},
) {
    /**
     * Writes the call as a message.
     *
     * @param serial the number the reply names.
     * @return the message.
     * @since 1.0.0
     */
    public fun message(serial: Int): DbusMessage {
        val fields = buildMap {
            this[DbusMessage.PATH] = path
            this[DbusMessage.INTERFACE] = interfaceName
            this[DbusMessage.MEMBER] = member
            this[DbusMessage.DESTINATION] = destination
            if (signature.isNotEmpty()) this[DbusMessage.SIGNATURE] = signature
            if (fds.isNotEmpty()) this[DbusMessage.UNIX_FDS] = fds.size
        }
        val writer = DbusWriter().apply(write)
        val body = writer.toByteArray()
        return DbusMessage(type = DbusMessage.CALL, serial = serial, fields = fields, body = body, fds = fds)
    }
}
