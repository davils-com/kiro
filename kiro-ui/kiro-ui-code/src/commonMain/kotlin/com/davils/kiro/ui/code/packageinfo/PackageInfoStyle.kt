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

package com.davils.kiro.ui.code.packageinfo

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.badge.BadgeStyle
import com.davils.kiro.ui.core.color.StatusColor
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.IconGraphic

/**
 * The look and the texts of a [PackageInfo].
 *
 * @property shape the shape of the card.
 * @property container the background color of the card.
 * @property border the border of the card.
 * @property padding the padding inside the card.
 * @property gap the space between the parts of the card.
 * @property icon the icon before the name of the package.
 * @property iconSize the size of the icon before the name.
 * @property iconColor the color of the icon before the name.
 * @property nameStyle the text style of the name of the package.
 * @property nameColor the color of the name of the package.
 * @property badge the look of the badge that names the change, which takes its colors from the tone of the change.
 * @property majorTone the colors of the badge of a major change.
 * @property minorTone the colors of the badge of a minor change.
 * @property patchTone the colors of the badge of a patch.
 * @property addedTone the colors of the badge of a package that was added.
 * @property removedTone the colors of the badge of a package that was removed.
 * @property majorLabel the text of the badge of a major change.
 * @property minorLabel the text of the badge of a minor change.
 * @property patchLabel the text of the badge of a patch.
 * @property addedLabel the text of the badge of a package that was added.
 * @property removedLabel the text of the badge of a package that was removed.
 * @property versionStyle the text style of the versions.
 * @property versionColor the color of the current version.
 * @property newVersionColor the color of the new version.
 * @property arrow the icon between the current and the new version, which is mirrored where the text runs from right to
 * left.
 * @property arrowSize the size of the icon between the versions.
 * @property arrowColor the color of the icon between the versions.
 * @property versionGap the space between the versions and the icon between them.
 * @property versionChange writes the spoken text of a change from one version to another.
 * @property descriptionStyle the text style of the description.
 * @property descriptionColor the color of the description.
 * @property separator the line above the dependencies.
 * @property dependenciesLabel the heading of the dependencies.
 * @property dependenciesStyle the text style of the heading of the dependencies.
 * @property dependenciesColor the color of the heading of the dependencies.
 * @property dependencyStyle the text style of a dependency.
 * @property dependencyColor the color of the name of a dependency.
 * @property dependencyVersionColor the color of the version of a dependency.
 * @property dependencyGap the space between the dependencies and between a name and its version.
 * @since 1.0.0
 */
