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

package com.davils.kiro.application.addon.navigation.ui

import androidx.compose.runtime.Immutable
import com.davils.kaddon.core.StartFailure
import com.davils.kaddon.core.addon.AddonId
import com.davils.kaddon.core.addon.AddonState
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableMap

/**
 * How far the start of an application is, as a [StartScreen] shows it.
 *
 * Immutable.
 *
 * @param addons the states of the addons of the application by their ids.
 * @property failure why the application did not start, or `null` while it has not failed.
 * @property onClose shuts the application down, also in the middle of its start; a screen calls it when the user closes
 *   it.
 * @since 1.0.0
 */
@Immutable
@OptIn(DavilsInternal::class)
public class ApplicationStart(
    addons: Map<AddonId, AddonState>,
    public val failure: StartFailure? = null,
    public val onClose: () -> Unit = {},
) {
    /**
     * The states of the addons of the application by their ids, in the order they start.
     *
     * @since 1.0.0
     */
    public val addons: Map<AddonId, AddonState> = addons.immutableMap()

    /**
     * The share of the addons that run, from `0` to `1`.
     *
     * @since 1.0.0
     */
    public val progress: Float
        get() {
            if (addons.isEmpty()) return 0f
            val running = addons.values.count { state -> state == AddonState.Running }
            return running.toFloat() / addons.size
        }

    /**
     * Shows the number of addons, the progress and whether the start failed.
     *
     * @return the start as text.
     * @since 1.0.0
     */
    override fun toString(): String =
        "ApplicationStart(addons=${addons.size}, progress=$progress, isFailed=${failure != null})"
}
