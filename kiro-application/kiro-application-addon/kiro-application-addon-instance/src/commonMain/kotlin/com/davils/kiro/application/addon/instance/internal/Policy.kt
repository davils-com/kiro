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

import com.davils.kiro.application.addon.instance.InstanceMode

private const val NONE: String = "none"

internal class Policy(
    val mode: InstanceMode? = null,
    val isForwarding: Boolean? = null,
    val schemes: Set<String>? = null,
    val bounds: Bounds = Bounds(),
) {
    override fun toString(): String =
        "Policy(mode=${mode ?: NONE}, forwarding=${isForwarding ?: NONE}, schemes=${schemes?.size ?: NONE}, " +
            "bounds=$bounds)"
}
