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

package com.davils.kiro.application.addon.instance.internal

import com.davils.kiro.application.addon.instance.Limits

internal class Bounds(
    val frameBytes: Int = Limits.MAX_FRAME_BYTES,
    val arguments: Int = Limits.MAX_ARGUMENTS,
    val files: Int = Limits.MAX_FILES,
    val links: Int = Limits.MAX_LINKS,
    val forwardsPerSecond: Int = Limits.MAX_FORWARDS_PER_SECOND,
) {
    override fun toString(): String =
        "Bounds(frameBytes=$frameBytes, arguments=$arguments, files=$files, links=$links, " +
            "forwardsPerSecond=$forwardsPerSecond)"
}
