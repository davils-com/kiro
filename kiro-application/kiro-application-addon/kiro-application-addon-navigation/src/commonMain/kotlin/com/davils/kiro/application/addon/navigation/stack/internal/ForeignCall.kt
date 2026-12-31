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

package com.davils.kiro.application.addon.navigation.stack.internal

internal enum class ForeignCall(val label: String, val isFrequent: Boolean = false) {
    RouteGuard(label = "route-guard"),
    LeaveGuard(label = "leave-guard"),
    Controller(label = "controller"),
    MenuAction(label = "menu-action"),
    ExternalLink(label = "external-link"),
    Title(label = "title", isFrequent = true),
    Badge(label = "badge", isFrequent = true),
    MenuState(label = "menu-state", isFrequent = true),
}
