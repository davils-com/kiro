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

package com.davils.kiro.ui.data.filetree

import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.motion.fadeTransition
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.data.TreeFocus
import com.davils.kiro.ui.data.TreeList
import com.davils.kiro.ui.data.TreeLook
import com.davils.kiro.ui.data.TreeNode
import com.davils.kiro.ui.data.TreeState
import com.davils.kiro.ui.data.TreeTexts
import com.davils.kiro.ui.data.texts.DataTexts
import com.davils.kiro.ui.data.treeColors
import com.davils.kiro.ui.data.treeSelectedColors
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.lucide.ChevronRight
import com.davils.kiro.ui.icons.lucide.File
import com.davils.kiro.ui.icons.lucide.Folder
import com.davils.kiro.ui.icons.lucide.FolderOpen
import com.davils.kiro.ui.icons.lucide.Lucide

private const val QUARTER_TURN: Float = 90f

/**
 * The folders and files of a project, as the side bar of an editor shows them: folders open and close, one file is
 * chosen, and a letter behind a name tells what version control knows of the file.
 *
 * The tree is one stop of the Tab key. The arrow keys up and down move between the rows, right opens a folder or
 * moves into it, left closes it or moves to its parent, Home and End move to the first and the last row, a letter
 * moves to the next row whose name starts with it, and Enter or the space bar opens a folder or chooses a file, as a
 * click does. A click on the chevron of a folder opens or closes it.
 *
 * @param nodes the folders and files at the top of the tree; a folder is a branch.
 * @param state which folders are open and which file is chosen; the tree changes it.
 * @param modifier the modifier of the tree.
 * @param statuses the state in version control of the files, by their identifiers.
 * @param onSelect called with a file when it is chosen.
 * @param style the look, the motion and the texts of the tree.
 * @param icon the icon before a name, by default a folder that opens or a file.
 * @param mark the mark behind the name of a file with a status, by default its letter.
 * @since 1.0.0
 */
@Composable
public fun FileTree(
    nodes: List<TreeNode>,
    state: TreeState,
    modifier: Modifier = Modifier,
    statuses: Map<String, FileStatus> = emptyMap(),
    onSelect: (TreeNode) -> Unit = {},
    style: FileTreeStyle = fileTreeStyle(),
    icon: @Composable (node: TreeNode, isExpanded: Boolean) -> Unit = { node, isExpanded ->
        FileIcon(node = node, isExpanded = isExpanded, style = style)
    },
    mark: @Composable (status: FileStatus) -> Unit = { status -> FileMark(status = status, style = style) },
) {
    val handler = FileTreeHandler(state = state, statuses = statuses, style = style, onSelect = onSelect)
    val focus = remember { TreeFocus() }
    TreeList(
        nodes = nodes,
        state = state,
        look = lookOf(style),
        handler = handler,
        focus = focus,
        modifier = modifier,
    ) { row ->
        icon(row.node, row.isExpanded)
        Name(text = row.node.label)
        statuses[row.id]?.let { status -> mark(status) }
    }
}

/**
 * The icon of a folder or a file in a [FileTree]: a folder that opens with its branch, or a file.
 *
 * @param node the folder or the file.
 * @param isExpanded whether the folder is open.
 * @param style the style whose icons, size and color are used.
 * @since 1.0.0
 */
@Composable
public fun FileIcon(node: TreeNode, isExpanded: Boolean, style: FileTreeStyle = fileTreeStyle()) {
    val folder = style.openFolderIcon.takeIf { isExpanded } ?: style.folderIcon
    Icon(
        icon = folder.takeIf { node.isBranch } ?: style.fileIcon,
        contentDescription = null,
        style = IconStyle(size = style.iconSize.scaledWithText(), color = style.iconColor),
    )
}

@Composable
internal fun FileMark(status: FileStatus, style: FileTreeStyle) {
    val shown = style.marks[status] ?: return
    Text(text = shown.letter, style = style.markStyle, color = shown.color)
}

@Composable
private fun RowScope.Name(text: String) {
    Text(text = text, modifier = Modifier.weight(weight = 1f, fill = true))
}

private fun lookOf(style: FileTreeStyle): TreeLook = TreeLook(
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

internal fun defaultFileTreeStyle(theme: Theme): FileTreeStyle {
    val colors = theme.colors
    val formats = theme.formats
    return FileTreeStyle(
        rowHeight = theme.sizes.sm.height,
        indent = theme.spacing(steps = 4f),
        padding = theme.spacing(steps = 2f),
        gap = theme.sizes.sm.gap,
        shape = theme.radii.shape(theme.radii.sm),
        colors = theme.treeColors(),
        selectedColors = theme.treeSelectedColors(),
        colorAnimation = theme.fadeTransition(),
        textStyle = theme.textStyleOf(size = theme.typography.scale.sm),
        guide = Border(width = theme.borders.thin, color = colors.stroke.hairline),
        chevronIcon = Lucide.ChevronRight,
        chevronSize = theme.sizes.sm.icon,
        chevronColor = colors.content.subtle,
        chevronTurn = QUARTER_TURN,
        chevronAnimation = theme.fadeTransition(),
        folderIcon = Lucide.Folder,
        openFolderIcon = Lucide.FolderOpen,
        fileIcon = Lucide.File,
        iconSize = theme.sizes.sm.icon,
        iconColor = colors.content.subtle,
        markStyle = theme.textStyleOf(
            size = theme.typography.scale.xs,
            weight = FontWeight.Medium,
            family = theme.typography.families.mono,
        ),
        marks = marksOf(theme),
        expandedText = DataTexts.tree.expanded.text(formats),
        collapsedText = DataTexts.tree.collapsed.text(formats),
        loadingText = DataTexts.tree.loading.text(formats),
        loadingColor = colors.content.subtle,
    )
}

private fun marksOf(theme: Theme): Map<FileStatus, FileStatusMark> {
    val status = theme.colors.status
    val texts = DataTexts.fileTree
    val formats = theme.formats
    return mapOf(
        FileStatus.Added to FileStatusMark(
            letter = texts.addedLetter.text(formats),
            label = texts.added.text(formats),
            color = status.success.content,
        ),
        FileStatus.Modified to FileStatusMark(
            letter = texts.modifiedLetter.text(formats),
            label = texts.modified.text(formats),
            color = status.warning.content,
        ),
        FileStatus.Deleted to FileStatusMark(
            letter = texts.deletedLetter.text(formats),
            label = texts.deleted.text(formats),
            color = status.critical.content,
        ),
        FileStatus.Renamed to FileStatusMark(
            letter = texts.renamedLetter.text(formats),
            label = texts.renamed.text(formats),
            color = status.info.content,
        ),
        FileStatus.Untracked to FileStatusMark(
            letter = texts.untrackedLetter.text(formats),
            label = texts.untracked.text(formats),
            color = theme.colors.content.subtle,
        ),
    )
}
