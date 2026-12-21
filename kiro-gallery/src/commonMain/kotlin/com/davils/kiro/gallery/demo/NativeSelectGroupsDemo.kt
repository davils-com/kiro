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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.davils.kiro.ui.components.nativeselect.NativeSelect

@Composable
internal fun NativeSelectGroupsDemo() {
    var runtime by remember { mutableStateOf("jvm-21") }
    NativeSelect(selected = runtime, onSelectedChange = { chosen -> runtime = chosen }) {
        group(label = "JVM") {
            option(value = "jvm-21", label = "Java 21")
            option(value = "jvm-25", label = "Java 25")
        }
        group(label = "Native") {
            option(value = "linux-x64", label = "Linux x64")
            option(value = "macos-arm64", label = "macOS arm64")
            option(value = "windows-x64", label = "Windows x64, coming soon", enabled = false)
        }
    }
}
