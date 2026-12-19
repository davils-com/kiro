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

package com.davils.kiro.application.addon.shortcut.config

import com.davils.kiro.application.addon.config.ConfigBuilder
import com.davils.kiro.application.addon.shortcut.config.internal.ShortcutConnector

/**
 * Keeps the changed bindings of the shortcuts in `config://shortcuts.yaml`, at most once, for an application with the
 * addon [com.davils.kiro.application.addon.shortcut.Shortcuts].
 *
 * A change of the text shows at once. The defaults an administrator shares lie below the text of the user, and a
 * policy above it, whose bindings nothing changes. A text that is not valid leaves the bindings of the application and
 * degrades the health; a single binding that cannot be read is left out and told. Only a policy with such a binding
 * refuses the start.
 *
 * @since 1.0.0
 */
public fun ConfigBuilder.shortcuts() {
    connect(ShortcutConnector())
}
