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
 * Why the addon [Autostart] did not carry out [AutostartControl.enable] or [AutostartControl.disable].
 *
 * @since 1.0.0
 */
public enum class AutostartRefusal {
    /**
     * The policy of an administrator sets the autostart to the opposite, or an administrator manages the entry of the
     * system itself.
     *
     * @since 1.0.0
     */
    Policy,

    /**
     * The policy of an administrator locks the autostart, so the user cannot change it.
     *
     * @since 1.0.0
     */
    Locked,

    /**
     * The platform offers no autostart the addon can use, see [AutostartState.Unsupported].
     *
     * @since 1.0.0
     */
    Unsupported,

    /**
     * The system or the storage refused it: the wish could not be kept, the entry could not be written or removed, or
     * the installation is not trusted, see [AutostartState.Broken].
     *
     * @since 1.0.0
     */
    System,
}
