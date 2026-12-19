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

package com.davils.kiro.application.addon.navigation.ui

import com.davils.kiro.application.addon.navigation.ui.internal.BrowserPresentation

/**
 * Describes what the interface of the application has in the browser only, at most once: the path it is served under
 * and the modifier of its window.
 *
 * @param block describes it.
 * @since 1.0.0
 */
public fun InterfaceBuilder.browser(block: BrowserInterfaceBuilder.() -> Unit) {
    platform(builder = BrowserInterfaceBuilder(), block = block, present = ::BrowserPresentation)
}
