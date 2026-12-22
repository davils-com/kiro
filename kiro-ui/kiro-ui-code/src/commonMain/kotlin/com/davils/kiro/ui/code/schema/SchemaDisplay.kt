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

package com.davils.kiro.ui.code.schema

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import com.davils.kiro.ui.code.disclosure.DisclosureContent
import com.davils.kiro.ui.code.disclosure.DisclosureKeys
import com.davils.kiro.ui.code.disclosure.DisclosureRow
import com.davils.kiro.ui.code.disclosure.DisclosureStyleKey
import com.davils.kiro.ui.code.disclosure.rememberDisclosureKeys
import com.davils.kiro.ui.code.primitive.ToneBadge
import com.davils.kiro.ui.code.primitive.codeStyleOf
import com.davils.kiro.ui.code.primitive.neutralTone
import com.davils.kiro.ui.code.texts.CodeTexts
import com.davils.kiro.ui.components.badge.BadgeStyleKey
import com.davils.kiro.ui.components.badge.BadgeVariant
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.color.StatusColor
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.typography.textStyleOf

private const val REQUEST: String = "request"
private const val RESPONSE: String = "response"

/**
 * A card for one endpoint of an API: its method in a badge, its path with the path parameters marked, what it does,
 * its parameters, and the bodies of its request and its response as trees of properties.
 *
 * The card shows what it is given and calls nothing. Each parameter and property shows its name, its type and
 * whether it is required; a property that holds other properties is a row that shows and hides them.
 *
 * @param endpoint the endpoint.
 * @param modifier the modifier of the card.
 * @param keys which properties show the properties they hold, by their path from the body, such as
 * `request/items` or `response/customer/address`; remembered and none by default.
 * @param style the look and the texts of the card.
 * @since 1.0.0
 */
@Composable
public fun SchemaDisplay(
    endpoint: SchemaEndpoint,
    modifier: Modifier = Modifier,
    keys: DisclosureKeys = rememberDisclosureKeys(),
    style: SchemaDisplayStyle = schemaDisplayStyle(),
) {
    val card = Modifier.surface(shape = style.shape, color = style.container, border = style.border)
    Column(
        modifier = modifier.then(card.padding(style.padding)),
        verticalArrangement = Arrangement.spacedBy(style.gap),
    ) {
        Header(method = endpoint.method, path = endpoint.path, style = style)
        endpoint.description?.let { text ->
            Text(text = text, style = style.descriptionStyle, color = style.descriptionColor)
        }
        if (endpoint.parameters.isNotEmpty()) {
            Section(label = style.parametersLabel, style = style) {
                endpoint.parameters.forEach { parameter -> Parameter(parameter = parameter, style = style) }
            }
        }
        if (endpoint.requestBody.isNotEmpty()) {
            Section(label = style.requestLabel, style = style) {
                Properties(properties = endpoint.requestBody, prefix = REQUEST, keys = keys, style = style)
            }
        }
        if (endpoint.responseBody.isNotEmpty()) {
            Section(label = style.responseLabel, style = style) {
                Properties(properties = endpoint.responseBody, prefix = RESPONSE, keys = keys, style = style)
            }
        }
    }
}

@Composable
private fun Header(method: SchemaMethod, path: String, style: SchemaDisplayStyle) {
    val marked = remember(path, style.pathParameterColor) { markedPathOf(path = path, style = style) }
    Row(horizontalArrangement = Arrangement.spacedBy(style.rowGap), verticalAlignment = Alignment.CenterVertically) {
        ToneBadge(text = method.name.uppercase(), tone = toneOf(method = method, style = style), style = style.badge)
        BasicText(text = marked, style = style.pathStyle.copy(color = style.pathColor))
    }
}

private fun markedPathOf(path: String, style: SchemaDisplayStyle): AnnotatedString = buildAnnotatedString {
    pathSegmentsOf(path).forEach { segment ->
        if (segment.isParameter) {
            withStyle(SpanStyle(color = style.pathParameterColor)) { append(segment.text) }
        }
        if (!segment.isParameter) append(segment.text)
    }
}

private fun toneOf(method: SchemaMethod, style: SchemaDisplayStyle): StatusColor = when (method) {
    SchemaMethod.Get -> style.getTone
    SchemaMethod.Post -> style.postTone
    SchemaMethod.Put -> style.putTone
    SchemaMethod.Patch -> style.patchTone
    SchemaMethod.Delete -> style.deleteTone
    SchemaMethod.Head -> style.otherTone
    SchemaMethod.Options -> style.otherTone
}

@Composable
private fun Section(label: String, style: SchemaDisplayStyle, content: @Composable ColumnScope.() -> Unit) {
    val line = Modifier.drawBehind {
        drawLine(
            color = style.separator.color,
            start = Offset.Zero,
            end = Offset(x = size.width, y = 0f),
            strokeWidth = style.separator.width.toPx(),
        )
    }
    Column(modifier = Modifier.fillMaxWidth().then(line).padding(top = style.gap)) {
        Text(
            text = label,
            modifier = Modifier.semantics { heading() },
            style = style.sectionStyle,
            color = style.sectionColor,
        )
        content()
    }
}

