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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.application.addon.config.internal

import com.davils.kiro.application.addon.config.ProfilesConfiguration
import com.davils.knot.environment.Environment
import com.davils.konfig.store.StoreLimits
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.text.SafeText

internal object ActiveProfiles {
    fun of(profiles: ProfilesConfiguration, environment: Environment): List<String> {
        val variable = profiles.environment
        val text = variable?.let(environment::variable) ?: return profiles.active
        return named(text = text, variable = variable, profiles = profiles)
    }

    private fun named(text: String, variable: String, profiles: ProfilesConfiguration): List<String> {
        val parts = text.split(',').map(String::trim)
        val named = parts.filter(String::isNotEmpty)
        val unknown = named.firstOrNull { name -> name !in profiles.names }
        check(unknown == null) {
            "$variable names the profile ${SafeText.quoted(unknown.orEmpty())}, which is not declared"
        }
        val isPossible = named.distinct().size == named.size && named.size <= StoreLimits.MAX_PROFILES
        check(isPossible) { "$variable names a profile twice or more than ${StoreLimits.MAX_PROFILES}" }
        return named
    }
}
