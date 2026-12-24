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

package com.davils.kiro.platform.foreign

import com.davils.kore.core.annotation.DavilsInternal

/**
 * Builds on something that was opened before and gives it back when that fails for any reason, a cancellation and an
 * error of the JVM included.
 *
 * @param T the type of what is built.
 * @param release gives back what was opened before.
 * @param block builds on it.
 * @return what was built, which owns what was opened from now on.
 * @since 1.0.0
 */
@DavilsInternal
public inline fun <T> builtOn(release: () -> Unit, block: () -> T): T {
    var isBuilt = false
    try {
        val built = block()
        isBuilt = true
        return built
    } finally {
        if (!isBuilt) release()
    }
}
