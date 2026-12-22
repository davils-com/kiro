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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.foreign.dbus

import com.davils.kore.core.annotation.DavilsInternal

/**
 * What an application asks the desktop portal for, a method that ends in the answer of a person.
 *
 * @property interfaceName the interface of the portal, such as `org.freedesktop.portal.FileChooser`.
 * @property member the method.
 * @property signature the types of the arguments before the options.
 * @property options the type and the writer of every option by its name, without the token of the request.
 * @property write writes the arguments before the options.
 * @since 1.0.0
 */
@DavilsInternal
public class PortalRequest(
    public val interfaceName: String,
    public val member: String,
    public val signature: String,
    public val options: Map<String, Pair<String, DbusWriter.() -> Unit>>,
    public val write: DbusWriter.() -> Unit,
) {
    override fun toString(): String = "PortalRequest($member)"
}
