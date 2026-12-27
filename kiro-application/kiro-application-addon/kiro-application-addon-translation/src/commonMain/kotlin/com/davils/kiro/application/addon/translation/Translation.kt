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

package com.davils.kiro.application.addon.translation

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.createAddon
import com.davils.kiro.application.addon.system.System
import com.davils.kiro.application.addon.translation.internal.TranslationLog
import com.davils.kiro.application.addon.translation.internal.TranslatorImpl
import com.davils.kiro.application.addon.translation.internal.systemLocale
import com.davils.kiro.application.core.addon.FollowedAddon
import com.davils.kiro.application.core.translation.ApplicationTranslations
import com.davils.kore.core.annotation.DavilsInternal

private const val ID: String = "com.davils.kiro.translation"

/**
 * The languages of an application, configured by [TranslationBuilder] and installed with `install(Translation) { … }`
 * in the `kaddon { }` of `kiro { }`; its id is `com.davils.kiro.translation`. Its instance is the [Translator].
 *
 * The application speaks the language the user chose, or the one that suits the languages of the system or the browser
 * best, or the language it is written in. Every message of a page, a title, a menu, the tray and the splash screen
 * follows a change at once, without a restart. The choice is forgotten when the application ends, unless `language()`
 * in the block of the addon `Config` keeps it.
 *
 * With the addon `System`, a change of the languages of the system renegotiates the language while the application
 * follows the system, without a restart; a change of the region alone changes the formats and never the language.
 *
 * The browser tells every language of the user. The JVM tells only the first one, so an application on the desktop that
 * offers no language close to it starts in the language it is written in, also when it offers the second one, until
 * the user chooses a language or the languages of the system change.
 *
 * The log tells the tag of a language and the region when they change, never a text.
 *
 * @since 1.0.0
 */
public val Translation: Addon<TranslationBuilder, TranslationConfiguration, Translator> =
    createAddon(id = ID, configuration = ::TranslationBuilder) {
        val translator = TranslatorImpl(
            configuration = configuration,
            system = systemLocale(),
            stores = declare(LanguageStores),
        )
        val system = optional(System)
        extend(ApplicationTranslations, translator)
        start {
            translator.follow(scope = scope, log = TranslationLog(logger))
            translator
        }
        started {
            val followed = FollowedAddon(context = this, addon = System.id, name = "$ID.system", find = system::get)
            translator.followSystem(scope = scope, system = followed, log = TranslationLog(logger))
        }
    }
