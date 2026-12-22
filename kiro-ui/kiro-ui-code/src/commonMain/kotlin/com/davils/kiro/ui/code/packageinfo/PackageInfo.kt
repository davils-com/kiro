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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.ui.code.packageinfo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import com.davils.kiro.ui.code.primitive.ToneBadge
import com.davils.kiro.ui.code.primitive.codeStyleOf
import com.davils.kiro.ui.code.primitive.neutralTone
import com.davils.kiro.ui.code.texts.CodeTexts
import com.davils.kiro.ui.components.badge.BadgeStyleKey
import com.davils.kiro.ui.components.badge.BadgeVariant
import com.davils.kiro.ui.components.primitive.layout.mirroredInRtl
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.core.color.StatusColor
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.lucide.ArrowRight
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Package
import com.davils.kore.core.annotation.DavilsInternal

/**
 * A card for one package: its name, the change from the current to the new version with a badge that names the
 * change, a description and the packages it depends on.
 *
 * The card shows what it is given and resolves nothing itself. A change from one version to another is spoken as
 * one text, such as "Version 1.4.0 to 2.0.0".
 *
 * @param name the name of the package.
 * @param modifier the modifier of the card.
 * @param currentVersion the version in use, or `null` for none, such as for a package that was added.
 * @param newVersion the version the package changes to, or `null` for none, such as for a package that was removed.
 * @param change what happened to the package, shown as a badge, or `null` for no badge.
 * @param description what the package is for, or `null` for none.
 * @param dependencies the packages the package depends on; the list is left out while it is empty.
 * @param style the look and the texts of the card.
 * @since 1.0.0
 */
@Composable
public fun PackageInfo(
    name: String,
    modifier: Modifier = Modifier,
    currentVersion: String? = null,
    newVersion: String? = null,
    change: PackageChange? = null,
    description: String? = null,
    dependencies: List<PackageDependency> = emptyList(),
    style: PackageInfoStyle = packageInfoStyle(),
) {
    val card = Modifier.surface(shape = style.shape, color = style.container, border = style.border)
    Column(
        modifier = modifier.then(card.padding(style.padding)),
        verticalArrangement = Arrangement.spacedBy(style.gap),
    ) {
        Heading(name = name, change = change, style = style)
        Versions(current = currentVersion, next = newVersion, style = style)
        description?.let { text -> Text(text = text, style = style.descriptionStyle, color = style.descriptionColor) }
        if (dependencies.isNotEmpty()) Dependencies(dependencies = dependencies, style = style)
    }
}

@Composable
private fun Heading(name: String, change: PackageChange?, style: PackageInfoStyle) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(style.versionGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            icon = style.icon,
            contentDescription = null,
            style = IconStyle(size = style.iconSize.scaledWithText(), color = style.iconColor),
        )
        Text(text = name, modifier = Modifier.weight(1f), style = style.nameStyle, color = style.nameColor)
        change?.let { kind ->
            ToneBadge(
                text = labelOf(change = kind, style = style),
                tone = toneOf(change = kind, style = style),
                style = style.badge,
            )
        }
    }
}

@Composable
private fun Versions(current: String?, next: String?, style: PackageInfoStyle) {
    val versions = listOfNotNull(current, next)
    if (versions.isEmpty()) return
    val spoken = Modifier.clearAndSetSemantics {
        contentDescription = style.versionChange(current.orEmpty(), next.orEmpty())
    }
    Row(
        modifier = spoken.takeIf { versions.size == 2 } ?: Modifier,
        horizontalArrangement = Arrangement.spacedBy(style.versionGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        current?.let { version -> Text(text = version, style = style.versionStyle, color = style.versionColor) }
        if (versions.size == 2) {
            Icon(
                icon = style.arrow,
                contentDescription = null,
                modifier = Modifier.mirroredInRtl(),
                style = IconStyle(size = style.arrowSize.scaledWithText(), color = style.arrowColor),
            )
        }
        next?.let { version -> Text(text = version, style = style.versionStyle, color = style.newVersionColor) }
    }
}

@Composable
private fun Dependencies(dependencies: List<PackageDependency>, style: PackageInfoStyle) {
    val line = Modifier.drawBehind {
        drawLine(
            color = style.separator.color,
            start = Offset.Zero,
            end = Offset(x = size.width, y = 0f),
            strokeWidth = style.separator.width.toPx(),
        )
    }
    Column(
        modifier = Modifier.fillMaxWidth().then(line).padding(top = style.gap),
        verticalArrangement = Arrangement.spacedBy(style.dependencyGap),
    ) {
        Text(text = style.dependenciesLabel, style = style.dependenciesStyle, color = style.dependenciesColor)
        dependencies.forEach { dependency -> Dependency(dependency = dependency, style = style) }
    }
}

@Composable
private fun Dependency(dependency: PackageDependency, style: PackageInfoStyle) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(style.dependencyGap)) {
        Text(
            text = dependency.name,
            modifier = Modifier.weight(1f),
            style = style.dependencyStyle,
            color = style.dependencyColor,
        )
        dependency.version?.let { version ->
            Text(text = version, style = style.dependencyStyle, color = style.dependencyVersionColor)
        }
    }
}

