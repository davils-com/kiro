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

package com.davils.kiro.translation.data

/**
 * A kind of subtag in the registry of IANA.
 *
 * @property id the name of the kind in the registry.
 * @since 1.0.0
 */
public enum class SubtagKind(internal val id: String) {
    /**
     * A language, such as `de`.
     *
     * @since 1.0.0
     */
    Language("language"),

    /**
     * A language that extends another one, such as `yue` in `zh-yue`.
     *
     * @since 1.0.0
     */
    ExtendedLanguage("extlang"),

    /**
     * A script, such as `Hant`.
     *
     * @since 1.0.0
     */
    Script("script"),

    /**
     * A region, such as `AT` or `419`.
     *
     * @since 1.0.0
     */
    Region("region"),

    /**
     * A variant, such as `nedis`.
     *
     * @since 1.0.0
     */
    Variant("variant"),

    /**
     * A whole tag from before RFC 4646 that does not follow the syntax, such as `i-klingon`.
     *
     * @since 1.0.0
     */
    Grandfathered("grandfathered"),

    /**
     * A whole tag that was registered before its subtags were, such as `zh-Hant`.
     *
     * @since 1.0.0
     */
    Redundant("redundant"),
}
