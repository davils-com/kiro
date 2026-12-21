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

package com.davils.kiro.ui.data.gantt

internal sealed interface GanttLine {
    val key: String

    data class Group(val name: String) : GanttLine {
        override val key: String get() = "group:$name"
    }

    data class Item(val feature: GanttFeature) : GanttLine {
        override val key: String get() = "feature:${feature.id}"
    }

    companion object {
        fun of(features: List<GanttFeature>): List<GanttLine> = features.flatMapIndexed { index, feature ->
            val previous = features.getOrNull(index - 1)?.group
            val isNewGroup = feature.group.isNotEmpty() && feature.group != previous
            listOfNotNull(Group(name = feature.group).takeIf { isNewGroup }, Item(feature = feature))
        }
    }
}