@Immutable
public class PackageInfoStyle(
    public val shape: Shape,
    public val container: Color,
    public val border: Border,
    public val padding: Dp,
    public val gap: Dp,
    public val icon: IconGraphic,
    public val iconSize: Dp,
    public val iconColor: Color,
    public val nameStyle: TextStyle,
    public val nameColor: Color,
    public val badge: BadgeStyle,
    public val majorTone: StatusColor,
    public val minorTone: StatusColor,
    public val patchTone: StatusColor,
    public val addedTone: StatusColor,
    public val removedTone: StatusColor,
    public val majorLabel: String,
    public val minorLabel: String,
    public val patchLabel: String,
    public val addedLabel: String,
    public val removedLabel: String,
    public val versionStyle: TextStyle,
    public val versionColor: Color,
    public val newVersionColor: Color,
    public val arrow: IconGraphic,
    public val arrowSize: Dp,
    public val arrowColor: Color,
    public val versionGap: Dp,
    public val versionChange: (current: String, next: String) -> String,
    public val descriptionStyle: TextStyle,
    public val descriptionColor: Color,
    public val separator: Border,
    public val dependenciesLabel: String,
    public val dependenciesStyle: TextStyle,
    public val dependenciesColor: Color,
    public val dependencyStyle: TextStyle,
    public val dependencyColor: Color,
    public val dependencyVersionColor: Color,
    public val dependencyGap: Dp,
) {
    /**
     * Returns a copy of this [PackageInfoStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        shape: Shape = this.shape,
        container: Color = this.container,
        border: Border = this.border,
        padding: Dp = this.padding,
        gap: Dp = this.gap,
        icon: IconGraphic = this.icon,
        iconSize: Dp = this.iconSize,
        iconColor: Color = this.iconColor,
        nameStyle: TextStyle = this.nameStyle,
        nameColor: Color = this.nameColor,
        badge: BadgeStyle = this.badge,
        majorTone: StatusColor = this.majorTone,
        minorTone: StatusColor = this.minorTone,
        patchTone: StatusColor = this.patchTone,
        addedTone: StatusColor = this.addedTone,
        removedTone: StatusColor = this.removedTone,
        majorLabel: String = this.majorLabel,
        minorLabel: String = this.minorLabel,
        patchLabel: String = this.patchLabel,
        addedLabel: String = this.addedLabel,
        removedLabel: String = this.removedLabel,
        versionStyle: TextStyle = this.versionStyle,
        versionColor: Color = this.versionColor,
        newVersionColor: Color = this.newVersionColor,
        arrow: IconGraphic = this.arrow,
        arrowSize: Dp = this.arrowSize,
        arrowColor: Color = this.arrowColor,
        versionGap: Dp = this.versionGap,
        versionChange: (current: String, next: String) -> String = this.versionChange,
        descriptionStyle: TextStyle = this.descriptionStyle,
        descriptionColor: Color = this.descriptionColor,
        separator: Border = this.separator,
        dependenciesLabel: String = this.dependenciesLabel,
        dependenciesStyle: TextStyle = this.dependenciesStyle,
        dependenciesColor: Color = this.dependenciesColor,
        dependencyStyle: TextStyle = this.dependencyStyle,
        dependencyColor: Color = this.dependencyColor,
        dependencyVersionColor: Color = this.dependencyVersionColor,
        dependencyGap: Dp = this.dependencyGap,
    ): PackageInfoStyle = PackageInfoStyle(
        shape = shape,
        container = container,
        border = border,
        padding = padding,
        gap = gap,
        icon = icon,
        iconSize = iconSize,
        iconColor = iconColor,
        nameStyle = nameStyle,
        nameColor = nameColor,
        badge = badge,
        majorTone = majorTone,
        minorTone = minorTone,
        patchTone = patchTone,
        addedTone = addedTone,
        removedTone = removedTone,
        majorLabel = majorLabel,
        minorLabel = minorLabel,
        patchLabel = patchLabel,
        addedLabel = addedLabel,
        removedLabel = removedLabel,
        versionStyle = versionStyle,
        versionColor = versionColor,
        newVersionColor = newVersionColor,
        arrow = arrow,
        arrowSize = arrowSize,
        arrowColor = arrowColor,
        versionGap = versionGap,
        versionChange = versionChange,
        descriptionStyle = descriptionStyle,
        descriptionColor = descriptionColor,
        separator = separator,
        dependenciesLabel = dependenciesLabel,
        dependenciesStyle = dependenciesStyle,
        dependenciesColor = dependenciesColor,
        dependencyStyle = dependencyStyle,
        dependencyColor = dependencyColor,
        dependencyVersionColor = dependencyVersionColor,
        dependencyGap = dependencyGap,
    )

    override fun equals(other: Any?): Boolean = other is PackageInfoStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "PackageInfoStyle(" +
        "shape=$shape, " +
        "container=$container, " +
        "border=$border, " +
        "padding=$padding, " +
        "gap=$gap, " +
        "icon=$icon, " +
        "iconSize=$iconSize, " +
        "iconColor=$iconColor, " +
        "nameStyle=$nameStyle, " +
        "nameColor=$nameColor, " +
        "badge=$badge, " +
        "majorTone=$majorTone, " +
        "minorTone=$minorTone, " +
        "patchTone=$patchTone, " +
        "addedTone=$addedTone, " +
        "removedTone=$removedTone, " +
        "majorLabel=$majorLabel, " +
        "minorLabel=$minorLabel, " +
        "patchLabel=$patchLabel, " +
        "addedLabel=$addedLabel, " +
        "removedLabel=$removedLabel, " +
        "versionStyle=$versionStyle, " +
        "versionColor=$versionColor, " +
        "newVersionColor=$newVersionColor, " +
        "arrow=$arrow, " +
        "arrowSize=$arrowSize, " +
        "arrowColor=$arrowColor, " +
        "versionGap=$versionGap, " +
        "versionChange=$versionChange, " +
        "descriptionStyle=$descriptionStyle, " +
        "descriptionColor=$descriptionColor, " +
        "separator=$separator, " +
        "dependenciesLabel=$dependenciesLabel, " +
        "dependenciesStyle=$dependenciesStyle, " +
        "dependenciesColor=$dependenciesColor, " +
        "dependencyStyle=$dependencyStyle, " +
        "dependencyColor=$dependencyColor, " +
        "dependencyVersionColor=$dependencyVersionColor, " +
        "dependencyGap=$dependencyGap)"

    private fun values(): List<Any?> = listOf(
        shape,
        container,
        border,
        padding,
        gap,
        icon,
        iconSize,
        iconColor,
        nameStyle,
        nameColor,
        badge,
        majorTone,
        minorTone,
        patchTone,
        addedTone,
        removedTone,
        majorLabel,
        minorLabel,
        patchLabel,
        addedLabel,
        removedLabel,
        versionStyle,
        versionColor,
        newVersionColor,
        arrow,
        arrowSize,
        arrowColor,
        versionGap,
        versionChange,
        descriptionStyle,
        descriptionColor,
        separator,
        dependenciesLabel,
        dependenciesStyle,
        dependenciesColor,
        dependencyStyle,
        dependencyColor,
        dependencyVersionColor,
        dependencyGap,
    )
}
