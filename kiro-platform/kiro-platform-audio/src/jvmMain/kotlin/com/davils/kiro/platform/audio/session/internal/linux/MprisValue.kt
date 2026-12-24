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

package com.davils.kiro.platform.audio.session.internal.linux

import com.davils.kiro.platform.foreign.dbus.DbusWriter
import com.davils.kore.core.annotation.DavilsInternal
import kotlin.time.Duration

internal class MprisValue private constructor(val signature: String, private val write: DbusWriter.() -> Unit) {
    fun writeTo(writer: DbusWriter) {
        writer.variant(signature = signature, write = write)
    }

    override fun toString(): String = "MprisValue($signature)"

    companion object {
        fun text(value: String): MprisValue = MprisValue("s") { string(value) }

        fun path(value: String): MprisValue = MprisValue("o") { string(value) }

        fun texts(values: List<String>): MprisValue = MprisValue("as") { strings(values) }

        fun truth(value: Boolean): MprisValue = MprisValue("b") { boolean(value) }

        fun number(value: Double): MprisValue = MprisValue("d") { double(value) }

        fun time(value: Duration): MprisValue = MprisValue("x") { long(value.inWholeMicroseconds) }

        fun table(values: Map<String, MprisValue>): MprisValue = MprisValue("a{sv}") { write(values) }

        fun DbusWriter.write(values: Map<String, MprisValue>) {
            dictionary(values.mapValues { [_, value] -> value.signature to value.write })
        }
    }
}
