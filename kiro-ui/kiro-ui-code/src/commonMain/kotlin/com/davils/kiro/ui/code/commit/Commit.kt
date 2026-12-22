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

package com.davils.kiro.ui.code.commit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.code.disclosure.DisclosureContent
import com.davils.kiro.ui.code.disclosure.DisclosureRow
import com.davils.kiro.ui.code.disclosure.DisclosureState
import com.davils.kiro.ui.code.disclosure.DisclosureStyleKey
import com.davils.kiro.ui.code.disclosure.rememberDisclosureState
import com.davils.kiro.ui.code.primitive.codeStyleOf
import com.davils.kiro.ui.code.texts.CodeTexts
import com.davils.kiro.ui.components.avatar.Avatar
import com.davils.kiro.ui.components.avatar.AvatarSize
import com.davils.kiro.ui.components.avatar.AvatarStyleKey
import com.davils.kiro.ui.components.codeblock.CodeBlockCopyButton
import com.davils.kiro.ui.components.codeblock.CodeBlockSize
import com.davils.kiro.ui.components.codeblock.CodeBlockStyleKey
import com.davils.kiro.ui.components.codeblock.CodeBlockVariant
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.lucide.FileMinus
import com.davils.kiro.ui.icons.lucide.FilePen
import com.davils.kiro.ui.icons.lucide.FilePlus
import com.davils.kiro.ui.icons.lucide.FileSymlink
import com.davils.kiro.ui.icons.lucide.Lucide

private const val HASH_LENGTH: Int = 7

/**
 * A card for one commit: its message, the author with a picture or initials, the time, the short hash with a button
 * that copies the whole hash, and the files it changed in a list that can be shown and hidden.
 *
 * The card shows what it is given and reads no repository. Each file has an icon in the color of what happened to
 * it, named for a screen reader, and the counts of the lines that were added and deleted.
 *
 * @param hash the hash of the commit; only its first characters are shown, the copy button copies all of it.
 * @param message the message of the commit.
 * @param modifier the modifier of the card.
 * @param author the person who wrote the commit, or `null` for none.
 * @param time when the commit was made, already written as a text such as "2 hours ago", or `null` for none.
 * @param files the files the commit changed; the list is left out while it is empty.
 * @param filesState whether the files are shown, remembered and hidden by default.
 * @param style the look and the texts of the card.
 * @since 1.0.0
 */
@Composable
public fun Commit(
    hash: String,
    message: String,
    modifier: Modifier = Modifier,
    author: CommitAuthor? = null,
    time: String? = null,
    files: List<CommitFile> = emptyList(),
    filesState: DisclosureState = rememberDisclosureState(),
    style: CommitStyle = commitStyle(),
) {
    val card = Modifier.surface(shape = style.shape, color = style.container, border = style.border)
    Column(
        modifier = modifier.then(card.padding(style.padding)),
        verticalArrangement = Arrangement.spacedBy(style.gap),
    ) {
        Summary(hash = hash, message = message, author = author, time = time, style = style)
        if (files.isNotEmpty()) Files(files = files, state = filesState, style = style)
    }
}

@Composable
private fun Summary(hash: String, message: String, author: CommitAuthor?, time: String?, style: CommitStyle) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(style.gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        author?.let { person ->
            Avatar(modifier = Modifier.clearAndSetSemantics {}, image = person.avatar, style = style.avatar) {
                Text(text = initialsOf(person.name))
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = message, style = style.messageStyle, color = style.messageColor)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(style.metaGap)) {
                author?.let { person -> Text(text = person.name, style = style.metaStyle, color = style.authorColor) }
                time?.let { text -> Text(text = text, style = style.metaStyle, color = style.timeColor) }
            }
        }
        Text(text = hash.take(style.hashLength), style = style.hashStyle, color = style.hashColor)
        CodeBlockCopyButton(value = hash, style = style.copyButton)
    }
}

@Composable
private fun Files(files: List<CommitFile>, state: DisclosureState, style: CommitStyle) {
    Column(modifier = Modifier.fillMaxWidth()) {
        DisclosureRow(
            isExpanded = state.isExpanded,
            onToggle = state::toggle,
            style = style.disclosure,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = style.filesChanged(files.size),
                modifier = Modifier.weight(1f),
                style = style.filesStyle,
                color = style.filesColor,
            )
            Counts(
                additions = files.sumOf(CommitFile::additions),
                deletions = files.sumOf(CommitFile::deletions),
                style = style,
            )
        }
        DisclosureContent(isExpanded = state.isExpanded, style = style.disclosure) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(start = style.fileIndent, top = style.fileGap),
                verticalArrangement = Arrangement.spacedBy(style.fileGap),
            ) {
                files.forEach { file -> ChangedFile(file = file, style = style) }
            }
        }
    }
}

