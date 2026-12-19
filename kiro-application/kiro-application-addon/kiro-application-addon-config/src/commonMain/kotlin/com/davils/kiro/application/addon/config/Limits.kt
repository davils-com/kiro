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

/**
 * The hard limits of the addon [Config], next to those of konfig. What breaks one is refused, never truncated.
 *
 * @since 1.0.0
 */
public object Limits {
    /**
     * The longest name of a profile, in characters.
     *
     * @since 1.0.0
     */
    public const val MAX_PROFILE_LENGTH: Int = 64
}
