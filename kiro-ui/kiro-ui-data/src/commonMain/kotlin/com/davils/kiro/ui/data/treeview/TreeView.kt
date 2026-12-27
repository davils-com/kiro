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

package com.davils.kiro.ui.data.treeview

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextRange
import com.davils.kiro.ui.components.checkbox.Checkbox
import com.davils.kiro.ui.components.checkbox.CheckboxStyleKey
import com.davils.kiro.ui.components.primitive.interaction.isChord
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.motion.fadeTransition
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.data.TreeFocus
import com.davils.kiro.ui.data.TreeList
import com.davils.kiro.ui.data.TreeLook
import com.davils.kiro.ui.data.TreeNode
import com.davils.kiro.ui.data.TreeRow
import com.davils.kiro.ui.data.TreeState
import com.davils.kiro.ui.data.TreeTexts
import com.davils.kiro.ui.data.texts.DataTexts
import com.davils.kiro.ui.data.treeColors
import com.davils.kiro.ui.data.treeSelectedColors
import com.davils.kiro.ui.icons.lucide.ChevronRight
import com.davils.kiro.ui.icons.lucide.Lucide

private const val QUARTER_TURN: Float = 90f

/**
 * A tree of nodes, such as the pages of a site, the parts of an organisation or the layers of a drawing, whose
 * branches open and close and whose nodes can be chosen, checked and renamed.
 *
 * The tree is one stop of the Tab key. The arrow keys up and down move between the rows, right opens a branch or
 * moves into it, left closes it or moves to its parent, Home and End move to the first and the last row, and a letter
 * moves to the next row whose label starts with it. Enter chooses a node as a click does, the space bar checks it in a
 * tree with check boxes and otherwise chooses it, F2 renames it when [onRename] is given, and Control or Command with A
 * chooses every row that is shown when several nodes can be chosen. A click on the chevron of a branch opens or closes
 * it. A branch without children that opens shows that its children are loading, until the caller hands them in. With
 * [TreeCheckStrategy.Cascade] the children that arrive below a checked branch are checked as well, and the tree brings
 * [TreeState.checked] in line with its nodes whenever they change.
 *
 * @param nodes the nodes at the top of the tree.
 * @param state which branches are open and which nodes are chosen and checked; the tree changes it.
 * @param modifier the modifier of the tree.
 * @param options how many nodes can be chosen and whether the rows have check boxes.
 * @param onRename called with a node and its new label when the user renamed it; `null` allows no renaming.
 * @param style the look, the motion and the texts of the tree.
 * @param icon what is shown before a label, by default nothing.
 * @param trailing what is shown at the end of a row, such as a count or a badge, by default nothing.
 * @since 1.0.0
 */
@Composable
public fun TreeView(
    nodes: List<TreeNode>,
    state: TreeState,
    modifier: Modifier = Modifier,
    options: TreeViewOptions = TreeViewOptions(),
    onRename: ((node: TreeNode, label: String) -> Unit)? = null,
    style: TreeViewStyle = treeViewStyle(),
    icon: @Composable (node: TreeNode, isExpanded: Boolean) -> Unit = { _, _ -> },
    trailing: @Composable (node: TreeNode) -> Unit = {},
) {
    val focus = remember { TreeFocus() }
    val renaming = remember { TreeRenaming() }
    renaming.isRenameAllowed = onRename != null
    val checked = settledChecks(nodes = nodes, state = state, strategy = options.checks)
    val handler = TreeViewHandler(
        nodes = nodes,
        state = state,
        options = options,
        style = style,
        renaming = renaming,
        checked = checked,
    )
    TreeList(
        nodes = nodes,
        state = state,
        look = lookOf(style),
        handler = handler,
        focus = focus,
        modifier = modifier,
    ) { row ->
        handler.toggleStateOf(row)?.let { check ->
            RowCheck(state = check, isEnabled = !row.node.isDisabled, style = style) { handler.check(row) }
        }
        icon(row.node, row.isExpanded)
        val rename = onRename?.takeIf { renaming.editing == row.id }
        if (rename == null) Text(text = row.node.label, modifier = Modifier.weight(weight = 1f, fill = true))
        rename?.let { change ->
            RenameField(label = row.node.label, style = style) { label, isByKey ->
                renamed(row = row, label = label, onRename = change)
                renaming.editing = null
                if (isByKey) focus.move(row.id)
            }
        }
        trailing(row.node)
    }
}

@Composable
private fun settledChecks(nodes: List<TreeNode>, state: TreeState, strategy: TreeCheckStrategy?): Set<String> {
    val settled by remember(nodes, state, strategy) {
        derivedStateOf {
            val checks = strategy?.let(::TreeChecks)
            checks?.settled(nodes = nodes, checked = state.checked) ?: state.checked
        }
    }
    val checked = settled
    SideEffect { if (state.checked != checked) state.checked = checked }
    return checked
}

private fun renamed(row: TreeRow, label: String?, onRename: (node: TreeNode, label: String) -> Unit) {
    val text = label?.trim().orEmpty()
    if (text.isNotEmpty() && text != row.node.label) onRename(row.node, text)
}

