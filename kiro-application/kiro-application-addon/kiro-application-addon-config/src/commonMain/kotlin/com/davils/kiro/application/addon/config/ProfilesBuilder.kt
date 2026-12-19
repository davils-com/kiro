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

package com.davils.kiro.application.addon.config

import com.davils.kore.core.annotation.DavilsDsl
import com.davils.kore.core.dsl.ValidatingBuilder

/**
 * Describes which of the declared profiles are active.
 *
 * Not thread-safe: a builder is used only while its block runs.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class ProfilesBuilder internal constructor(private val names: List<String>) :
    ValidatingBuilder<ProfilesConfiguration>() {
    private val active: MutableList<String> = mutableListOf()

    override val subject: String get() = "profiles"

    /**
     * The environment variable that names the active profiles, separated by commas, such as `STUDIO_PROFILE`; `null`,
     * the default, for none. It replaces [active]. A name that is not declared refuses the start, so that a typing
     * error never starts the application with other settings than meant.
     *
     * @since 1.0.0
     */
    public var environment: String? = null
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * Activates profiles where no environment variable does, a later one above an earlier one; none by default.
     *
     * @param names the profiles, each of them declared.
     * @since 1.0.0
     */
    public fun active(vararg names: String) {
        checkOpen()
        active += names
    }

    override fun assemble(): ProfilesConfiguration =
        ProfilesConfiguration(names = names, active = active.toList(), environment = environment)
}
