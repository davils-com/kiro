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

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.code.stacktrace.StackFrame
import com.davils.kiro.ui.code.stacktrace.StackTrace

@Composable
internal fun StackTraceLibraryDemo() {
    StackTrace(
        type = "SocketTimeoutException",
        message = "Read timed out after 30000 ms",
        frames = listOf(
            StackFrame(function = "InventoryClient.reserve", file = "InventoryClient.kt", line = 57, column = 21),
            StackFrame(function = "HttpClient.execute", file = "HttpClient.kt", line = 191, isLibrary = true),
            StackFrame(function = "HttpSend.intercept", file = "HttpSend.kt", line = 104, isLibrary = true),
            StackFrame(function = "SocketChannel.read", file = "SocketChannel.kt", line = 63, isLibrary = true),
            StackFrame(function = "CheckoutService.confirm", file = "CheckoutService.kt", line = 34, column = 13),
        ),
        modifier = Modifier.width(560.dp),
    )
}
