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

/**
 * Names a menu, a top-level value such as `val Sidebar = menuKey("sidebar")`. The id is checked when a menu is
 * described with it.
 *
 * @param id the id, a dotted name in lower case of at most
 *   [com.davils.kiro.application.addon.navigation.Limits.MAX_ID_LENGTH] characters.
 * @return the key.
 * @since 1.0.0
 */
public fun menuKey(id: String): MenuKey = MenuKey(id)
