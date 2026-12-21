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

package com.davils.kiro.gallery.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.code.packageinfo.PackageChange
import com.davils.kiro.ui.code.packageinfo.PackageInfo

@Composable
internal fun PackageInfoChangesDemo() {
    Column(modifier = Modifier.width(420.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PackageInfo(name = "kotlin", currentVersion = "2.1.21", newVersion = "2.2.0", change = PackageChange.Major)
        PackageInfo(name = "ktor", currentVersion = "3.1.3", newVersion = "3.2.0", change = PackageChange.Minor)
        PackageInfo(name = "okio", currentVersion = "3.11.0", newVersion = "3.11.1", change = PackageChange.Patch)
        PackageInfo(name = "kotlinx-io", newVersion = "0.7.0", change = PackageChange.Added)
        PackageInfo(name = "commons-logging", currentVersion = "1.3.5", change = PackageChange.Removed)
    }
}
