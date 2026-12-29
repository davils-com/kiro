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
package com.davils.kiro.application.core.data

/**
 * The [DataSource] that talks to the real thing, such as a file, a server or the operating system. It implements the
 * interface of its source and this one:
 *
 * ```kotlin
 * class ServerService(private val client: HttpClient) : ServerSource, Service
 * ```
 *
 * Only the place that wires the application together names a service.
 *
 * @since 1.0.0
 */
public interface Service : DataSource
