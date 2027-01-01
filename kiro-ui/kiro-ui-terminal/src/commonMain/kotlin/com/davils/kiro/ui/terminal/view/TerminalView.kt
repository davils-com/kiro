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

package com.davils.kiro.ui.terminal.view

import androidx.compose.foundation.ScrollbarStyle
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.IntSize
import com.davils.kiro.ui.core.accessibility.announced
import com.davils.kiro.ui.terminal.drawing.internal.CellMetrics
import com.davils.kiro.ui.terminal.drawing.internal.ScreenPainter
import com.davils.kiro.ui.terminal.input.TerminalGrid
import com.davils.kiro.ui.terminal.input.TerminalInput
import com.davils.kiro.ui.terminal.input.internal.PointerHand
import com.davils.kiro.ui.terminal.texts.TerminalTexts
import com.davils.kiro.ui.terminal.theme
import com.davils.kiro.ui.terminal.view.internal.HistoryAdapter
import com.davils.kiro.ui.terminal.view.internal.rememberBlink
import com.davils.kiro.ui.terminal.view.internal.rememberPainter
import com.davils.kiro.ui.terminal.writing.internal.Writing
import kotlin.math.roundToInt

/**
 * The lines a turn of the wheel moves by, unless a [TerminalView] is told another number.
 *
 * @since 1.0.0
 */
public const val TERMINAL_WHEEL_LINES: Float = 3f

/**
 * Draws the cells of a terminal and tells what a person does in it.
 *
 * It is a view and nothing else: it starts no program, understands no control sequence and remembers no output. The
 * application turns what a program says into a [TerminalScreen][com.davils.kiro.ui.terminal.screen.TerminalScreen],
 * sets it on the [state], and turns what the [input] hears into what the program understands.
 *
 * Give it a size. It tells the input how many cells fit, and shows whatever screen it has until another one comes.
 * Lines, blocks, dots and the arrows of a prompt are drawn by the view itself, so they meet without a gap at every
 * size, and the symbols of the Nerd Fonts come with it. Letters a font lacks are taken from the fonts of the system
 * and kept within their cells.
 *
 * While the terminal has the keyboard, every key is its own, also Tab. Ctrl+Tab and Ctrl+Shift+Tab leave it, so nobody
 * is caught in it.
 *
 * @param state what to show.
 * @param input hears what a person does.
 * @param modifier the modifier of the view.
 * @param label the name a screen reader says for the terminal, or `null` for the word for one.
 * @param wheelLines how many lines one step of the wheel moves by.
 * @param style the look.
 * @since 1.0.0
 */
@Composable
public fun TerminalView(
    state: TerminalViewState,
    input: TerminalInput,
    modifier: Modifier = Modifier,
    label: String? = null,
    wheelLines: Float = TERMINAL_WHEEL_LINES,
    style: TerminalViewStyle = terminalViewStyle(),
) {
    val name = label ?: TerminalTexts.view.label.text(theme.formats)
    val painter = rememberPainter(style)
    val spoken = modifier.semantics {
        contentDescription = name
        text = AnnotatedString(state.screen.text)
    }
    Box(modifier = spoken.announced(state.announcement).background(style.colors.background)) {
        Screen(state = state, input = input, painter = painter, style = style, wheelLines = wheelLines)
        History(state = state, input = input, metrics = painter.metrics, style = style)
    }
}

