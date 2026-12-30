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

package com.davils.kiro.application.addon.navigation.stack.internal

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.route.RouteLink

internal fun TargetRouter.links(): List<RouteLink> {
    val entries = stack.value.entries
    val covered = holding.engaged.firstOrNull()?.covered
    val kept = entries.takeWhile { entry -> covered == null || entry.id in covered }.ifEmpty { entries }
    val links = kept.map { entry -> entry.target.linkOf() }.takeWhile { link -> link != null }
    return links.filterNotNull().take(Limits.MAX_STACK_DEPTH)
}
