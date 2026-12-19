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

package com.davils.kiro.application.addon.navigation.ui.internal

private const val SECURE: String = "https://"

private const val SLASH: String = "/"

internal fun isFontAddress(address: String?): Boolean {
    if (address == null) return true
    val isPath = address.startsWith(SLASH) && !address.startsWith(SLASH + SLASH)
    val isSecure = address.startsWith(SECURE) && address.length > SECURE.length + 1
    val isClean = address.none { character -> character.isWhitespace() || character.isISOControl() }
    return (isPath || isSecure) && isClean && address.endsWith(SLASH)
}
