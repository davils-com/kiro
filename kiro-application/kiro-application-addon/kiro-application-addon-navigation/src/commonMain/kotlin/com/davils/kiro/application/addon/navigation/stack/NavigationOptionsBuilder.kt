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

import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kore.core.annotation.DavilsDsl

/**
 * Describes the [NavigationOptions] of one navigation.
 *
 * Not thread-safe; it lives for one call.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class NavigationOptionsBuilder internal constructor() {
    private var pop: PopUpTo? = null

    /**
     * The launch mode; [Launch.Push] by default.
     *
     * @since 1.0.0
     */
    public var launch: Launch = Launch.Push

    /**
     * Closes the entries above the topmost entry of [destination] first, and that entry as well when [isInclusive];
     * replaces a pop declared before.
     *
     * @param destination the destination to pop up to.
     * @param isInclusive whether the entry of [destination] is closed too.
     * @since 1.0.0
     */
    public fun popUpTo(destination: Destination<*, *>, isInclusive: Boolean = false) {
        pop = PopUpTo(destination = destination, isInclusive = isInclusive)
    }

    internal fun build(): NavigationOptions = NavigationOptions(launch = launch, popUpTo = pop)
}