@Composable
private fun ChangedFile(file: CommitFile, style: CommitStyle) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(style.fileGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            icon = iconOf(status = file.status, style = style),
            contentDescription = labelOf(status = file.status, style = style),
            style = IconStyle(
                size = style.statusIconSize.scaledWithText(),
                color = colorOf(status = file.status, style = style),
            ),
        )
        Text(text = file.path, modifier = Modifier.weight(1f), style = style.fileStyle, color = style.fileColor)
        Counts(additions = file.additions, deletions = file.deletions, style = style)
    }
}

@Composable
private fun Counts(additions: Int, deletions: Int, style: CommitStyle) {
    Row(horizontalArrangement = Arrangement.spacedBy(style.fileGap)) {
        if (additions > 0) {
            Text(text = style.additions(additions), style = style.countStyle, color = style.additionsColor)
        }
        if (deletions > 0) {
            Text(text = style.deletions(deletions), style = style.countStyle, color = style.deletionsColor)
        }
    }
}

private fun iconOf(status: CommitFileStatus, style: CommitStyle): IconGraphic = when (status) {
    CommitFileStatus.Added -> style.addedIcon
    CommitFileStatus.Modified -> style.modifiedIcon
    CommitFileStatus.Deleted -> style.deletedIcon
    CommitFileStatus.Renamed -> style.renamedIcon
}

private fun labelOf(status: CommitFileStatus, style: CommitStyle): String = when (status) {
    CommitFileStatus.Added -> style.addedLabel
    CommitFileStatus.Modified -> style.modifiedLabel
    CommitFileStatus.Deleted -> style.deletedLabel
    CommitFileStatus.Renamed -> style.renamedLabel
}

private fun colorOf(status: CommitFileStatus, style: CommitStyle): Color = when (status) {
    CommitFileStatus.Added -> style.addedColor
    CommitFileStatus.Modified -> style.modifiedColor
    CommitFileStatus.Deleted -> style.deletedColor
    CommitFileStatus.Renamed -> style.renamedColor
}

internal fun defaultCommitStyle(theme: Theme): CommitStyle {
    val colors = theme.colors
    val scale = theme.typography.scale
    val texts = CodeTexts.commit
    val avatars = theme.components.resolve(AvatarStyleKey, theme)
    val blocks = theme.components.resolve(CodeBlockStyleKey, theme)
    val copy = blocks.resolve(theme, CodeBlockVariant.Default, CodeBlockSize.Default)
    return CommitStyle(
        shape = RoundedCornerShape(theme.radii.lg),
        container = colors.surface.raised,
        border = Border(width = theme.borders.thin, color = colors.stroke.default),
        padding = theme.spacing(steps = 4f),
        gap = theme.spacing(steps = 3f),
        avatar = avatars.resolve(theme, AvatarSize.Default),
        messageStyle = theme.textStyleOf(size = scale.sm, weight = FontWeight.Medium),
        messageColor = colors.content.strong,
        metaStyle = theme.textStyleOf(size = scale.xs),
        authorColor = colors.content.default,
        timeColor = colors.content.subtle,
        metaGap = theme.spacing(steps = 2f),
        hashStyle = theme.codeStyleOf(size = scale.xs),
        hashColor = colors.content.subtle,
        hashLength = HASH_LENGTH,
        copyButton = copy.copy(copyLabel = texts.copyHash.text(theme.formats)),
        disclosure = theme.components.resolve(DisclosureStyleKey, theme).resolve(theme),
        filesChanged = { count -> texts.filesChanged(count = count.toLong()).text(theme.formats) },
        filesStyle = theme.textStyleOf(size = scale.sm),
        filesColor = colors.content.default,
        fileStyle = theme.codeStyleOf(size = scale.xs),
        fileColor = colors.content.default,
        fileGap = theme.spacing(steps = 2f),
        fileIndent = theme.spacing(steps = 1.5f),
        statusIconSize = theme.sizes.sm.icon,
        addedIcon = Lucide.FilePlus,
        modifiedIcon = Lucide.FilePen,
        deletedIcon = Lucide.FileMinus,
        renamedIcon = Lucide.FileSymlink,
        addedColor = colors.status.success.content,
        modifiedColor = colors.status.info.content,
        deletedColor = colors.status.critical.content,
        renamedColor = colors.content.subtle,
        addedLabel = texts.added.text(theme.formats),
        modifiedLabel = texts.modified.text(theme.formats),
        deletedLabel = texts.deleted.text(theme.formats),
        renamedLabel = texts.renamed.text(theme.formats),
        countStyle = theme.codeStyleOf(size = scale.xs),
        additions = { count -> texts.additions(count = count.toLong()).text(theme.formats) },
        deletions = { count -> texts.deletions(count = count.toLong()).text(theme.formats) },
        additionsColor = colors.status.success.content,
        deletionsColor = colors.status.critical.content,
    )
}
