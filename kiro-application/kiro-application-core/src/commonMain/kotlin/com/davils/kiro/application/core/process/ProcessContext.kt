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

package com.davils.kiro.application.core.process

import com.davils.knot.shutdown.Shutdown

/**
 * What an application offers the tie that a [ProcessProvider] makes.
 *
 * Used only while [ProcessProvider.bind] runs.
 *
 * @property shutdown the coordinated shutdown of the application.
 * @since 1.0.0
 */
public class ProcessContext internal constructor(
    public val shutdown: Shutdown,
    private val refuse: (property: String) -> Unit,
) {
    /**
     * Reports that the block of the tie replaced [property], which the application decides itself. The description is
     * refused with [RESERVED][com.davils.kiro.application.core.ViolationCodes.RESERVED] under `process`, together with
     * every other problem.
     *
     * @param property the name of the value, such as `fatalErrors`.
     * @since 1.0.0
     */
    public fun reserved(property: String) {
        refuse(property)
    }

    /**
     * Shows the shutdown.
     *
     * @return the context as text.
     * @since 1.0.0
     */
    override fun toString(): String = "ProcessContext($shutdown)"
}
