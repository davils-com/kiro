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

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.code.disclosure.DisclosureStyle
import com.davils.kiro.ui.components.avatar.AvatarStyle
import com.davils.kiro.ui.components.codeblock.CodeBlockStyle
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look and the texts of a [Commit].
 *
 * @property shape the shape of the card.
 * @property container the background color of the card.
 * @property border the border of the card.
 * @property padding the padding inside the card.
 * @property gap the space between the parts of the card.
 * @property avatar the look of the picture of the author.
 * @property messageStyle the text style of the message.
 * @property messageColor the color of the message.
 * @property metaStyle the text style of the name of the author and of the time.
 * @property authorColor the color of the name of the author.
 * @property timeColor the color of the time.
 * @property metaGap the space between the name of the author and the time.
 * @property hashStyle the text style of the short hash.
 * @property hashColor the color of the short hash.
 * @property hashLength how many characters of the hash are shown; the copy button copies all of them.
 * @property copyButton the icons, the labels and the timing of the button that copies the hash.
 * @property disclosure the look of the row that shows and hides the files.
 * @property filesChanged writes the text of the row above the files from their count.
 * @property filesStyle the text style of the row above the files.
 * @property filesColor the color of the row above the files.
 * @property fileStyle the text style of the path of a file.
 * @property fileColor the color of the path of a file.
 * @property fileGap the space between the parts of a file and between two files.
 * @property fileIndent the space before the files, which sets them in below their row.
 * @property statusIconSize the size of the icon that shows what happened to a file.
 * @property addedIcon the icon of a file that was added.
 * @property modifiedIcon the icon of a file that was modified.
 * @property deletedIcon the icon of a file that was deleted.
 * @property renamedIcon the icon of a file that was renamed.
 * @property addedColor the color of the icon of a file that was added.
 * @property modifiedColor the color of the icon of a file that was modified.
 * @property deletedColor the color of the icon of a file that was deleted.
 * @property renamedColor the color of the icon of a file that was renamed.
 * @property addedLabel the spoken label of the icon of a file that was added.
 * @property modifiedLabel the spoken label of the icon of a file that was modified.
 * @property deletedLabel the spoken label of the icon of a file that was deleted.
 * @property renamedLabel the spoken label of the icon of a file that was renamed.
 * @property countStyle the text style of the counts of added and deleted lines.
 * @property additions writes a count of added lines.
 * @property deletions writes a count of deleted lines.
 * @property additionsColor the color of a count of added lines.
 * @property deletionsColor the color of a count of deleted lines.
 * @since 1.0.0
 */
