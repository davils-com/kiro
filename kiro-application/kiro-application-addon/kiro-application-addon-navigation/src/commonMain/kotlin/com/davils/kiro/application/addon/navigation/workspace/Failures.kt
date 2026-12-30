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

package com.davils.kiro.application.addon.navigation.workspace

import com.davils.kiro.application.addon.navigation.workspace.internal.WorkspaceImpl

/**
 * Finds the view whose content threw [failure] while it was composed, measured or drawn the first time, such as in the
 * failure handler of a window, to put it aside with [Workspace.fail]. Ask once for each failure.
 *
 * @param failure what was thrown.
 * @return the id of the view, or `null` if none is known, as for a failure in an event handler of a view.
 * @since 1.0.0
 */
public fun Workspace.culpritOf(failure: Throwable): String? = (this as? WorkspaceImpl)?.failedBy(failure)
