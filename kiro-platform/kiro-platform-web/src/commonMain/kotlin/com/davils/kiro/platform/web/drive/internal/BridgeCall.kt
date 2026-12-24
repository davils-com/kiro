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

package com.davils.kiro.platform.web.drive.internal

import com.davils.kiro.platform.web.bridge.WebBridgeBuilder

internal class BridgeCall(val id: String, val name: String, val text: String) {
    companion object {
        const val LONGEST: Int = 1_048_576

        private const val LONGEST_ID: Int = 16
        private const val PARTS: Int = 3

        fun parse(written: String): BridgeCall? {
            val parts = written.split('\n', limit = PARTS)
            if (written.length > LONGEST || parts.size < PARTS) return null
            val [id, name, text] = parts
            val isNumber = id.length <= LONGEST_ID && id.all { digit -> digit in '0'..'9' }
            val call = BridgeCall(id = id, name = name, text = text)
            return call.takeIf { isNumber && name.length in 1..WebBridgeBuilder.LONGEST }
        }
    }
}