private fun labelOf(change: PackageChange, style: PackageInfoStyle): String = when (change) {
    PackageChange.Major -> style.majorLabel
    PackageChange.Minor -> style.minorLabel
    PackageChange.Patch -> style.patchLabel
    PackageChange.Added -> style.addedLabel
    PackageChange.Removed -> style.removedLabel
}

private fun toneOf(change: PackageChange, style: PackageInfoStyle): StatusColor = when (change) {
    PackageChange.Major -> style.majorTone
    PackageChange.Minor -> style.minorTone
    PackageChange.Patch -> style.patchTone
    PackageChange.Added -> style.addedTone
    PackageChange.Removed -> style.removedTone
}

internal fun defaultPackageInfoStyle(theme: Theme): PackageInfoStyle {
    val colors = theme.colors
    val scale = theme.typography.scale
    val badges = theme.components.resolve(BadgeStyleKey, theme)
    val texts = CodeTexts.packageInfo
    return PackageInfoStyle(
        shape = RoundedCornerShape(theme.radii.lg),
        container = colors.surface.raised,
        border = Border(width = theme.borders.thin, color = colors.stroke.default),
        padding = theme.spacing(steps = 4f),
        gap = theme.spacing(steps = 3f),
        icon = Lucide.Package,
        iconSize = theme.sizes.md.icon,
        iconColor = colors.content.subtle,
        nameStyle = theme.codeStyleOf(size = scale.sm, weight = FontWeight.Medium),
        nameColor = colors.content.strong,
        badge = badges.resolve(theme, BadgeVariant.Outline),
        majorTone = colors.status.warning,
        minorTone = colors.status.info,
        patchTone = theme.neutralTone(),
        addedTone = colors.status.success,
        removedTone = colors.status.critical,
        majorLabel = texts.major.text(theme.formats),
        minorLabel = texts.minor.text(theme.formats),
        patchLabel = texts.patch.text(theme.formats),
        addedLabel = texts.added.text(theme.formats),
        removedLabel = texts.removed.text(theme.formats),
        versionStyle = theme.codeStyleOf(size = scale.sm),
        versionColor = colors.content.subtle,
        newVersionColor = colors.content.strong,
        arrow = Lucide.ArrowRight,
        arrowSize = theme.sizes.sm.icon,
        arrowColor = colors.content.subtle,
        versionGap = theme.spacing(steps = 2f),
        versionChange = { current, next -> texts.versionChange(current = current, next = next).text(theme.formats) },
        descriptionStyle = theme.textStyleOf(size = scale.sm),
        descriptionColor = colors.content.subtle,
        separator = Border(width = theme.borders.thin, color = colors.stroke.hairline),
        dependenciesLabel = texts.dependencies.text(theme.formats),
        dependenciesStyle = theme.textStyleOf(size = scale.xs, weight = FontWeight.Medium),
        dependenciesColor = colors.content.subtle,
        dependencyStyle = theme.codeStyleOf(size = scale.xs),
        dependencyColor = colors.content.default,
        dependencyVersionColor = colors.content.subtle,
        dependencyGap = theme.spacing(steps = 1.5f),
    )
}
