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

package com.davils.kiro.application.addon.navigation.ui.internal

import com.davils.katalog.files.FilePath
import com.davils.kiro.application.addon.instance.Handoff
import com.davils.kiro.application.addon.instance.InstanceState
import com.davils.kiro.application.addon.navigation.host.internal.linkTextOf
import com.davils.kore.core.failure.isolated
import java.net.URI

internal class DesktopTarget(
    private val session: DesktopSessionImpl,
    private val actions: MenuActions,
    private val instance: () -> InstanceState?,
) : ActivationTarget {
    override val isShownOnHandoff: Boolean get() = instance()?.handoff == Handoff.Show

    override fun allows(link: String): Boolean = instance()?.isAllowed(link) ?: true

    override suspend fun link(link: String) {
        val text = isolated { linkTextOf(URI(link)) }.getOrNull() ?: return
        val result = session.router.links.open(text = text, target = actions.linkTarget)
        session.call(name = "link") { actions.onLink(this, result) }
    }

    override fun files(files: List<FilePath>) {
        val action = actions.openFiles ?: return
        session.call(name = "open-files") { action(files) }
    }

    override fun show() {
        session.show()
    }

    override fun toString(): String = "DesktopTarget($session)"
}
