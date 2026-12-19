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

package com.davils.kiro.application.addon.desktop.tray

/**
 * Entries an addon adds to the menu of the tray; the extension it hands
 * [com.davils.kiro.application.addon.desktop.TrayEntries].
 *
 * @since 1.0.0
 */
public fun interface TrayEntry {
    /**
     * Declares the entries. It runs again when a state it reads changes; when it throws, its failure is contained and
     * reported, and the menu shows without the rest of its entries.
     *
     * @since 1.0.0
     */
    public fun TrayMenuScope.describe()
}
