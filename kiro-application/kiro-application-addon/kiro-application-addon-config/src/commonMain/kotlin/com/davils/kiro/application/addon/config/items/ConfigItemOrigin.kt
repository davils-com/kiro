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

package com.davils.kiro.application.addon.config.items

/**
 * Who keeps an item of [ConfigItems], the weakest first: of two items with one name the later one counts.
 *
 * @since 1.0.0
 */
public enum class ConfigItemOrigin {
    /**
     * The machine, in the folder `system://`, where no user changes it.
     *
     * @since 1.0.0
     */
    System,

    /**
     * The user, in the folder `config://`.
     *
     * @since 1.0.0
     */
    User,

    /**
     * The administrator, in the folder `policy://`, above everything of the user.
     *
     * @since 1.0.0
     */
    Policy,
}
