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

package com.davils.kiro.application.addon.navigation.route

import com.davils.kore.core.annotation.DavilsDsl

/**
 * Describes the sections of a destination, in the order they are shown. The rules are checked when the destination
 * is built: at most [com.davils.kiro.application.addon.navigation.Limits.MAX_SECTIONS] sections, each opening a
 * different page destination that has no sections of its own.
 *
 * Not thread-safe; it lives for one call of `sections { }`.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class SectionsBuilder internal constructor() {
    internal val sections: MutableList<Section> = mutableListOf()

    /**
     * Declares a section that opens [start] of [destination].
     *
     * @param R the class of the route.
     * @param destination the destination of the first entry of the section.
     * @param start the route of the first entry of the section.
     * @return the section.
     * @since 1.0.0
     */
    public fun <R : Route> section(destination: Destination<R, *>, start: R): Section {
        val section = Section(destination = destination, start = start)
        sections += section
        return section
    }
}
