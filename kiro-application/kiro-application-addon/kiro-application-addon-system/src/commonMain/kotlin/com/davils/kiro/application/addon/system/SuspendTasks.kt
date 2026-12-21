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

package com.davils.kiro.application.addon.system

import com.davils.kaddon.core.extension.ExtensionPoint
import com.davils.kaddon.core.extension.extensionPoint

/**
 * The extension point through which addons contribute a [SuspendTask] with `extend(SuspendTasks, task)`, keyed by its
 * name. At most [Limits.MAX_SUSPEND_TASKS] tasks run before a sleep; the rest are left out and logged.
 *
 * @since 1.0.0
 */
public val SuspendTasks: ExtensionPoint<SuspendTask> = extensionPoint(name = "kiro.system.suspend-tasks") {
    key { task -> task.name }
}
