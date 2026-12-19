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

package com.davils.kiro.application.core.translation

import com.davils.kiro.translation.core.format.Formats
import kotlinx.coroutines.flow.StateFlow

/**
 * The language of an application; the extension an addon hands [ApplicationTranslations].
 *
 * Thread-safe.
 *
 * @since 1.0.0
 */
public interface ApplicationTranslation {
    /**
     * The language and the formats the application speaks now. It has a value before the addon starts, so that a splash
     * screen speaks the language of the user as well.
     *
     * @since 1.0.0
     */
    public val formats: StateFlow<Formats>
}
