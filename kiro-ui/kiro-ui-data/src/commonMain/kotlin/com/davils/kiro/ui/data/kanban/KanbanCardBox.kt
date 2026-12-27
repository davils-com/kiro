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

package com.davils.kiro.ui.data.kanban

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.zIndex
import com.davils.kiro.ui.components.primitive.interaction.animate
import com.davils.kiro.ui.components.primitive.interaction.collectInteractionState
import com.davils.kiro.ui.components.primitive.interaction.detectHeldDrags
import com.davils.kiro.ui.components.primitive.interaction.focusOutline
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.focus.onOwnKeyEvent
import com.davils.kiro.ui.core.state.pressableCursor

private const val RAISED: Float = 1f

@Composable
internal fun KanbanCardBox(
    card: KanbanCard,
    column: KanbanColumn,
    style: KanbanStyle,
    board: KanbanController,
    actions: KanbanCardActions,
    content: @Composable () -> Unit,
) {
    val id = card.id
    val moves = actions.moves
    val source = remember { MutableInteractionSource() }
    val isPicked = board.picked == id
    val colors = style.cardColors.animate(state = source.collectInteractionState(), animation = style.colorAnimation)
    val border = style.pickedBorder.takeIf { isPicked }
    val position = style.positionText(column.title, actions.index + 1, column.cards.size)
    val requester = board.requesters.requesterOf(id)
    DisposableEffect(board, id) { onDispose { board.leaveCard(id) } }
    Refocus(board = board, id = id)
    val clicking = Modifier.clickable(
        interactionSource = source,
        indication = null,
        role = Role.Button,
        onClick = { open(board = board, id = id, onOpen = actions.onOpen) },
    )
    val bordering = Modifier.border(
        width = border?.width ?: style.cardBorderWidth,
        color = border?.color ?: colors.border,
        shape = style.cardShape,
    )
    val described = Modifier.semantics {
        stateDescription = position
        customActions = actionsOf(id = id, style = style, moves = moves)
    }
    Box(
        modifier = Modifier
            .zIndex(zIndex = RAISED.takeIf { isPicked } ?: 0f)
            .fillMaxWidth()
            .onGloballyPositioned { coordinates -> board.placeCard(id = id, coordinates = coordinates) }
            .then(draggingOf(board = board, moves = moves, id = id, isPicked = isPicked))
            .background(color = colors.container, shape = style.cardShape)
            .then(bordering)
            .focusOutline(source = source, shape = style.cardShape)
            .pressableCursor()
            .onFocusChanged { focus -> watch(board = board, moves = moves, id = id, isFocused = focus.isFocused) }
            .focusRequester(requester)
            .focusProperties { canFocus = board.canFocus(id = id, stop = actions.stop) }
            .onOwnKeyEvent { event -> keyOf(event = event, id = id, actions = actions) }
            .then(clicking)
            .then(described)
            .padding(all = style.cardPadding),
    ) {
        CompositionLocalProvider(LocalContentColor provides colors.content) { content() }
    }
}

@Composable
private fun Refocus(board: KanbanController, id: String) {
    LaunchedEffect(board.refocus) {
        if (board.refocus == id) {
            board.refocus = null
            board.focus(id)
        }
    }
}

@Composable
private fun draggingOf(board: KanbanController, moves: KanbanMoves, id: String, isPicked: Boolean): Modifier {
    val current by rememberUpdatedState(moves)
    val moving = Modifier.graphicsLayer {
        val shift = board.drag.takeIf { isPicked && board.isDragging }
        translationX = shift?.x ?: 0f
        translationY = shift?.y ?: 0f
    }
    val dragging = Modifier.pointerInput(id) {
        try {
            detectHeldDrags(
                onStart = { current.pick(id = id, isDrag = true) },
                onEnd = { isDropped ->
                    if (isDropped) current.drop()
                    if (!isDropped) current.cancel(isQuiet = true)
                },
                onDrag = { change, amount ->
                    current.dragTo(id = id, position = change.position, amount = amount)
                },
            )
        } finally {
            if (board.picked == id && board.isDragging) current.cancel(isQuiet = true)
        }
    }
    return moving.then(dragging)
}

private fun keyOf(event: KeyEvent, id: String, actions: KanbanCardActions): Boolean {
    val isOpen = actions.moves.isOpening(event = event, id = id)
    if (isOpen) actions.onOpen()
    return isOpen || actions.moves.handle(event = event, id = id, isRtl = actions.isRtl)
}

private fun open(board: KanbanController, id: String, onOpen: () -> Unit) {
    board.focus(id)
    onOpen()
}

private fun watch(board: KanbanController, moves: KanbanMoves, id: String, isFocused: Boolean) {
    if (isFocused) board.focused = id
    val isLeft = !isFocused && board.picked == id && !board.isDragging
    if (isLeft) moves.cancel(isQuiet = false)
}

private fun actionsOf(id: String, style: KanbanStyle, moves: KanbanMoves): List<CustomAccessibilityAction> {
    val keys = listOf(
        style.moveUpLabel to KanbanKey.Up,
        style.moveDownLabel to KanbanKey.Down,
        style.movePreviousLabel to KanbanKey.Previous,
        style.moveNextLabel to KanbanKey.Next,
    )
    val possible = keys.filter { (_, key) -> moves.canMove(id = id, key = key) }
    return possible.map { (name, key) -> CustomAccessibilityAction(label = name) { moves.moveNow(id = id, key = key) } }
}
