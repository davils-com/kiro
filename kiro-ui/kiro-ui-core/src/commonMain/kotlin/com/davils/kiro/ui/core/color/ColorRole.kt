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

package com.davils.kiro.ui.core.color

/**
 * One of the color roles of [Colors], so that a theme can name and replace a single one.
 *
 * @property path the name of the role in a file, its group first, such as `surface.canvas`.
 * @since 1.0.0
 */
public enum class ColorRole(public val path: String) {
    /**
     * The color of the floor of a window.
     *
     * @since 1.0.0
     */
    SurfaceCanvas("surface.canvas"),

    /**
     * The color of an area set into the floor.
     *
     * @since 1.0.0
     */
    SurfaceSunken("surface.sunken"),

    /**
     * The color of a card that lies on the floor.
     *
     * @since 1.0.0
     */
    SurfaceRaised("surface.raised"),

    /**
     * The color of what floats above everything.
     *
     * @since 1.0.0
     */
    SurfaceOverlay("surface.overlay"),

    /**
     * The color of titles and important text.
     *
     * @since 1.0.0
     */
    ContentStrong("content.strong"),

    /**
     * The color of running text.
     *
     * @since 1.0.0
     */
    ContentDefault("content.default"),

    /**
     * The color of secondary text.
     *
     * @since 1.0.0
     */
    ContentSubtle("content.subtle"),

    /**
     * The color of what is there but hardly matters.
     *
     * @since 1.0.0
     */
    ContentFaint("content.faint"),

    /**
     * The color of the most important action.
     *
     * @since 1.0.0
     */
    AccentSolid("accent.solid"),

    /**
     * The color of text and icons on the most important action.
     *
     * @since 1.0.0
     */
    AccentOnSolid("accent.onSolid"),

    /**
     * The color of the most important action under the pointer.
     *
     * @since 1.0.0
     */
    AccentHover("accent.hover"),

    /**
     * The color of the most important action while it is pressed.
     *
     * @since 1.0.0
     */
    AccentPressed("accent.pressed"),

    /**
     * The color of a selected item.
     *
     * @since 1.0.0
     */
    AccentSoft("accent.soft"),

    /**
     * The color of accented text and icons.
     *
     * @since 1.0.0
     */
    AccentContent("accent.content"),

    /**
     * The color of the weakest neutral fill.
     *
     * @since 1.0.0
     */
    FillFaint("fill.faint"),

    /**
     * The color of a neutral control.
     *
     * @since 1.0.0
     */
    FillSoft("fill.soft"),

    /**
     * The color of a neutral control under the pointer.
     *
     * @since 1.0.0
     */
    FillHover("fill.hover"),

    /**
     * The color of a neutral control while it is pressed.
     *
     * @since 1.0.0
     */
    FillPressed("fill.pressed"),

    /**
     * The color of the finest line.
     *
     * @since 1.0.0
     */
    StrokeHairline("stroke.hairline"),

    /**
     * The color of borders and separators.
     *
     * @since 1.0.0
     */
    StrokeDefault("stroke.default"),

    /**
     * The color of borders that stand out.
     *
     * @since 1.0.0
     */
    StrokeStrong("stroke.strong"),

    /**
     * The color of the border of a control.
     *
     * @since 1.0.0
     */
    StrokeField("stroke.field"),

    /**
     * The color of the focus ring.
     *
     * @since 1.0.0
     */
    StrokeFocus("stroke.focus"),

    /**
     * The color of a solid surface of the status info.
     *
     * @since 1.0.0
     */
    InfoSolid("info.solid"),

    /**
     * The color of text and icons on a solid surface of the status info.
     *
     * @since 1.0.0
     */
    InfoOnSolid("info.onSolid"),

    /**
     * The color of a soft surface of the status info.
     *
     * @since 1.0.0
     */
    InfoSoft("info.soft"),

    /**
     * The color of text and icons of the status info.
     *
     * @since 1.0.0
     */
    InfoContent("info.content"),

    /**
     * The color of the border of a surface of the status info.
     *
     * @since 1.0.0
     */
    InfoStroke("info.stroke"),

