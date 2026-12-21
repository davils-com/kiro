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
