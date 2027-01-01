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

package com.davils.kiro.application.addon.navigation.appearance

import com.davils.kiro.application.addon.navigation.appearance.internal.AlwaysRead
import kotlinx.coroutines.flow.StateFlow

/**
 * The [Appearance] of an application: what it is now and the way to change it, such as from a switch for the dark
 * theme.
 *
 * Thread-safe.
 *
 * @since 1.0.0
 */
public interface AppearanceState {
    /**
     * The appearance.
     *
     * @since 1.0.0
     */
    public val value: StateFlow<Appearance>

    /**
     * Whether [value] is what was kept: `false` while an addon still reads it, such as from a file, and `true` from
     * then on. It is `true` from the beginning for an appearance nobody keeps.
     *
     * @since 1.0.0
     */
    public val settled: StateFlow<Boolean> get() = AlwaysRead

    /**
     * What an administrator enforces, so that a switch for it is shown disabled.
     *
     * @since 1.0.0
     */
    public val enforcement: StateFlow<AppearanceEnforcement>

    /**
     * Changes the appearance and keeps it, where an addon keeps it.
     *
     * @param transform returns the new appearance from the current one; it may run twice.
     * @return whether it changed; `false` when a value is enforced or could not be kept.
     * @since 1.0.0
     */
    public suspend fun change(transform: (Appearance) -> Appearance): Boolean
}
