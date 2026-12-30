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

package com.davils.kiro.application.addon.navigation

import com.davils.kore.core.validation.violation.ViolationCode

/**
 * The violation codes of the descriptions of the navigation. Their values never change once released.
 *
 * @since 1.0.0
 */
public object ViolationCodes {
    /**
     * The id of a destination is no dotted name in lower case of at most [Limits.MAX_ID_LENGTH] characters.
     *
     * @since 1.0.0
     */
    public val INVALID_ID: ViolationCode = ViolationCode("kiro.application.navigation.invalid-id")

    /**
     * The path template of a destination breaks its grammar or a limit.
     *
     * @since 1.0.0
     */
    public val INVALID_PATH: ViolationCode = ViolationCode("kiro.application.navigation.invalid-path")

    /**
     * The name of a parameter is no name in lower case of at most [Limits.MAX_NAME_LENGTH] characters.
     *
     * @since 1.0.0
     */
    public val INVALID_PARAMETER: ViolationCode = ViolationCode("kiro.application.navigation.invalid-parameter")

    /**
     * Two parameters of a destination have the same name.
     *
     * @since 1.0.0
     */
    public val DUPLICATE_PARAMETER: ViolationCode = ViolationCode("kiro.application.navigation.duplicate-parameter")

    /**
     * A path parameter is missing from the path template, or a placeholder of the template has no path parameter.
     *
     * @since 1.0.0
     */
    public val UNBOUND_PARAMETER: ViolationCode = ViolationCode("kiro.application.navigation.unbound-parameter")

    /**
     * A destination has no decoder, which every destination needs to be opened from a link or a snapshot.
     *
     * @since 1.0.0
     */
    public val MISSING_DECODER: ViolationCode = ViolationCode("kiro.application.navigation.missing-decoder")

    /**
     * A destination with parameters has no encoder.
     *
     * @since 1.0.0
     */
    public val MISSING_ENCODER: ViolationCode = ViolationCode("kiro.application.navigation.missing-encoder")

    /**
     * A description holds more of something than a limit of [Limits] allows.
     *
     * @since 1.0.0
     */
    public val TOO_MANY: ViolationCode = ViolationCode("kiro.application.navigation.too-many")

    /**
     * A destination whose entries need a controller declares none.
     *
     * @since 1.0.0
     */
    public val MISSING_CONTROLLER: ViolationCode = ViolationCode("kiro.application.navigation.missing-controller")

    /**
     * A destination declares no content.
     *
     * @since 1.0.0
     */
    public val MISSING_CONTENT: ViolationCode = ViolationCode("kiro.application.navigation.missing-content")

    /**
     * Two sections of a destination open the same destination.
     *
     * @since 1.0.0
     */
    public val DUPLICATE_SECTION: ViolationCode = ViolationCode("kiro.application.navigation.duplicate-section")

    /**
     * A section opens a destination that has sections itself.
     *
     * @since 1.0.0
     */
    public val NESTED_SECTIONS: ViolationCode = ViolationCode("kiro.application.navigation.nested-sections")

    /**
     * A destination with sections, or a section, is presented as a dialog or a sheet instead of a page.
     *
     * @since 1.0.0
     */
    public val INVALID_PRESENTATION: ViolationCode = ViolationCode("kiro.application.navigation.invalid-presentation")

    /**
     * A timeout is not positive or longer than [Limits.MAX_TIMEOUT].
     *
     * @since 1.0.0
     */
    public val INVALID_TIMEOUT: ViolationCode = ViolationCode("kiro.application.navigation.invalid-timeout")

    /**
     * Two destinations of a navigation have the same id or the same class of routes.
     *
     * @since 1.0.0
     */
    public val DUPLICATE_DESTINATION: ViolationCode = ViolationCode("kiro.application.navigation.duplicate-destination")

    /**
     * A role is blank, has whitespace or control characters at its ends or within, or is longer than
     * [Limits.MAX_ROLE_LENGTH].
     *
     * @since 1.0.0
     */
    public val INVALID_ROLE: ViolationCode = ViolationCode("kiro.application.navigation.invalid-role")

    /**
     * The fallback of a navigation requires a role, so a principal that lost its roles could not be shown it.
     *
     * @since 1.0.0
     */
    public val FALLBACK_REQUIRES_ROLE: ViolationCode =
        ViolationCode("kiro.application.navigation.fallback-requires-role")

    /**
     * The start of a window or a section requires a role.
     *
     * @since 1.0.0
     */
    public val START_REQUIRES_ROLE: ViolationCode = ViolationCode("kiro.application.navigation.start-requires-role")

    /**
     * A window kind declares no start.
     *
     * @since 1.0.0
     */
    public val MISSING_START: ViolationCode = ViolationCode("kiro.application.navigation.missing-start")

    /**
     * The start of a window kind is not one of the destinations the kind allows.
     *
     * @since 1.0.0
     */
    public val START_NOT_ALLOWED: ViolationCode = ViolationCode("kiro.application.navigation.start-not-allowed")

