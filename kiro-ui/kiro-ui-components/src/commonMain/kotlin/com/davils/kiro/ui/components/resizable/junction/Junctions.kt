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

package com.davils.kiro.ui.components.resizable.junction

internal fun junctionsOf(
    crossings: List<Crossing>,
    joined: Set<Set<HandleActions>> = emptySet(),
    lead: Set<HandleActions> = emptySet(),
): List<Junction> {
    val groups = crossings.fold(emptyList<List<Crossing>>()) { known, crossing ->
        val group = known.firstOrNull { members -> isMember(crossing = crossing, members = members, joined = joined) }
        known.minusElement(group.orEmpty()).plusElement(group.orEmpty() + crossing)
    }
    return groups.map { members -> junctionOf(members = members, lead = lead) }
}

private fun isMember(crossing: Crossing, members: List<Crossing>, joined: Set<Set<HandleActions>>): Boolean =
    members.any { member -> bondOf(from = member, to = crossing)?.lines in joined }

private fun junctionOf(members: List<Crossing>, lead: Set<HandleActions>): Junction {
    val first = members.firstOrNull { member -> member.lines == lead } ?: members.first()
    val columns = members.map { member -> member.column.actions }
    val rows = members.map { member -> member.row.actions }
    return Junction(key = first.lines, point = first.point, columns = columns.distinct(), rows = rows.distinct())
}
