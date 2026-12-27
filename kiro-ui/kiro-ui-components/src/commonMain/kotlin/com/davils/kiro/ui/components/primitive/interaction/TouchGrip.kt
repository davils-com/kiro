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

package com.davils.kiro.ui.components.primitive.interaction

import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerType

internal suspend fun AwaitPointerEventScope.awaitGrip(
    down: PointerInputChange,
    claim: TouchClaim,
): PointerInputChange? {
    if (down.type != PointerType.Touch) return down
    var latest: PointerInputChange? = down
    var verdict = TouchVerdict.Open
    while (verdict == TouchVerdict.Open) {
        val event = awaitPointerEvent()
        latest = event.changes.firstOrNull { change -> change.id == down.id }
        verdict = verdictOf(down = down, change = latest, claim = claim)
    }
    latest?.takeIf { verdict == TouchVerdict.Taken }?.consume()
    return latest?.takeIf { verdict == TouchVerdict.Taken }
}

private suspend fun AwaitPointerEventScope.verdictOf(
    down: PointerInputChange,
    change: PointerInputChange?,
    claim: TouchClaim,
): TouchVerdict {
    if (change == null || change.isConsumed) return TouchVerdict.Left
    val slop = viewConfiguration.touchSlop
    val moved = change.position - down.position
    val isTaken = !change.pressed || claim.isAlong(moved = moved, slop = slop)
    val isStill = moved.getDistance() <= slop
    return TouchVerdict.Taken.takeIf { isTaken }
        ?: TouchVerdict.Open.takeIf { isStill }
        ?: verdictAfterOthers(change = change, claim = claim)
}

private suspend fun AwaitPointerEventScope.verdictAfterOthers(
    change: PointerInputChange,
    claim: TouchClaim,
): TouchVerdict {
    awaitPointerEvent(PointerEventPass.Final)
    if (change.isConsumed) return TouchVerdict.Left
    return TouchVerdict.Taken.takeIf { claim.isUnclaimedTaken } ?: TouchVerdict.Open
}
