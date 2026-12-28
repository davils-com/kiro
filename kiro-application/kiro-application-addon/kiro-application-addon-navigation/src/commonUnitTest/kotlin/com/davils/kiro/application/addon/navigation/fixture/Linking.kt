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

package com.davils.kiro.application.addon.navigation.fixture

import com.davils.kiro.application.addon.navigation.link.internal.LinkObserver
import com.davils.kiro.application.addon.navigation.link.internal.LinkResolver
import com.davils.kiro.application.addon.navigation.link.internal.LinksImpl
import com.davils.kiro.application.addon.navigation.state.internal.Snapshots
import com.davils.kiro.application.addon.navigation.window.WindowKind

internal fun Desk.linksOf(vararg kinds: WindowKind<*>, observer: LinkObserver = LinkObserver.NONE): LinksImpl =
    LinksImpl(
        resolver = { LinkResolver(destinations) },
        windows = router,
        kinds = { kinds.toList() },
        fallback = fallback,
        observer = observer,
    )

internal fun Desk.snapshotsOf(vararg kinds: WindowKind<*>): Snapshots = Snapshots(
    windows = router,
    resolver = { LinkResolver(destinations) },
    kinds = { kinds.toList() },
    fallback = fallback,
)
