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
 * What happens when the application starts and a text of a configuration is not valid.
 *
 * @since 1.0.0
 */
public enum class OnInvalidText {
    /**
     * The application does not start.
     *
     * @since 1.0.0
     */
    Refuse,

    /**
     * The configuration starts with its defaults and what is left of its texts. The text stays as it is, cannot be
     * written to and is taken up again once it is valid. A policy that is not valid still refuses the start.
     *
     * @since 1.0.0
     */
    Defaults,
}