@Composable
private fun Screen(
    state: TerminalViewState,
    input: TerminalInput,
    painter: ScreenPainter,
    style: TerminalViewStyle,
    wheelLines: Float,
) {
    val metrics = painter.metrics
    val listener by rememberUpdatedState(input)
    val manager = LocalFocusManager.current
    var isFocused by remember { mutableStateOf(false) }
    val isBlinkOff by rememberBlink(state = state, isMoving = !theme.motion.isReduced)
    val end = style.scroll.thickness
    val inside = Modifier.fillMaxSize().clipToBounds()
    val padded = inside.padding(
        start = style.padding,
        top = style.padding,
        end = maxOf(a = style.padding, b = end),
        bottom = style.padding,
    )
    var space by remember { mutableStateOf(IntSize.Zero) }
    LaunchedEffect(state, metrics) {
        if (space != IntSize.Zero) state.follow(size = space, metrics = metrics, input = listener)
    }
    val sized = padded.onSizeChanged { size ->
        space = size
        state.follow(size = size, metrics = metrics, input = listener)
    }
    val drawn = sized.drawBehind {
        with(painter) {
            val screen = state.screen
            screen(screen = screen, marks = state.marks, isBlinkOff = isBlinkOff)
            val isHidden = isFocused && isBlinkOff
            val shown = screen.cursors.filter { cursor -> !isHidden || !cursor.isBlinking }
            val own = screen.cursors.firstOrNull()
            val isWriting = state.draft.isNotEmpty() && own != null
            if (!isWriting) shown.forEach { cursor -> cursor(screen, cursor, isFocused) }
            if (isWriting) draft(text = state.draft, cursor = own)
        }
    }
    val pointed = drawn.pointerHoverIcon(state.pointer).pointerInput(state, metrics, wheelLines, input) {
        val hand = PointerHand(state = state, input = input, metrics = metrics, wheelLines = wheelLines)
        with(hand) { follow() }
    }
    val writing = Writing(
        state = state,
        isActive = isFocused,
        onText = { text -> listener.text(text) },
        caret = { state.caret(metrics) },
    )
    val typed = pointed.onKeyEvent { event -> leaves(event, manager) || listener.key(event) }
    val focused = typed.focusRequester(state.requester).onFocusChanged { focus ->
        val isChanged = isFocused != focus.isFocused
        isFocused = focus.isFocused
        if (isChanged) listener.focus(focus.isFocused)
    }
    Box(modifier = focused.then(writing).focusable())
}

@Composable
private fun BoxScope.History(
    state: TerminalViewState,
    input: TerminalInput,
    metrics: CellMetrics,
    style: TerminalViewStyle,
) {
    val hasHistory by remember(state) { derivedStateOf { state.screen.bottom > state.screen.first } }
    if (!hasHistory) return
    val scroll = style.scroll
    val adapter = remember(state, input, metrics) {
        HistoryAdapter(state = state, input = input, lineHeight = metrics.height)
    }
    VerticalScrollbar(
        adapter = adapter,
        modifier = Modifier
            .align(Alignment.CenterEnd)
            .fillMaxHeight()
            .width(scroll.thickness)
            .padding(scroll.inset),
        style = ScrollbarStyle(
            minimalHeight = scroll.minimalThumbLength,
            thickness = scroll.thickness - scroll.inset * 2,
            shape = scroll.thumbShape,
            hoverDurationMillis = scroll.hoverDurationMillis,
            unhoverColor = scroll.thumbColor,
            hoverColor = scroll.thumbHoverColor,
        ),
    )
}

private fun TerminalViewState.follow(size: IntSize, metrics: CellMetrics, input: TerminalInput) {
    val next = TerminalGrid(
        columns = (size.width / metrics.width).toInt().coerceAtLeast(1),
        rows = (size.height / metrics.height).coerceAtLeast(1),
        cellWidth = metrics.width.roundToInt(),
        cellHeight = metrics.height,
    )
    if (next == grid) return
    grid = next
    input.resize(next)
}

private fun TerminalViewState.caret(metrics: CellMetrics): Rect? {
    val cursor = screen.cursors.firstOrNull() ?: return null
    return Rect(
        offset = Offset(x = metrics.left(cursor.column + draft.length), y = metrics.top(cursor.row)),
        size = Size(width = metrics.width, height = metrics.height.toFloat()),
    )
}

private fun leaves(event: KeyEvent, manager: FocusManager): Boolean {
    val isLeaving = event.key == Key.Tab && event.isCtrlPressed
    if (!isLeaving) return false
    val direction = FocusDirection.Previous.takeIf { event.isShiftPressed } ?: FocusDirection.Next
    return event.type != KeyEventType.KeyDown || manager.moveFocus(direction)
}
