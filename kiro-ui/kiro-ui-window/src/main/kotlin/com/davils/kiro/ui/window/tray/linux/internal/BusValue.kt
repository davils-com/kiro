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

import com.davils.kiro.platform.foreign.dbus.DbusWriter
import com.davils.kore.core.annotation.DavilsInternal

private const val NULL: Char = '\u0000'

private const val POINTER: Int = 4

internal class BusValue private constructor(
    private val signature: String,
    private val value: Any,
    private val write: DbusWriter.() -> Unit,
) {
    val entry: Pair<String, DbusWriter.() -> Unit> get() = signature to write

    fun writeTo(writer: DbusWriter) {
        writer.variant(signature = signature, write = write)
    }

    override fun equals(other: Any?): Boolean =
        other is BusValue && signature == other.signature && value == other.value

    override fun hashCode(): Int = listOf(signature, value).hashCode()

    override fun toString(): String = "BusValue($signature)"

    companion object {
        fun text(value: String): BusValue {
            val plain = value.filterNot { character -> character == NULL }
            return BusValue(signature = "s", value = plain) { string(plain) }
        }

        fun path(value: String): BusValue = BusValue(signature = "o", value = value) { string(value) }

        fun number(value: Int): BusValue = BusValue(signature = "i", value = value) { int(value) }

        fun count(value: Int): BusValue = BusValue(signature = "u", value = value) { int(value) }

        fun truth(value: Boolean): BusValue = BusValue(signature = "b", value = value) { boolean(value) }

        fun texts(value: List<String>): BusValue = BusValue(signature = "as", value = value) { strings(value) }

        fun shortcut(keys: List<String>): BusValue =
            BusValue(signature = "aas", value = keys) { array(POINTER) { strings(keys) } }

        fun pixmaps(value: List<TrayPixmap>): BusValue =
            BusValue(signature = "a(iiay)", value = value) { pixmapsOf(value) }

        fun toolTip(title: String): BusValue {
            val plain = title.filterNot { character -> character == NULL }
            return BusValue(signature = "(sa(iiay)ss)", value = plain) {
                struct {
                    string("")
                    pixmapsOf(emptyList())
                    string(plain)
                    string("")
                }
            }
        }

        private fun DbusWriter.pixmapsOf(value: List<TrayPixmap>) {
            array(Long.SIZE_BYTES) { value.forEach { pixmap -> pixmap.write(this) } }
        }
    }
}
