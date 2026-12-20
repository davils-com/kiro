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
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.davils.kiro.ui.components.inputotp.InputOtp

private const val LENGTH: Int = 6
private const val HALF: Int = 3

@Composable
internal fun InputOTPDemo() {
    var code by remember { mutableStateOf("") }
    val named = Modifier.semantics { contentDescription = "Code" }
    InputOtp(value = code, onValueChange = { typed -> code = typed }, length = LENGTH, modifier = named) {
        group(0 until HALF)
        separator()
        group(HALF until LENGTH)
    }
}
