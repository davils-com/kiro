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

@file:OptIn(ExperimentalWasmJsInterop::class)

package com.davils.kiro.application.addon.instance.internal

import kotlin.js.ExperimentalWasmJsInterop

internal actual fun systemPlatform(): InstancePlatform = InstancePlatform(
    election = { _, name -> WebLockElection(name) },
    machine = { null },
    courier = BroadcastCourier(),
    foreground = { _ -> },
    token = { null },
    links = { listOfNotNull(locationOf().ifEmpty { null }) },
    processId = null,
    isConcluding = false,
)

@JsFun("() => (globalThis.location && globalThis.location.href) || ''")
private external fun locationOf(): String
