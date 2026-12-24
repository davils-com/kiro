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

package com.davils.kiro.platform.foreign.macos

import com.davils.kore.core.annotation.DavilsInternal
import java.lang.foreign.MemorySegment

/**
 * A method Kiro adds to a class of its own.
 *
 * @property message the selector.
 * @property types the type encoding, such as `v@:@`.
 * @property function the implementation, whose first two arguments are the receiver and the selector.
 * @since 1.0.0
 */
@DavilsInternal
public class ObjectiveMethod(
    public val message: String,
    public val types: String,
    public val function: MemorySegment,
) {
    override fun toString(): String = "ObjectiveMethod(message=$message, types=$types)"
}
