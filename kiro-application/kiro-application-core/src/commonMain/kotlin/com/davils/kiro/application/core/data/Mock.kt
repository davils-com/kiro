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
 * The [DataSource] that keeps everything in memory, for tests. It implements the interface of its source and this one,
 * and behaves like the [Service] of the same source:
 *
 * ```kotlin
 * class ServerMock(servers: List<ServerRecord> = emptyList()) : ServerSource, Mock
 * ```
 *
 * @since 1.0.0
 */
public interface Mock : DataSource