@Composable
private fun RowCheck(state: ToggleableState, isEnabled: Boolean, style: TreeViewStyle, onToggle: () -> Unit) {
    Box(modifier = Modifier.focusProperties { canFocus = false }.clearAndSetSemantics {}) {
        Checkbox(
            checked = state == ToggleableState.On,
            onCheckedChange = { onToggle() },
            enabled = isEnabled,
            isIndeterminate = state == ToggleableState.Indeterminate,
            style = style.checkbox,
        )
    }
}

@Composable
private fun RowScope.RenameField(
    label: String,
    style: TreeViewStyle,
    onDone: (label: String?, isByKey: Boolean) -> Unit,
) {
    val requester = remember { FocusRequester() }
    val field = rememberTextFieldState(initialText = label, initialSelection = TextRange(start = 0, end = label.length))
    var hasFocus by remember { mutableStateOf(false) }
    var isDone by remember { mutableStateOf(false) }
    val finish = { text: String?, isByKey: Boolean ->
        val isFirst = !isDone
        isDone = true
        if (isFirst) onDone(text, isByKey)
    }
    LaunchedEffect(key1 = requester) { requester.requestFocus() }
    val watching = Modifier.onFocusChanged { focus ->
        if (hasFocus && !focus.isFocused) finish(field.text.toString(), false)
        hasFocus = focus.isFocused
    }
    BasicTextField(
        state = field,
        modifier = Modifier
            .weight(weight = 1f, fill = true)
            .focusRequester(requester)
            .then(watching)
            .onPreviewKeyEvent { event -> keyOf(event = event, value = field.text.toString(), finish = finish) }
            .semantics { contentDescription = style.renameLabel }
            .background(color = style.renameContainer, shape = style.renameShape)
            .border(width = style.renameBorder.width, color = style.renameBorder.color, shape = style.renameShape)
            .padding(horizontal = style.renamePadding),
        textStyle = style.renameStyle.copy(color = style.renameColor),
        lineLimits = TextFieldLineLimits.SingleLine,
        cursorBrush = SolidColor(style.cursorColor),
    )
}

private fun keyOf(event: KeyEvent, value: String, finish: (label: String?, isByKey: Boolean) -> Unit): Boolean {
    val isDown = event.type == KeyEventType.KeyDown && !event.isChord
    val isCommit = isDown && (event.key == Key.Enter || event.key == Key.NumPadEnter)
    val isCancel = isDown && event.key == Key.Escape
    if (isCommit) finish(value, true)
    if (isCancel) finish(null, true)
    return isCommit || isCancel
}

private fun lookOf(style: TreeViewStyle): TreeLook = TreeLook(
    rowHeight = style.rowHeight,
    indent = style.indent,
    padding = style.padding,
    gap = style.gap,
    shape = style.shape,
    colors = style.colors,
    selectedColors = style.selectedColors,
    colorAnimation = style.colorAnimation,
    textStyle = style.textStyle,
    guide = style.guide,
    chevron = style.chevronIcon,
    chevronSize = style.chevronSize,
    chevronColor = style.chevronColor,
    chevronTurn = style.chevronTurn,
    chevronAnimation = style.chevronAnimation,
    loadingColor = style.loadingColor,
    texts = TreeTexts(expanded = style.expandedText, collapsed = style.collapsedText, loading = style.loadingText),
)

internal fun defaultTreeViewStyle(theme: Theme): TreeViewStyle {
    val colors = theme.colors
    val formats = theme.formats
    val text = theme.textStyleOf(size = theme.typography.scale.sm)
    return TreeViewStyle(
        rowHeight = theme.sizes.sm.height,
        indent = theme.spacing(steps = 4f),
        padding = theme.spacing(steps = 2f),
        gap = theme.sizes.sm.gap,
        shape = theme.radii.shape(theme.radii.sm),
        colors = theme.treeColors(),
        selectedColors = theme.treeSelectedColors(),
        colorAnimation = theme.fadeTransition(),
        textStyle = text,
        guide = Border(width = theme.borders.thin, color = colors.stroke.hairline),
        chevronIcon = Lucide.ChevronRight,
        chevronSize = theme.sizes.sm.icon,
        chevronColor = colors.content.subtle,
        chevronTurn = QUARTER_TURN,
        chevronAnimation = theme.fadeTransition(),
        checkbox = theme.components.resolve(CheckboxStyleKey, theme).resolve(theme),
        renameStyle = text,
        renameColor = colors.content.strong,
        renameContainer = colors.surface.raised,
        renameBorder = Border(width = theme.borders.thin, color = colors.stroke.focus),
        renameShape = theme.radii.shape(theme.radii.sm),
        renamePadding = theme.spacing(steps = 1f),
        cursorColor = colors.accent.solid,
        renameLabel = DataTexts.treeView.rename.text(formats),
        expandedText = DataTexts.tree.expanded.text(formats),
        collapsedText = DataTexts.tree.collapsed.text(formats),
        loadingText = DataTexts.tree.loading.text(formats),
        loadingColor = colors.content.subtle,
    )
}
