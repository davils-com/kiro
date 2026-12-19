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

package com.davils.kiro.application.addon.shortcut.dispatch.internal

import com.davils.kiro.application.addon.shortcut.action.ShortcutAction

internal interface KeymapObserver {
    fun started(action: ShortcutAction) = Unit

    fun denied(action: ShortcutAction) = Unit

    fun failed(action: ShortcutAction, cause: Throwable) = Unit

    fun failed(call: String, cause: Throwable) = Unit

    fun misplaced(action: ShortcutAction) = Unit

    companion object {
        val NONE: KeymapObserver = object : KeymapObserver {
            override fun toString(): String = "None"
        }
    }
}
