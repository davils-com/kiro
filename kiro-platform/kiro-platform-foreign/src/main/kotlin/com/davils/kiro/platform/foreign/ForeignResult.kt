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
@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.foreign

import com.davils.kore.core.annotation.DavilsInternal

/**
 * What a native function returned, with the reason the system keeps when it failed.
 *
 * @property value the result.
 * @property error the last error of the system, which means something only when [value] tells a failure.
 * @constructor Holds the result.
 * @since 1.0.0
 */
@DavilsInternal
public class ForeignResult(public val value: Int, public val error: Int) {
    /**
     * Shows both numbers.
     *
     * @return the result as text.
     * @since 1.0.0
     */
    override fun toString(): String = "ForeignResult(value=$value, error=$error)"
}
