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

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kore.core.naming.NameRule
import com.davils.kore.core.naming.nameRule

internal object Names {
    val DESTINATION: NameRule = nameRule {
        segmentSeparator = '.'
        maxLength = Limits.MAX_ID_LENGTH
        example = "servers.detail"
    }

    val PARAMETER: NameRule = nameRule {
        isStrict = true
        maxLength = Limits.MAX_NAME_LENGTH
        example = "server-id"
    }

    val CODE: NameRule = nameRule {
        segmentSeparator = '.'
        maxLength = Limits.MAX_NAME_LENGTH
        example = "servers.locked"
    }

    fun isRole(role: String): Boolean {
        val isWithinLimit = role.isNotEmpty() && role.length <= Limits.MAX_ROLE_LENGTH
        return isWithinLimit && role.none { character -> character.isWhitespace() || character.isISOControl() }
    }
}
