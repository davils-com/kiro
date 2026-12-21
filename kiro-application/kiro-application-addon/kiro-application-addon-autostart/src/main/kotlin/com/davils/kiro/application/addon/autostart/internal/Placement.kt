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

package com.davils.kiro.application.addon.autostart.internal

import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.path.Scheme

internal class Placement(
    val files: FileSystem,
    val appId: String,
    val name: String,
    val launcher: String?,
    val reason: String?,
) {
    val hasMount: Boolean get() = files.mount(AUTOSTART) != null

    override fun toString(): String = "Placement(appId=$appId, hasLauncher=${launcher != null})"

    companion object {
        val AUTOSTART: Scheme = Scheme.of("autostart")
    }
}
