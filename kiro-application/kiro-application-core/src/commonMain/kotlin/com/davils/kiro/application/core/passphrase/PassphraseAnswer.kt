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
package com.davils.kiro.application.core.passphrase

/**
 * What a [PassphrasePrompt] answers.
 *
 * @since 1.0.0
 */
public sealed interface PassphraseAnswer {
    /**
     * The user entered a passphrase.
     *
     * @property characters the passphrase; who asked overwrites it as soon as it is used.
     * @constructor Holds [characters] without a copy.
     * @since 1.0.0
     */
    public class Given(public val characters: CharArray) : PassphraseAnswer {
        /**
         * Shows nothing of the passphrase.
         *
         * @return the answer as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Given"
    }

    /**
     * The user does not want to enter one.
     *
     * @since 1.0.0
     */
    public object Cancelled : PassphraseAnswer {
        override fun toString(): String = "Cancelled"
    }

    /**
     * Nobody can be asked, such as on a server without a screen.
     *
     * @since 1.0.0
     */
    public object Unavailable : PassphraseAnswer {
        override fun toString(): String = "Unavailable"
    }
}
