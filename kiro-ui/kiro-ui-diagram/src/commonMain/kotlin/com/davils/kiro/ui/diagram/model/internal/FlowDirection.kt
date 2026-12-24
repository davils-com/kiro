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

package com.davils.kiro.ui.diagram.model.internal

internal enum class FlowDirection(val isSideways: Boolean, val isBackward: Boolean) {
    Down(isSideways = false, isBackward = false),
    Up(isSideways = false, isBackward = true),
    Right(isSideways = true, isBackward = false),
    Left(isSideways = true, isBackward = true),
    ;

    companion object {
        private val Names: Map<String, FlowDirection> =
            mapOf("TB" to Down, "TD" to Down, "BT" to Up, "LR" to Right, "RL" to Left)

        fun of(name: String): FlowDirection? = Names[name]
    }
}
