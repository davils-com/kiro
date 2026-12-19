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

package com.davils.kiro.application.addon.config

import com.davils.konfig.store.StoreLimits
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableList
import com.davils.kore.core.naming.NameRule
import com.davils.kore.core.naming.nameRule
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope

private val PROFILE: NameRule = nameRule {
    maxLength = Limits.MAX_PROFILE_LENGTH
    example = "production"
}

/**
 * The validated profiles of an application, as [ProfilesBuilder] describes them.
 *
 * Immutable and thread-safe.
 *
 * @param names the declared profiles.
 * @param active the profiles that are active where no environment variable names others.
 * @property environment the environment variable that names the active profiles, or `null` for none.
 * @since 1.0.0
 */
public class ProfilesConfiguration internal constructor(
    names: List<String>,
    active: List<String>,
    public val environment: String?,
) : Validatable {
    /**
     * The declared profiles.
     *
     * @since 1.0.0
     */
    public val names: List<String> = names.immutableList()

    /**
     * The profiles that are active where no environment variable names others.
     *
     * @since 1.0.0
     */
    public val active: List<String> = active.immutableList()

    override fun ValidationScope.validate() {
        val isNamed = names.all(PROFILE::matches) && names.distinct().size == names.size
        if (!isNamed) fail(::names, "must be distinct lower-case kebab names", ViolationCodes.INVALID_PROFILE)
        val isKnown = names.containsAll(active) && active.distinct().size == active.size
        if (!isKnown) fail(::active, "must be distinct declared profiles", ViolationCodes.UNKNOWN_PROFILE)
        if (active.size > StoreLimits.MAX_PROFILES) {
            fail(::active, "may hold at most ${StoreLimits.MAX_PROFILES}", ViolationCodes.TOO_MANY)
        }
    }

    /**
     * Shows the names.
     *
     * @return the profiles as text.
     * @since 1.0.0
     */
    override fun toString(): String = "ProfilesConfiguration(names=$names, active=$active)"
}
