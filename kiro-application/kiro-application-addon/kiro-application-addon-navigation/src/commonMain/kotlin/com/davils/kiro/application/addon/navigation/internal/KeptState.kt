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

package com.davils.kiro.application.addon.navigation.internal

import com.davils.kaddon.core.extension.Extensions
import com.davils.kiro.application.addon.navigation.appearance.AppearanceState
import com.davils.kiro.application.addon.navigation.state.SnapshotStore
import com.davils.kiro.application.addon.navigation.theme.internal.ThemeShelf

internal class KeptState(
    private val stores: Extensions<SnapshotStore>,
    val appearances: Extensions<AppearanceState>,
    val themes: ThemeShelf,
) {
    val store: SnapshotStore?
        get() {
            val extension = stores.values.value.firstOrNull()
            return extension?.value
        }
}
