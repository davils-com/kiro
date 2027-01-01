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

package com.davils.kiro.application.addon.shortcut.dispatch.internal

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.dispatch.KeyClaims
import com.davils.kiro.application.addon.shortcut.key.internal.Stroke
import com.davils.kiro.application.addon.shortcut.key.internal.isModifier
import com.davils.kiro.application.addon.shortcut.key.internal.repetitionOf
import com.davils.kiro.application.addon.shortcut.key.internal.strokeOf
import com.davils.kiro.application.addon.shortcut.keymap.KeymapImpl
import com.davils.kiro.application.addon.shortcut.keymap.internal.KeyMatch
import com.davils.kiro.ui.core.focus.InputModality
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.TimeSource

private fun reachable(match: KeyMatch, isHost: Boolean): KeyMatch {
    val actions = when (match) {
        is KeyMatch.Found -> listOf(match.action)
        is KeyMatch.Begun -> match.actions
        KeyMatch.None -> emptyList()
    }
    val isReachable = isHost || actions.any { action -> action.isAvailableInDialogs }
    return match.takeIf { isReachable } ?: KeyMatch.None
}

internal class KeyDispatcher(
    val keymap: KeymapImpl,
    val claims: KeyClaims,
    private val scope: CoroutineScope,
    time: TimeSource = TimeSource.Monotonic,
) {
    private val held: HeldKeys = HeldKeys(time)
    private var repeated: Any? = null
    private var waiting: Job? = null

    var modality: InputModality? = null

    var pending: PendingKeys? by mutableStateOf(null)
        private set

    fun preview(event: KeyEvent, level: ShortcutLevel): Boolean {
        if (!level.isLayerRoot) return leads(event, level)
        follow(event)
        if (pending?.run { this.level.layer !== level.layer } == true) cancel()
        val isTaken = isPress(event) && pressed(event = event, level = level)
        return isTaken || leads(event, level)
    }

    private fun pressed(event: KeyEvent, level: ShortcutLevel): Boolean {
        val stroke = strokeOf(event)
        val isPreempted = stroke?.let { found -> preempt(stroke = found, event = event, level = level) } == true
        if (isPreempted) cancel()
        return isPreempted || continued(stroke = stroke, event = event)
    }

    fun press(stroke: Stroke, level: ShortcutLevel): Boolean {
        val isTaken = !keymap.paused.value && preempt(stroke = stroke, event = null, level = level)
        if (isTaken) cancel()
        return isTaken
    }

    fun handle(event: KeyEvent, level: ShortcutLevel): Boolean {
        val stroke = strokeOf(event).takeIf { pending == null && isPress(event) } ?: return false
        val isCharacter = stroke.isTyping || stroke.mayType(keymap.platform)
        val isText = isCharacter && modality?.isTextInput(event) == true
        val strokes = listOf(stroke)
        val isLeft = isText || isClaimed(strokes)
        val found = matchAt(level = level, strokes = strokes).takeUnless { isLeft }
        return apply(found = found, strokes = strokes, event = event, level = level)
    }

    fun startableAt(level: ShortcutLevel): List<ShortcutAction> {
        val actions = keymap.resolved.actions.filter { action -> action.context == level.context }
        return actions.filter { action -> isHandled(action = action, level = level) }
    }

    fun start(action: ShortcutAction, level: ShortcutLevel, event: KeyEvent?): Boolean {
        val composed = level.handlerOf(action)
        val global = keymap.runner.handlingOf(action).takeIf { action.context == null }
        val scope = composed?.scope ?: global?.scope ?: return false
        val isIgnored = event?.let(::isRepetition) == true && !action.isRepeatable
        val trigger = composed?.let { handler -> suspend { handler.run() } } ?: global?.run { onTrigger }
        val run = trigger?.let { block -> ActionRun(action = action, owner = composed ?: action, onTrigger = block) }
        run?.takeUnless { isIgnored }?.let { found -> keymap.runner.run(run = found, scope = scope) }
        return true
    }

    fun isHandled(action: ShortcutAction, level: ShortcutLevel): Boolean =
        level.handlerOf(action) != null || keymap.runner.handlingOf(action) != null

    fun cancel() {
        waiting?.cancel()
        waiting = null
        pending = null
    }

    fun leave() {
        held.clear()
        cancel()
    }

    override fun toString(): String = "KeyDispatcher(isPending=${pending != null})"

    private fun isClaimed(strokes: List<Stroke>): Boolean =
        claims.contains(strokes = strokes, platform = keymap.platform)

    private fun isPress(event: KeyEvent): Boolean {
        val isDown = event.type == KeyEventType.KeyDown && !isModifier(event.key)
        return isDown && !keymap.paused.value
    }

    private fun follow(event: KeyEvent) {
        if (event.type == KeyEventType.KeyUp) held.release(event.key)
        if (event.type != KeyEventType.KeyDown) return
        val isHeld = held.press(event.key)
        repeated = event.nativeKeyEvent.takeIf { repetitionOf(event) ?: isHeld }
    }

    private fun continued(stroke: Stroke?, event: KeyEvent): Boolean {
        val begun = pending ?: return false
        if (!isRepetition(event)) advance(begun = begun, stroke = stroke, event = event)
        return true
    }

    private fun isRepetition(event: KeyEvent): Boolean = event.nativeKeyEvent === repeated

    private fun preempt(stroke: Stroke, event: KeyEvent?, level: ShortcutLevel): Boolean {
        val strokes = listOf(stroke)
        val match = keymap.resolved.matchOf(context = null, strokes = strokes).takeUnless { isClaimed(strokes) }
        val found = (match as? KeyMatch.Found)?.run { action }
        val action = found?.takeIf { candidate -> candidate.isPreemptive } ?: return false
        val isAvailable = level.isHost || action.isAvailableInDialogs
        return isAvailable && start(action = action, level = level.host, event = event)
    }

    private fun leads(event: KeyEvent, level: ShortcutLevel): Boolean {
        val isLeading = level.context?.isLeading == true && pending == null && isPress(event)
        val stroke = strokeOf(event).takeIf { isLeading } ?: return false
        val strokes = listOf(stroke)
        val found = ownAt(level = level, strokes = strokes).takeUnless { isClaimed(strokes) }
        return apply(found = found, strokes = strokes, event = event, level = level)
    }

    private fun matchAt(level: ShortcutLevel, strokes: List<Stroke>): LevelMatch? =
        ownAt(level = level, strokes = strokes) ?: globalAt(level, strokes)

    private fun ownAt(level: ShortcutLevel, strokes: List<Stroke>): LevelMatch? {
        val own = level.context?.let { context -> keymap.resolved.matchOf(context = context.id, strokes = strokes) }
        val found = own.takeUnless { match -> match is KeyMatch.None }
        return found?.let { match -> LevelMatch(level = level, match = match) }
    }

    private fun globalAt(level: ShortcutLevel, strokes: List<Stroke>): LevelMatch? {
        if (!level.isLayerRoot) return null
        val global = reachable(keymap.resolved.matchOf(context = null, strokes = strokes), isHost = level.isHost)
        return LevelMatch(level = level.host, match = global).takeUnless { global is KeyMatch.None }
    }

    private fun apply(found: LevelMatch?, strokes: List<Stroke>, event: KeyEvent, level: ShortcutLevel): Boolean {
        val place = found ?: return false
        return when (val match = place.match) {
            is KeyMatch.Found -> start(action = match.action, level = place.level, event = event)
            is KeyMatch.Begun -> begin(PendingKeys(strokes, level, possible(match, place.level)), event)
            KeyMatch.None -> false
        }
    }

    private fun possible(match: KeyMatch.Begun, level: ShortcutLevel): List<ShortcutAction> =
        match.actions.filter { action -> isHandled(action = action, level = level) }

    private fun begin(keys: PendingKeys, event: KeyEvent): Boolean {
        val isPossible = keys.actions.isNotEmpty()
        if (!isPossible || isRepetition(event)) return isPossible
        waiting?.cancel()
        pending = keys
        val timeout = keymap.resolved.sequenceTimeout
        waiting = null
        if (timeout.isPositive()) waiting = scope.launch { expire(timeout) }
        return true
    }

    private suspend fun expire(timeout: Duration) {
        delay(timeout)
        pending = null
    }

    private fun advance(begun: PendingKeys, stroke: Stroke?, event: KeyEvent) {
        cancel()
        val strokes = begun.strokes + (stroke ?: return)
        val levels = begun.level.layerPath.asSequence()
        val found = levels.firstNotNullOfOrNull { level -> matchAt(level = level, strokes = strokes) }
        val _ = apply(found = found, strokes = strokes, event = event, level = begun.level)
    }
}
