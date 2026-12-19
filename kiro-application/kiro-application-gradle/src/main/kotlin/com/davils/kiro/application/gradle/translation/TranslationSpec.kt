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

package com.davils.kiro.application.gradle.translation

import org.gradle.api.Action
import org.gradle.api.NamedDomainObjectContainer
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property

/**
 * The translations of a module.
 *
 * ```kotlin
 * kiroApplication {
 *     translations {
 *         packageName = "com.acme.shop"
 *         source = "en"
 *         languages("de", "ar", "zh-Hant")
 *         dialect("de-AT")
 *         dialect("bar") { fallback = "de" }
 *         bundle("shop")
 *     }
 * }
 * ```
 *
 * **Files.** A bundle is a folder of [directory] with one file per language, such as `shop/de.yaml`. A file holds
 * texts and groups of texts; a text is a message of MessageFormat 2, so a plain text is just itself.
 *
 * **Tasks.** `kiroTranslationsGenerate` checks the translations and writes the Kotlin, `kiroTranslationsCheck` only
 * checks them and is part of `check`, and `kiroTranslationsReview` records in `translations.lock` that every
 * translation suits the current text of the source language. The first two write
 * `build/reports/kiro/translations/report.json` and `report.sarif`.
 *
 * **What is checked.** Every language tag against the registry of IANA, every text against the grammar, every key and
 * every variable against the source language, every plural category against CLDR and every translation against the
 * lock. A build with an error writes no code.
 *
 * **Security.** The compiler runs in a process of its own with at most 512 MiB of heap, reads only [directory] and
 * never uses the network. Texts reach the code as escaped literals only.
 *
 * @since 1.0.0
 */
public abstract class TranslationSpec {
    /**
     * The package of the generated code. Required.
     *
     * @since 1.0.0
     */
    public abstract val packageName: Property<String>

    /**
     * The tag of the language the module is written in, which has every text and declares the variables; `en` by
     * default.
     *
     * @since 1.0.0
     */
    public abstract val source: Property<String>

    /**
     * The folder of the bundles; `src/commonMain/translations` in a multiplatform project and `src/main/translations`
     * in a JVM project by default.
     *
     * @since 1.0.0
     */
    public abstract val directory: DirectoryProperty

    /**
     * The name of the generated value with the languages, which `install(Translation)` takes; the last part of the
     * package with `Languages` by default, such as `ShopLanguages`. A library, whose languages are those of the
     * application, sets it to an empty text.
     *
     * @since 1.0.0
     */
    public abstract val languagesName: Property<String>

    /**
     * Who sees the generated messages; [Visibility.Public] by default.
     *
     * @since 1.0.0
     */
    public abstract val visibility: Property<Visibility>

    /**
     * What happens with a translation whose source text changed; [OutdatedTranslations.Fail] by default.
     *
     * @since 1.0.0
     */
    public abstract val outdated: Property<OutdatedTranslations>

    /**
     * Whether the plugin adds `com.davils:kiro-translation-core`, which the generated code needs; `true` by default.
     *
     * @since 1.0.0
     */
    public abstract val runtime: Property<Boolean>

    /**
     * The class path of the compiler. By default `com.davils:kiro-translation-compiler` with its dependencies from
     * the repositories of the project; a build that sets it replaces it entirely.
     *
     * @since 1.0.0
     */
    public abstract val compilerClasspath: ConfigurableFileCollection

    /**
     * The languages besides [source].
     *
     * @since 1.0.0
     */
    public abstract val languages: NamedDomainObjectContainer<LanguageSpec>

    /**
     * The names of the bundles.
     *
     * @since 1.0.0
     */
    public abstract val bundles: ListProperty<String>

    init {
        source.convention("en")
        visibility.convention(Visibility.Public)
        outdated.convention(OutdatedTranslations.Fail)
        runtime.convention(true)
        languagesName.convention(packageName.map(::languagesNameOf))
    }

    /**
     * Adds languages that have every text.
     *
     * @param tags their tags of BCP 47, such as `de` or `zh-Hant`.
     * @throws org.gradle.api.InvalidUserDataException if a language is added twice.
     * @since 1.0.0
     */
    public fun languages(vararg tags: String) {
        tags.forEach { tag -> language(tag) { } }
    }

    /**
     * Adds a language that has every text.
     *
     * @param tag its tag of BCP 47.
     * @param configure the configuration.
     * @throws org.gradle.api.InvalidUserDataException if the language is added twice.
     * @since 1.0.0
     */
    public fun language(tag: String, configure: Action<LanguageSpec>) {
        languages.create(tag, configure)
    }

    /**
     * Adds a dialect or a regional language, whose files hold only the texts in which it differs.
     *
     * @param tag its tag of BCP 47, such as `de-AT`, `gsw` or `bar`.
     * @throws org.gradle.api.InvalidUserDataException if the language is added twice.
     * @since 1.0.0
     */
    public fun dialect(tag: String) {
        dialect(tag) { }
    }

    /**
     * Adds a dialect or a regional language, whose files hold only the texts in which it differs.
     *
     * @param tag its tag of BCP 47, such as `de-AT`, `gsw` or `bar`.
     * @param configure the configuration, such as its fallback.
     * @throws org.gradle.api.InvalidUserDataException if the language is added twice.
     * @since 1.0.0
     */
    public fun dialect(tag: String, configure: Action<LanguageSpec>) {
        languages.create(tag) { language ->
            language.dialect.set(true)
            configure.execute(language)
        }
    }

    /**
     * Adds bundles.
     *
     * @param names their names, which are those of their folders, such as `shop`.
     * @since 1.0.0
     */
    public fun bundle(vararg names: String) {
        bundles.addAll(*names)
    }

    private fun languagesNameOf(name: String): String {
        val last = name.substringAfterLast('.')
        return last.replaceFirstChar(Char::uppercaseChar) + "Languages"
    }
}
