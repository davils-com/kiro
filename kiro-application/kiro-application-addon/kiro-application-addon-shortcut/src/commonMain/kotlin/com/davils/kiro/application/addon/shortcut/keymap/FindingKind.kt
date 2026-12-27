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

package com.davils.kiro.application.addon.shortcut.keymap

/**
 * What a [KeymapFinding] says about a binding.
 *
 * @property severity how much it matters.
 * @since 1.0.0
 */
public enum class FindingKind(public val severity: FindingSeverity) {
    /**
     * Two bindings of equal weight are the same, or one begins the other. Neither works, so that the keys never start
     * an action by chance.
     *
     * @since 1.0.0
     */
    Ambiguous(FindingSeverity.Error),

    /**
     * Another action with more weight has the same keys, or keys that begin or continue them, so that this binding
     * does not work. An action of a context also loses to one of the whole application that is protected or whose keys
     * an administrator enforces.
     *
     * @since 1.0.0
     */
    Overridden(FindingSeverity.Warning),

    /**
     * An action of a context has the keys of an action of the whole application, which therefore rests while the
     * focus is in the context.
     *
     * @since 1.0.0
     */
    Shadowed(FindingSeverity.Info),

    /**
     * The operating system or the browser keeps the keys for itself, so that they may never arrive.
     *
     * @since 1.0.0
     */
    Reserved(FindingSeverity.Warning),

    /**
     * The platform does not deliver the key at all.
     *
     * @since 1.0.0
     */
    Unavailable(FindingSeverity.Warning),

    /**
     * The keys type a character on some keyboards, where they do not start the action.
     *
     * @since 1.0.0
     */
    TypesCharacter(FindingSeverity.Info),

    /**
     * A protected action was to lose its last binding, by a change of its own or to an action with more weight, and
     * keeps its defaults.
     *
     * @since 1.0.0
     */
    Protected(FindingSeverity.Warning),

    /**
     * A stored binding cannot be read or is not allowed for the action, and is left out.
     *
     * @since 1.0.0
     */
    Invalid(FindingSeverity.Error),

    /**
     * The store names an action that is not there, such as one of an addon that is not loaded.
     *
     * @since 1.0.0
     */
    UnknownAction(FindingSeverity.Warning),

    /**
     * Two parts describe an action with the same id, and the later one is left out.
     *
     * @since 1.0.0
     */
    DuplicateAction(FindingSeverity.Error),

    /**
     * There are more actions than [com.davils.kiro.application.addon.shortcut.Limits.MAX_ACTIONS], and those after the
     * limit are left out; the finding names the first of them.
     *
     * @since 1.0.0
     */
    TooMany(FindingSeverity.Error),
}
