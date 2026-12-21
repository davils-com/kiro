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

package com.davils.kiro.ui.code.fixture

import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.code.packageinfo.PackageDependency
import com.davils.kiro.ui.code.packageinfo.PackageInfoStyles
import com.davils.kiro.ui.core.Theme

internal fun packageSamples(theme: Theme): List<ValueSample> {
    val style = PackageInfoStyles.Default.resolve(theme)
    val dependency = PackageDependency(name = "kotlinx-coroutines-core", version = "1.10.2")
    return listOf(
        ValueSample(
            name = "PackageInfoStyle",
            value = style,
            copy = style.copy(),
            changed = style.copy(gap = 1.dp),
        ),
        ValueSample(
            name = "PackageDependency",
            value = dependency,
            copy = dependency.copy(),
            changed = dependency.copy(version = null),
        ),
    )
}
