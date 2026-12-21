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

package com.davils.kiro.application.addon.navigation.ui

import com.davils.kaddon.core.extension.Cardinality
import com.davils.kaddon.core.extension.ExtensionPoint
import com.davils.kaddon.core.extension.extensionPoint

/**
 * The extension point through which an addon shows the start of the application, such as the splash screen of `Desktop`
 * of `kiro-application-addon-desktop`. It takes one [StartScreen]; a second one is refused.
 *
 * The addon Navigation declares it when it is installed with a `ui`, so an addon that extends it is refused otherwise.
 *
 * @since 1.0.0
 */
public val StartScreens: ExtensionPoint<StartScreen> =
    extensionPoint(name = "kiro.navigation.start-screens") { cardinality = Cardinality.Single }

/**
 * The extension point through which addons show something next to the windows of the application, such as the tray of
 * `Desktop` of `kiro-application-addon-desktop`, live as addons are loaded and unloaded.
 *
 * The addon Navigation declares it when it is installed with a `ui`, so an addon that extends it is refused otherwise.
 *
 * @since 1.0.0
 */
public val ApplicationParts: ExtensionPoint<ApplicationPart> =
    extensionPoint(name = "kiro.navigation.application-parts")

/**
 * The extension point through which addons open a window whenever they need one, also while the application starts,
 * such as the question for a passphrase of `Desktop` of `kiro-application-addon-desktop`.
 *
 * The addon Navigation declares it when it is installed with a `ui`, so an addon that extends it is refused otherwise.
 *
 * @since 1.0.0
 */
public val ApplicationDialogs: ExtensionPoint<ApplicationDialog> =
    extensionPoint(name = "kiro.navigation.application-dialogs")