@Immutable
public class CommitStyle(
    public val shape: Shape,
    public val container: Color,
    public val border: Border,
    public val padding: Dp,
    public val gap: Dp,
    public val avatar: AvatarStyle,
    public val messageStyle: TextStyle,
    public val messageColor: Color,
    public val metaStyle: TextStyle,
    public val authorColor: Color,
    public val timeColor: Color,
    public val metaGap: Dp,
    public val hashStyle: TextStyle,
    public val hashColor: Color,
    public val hashLength: Int,
    public val copyButton: CodeBlockStyle,
    public val disclosure: DisclosureStyle,
    public val filesChanged: (count: Int) -> String,
    public val filesStyle: TextStyle,
    public val filesColor: Color,
    public val fileStyle: TextStyle,
    public val fileColor: Color,
    public val fileGap: Dp,
    public val fileIndent: Dp,
    public val statusIconSize: Dp,
    public val addedIcon: IconGraphic,
    public val modifiedIcon: IconGraphic,
    public val deletedIcon: IconGraphic,
    public val renamedIcon: IconGraphic,
    public val addedColor: Color,
    public val modifiedColor: Color,
    public val deletedColor: Color,
    public val renamedColor: Color,
    public val addedLabel: String,
    public val modifiedLabel: String,
    public val deletedLabel: String,
    public val renamedLabel: String,
    public val countStyle: TextStyle,
    public val additions: (count: Int) -> String,
    public val deletions: (count: Int) -> String,
    public val additionsColor: Color,
    public val deletionsColor: Color,
) {
    /**
     * Returns a copy of this [CommitStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        shape: Shape = this.shape,
        container: Color = this.container,
        border: Border = this.border,
        padding: Dp = this.padding,
        gap: Dp = this.gap,
        avatar: AvatarStyle = this.avatar,
        messageStyle: TextStyle = this.messageStyle,
        messageColor: Color = this.messageColor,
        metaStyle: TextStyle = this.metaStyle,
        authorColor: Color = this.authorColor,
        timeColor: Color = this.timeColor,
        metaGap: Dp = this.metaGap,
        hashStyle: TextStyle = this.hashStyle,
        hashColor: Color = this.hashColor,
        hashLength: Int = this.hashLength,
        copyButton: CodeBlockStyle = this.copyButton,
        disclosure: DisclosureStyle = this.disclosure,
        filesChanged: (count: Int) -> String = this.filesChanged,
        filesStyle: TextStyle = this.filesStyle,
        filesColor: Color = this.filesColor,
        fileStyle: TextStyle = this.fileStyle,
        fileColor: Color = this.fileColor,
        fileGap: Dp = this.fileGap,
        fileIndent: Dp = this.fileIndent,
        statusIconSize: Dp = this.statusIconSize,
        addedIcon: IconGraphic = this.addedIcon,
        modifiedIcon: IconGraphic = this.modifiedIcon,
        deletedIcon: IconGraphic = this.deletedIcon,
        renamedIcon: IconGraphic = this.renamedIcon,
        addedColor: Color = this.addedColor,
        modifiedColor: Color = this.modifiedColor,
        deletedColor: Color = this.deletedColor,
        renamedColor: Color = this.renamedColor,
        addedLabel: String = this.addedLabel,
        modifiedLabel: String = this.modifiedLabel,
        deletedLabel: String = this.deletedLabel,
        renamedLabel: String = this.renamedLabel,
        countStyle: TextStyle = this.countStyle,
        additions: (count: Int) -> String = this.additions,
        deletions: (count: Int) -> String = this.deletions,
        additionsColor: Color = this.additionsColor,
        deletionsColor: Color = this.deletionsColor,
    ): CommitStyle = CommitStyle(
        shape = shape,
        container = container,
        border = border,
        padding = padding,
        gap = gap,
        avatar = avatar,
        messageStyle = messageStyle,
        messageColor = messageColor,
        metaStyle = metaStyle,
        authorColor = authorColor,
        timeColor = timeColor,
        metaGap = metaGap,
        hashStyle = hashStyle,
        hashColor = hashColor,
        hashLength = hashLength,
        copyButton = copyButton,
        disclosure = disclosure,
        filesChanged = filesChanged,
        filesStyle = filesStyle,
        filesColor = filesColor,
        fileStyle = fileStyle,
        fileColor = fileColor,
        fileGap = fileGap,
        fileIndent = fileIndent,
        statusIconSize = statusIconSize,
        addedIcon = addedIcon,
        modifiedIcon = modifiedIcon,
        deletedIcon = deletedIcon,
        renamedIcon = renamedIcon,
        addedColor = addedColor,
        modifiedColor = modifiedColor,
        deletedColor = deletedColor,
        renamedColor = renamedColor,
        addedLabel = addedLabel,
        modifiedLabel = modifiedLabel,
        deletedLabel = deletedLabel,
        renamedLabel = renamedLabel,
        countStyle = countStyle,
        additions = additions,
        deletions = deletions,
        additionsColor = additionsColor,
        deletionsColor = deletionsColor,
    )

    override fun equals(other: Any?): Boolean = other is CommitStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "CommitStyle(" +
        "shape=$shape, " +
        "container=$container, " +
        "border=$border, " +
        "padding=$padding, " +
        "gap=$gap, " +
        "avatar=$avatar, " +
        "messageStyle=$messageStyle, " +
        "messageColor=$messageColor, " +
        "metaStyle=$metaStyle, " +
        "authorColor=$authorColor, " +
        "timeColor=$timeColor, " +
        "metaGap=$metaGap, " +
        "hashStyle=$hashStyle, " +
        "hashColor=$hashColor, " +
        "hashLength=$hashLength, " +
        "copyButton=$copyButton, " +
        "disclosure=$disclosure, " +
        "filesChanged=$filesChanged, " +
        "filesStyle=$filesStyle, " +
        "filesColor=$filesColor, " +
        "fileStyle=$fileStyle, " +
        "fileColor=$fileColor, " +
        "fileGap=$fileGap, " +
        "fileIndent=$fileIndent, " +
        "statusIconSize=$statusIconSize, " +
        "addedIcon=$addedIcon, " +
        "modifiedIcon=$modifiedIcon, " +
        "deletedIcon=$deletedIcon, " +
        "renamedIcon=$renamedIcon, " +
        "addedColor=$addedColor, " +
        "modifiedColor=$modifiedColor, " +
        "deletedColor=$deletedColor, " +
        "renamedColor=$renamedColor, " +
        "addedLabel=$addedLabel, " +
        "modifiedLabel=$modifiedLabel, " +
        "deletedLabel=$deletedLabel, " +
        "renamedLabel=$renamedLabel, " +
        "countStyle=$countStyle, " +
        "additions=$additions, " +
        "deletions=$deletions, " +
        "additionsColor=$additionsColor, " +
        "deletionsColor=$deletionsColor)"

    private fun values(): List<Any?> = listOf(
        shape,
        container,
        border,
        padding,
        gap,
        avatar,
        messageStyle,
        messageColor,
        metaStyle,
        authorColor,
        timeColor,
        metaGap,
        hashStyle,
        hashColor,
        hashLength,
        copyButton,
        disclosure,
        filesChanged,
        filesStyle,
        filesColor,
        fileStyle,
        fileColor,
        fileGap,
        fileIndent,
        statusIconSize,
        addedIcon,
        modifiedIcon,
        deletedIcon,
        renamedIcon,
        addedColor,
        modifiedColor,
        deletedColor,
        renamedColor,
        addedLabel,
        modifiedLabel,
        deletedLabel,
        renamedLabel,
        countStyle,
        additions,
        deletions,
        additionsColor,
        deletionsColor,
    )
}
