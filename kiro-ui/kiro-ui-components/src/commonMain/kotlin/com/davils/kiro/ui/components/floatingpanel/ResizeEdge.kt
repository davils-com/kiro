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

package com.davils.kiro.ui.components.floatingpanel

internal enum class ResizeEdge(val horizontal: Int, val vertical: Int) {
    Top(horizontal = 0, vertical = -1),
    Bottom(horizontal = 0, vertical = 1),
    Start(horizontal = -1, vertical = 0),
    End(horizontal = 1, vertical = 0),
    TopStart(horizontal = -1, vertical = -1),
    TopEnd(horizontal = 1, vertical = -1),
    BottomStart(horizontal = -1, vertical = 1),
    BottomEnd(horizontal = 1, vertical = 1),
    ;

    val isCorner: Boolean
        get() = horizontal != 0 && vertical != 0
}
