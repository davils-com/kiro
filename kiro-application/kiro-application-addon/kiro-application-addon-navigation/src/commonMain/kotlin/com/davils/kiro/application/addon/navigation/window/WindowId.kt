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

package com.davils.kiro.application.addon.navigation.window

import com.davils.kore.core.identity.UuidV7
import kotlin.jvm.JvmInline

/**
 * The id of a [WindowHandle], a random UUID of version 7, unique for the life of the application.
 *
 * The [WindowRouter] gives each of its windows a new one. A window that the router did not open, such as a test double
 * that renders a shell without a router, takes `WindowId(UuidV7.random())`; the router finds none of its windows by
 * such an id.
 *
 * @property value the UUID.
 * @since 1.0.0
 */
@JvmInline
public value class WindowId(public val value: UuidV7) {
    /**
     * Shows the UUID.
     *
     * @return the id as text.
     * @since 1.0.0
     */
    override fun toString(): String = "WindowId($value)"
}
