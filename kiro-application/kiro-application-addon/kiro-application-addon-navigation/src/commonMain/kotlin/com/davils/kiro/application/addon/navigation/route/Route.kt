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

package com.davils.kiro.application.addon.navigation.route

/**
 * A place of the application together with the values it needs, such as the server with the id 3.
 *
 * A route is a plain class of the application, immutable, with `equals` and `hashCode` over its values, so that two
 * routes to the same place are equal. The navigation finds the destination of a route by its exact class, never by a
 * supertype, and turns it into a link only through the explicit codec of its [Destination]. Nothing of the navigation
 * shows a route in a `toString`, a log record or an event, so a route may hold values the user must not see there.
 *
 * @since 1.0.0
 */
public interface Route
