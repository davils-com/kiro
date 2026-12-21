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

package com.davils.kiro.application.addon.system

/**
 * Why the addon [System] refused an inhibitor.
 *
 * @since 1.0.0
 */
public enum class InhibitRefusal {
    /**
     * The application or the settings of an administrator do not allow the kind; every kind is refused unless it is
     * allowed.
     *
     * @since 1.0.0
     */
    Policy,

    /**
     * The platform cannot hold the kind; [SystemSession.capabilities] says so.
     *
     * @since 1.0.0
     */
    Unsupported,

    /**
     * The system refused it, or the addon stopped.
     *
     * @since 1.0.0
     */
    System,

    /**
     * The timeout is not positive or longer than the policy allows, or too many inhibitors are held.
     *
     * @since 1.0.0
     */
    Limit,
}