    /**
     * A navigation, a window kind or a destination declares more than [Limits.MAX_CONDITIONS] reactive redirects.
     *
     * @since 1.0.0
     */
    public val TOO_MANY_CONDITIONS: ViolationCode = ViolationCode("kiro.application.navigation.too-many-conditions")

    /**
     * A reactive redirect leads to a route of no destination of the navigation.
     *
     * @since 1.0.0
     */
    public val CONDITION_TARGET_UNKNOWN: ViolationCode =
        ViolationCode("kiro.application.navigation.condition-target-unknown")

    /**
     * A reactive redirect leads to a destination shown as a dialog or a sheet instead of a page.
     *
     * @since 1.0.0
     */
    public val CONDITION_TARGET_NOT_A_PAGE: ViolationCode =
        ViolationCode("kiro.application.navigation.condition-target-not-a-page")

    /**
     * A reactive redirect leads to a destination that requires a role.
     *
     * @since 1.0.0
     */
    public val CONDITION_TARGET_REQUIRES_ROLE: ViolationCode =
        ViolationCode("kiro.application.navigation.condition-target-requires-role")

    /**
     * A menu nests groups deeper than [Limits.MAX_MENU_DEPTH] levels.
     *
     * @since 1.0.0
     */
    public val MENU_TOO_DEEP: ViolationCode = ViolationCode("kiro.application.navigation.menu-too-deep")

    /**
     * A group of a menu asks for fewer than one or more than [Limits.MAX_MENU_ENTRIES] visible entries.
     *
     * @since 1.0.0
     */
    public val INVALID_MINIMUM: ViolationCode = ViolationCode("kiro.application.navigation.invalid-minimum")

    /**
     * A menu item names a destination with parameters without a route.
     *
     * @since 1.0.0
     */
    public val MENU_ITEM_NEEDS_ROUTE: ViolationCode = ViolationCode("kiro.application.navigation.menu-item-needs-route")

    /**
     * A menu entry has a blank label or one longer than [Limits.MAX_TITLE_LENGTH] characters.
     *
     * @since 1.0.0
     */
    public val INVALID_LABEL: ViolationCode = ViolationCode("kiro.application.navigation.invalid-label")

    /**
     * An icon key is no dotted name in lower case.
     *
     * @since 1.0.0
     */
    public val INVALID_ICON: ViolationCode = ViolationCode("kiro.application.navigation.invalid-icon")

    /**
     * A menu names two actions with the same id.
     *
     * @since 1.0.0
     */
    public val DUPLICATE_ACTION: ViolationCode = ViolationCode("kiro.application.navigation.duplicate-action")

    /**
     * A shortcut binds a key that is no letter, no digit and none of the named keys.
     *
     * @since 1.0.0
     */
    public val INVALID_SHORTCUT: ViolationCode = ViolationCode("kiro.application.navigation.invalid-shortcut")

    /**
     * A menu binds the same shortcut twice.
     *
     * @since 1.0.0
     */
    public val DUPLICATE_SHORTCUT: ViolationCode = ViolationCode("kiro.application.navigation.duplicate-shortcut")

    /**
     * Two destinations of the navigation have paths of the same shape, such as `servers/{id}` and `servers/{name}`.
     *
     * @since 1.0.0
     */
    public val DUPLICATE_PATH: ViolationCode = ViolationCode("kiro.application.navigation.duplicate-path")

    /**
     * Two window kinds of the navigation have the same id.
     *
     * @since 1.0.0
     */
    public val DUPLICATE_KIND: ViolationCode = ViolationCode("kiro.application.navigation.duplicate-kind")

    /**
     * The navigation declares no window kind.
     *
     * @since 1.0.0
     */
    public val MISSING_WINDOW_KIND: ViolationCode = ViolationCode("kiro.application.navigation.missing-window-kind")

    /**
     * The name of the application on the desktop is blank, has several lines or is longer than
     * [Limits.MAX_APPLICATION_NAME_LENGTH] characters.
     *
     * @since 1.0.0
     */
    public val INVALID_APPLICATION_NAME: ViolationCode =
        ViolationCode("kiro.application.navigation.invalid-application-name")

    /**
     * The path a web application is served under is neither empty nor a path without a slash at its end.
     *
     * @since 1.0.0
     */
    public val INVALID_BASE_PATH: ViolationCode = ViolationCode("kiro.application.navigation.invalid-base-path")

    /**
     * The address the window of the browser loads fonts from is not one of HTTPS or a path.
     *
     * @since 1.0.0
     */
    public val INVALID_FONT_ADDRESS: ViolationCode =
        ViolationCode("kiro.application.navigation.invalid-font-address")

    /**
     * A start screen names an addon the application does not install.
     *
     * @since 1.0.0
     */
    public val UNKNOWN_ADDON: ViolationCode = ViolationCode("kiro.application.navigation.unknown-addon")

    /**
     * A tool window has parameters, so that nobody could open it from its button.
     *
     * @since 1.0.0
     */
    public val TOOL_WITH_PARAMETERS: ViolationCode =
        ViolationCode("kiro.application.navigation.tool-with-parameters")
}
