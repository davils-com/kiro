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

package com.davils.kiro.application.addon.autostart

import com.davils.kiro.application.addon.autostart.internal.AutostartPlatform
import com.davils.kiro.application.addon.autostart.internal.Launchers
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope

private val AppIds: Regex = Regex("[A-Za-z0-9][A-Za-z0-9._-]*")

/**
 * The validated description of the addon [Autostart], made by [AutostartBuilder].
 *
 * Immutable and safe to share between threads.
 *
 * @property launcher the absolute path of the program the entry starts, or `null` when the application names none.
 * @property appId the id that names the entry, or `null` for the name of the application.
 * @property name the name an entry shows, or `null` for the name of the application.
 * @property reason the reason the background portal of Flatpak shows, or `null` for none.
 * @property isEnabledByDefault whether the application starts at login while neither the user nor the policy said
 * otherwise.
 * @property platform the platform a test hands in, or `null` for the one the application runs on.
 * @since 1.0.0
 */
public class AutostartConfiguration internal constructor(
    public val launcher: String?,
    public val appId: String?,
    public val name: String?,
    public val reason: String?,
    public val isEnabledByDefault: Boolean,
    internal val platform: AutostartPlatform?,
) : Validatable {
    override fun ValidationScope.validate() {
        val path = launcher
        if (path != null && !Launchers.isValid(path)) {
            val message = "must be an absolute, normalized path of at most ${Limits.MAX_LAUNCHER} characters"
            fail(::launcher, message, ViolationCodes.INVALID_LAUNCHER)
        }
        val id = appId
        if (id != null && (id.length > Limits.MAX_APP_ID || !AppIds.matches(id))) {
            val message = "must be at most ${Limits.MAX_APP_ID} letters, digits, dots, hyphens and underscores"
            fail(::appId, message, ViolationCodes.INVALID_APP_ID)
        }
        if (!isText(name, Limits.MAX_NAME)) {
            fail(::name, "must be at most ${Limits.MAX_NAME} characters", ViolationCodes.INVALID_NAME)
        }
        if (!isText(reason, Limits.MAX_REASON)) {
            fail(::reason, "must be at most ${Limits.MAX_REASON} characters", ViolationCodes.INVALID_REASON)
        }
    }

    /**
     * Shows which values are set, never a path, a name or a reason.
     *
     * @return the configuration as text.
     * @since 1.0.0
     */
    override fun toString(): String =
        "AutostartConfiguration(hasLauncher=${launcher != null}, hasAppId=${appId != null}, " +
            "isEnabledByDefault=$isEnabledByDefault)"

    private fun isText(text: String?, limit: Int): Boolean =
        text?.let { found -> found.isNotBlank() && found.length <= limit && Launchers.isPrintable(found) } ?: true
}
