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

/**
 * Whether the application starts at the login of the user, as the addon [Autostart] found and left the entry of the
 * system; what a platform cannot tell or do is a state of its own, never left out.
 *
 * @since 1.0.0
 */
public sealed interface AutostartState {
    /**
     * The entry is there and points to this installation.
     *
     * @since 1.0.0
     */
    public object Enabled : AutostartState {
        override fun toString(): String = "Enabled"
    }

    /**
     * There is no entry.
     *
     * @since 1.0.0
     */
    public object Disabled : AutostartState {
        override fun toString(): String = "Disabled"
    }

    /**
     * The entry is there, but the user turned it off in the system, such as in the Task Manager of Windows, in the
     * settings of the desktop on Linux or in the background portal of Flatpak. The addon leaves it so unless the policy
     * enables the autostart.
     *
     * @since 1.0.0
     */
    public object DisabledByUser : AutostartState {
        override fun toString(): String = "DisabledByUser"
    }

    /**
     * macOS registered the login item and waits for the user to approve it in the settings of the system.
     *
     * @since 1.0.0
     */
    public object AwaitingApproval : AutostartState {
        override fun toString(): String = "AwaitingApproval"
    }

    /**
     * An administrator manages the autostart outside of the application, such as through a value below
     * `HKEY_LOCAL_MACHINE`; the addon changes nothing.
     *
     * @since 1.0.0
     */
    public object Managed : AutostartState {
        override fun toString(): String = "Managed"
    }

    /**
     * The platform offers no autostart the addon can use.
     *
     * @property reason why.
     * @since 1.0.0
     */
    public class Unsupported internal constructor(public val reason: UnsupportedReason) : AutostartState {
        override fun equals(other: Any?): Boolean = other is Unsupported && other.reason == reason

        override fun hashCode(): Int = reason.hashCode()

        override fun toString(): String = "Unsupported($reason)"
    }

    /**
     * The entry could not be brought to the wish; the health of the addon is degraded until it can.
     *
     * @property failure why.
     * @since 1.0.0
     */
    public class Broken internal constructor(public val failure: AutostartFailure) : AutostartState {
        override fun equals(other: Any?): Boolean = other is Broken && other.failure == failure

        override fun hashCode(): Int = failure.hashCode()

        override fun toString(): String = "Broken($failure)"
    }
}