    /**
     * The color of a solid surface of the status success.
     *
     * @since 1.0.0
     */
    SuccessSolid("success.solid"),

    /**
     * The color of text and icons on a solid surface of the status success.
     *
     * @since 1.0.0
     */
    SuccessOnSolid("success.onSolid"),

    /**
     * The color of a soft surface of the status success.
     *
     * @since 1.0.0
     */
    SuccessSoft("success.soft"),

    /**
     * The color of text and icons of the status success.
     *
     * @since 1.0.0
     */
    SuccessContent("success.content"),

    /**
     * The color of the border of a surface of the status success.
     *
     * @since 1.0.0
     */
    SuccessStroke("success.stroke"),

    /**
     * The color of a solid surface of the status warning.
     *
     * @since 1.0.0
     */
    WarningSolid("warning.solid"),

    /**
     * The color of text and icons on a solid surface of the status warning.
     *
     * @since 1.0.0
     */
    WarningOnSolid("warning.onSolid"),

    /**
     * The color of a soft surface of the status warning.
     *
     * @since 1.0.0
     */
    WarningSoft("warning.soft"),

    /**
     * The color of text and icons of the status warning.
     *
     * @since 1.0.0
     */
    WarningContent("warning.content"),

    /**
     * The color of the border of a surface of the status warning.
     *
     * @since 1.0.0
     */
    WarningStroke("warning.stroke"),

    /**
     * The color of a solid surface of the status critical.
     *
     * @since 1.0.0
     */
    CriticalSolid("critical.solid"),

    /**
     * The color of text and icons on a solid surface of the status critical.
     *
     * @since 1.0.0
     */
    CriticalOnSolid("critical.onSolid"),

    /**
     * The color of a soft surface of the status critical.
     *
     * @since 1.0.0
     */
    CriticalSoft("critical.soft"),

    /**
     * The color of text and icons of the status critical.
     *
     * @since 1.0.0
     */
    CriticalContent("critical.content"),

    /**
     * The color of the border of a surface of the status critical.
     *
     * @since 1.0.0
     */
    CriticalStroke("critical.stroke"),

    /**
     * The color of what lies over the page behind a modal surface.
     *
     * @since 1.0.0
     */
    Scrim("scrim"),

    /**
     * The color of every shadow.
     *
     * @since 1.0.0
     */
    Shadow("shadow"),

    /**
     * The color of the knob of a control.
     *
     * @since 1.0.0
     */
    Knob("knob"),

    /**
     * The color of what lies behind a video or a picture.
     *
     * @since 1.0.0
     */
    Media("media"),

    /**
     * The color of marks and logos.
     *
     * @since 1.0.0
     */
    Brand("brand"),

    /**
     * The color of the first series of a chart.
     *
     * @since 1.0.0
     */
    ChartFirst("chart.first"),

    /**
     * The color of the second series of a chart.
     *
     * @since 1.0.0
     */
    ChartSecond("chart.second"),

    /**
     * The color of the third series of a chart.
     *
     * @since 1.0.0
     */
    ChartThird("chart.third"),

    /**
     * The color of the fourth series of a chart.
     *
     * @since 1.0.0
     */
    ChartFourth("chart.fourth"),

    /**
     * The color of the fifth series of a chart.
     *
     * @since 1.0.0
     */
    ChartFifth("chart.fifth"),

    /**
     * The color of a filled star of a rating.
     *
     * @since 1.0.0
     */
    RatingFill("rating.fill"),

    /**
     * The color of the outline of a star of a rating.
     *
     * @since 1.0.0
     */
    RatingOutline("rating.outline"),
    ;

    /**
     * Finds a role by its name in a file.
     *
     * @since 1.0.0
     */
    public companion object {
        private val paths: Map<String, ColorRole> = entries.associateBy(ColorRole::path)

        /**
         * Returns the role of a name.
         *
         * @param path the name of the role, such as `surface.canvas`.
         * @return the role, or `null` when no role has this name.
         * @since 1.0.0
         */
        public fun of(path: String): ColorRole? = paths[path]
    }
}
