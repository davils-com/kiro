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
 * Where the bindings of an action come from; a later one wins over an earlier one.
 *
 * @since 1.0.0
 */
public enum class BindingSource {
    /**
     * The description of the action.
     *
     * @since 1.0.0
     */
    Default,

    /**
     * The store, such as the configuration of the user or the defaults an administrator shares.
     *
     * @since 1.0.0
     */
    Changed,

    /**
     * The policy of an administrator, which nothing changes.
     *
     * @since 1.0.0
     */
    Enforced,
}
