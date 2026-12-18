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

package com.davils.kiro.application.addon.navigation.stack.internal

import com.davils.kiro.application.addon.navigation.ViolationCodes
import com.davils.kiro.application.addon.navigation.route.Presentation
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope

internal class RouterSettings(val fallback: Target?, val starts: List<Target>) : Validatable {
    override fun ValidationScope.validate() {
        val fallbackDestination = fallback?.destination
        val isFallbackPublic = fallbackDestination?.roles.isNullOrEmpty()
        if (!isFallbackPublic) fail("must need no role for its fallback", ViolationCodes.FALLBACK_REQUIRES_ROLE)
        val isFallbackPage = fallbackDestination == null || fallbackDestination.presentation == Presentation.Page
        if (!isFallbackPage) fail("must show its fallback as a page", ViolationCodes.INVALID_PRESENTATION)
        val areStartsPublic = starts.all { start -> start.destination.roles.isEmpty() }
        if (!areStartsPublic) fail("must need no role for a start", ViolationCodes.START_REQUIRES_ROLE)
    }

    override fun toString(): String = "RouterSettings(fallback=${fallback != null}, starts=${starts.size})"
}