@Composable
private fun Parameter(parameter: SchemaParameter, style: SchemaDisplayStyle) {
    Field(
        name = parameter.name,
        type = parameter.type,
        location = style.locationLabel(parameter.location),
        isRequired = parameter.isRequired,
        description = parameter.description,
        style = style,
        modifier = Modifier.padding(vertical = style.rowPadding),
    )
}

@Composable
private fun Properties(
    properties: List<SchemaProperty>,
    prefix: String,
    keys: DisclosureKeys,
    style: SchemaDisplayStyle,
) {
    properties.forEach { property ->
        Property(property = property, key = "$prefix/${property.name}", keys = keys, style = style)
    }
}

@Composable
private fun Property(property: SchemaProperty, key: String, keys: DisclosureKeys, style: SchemaDisplayStyle) {
    if (property.properties.isEmpty()) {
        val padding = Modifier.padding(start = style.leafIndent, top = style.rowPadding, bottom = style.rowPadding)
        Field(property = property, style = style, modifier = padding)
        return
    }
    val isExpanded = keys.isExpanded(key)
    DisclosureRow(
        isExpanded = isExpanded,
        onToggle = { keys.toggle(key) },
        style = style.disclosure,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Field(property = property, style = style)
    }
    DisclosureContent(isExpanded = isExpanded, style = style.disclosure) {
        Column(modifier = Modifier.fillMaxWidth().padding(start = style.nestIndent)) {
            Properties(properties = property.properties, prefix = key, keys = keys, style = style)
        }
    }
}

@Composable
private fun Field(property: SchemaProperty, style: SchemaDisplayStyle, modifier: Modifier = Modifier) {
    Field(
        name = property.name,
        type = property.type,
        location = null,
        isRequired = property.isRequired,
        description = property.description,
        style = style,
        modifier = modifier,
    )
}

@Composable
private fun Field(
    name: String,
    type: String,
    location: String?,
    isRequired: Boolean,
    description: String?,
    style: SchemaDisplayStyle,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(style.rowGap),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = name, style = style.nameStyle, color = style.nameColor)
            Text(text = type, style = style.typeStyle, color = style.typeColor)
            location?.let { text -> Text(text = text, style = style.typeStyle, color = style.typeColor) }
            if (isRequired) Text(text = style.requiredLabel, style = style.typeStyle, color = style.requiredColor)
        }
        description?.let { text ->
            Text(text = text, style = style.fieldDescriptionStyle, color = style.fieldDescriptionColor)
        }
    }
}

internal fun defaultSchemaDisplayStyle(theme: Theme): SchemaDisplayStyle {
    val colors = theme.colors
    val scale = theme.typography.scale
    val texts = CodeTexts.schema
    val formats = theme.formats
    val disclosure = theme.components.resolve(DisclosureStyleKey, theme).resolve(theme)
    return SchemaDisplayStyle(
        shape = RoundedCornerShape(theme.radii.lg),
        container = colors.surface.raised,
        border = Border(width = theme.borders.thin, color = colors.stroke.default),
        padding = theme.spacing(steps = 4f),
        gap = theme.spacing(steps = 3f),
        badge = theme.components.resolve(BadgeStyleKey, theme).resolve(theme, BadgeVariant.Outline),
        getTone = colors.status.info,
        postTone = colors.status.success,
        putTone = colors.status.warning,
        patchTone = colors.status.warning,
        deleteTone = colors.status.critical,
        otherTone = theme.neutralTone(),
        pathStyle = theme.codeStyleOf(size = scale.sm, weight = FontWeight.Medium),
        pathColor = colors.content.strong,
        pathParameterColor = colors.accent.content,
        descriptionStyle = theme.textStyleOf(size = scale.sm),
        descriptionColor = colors.content.default,
        separator = Border(width = theme.borders.thin, color = colors.stroke.hairline),
        sectionStyle = theme.textStyleOf(size = scale.xs, weight = FontWeight.Medium),
        sectionColor = colors.content.subtle,
        parametersLabel = texts.parameters.text(formats),
        requestLabel = texts.request.text(formats),
        responseLabel = texts.response.text(formats),
        nameStyle = theme.codeStyleOf(size = scale.xs, weight = FontWeight.Medium),
        nameColor = colors.content.strong,
        typeStyle = theme.codeStyleOf(size = scale.xs),
        typeColor = colors.content.subtle,
        locationLabel = { location -> locationTextOf(location = location, theme = theme) },
        requiredLabel = texts.required.text(formats),
        requiredColor = colors.status.critical.content,
        fieldDescriptionStyle = theme.textStyleOf(size = scale.xs),
        fieldDescriptionColor = colors.content.subtle,
        disclosure = disclosure,
        rowGap = theme.spacing(steps = 2f),
        rowPadding = theme.spacing(steps = 1f),
        leafIndent = theme.spacing(steps = 1.5f) + theme.sizes.sm.icon + theme.sizes.sm.gap,
        nestIndent = theme.spacing(steps = 4f),
    )
}

private fun locationTextOf(location: SchemaParameterLocation, theme: Theme): String {
    val texts = CodeTexts.schema
    val message = when (location) {
        SchemaParameterLocation.Path -> texts.path
        SchemaParameterLocation.Query -> texts.query
        SchemaParameterLocation.Header -> texts.header
        SchemaParameterLocation.Cookie -> texts.cookie
    }
    return message.text(theme.formats)
}
