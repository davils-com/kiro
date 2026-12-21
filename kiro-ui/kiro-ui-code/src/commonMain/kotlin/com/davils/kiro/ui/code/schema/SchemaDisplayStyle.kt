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

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.code.disclosure.DisclosureStyle
import com.davils.kiro.ui.components.badge.BadgeStyle
import com.davils.kiro.ui.core.color.StatusColor
import com.davils.kiro.ui.core.style.Border

/**
 * The look and the texts of a [SchemaDisplay].
 *
 * @property shape the shape of the card.
 * @property container the background color of the card.
 * @property border the border of the card.
 * @property padding the padding inside the card.
 * @property gap the space between the parts of the card.
 * @property badge the look of the badge of the method, which takes its colors from the tone of the method.
 * @property getTone the colors of the badge of `GET`.
 * @property postTone the colors of the badge of `POST`.
 * @property putTone the colors of the badge of `PUT`.
 * @property patchTone the colors of the badge of `PATCH`.
 * @property deleteTone the colors of the badge of `DELETE`.
 * @property otherTone the colors of the badge of the other methods.
 * @property pathStyle the text style of the path.
 * @property pathColor the color of the path.
 * @property pathParameterColor the color of the path parameters in the path.
 * @property descriptionStyle the text style of the description of the endpoint.
 * @property descriptionColor the color of the description of the endpoint.
 * @property separator the line above each section.
 * @property sectionStyle the text style of the heading of a section.
 * @property sectionColor the color of the heading of a section.
 * @property parametersLabel the heading of the parameters.
 * @property requestLabel the heading of the body of a request.
 * @property responseLabel the heading of the body of a response.
 * @property nameStyle the text style of the name of a parameter or a property.
 * @property nameColor the color of the name of a parameter or a property.
 * @property typeStyle the text style of the type and the location of a parameter or a property.
 * @property typeColor the color of the type and the location of a parameter or a property.
 * @property locationLabel writes where a parameter is sent.
 * @property requiredLabel the mark of a parameter or a property that is required.
 * @property requiredColor the color of the mark of a required parameter or property.
 * @property fieldDescriptionStyle the text style of the description of a parameter or a property.
 * @property fieldDescriptionColor the color of the description of a parameter or a property.
 * @property disclosure the look of the rows that show and hide the properties of a property.
 * @property rowGap the space between the parts of a parameter or a property.
 * @property rowPadding the space above and below a parameter or a property without properties.
 * @property leafIndent the space before a property without properties, which lines it up with the rows that show and
 * hide properties.
 * @property nestIndent the space before the properties of a property, which sets them in below it.
 * @since 1.0.0
 */
