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
internal fun StackTraceDemo() {
    StackTrace(
        type = "IllegalStateException",
        message = "Order 4711 was already shipped and cannot be cancelled",
        frames = listOf(
            StackFrame(function = "OrderService.cancel", file = "OrderService.kt", line = 88, column = 17),
            StackFrame(function = "OrderRoutes.delete", file = "OrderRoutes.kt", line = 42, column = 9),
            StackFrame(function = "Application.module", file = "Application.kt", line = 21, column = 5),
        ),
        modifier = Modifier.width(560.dp),
    )
}
