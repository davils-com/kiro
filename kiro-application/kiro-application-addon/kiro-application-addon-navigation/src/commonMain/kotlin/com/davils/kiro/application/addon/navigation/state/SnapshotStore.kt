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

package com.davils.kiro.application.addon.navigation.state

/**
 * Keeps the text of a [NavigationSnapshot] between runs, such as in a file of the application or in the local
 * storage of the browser; the navigation itself reads and writes nothing.
 *
 * Both functions run under the store timeout of the navigation, and a failure is contained.
 *
 * @since 1.0.0
 */
public interface SnapshotStore {
    /**
     * Loads the text that [save] kept last.
     *
     * @return the text; `null` when there is none.
     * @since 1.0.0
     */
    public suspend fun load(): String?

    /**
     * Keeps [text], replacing what was kept before.
     *
     * @param text the text of the snapshot.
     * @since 1.0.0
     */
    public suspend fun save(text: String)
}
