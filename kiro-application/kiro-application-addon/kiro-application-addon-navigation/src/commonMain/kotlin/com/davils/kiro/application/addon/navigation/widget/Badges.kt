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

package com.davils.kiro.application.addon.navigation.widget

import com.davils.kiro.application.addon.navigation.menu.Badge

/**
 * Returns the text a menu shows for [badge]: the number of a count, a dot for a dot and the text of a text badge.
 *
 * @param badge the badge.
 * @return its text.
 * @since 1.0.0
 */
public fun badgeText(badge: Badge): String = when (badge) {
    is Badge.Count -> badge.value.toString()
    Badge.Dot -> "\u2022"
    is Badge.Text -> badge.text
}
