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

package com.davils.kiro.application.addon.navigation.menu.internal

import com.davils.kiro.application.addon.navigation.menu.MenuMark
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.core.domain.LiveValue

internal class EntryStatus(
    val enabled: ((WindowHandle) -> LiveValue<Boolean>)? = null,
    val on: ((WindowHandle) -> LiveValue<Boolean>)? = null,
    val mark: MenuMark? = null,
) {
    override fun toString(): String = "EntryStatus(mark=${mark?.name.orEmpty()})"

    companion object {
        val None: EntryStatus = EntryStatus()
    }
}
