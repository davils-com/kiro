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

package com.davils.kiro.platform.terminal

/**
 * What a program did that cannot be seen on the screen. Every text comes from the program and is nothing to trust.
 *
 * @since 1.0.0
 */
public sealed interface TerminalEvent {
    /**
     * The program rang the bell.
     *
     * @since 1.0.0
     */
    public data object Bell : TerminalEvent

    /**
     * The program named the terminal.
     *
     * @property text the name without control characters, empty for none.
     * @constructor Holds the name.
     * @since 1.0.0
     */
    public class Title(public val text: String) : TerminalEvent {
        /**
         * Shows what may be seen, never a text.
         *
         * @return the event as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Title(length=${text.length})"
    }

    /**
     * The shell went to another folder.
     *
     * @property path the absolute path.
     * @property host the computer the folder lies on, or `null` when the program named none.
     * @constructor Holds the folder.
     * @since 1.0.0
     */
    public class Folder(public val path: String, public val host: String?) : TerminalEvent {
        /**
         * Shows what may be seen, never a text.
         *
         * @return the event as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Folder(isHostNamed=${host != null})"
    }

    /**
     * The program wants to put a text onto the clipboard. Nothing happened yet.
     *
     * @property text the text.
     * @constructor Holds the text.
     * @since 1.0.0
     */
    public class Clipboard(public val text: String) : TerminalEvent {
        /**
         * Shows what may be seen, never a text.
         *
         * @return the event as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Clipboard(length=${text.length})"
    }

    /**
     * The program wants to tell the person something.
     *
     * @property title the title, empty for none.
     * @property body the text.
     * @constructor Holds the message.
     * @since 1.0.0
     */
    public class Notification(public val title: String, public val body: String) : TerminalEvent {
        /**
         * Shows what may be seen, never a text.
         *
         * @return the event as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Notification(length=${body.length})"
    }

    /**
     * The program tells how far it is.
     *
     * @property state what the number means.
     * @property percent how much is done, from 0 to 100, or `null` when nobody knows.
     * @constructor Holds the progress.
     * @since 1.0.0
     */
    public class Progress(public val state: ProgressState, public val percent: Int?) : TerminalEvent {
        /**
         * Shows what may be seen, never a text.
         *
         * @return the event as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Progress(state=$state, percent=${percent ?: ""})"
    }

    /**
     * The shell started a command.
     *
     * @property number the number of the command in this terminal.
     * @constructor Holds the number.
     * @since 1.0.0
     */
    public class CommandStarted(public val number: Long) : TerminalEvent {
        /**
         * Shows what may be seen, never a text.
         *
         * @return the event as text.
         * @since 1.0.0
         */
        override fun toString(): String = "CommandStarted($number)"
    }

    /**
     * A command of the shell ended.
     *
     * @property number the number of the command in this terminal.
     * @property exitCode how it ended, 0 for success, or `null` when the shell did not say.
     * @property millis how long it ran.
     * @constructor Holds the end.
     * @since 1.0.0
     */
    public class CommandEnded(
        public val number: Long,
        public val exitCode: Int?,
        public val millis: Long,
    ) : TerminalEvent {
        /**
         * Shows what may be seen, never a text.
         *
         * @return the event as text.
         * @since 1.0.0
         */
        override fun toString(): String = "CommandEnded($number, exitCode=${exitCode ?: ""}, millis=$millis)"
    }

    /**
     * The program chose another shape for the mouse pointer.
     *
     * @property name the name as CSS knows it, such as `text` or `pointer`, or `null` for the usual one.
     * @constructor Holds the name.
     * @since 1.0.0
     */
    public class Pointer(public val name: String?) : TerminalEvent {
        /**
         * Shows what may be seen, never a text.
         *
         * @return the event as text.
         * @since 1.0.0
         */
        override fun toString(): String = "Pointer(${name.orEmpty()})"
    }
}
