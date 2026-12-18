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

package com.davils.kiro.application.addon.navigation.guard

/**
 * Decides whether a route may be opened, before its entry is created. Declared on a destination with
 * `guard(guard)`, and checked for every entry a request would create: navigating, going forward, opening a link,
 * restoring a snapshot and following a redirect. Going back opens no new entry and asks no route guard.
 *
 * A guard runs contained under `Timeouts.guard`: an exception fails the request with `Failed`, a timeout with
 * `TimedOut`, and the navigation does not happen either way. A guard must be safe to call from any coroutine and
 * must not navigate the router that asks it; such a request returns `Busy`.
 *
 * @since 1.0.0
 */
public fun interface RouteGuard {
    /**
     * Decides about [request].
     *
     * @param request the request, without the route values in its `toString`.
     * @return whether the route may be opened, is denied or is redirected.
     * @since 1.0.0
     */
    public suspend fun check(request: NavigationRequest): GuardDecision
}
