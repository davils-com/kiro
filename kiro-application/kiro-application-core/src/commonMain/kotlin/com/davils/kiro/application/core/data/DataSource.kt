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
 * Where data comes from, described without saying how: an interface of an application extends this one with its own
 * functions, which speak in [DataTransferObject]s.
 *
 * ```kotlin
 * interface ServerSource : DataSource {
 *     suspend fun load(id: Long): ServerRecord?
 * }
 * ```
 *
 * It has two implementations: a [Service], which talks to the real thing, and a [Mock], which keeps everything in
 * memory. A [Repository] knows only the interface, so it never notices which of them it works with.
 *
 * @since 1.0.0
 */
public interface DataSource