@Immutable
public class SchemaDisplayStyle(
    public val shape: Shape,
    public val container: Color,
    public val border: Border,
    public val padding: Dp,
    public val gap: Dp,
    public val badge: BadgeStyle,
    public val getTone: StatusColor,
    public val postTone: StatusColor,
    public val putTone: StatusColor,
    public val patchTone: StatusColor,
    public val deleteTone: StatusColor,
    public val otherTone: StatusColor,
    public val pathStyle: TextStyle,
    public val pathColor: Color,
    public val pathParameterColor: Color,
    public val descriptionStyle: TextStyle,
    public val descriptionColor: Color,
    public val separator: Border,
    public val sectionStyle: TextStyle,
    public val sectionColor: Color,
    public val parametersLabel: String,
    public val requestLabel: String,
    public val responseLabel: String,
    public val nameStyle: TextStyle,
    public val nameColor: Color,
    public val typeStyle: TextStyle,
    public val typeColor: Color,
    public val locationLabel: (location: SchemaParameterLocation) -> String,
    public val requiredLabel: String,
    public val requiredColor: Color,
    public val fieldDescriptionStyle: TextStyle,
    public val fieldDescriptionColor: Color,
    public val disclosure: DisclosureStyle,
    public val rowGap: Dp,
    public val rowPadding: Dp,
    public val leafIndent: Dp,
    public val nestIndent: Dp,
) {
    /**
     * Returns a copy of this [SchemaDisplayStyle] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        shape: Shape = this.shape,
        container: Color = this.container,
        border: Border = this.border,
        padding: Dp = this.padding,
        gap: Dp = this.gap,
        badge: BadgeStyle = this.badge,
        getTone: StatusColor = this.getTone,
        postTone: StatusColor = this.postTone,
        putTone: StatusColor = this.putTone,
        patchTone: StatusColor = this.patchTone,
        deleteTone: StatusColor = this.deleteTone,
        otherTone: StatusColor = this.otherTone,
        pathStyle: TextStyle = this.pathStyle,
        pathColor: Color = this.pathColor,
        pathParameterColor: Color = this.pathParameterColor,
        descriptionStyle: TextStyle = this.descriptionStyle,
        descriptionColor: Color = this.descriptionColor,
        separator: Border = this.separator,
        sectionStyle: TextStyle = this.sectionStyle,
        sectionColor: Color = this.sectionColor,
        parametersLabel: String = this.parametersLabel,
        requestLabel: String = this.requestLabel,
        responseLabel: String = this.responseLabel,
        nameStyle: TextStyle = this.nameStyle,
        nameColor: Color = this.nameColor,
        typeStyle: TextStyle = this.typeStyle,
        typeColor: Color = this.typeColor,
        locationLabel: (location: SchemaParameterLocation) -> String = this.locationLabel,
        requiredLabel: String = this.requiredLabel,
        requiredColor: Color = this.requiredColor,
        fieldDescriptionStyle: TextStyle = this.fieldDescriptionStyle,
        fieldDescriptionColor: Color = this.fieldDescriptionColor,
        disclosure: DisclosureStyle = this.disclosure,
        rowGap: Dp = this.rowGap,
        rowPadding: Dp = this.rowPadding,
        leafIndent: Dp = this.leafIndent,
        nestIndent: Dp = this.nestIndent,
    ): SchemaDisplayStyle = SchemaDisplayStyle(
        shape = shape,
        container = container,
        border = border,
        padding = padding,
        gap = gap,
        badge = badge,
        getTone = getTone,
        postTone = postTone,
        putTone = putTone,
        patchTone = patchTone,
        deleteTone = deleteTone,
        otherTone = otherTone,
        pathStyle = pathStyle,
        pathColor = pathColor,
        pathParameterColor = pathParameterColor,
        descriptionStyle = descriptionStyle,
        descriptionColor = descriptionColor,
        separator = separator,
        sectionStyle = sectionStyle,
        sectionColor = sectionColor,
        parametersLabel = parametersLabel,
        requestLabel = requestLabel,
        responseLabel = responseLabel,
        nameStyle = nameStyle,
        nameColor = nameColor,
        typeStyle = typeStyle,
        typeColor = typeColor,
        locationLabel = locationLabel,
        requiredLabel = requiredLabel,
        requiredColor = requiredColor,
        fieldDescriptionStyle = fieldDescriptionStyle,
        fieldDescriptionColor = fieldDescriptionColor,
        disclosure = disclosure,
        rowGap = rowGap,
        rowPadding = rowPadding,
        leafIndent = leafIndent,
        nestIndent = nestIndent,
    )

    override fun equals(other: Any?): Boolean = other is SchemaDisplayStyle && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "SchemaDisplayStyle(" +
        "shape=$shape, " +
        "container=$container, " +
        "border=$border, " +
        "padding=$padding, " +
        "gap=$gap, " +
        "badge=$badge, " +
        "getTone=$getTone, " +
        "postTone=$postTone, " +
        "putTone=$putTone, " +
        "patchTone=$patchTone, " +
        "deleteTone=$deleteTone, " +
        "otherTone=$otherTone, " +
        "pathStyle=$pathStyle, " +
        "pathColor=$pathColor, " +
        "pathParameterColor=$pathParameterColor, " +
        "descriptionStyle=$descriptionStyle, " +
        "descriptionColor=$descriptionColor, " +
        "separator=$separator, " +
        "sectionStyle=$sectionStyle, " +
        "sectionColor=$sectionColor, " +
        "parametersLabel=$parametersLabel, " +
        "requestLabel=$requestLabel, " +
        "responseLabel=$responseLabel, " +
        "nameStyle=$nameStyle, " +
        "nameColor=$nameColor, " +
        "typeStyle=$typeStyle, " +
        "typeColor=$typeColor, " +
        "locationLabel=$locationLabel, " +
        "requiredLabel=$requiredLabel, " +
        "requiredColor=$requiredColor, " +
        "fieldDescriptionStyle=$fieldDescriptionStyle, " +
        "fieldDescriptionColor=$fieldDescriptionColor, " +
        "disclosure=$disclosure, " +
        "rowGap=$rowGap, " +
        "rowPadding=$rowPadding, " +
        "leafIndent=$leafIndent, " +
        "nestIndent=$nestIndent)"

    private fun values(): List<Any?> = listOf(
        shape,
        container,
        border,
        padding,
        gap,
        badge,
        getTone,
        postTone,
        putTone,
        patchTone,
        deleteTone,
        otherTone,
        pathStyle,
        pathColor,
        pathParameterColor,
        descriptionStyle,
        descriptionColor,
        separator,
        sectionStyle,
        sectionColor,
        parametersLabel,
        requestLabel,
        responseLabel,
        nameStyle,
        nameColor,
        typeStyle,
        typeColor,
        locationLabel,
        requiredLabel,
        requiredColor,
        fieldDescriptionStyle,
        fieldDescriptionColor,
        disclosure,
        rowGap,
        rowPadding,
        leafIndent,
        nestIndent,
    )
}
