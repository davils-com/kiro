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

package com.davils.kiro.application.addon.navigation.stack

import com.davils.kiro.application.addon.navigation.route.Section
import kotlinx.coroutines.flow.StateFlow

/**
 * The sections of an entry, such as tabs, each with a [PageRouter] and a back stack of its own. Every section is
 * opened with its start route when the entry is created, and closed with the entry.
 *
 * Thread-safe.
 *
 * @since 1.0.0
 */
public interface SectionRouter {
    /**
     * The sections, in the order they were declared.
     *
     * @since 1.0.0
     */
    public val sections: List<Section>

    /**
     * The section shown, the first one at first.
     *
     * @since 1.0.0
     */
    public val selected: StateFlow<Section>

    /**
     * Returns the router of [section].
     *
     * @param section one of [sections].
     * @return its router.
     * @throws IllegalArgumentException if [section] is none of [sections].
     * @since 1.0.0
     */
    public fun pages(section: Section): PageRouter

    /**
     * Shows [section]; its stack stays as it was.
     *
     * @param section one of [sections].
     * @throws IllegalArgumentException if [section] is none of [sections].
     * @since 1.0.0
     */
    public fun select(section: Section)
}
