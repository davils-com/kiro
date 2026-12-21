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

package com.davils.kiro.application.addon.instance

/**
 * Why the running instance refused what a later start handed over, or did not take a part of its own start.
 *
 * Its [code] is what travels between the processes and what events and records show.
 *
 * @property code the stable code of the rejection.
 * @since 1.0.0
 */
public enum class ForwardRejection(public val code: Int) {
    /**
     * An argument that the application did not declare, or an option without its value.
     *
     * @since 1.0.0
     */
    UnknownArgument(code = 1),

    /**
     * A link whose scheme the application or the policy does not allow.
     *
     * @since 1.0.0
     */
    DisallowedScheme(code = 2),

    /**
     * A link that carries a user, whitespace, a control character or is too long.
     *
     * @since 1.0.0
     */
    InvalidLink(code = 3),

    /**
     * A file that is no absolute, normalized path.
     *
     * @since 1.0.0
     */
    InvalidFile(code = 4),

    /**
     * More bytes, arguments, files or links than [Limits] or the policy allow.
     *
     * @since 1.0.0
     */
    TooLarge(code = 5),

    /**
     * More handoffs within a second than allowed.
     *
     * @since 1.0.0
     */
    RateLimited(code = 6),

    /**
     * A version of the protocol this instance does not speak.
     *
     * @since 1.0.0
     */
    ProtocolMismatch(code = 7),

    /**
     * A message that is not one of the protocol, or one that came too late.
     *
     * @since 1.0.0
     */
    Malformed(code = 8),

    /**
     * The application refused the activation, because it stopped or holds too many already.
     *
     * @since 1.0.0
     */
    Refused(code = 9),

    /**
     * A process of another user tried to connect and was turned away before it could send anything.
     *
     * @since 1.0.0
     */
    ForeignPeer(code = 10),

    ;

    /**
     * Finds rejections by their code.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The rejection with [code].
         *
         * @param code the code.
         * @return the rejection, or `null` if no rejection has it.
         * @since 1.0.0
         */
        public fun of(code: Int): ForwardRejection? = entries.firstOrNull { rejection -> rejection.code == code }
    }
}
