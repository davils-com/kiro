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

package com.davils.kiro.platform.web.drive.internal.remote

internal enum class RemoteEvent {
    Ready,
    Moved,
    Loaded,
    Titled,
    Progressed,
    Remembered,
    Failed,
    Called,
    Offered,
    Asked,
    Decide,
    Wished,
    Wanted,
    Evaluated,
    Searched,
    Shared,
    Painted,
    Pointed,
    Left,
    Writing,
    Menu,
    MenuClosed,
    Focused,
    Renamed,
    Pressed,
    ;

    val code: Int get() = ordinal + 1

    companion object {
        private val known: Map<Int, RemoteEvent> = entries.associateBy(RemoteEvent::code)

        fun of(code: Int): RemoteEvent? = known[code]
    }
}
