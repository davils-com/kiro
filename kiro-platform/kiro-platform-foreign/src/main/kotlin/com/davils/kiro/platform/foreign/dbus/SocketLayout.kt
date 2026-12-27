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

internal sealed class SocketLayout {
    abstract val addressSize: Long
    abstract val pathSize: Int
    abstract val messageSize: Long
    abstract val messageFlags: Long
    abstract val isLong: Boolean
    abstract val controlHeader: Long
    abstract val controlAlignment: Long
    abstract val socketLevel: Int
    abstract val truncated: Int
    abstract val socketType: Int
    abstract val sendFlags: Int
    abstract val receiveFlags: Int
    abstract val again: Int
    abstract val sendTimeout: Int

    val lengthSize: Long get() = Long.SIZE_BYTES.toLong().takeIf { isLong } ?: Int.SIZE_BYTES.toLong()

    object Linux : SocketLayout() {
        override val addressSize: Long = 110
        override val pathSize: Int = 108
        override val messageSize: Long = 56
        override val messageFlags: Long = 48
        override val isLong: Boolean = true
        override val controlHeader: Long = 16
        override val controlAlignment: Long = 8
        override val socketLevel: Int = 1
        override val truncated: Int = 0x8
        override val socketType: Int = 0x0008_0001
        override val sendFlags: Int = 0x4000
        override val receiveFlags: Int = 0x4000_0000
        override val again: Int = 11
        override val sendTimeout: Int = 21
    }

    object Darwin : SocketLayout() {
        override val addressSize: Long = 106
        override val pathSize: Int = 104
        override val messageSize: Long = 48
        override val messageFlags: Long = 44
        override val isLong: Boolean = false
        override val controlHeader: Long = 12
        override val controlAlignment: Long = 4
        override val socketLevel: Int = 0xFFFF
        override val truncated: Int = 0x20
        override val socketType: Int = 1
        override val sendFlags: Int = 0
        override val receiveFlags: Int = 0
        override val again: Int = 35
        override val sendTimeout: Int = 0x1005
    }

    companion object {
        fun of(system: String): SocketLayout? {
            val layouts = mapOf("Linux" to Linux, "Mac" to Darwin)
            return layouts.entries.firstOrNull { [prefix, _] -> system.startsWith(prefix) }?.value
        }
    }
}
