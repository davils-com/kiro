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

package com.davils.kiro.application.addon.navigation.menu

import com.davils.kore.core.validation.validateOrThrow

/**
 * Describes a [Menu], such as `menu(Sidebar) { item(Home); item(Servers, icon = IconKey("server")) }`.
 *
 * @param key the key of the menu.
 * @param block describes the entries.
 * @return the menu.
 * @throws com.davils.kore.core.validation.report.ValidationException if the description breaks a rule; each violation
 *   names its code of [com.davils.kiro.application.addon.navigation.ViolationCodes].
 * @since 1.0.0
 */
public fun menu(key: MenuKey, block: MenuBuilder.() -> Unit): Menu {
    val builder = MenuBuilder()
    builder.block()
    return Menu(key = key, entries = builder.entries()).validateOrThrow(SUBJECT)
}

private const val SUBJECT: String = "menu"
