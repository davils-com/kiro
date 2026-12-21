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
 * How far the network of the system reaches.
 *
 * @since 1.0.0
 */
public enum class Connectivity {
    /**
     * There is no network.
     *
     * @since 1.0.0
     */
    Offline,

    /**
     * Only a local network, or the internet behind a portal.
     *
     * @since 1.0.0
     */
    Limited,

    /**
     * The internet.
     *
     * @since 1.0.0
     */
    Online,

    /**
     * The system does not tell it, or it is not known yet.
     *
     * @since 1.0.0
     */
    Unknown,
}
