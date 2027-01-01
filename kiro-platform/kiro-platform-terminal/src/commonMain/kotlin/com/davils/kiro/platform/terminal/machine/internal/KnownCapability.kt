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

package com.davils.kiro.platform.terminal.machine.internal

internal enum class KnownCapability(val key: String, val value: String?) {
    Name(key = "TN", value = "xterm-256color"),
    Colors(key = "Co", value = "256"),
    ColorsLong(key = "colors", value = "256"),
    Direct(key = "RGB", value = "8/8/8"),
    TrueColor(key = "Tc", value = null),
    Underlines(key = "Smulx", value = "\u001B[4:%p1%dm"),
    UnderlineColor(
        key = "Setulc",
        value = "\u001B[58:2::%p1%{65536}%/%d:%p1%{256}%/%{255}%&%d:%p1%{255}%&%d%;m",
    ),
    Clipboard(key = "Ms", value = "\u001B]52;%p1%s;%p2%s\u0007"),
    CursorShape(key = "Ss", value = "\u001B[%p1%d q"),
    CursorReset(key = "Se", value = "\u001B[2 q"),
    Synchronized(key = "Sync", value = "\u001B[?2026%?%p1%{1}%-%tl%eh%;"),
    ;

    companion object {
        fun of(key: String): KnownCapability? = entries.firstOrNull { known -> known.key == key }
    }
}
