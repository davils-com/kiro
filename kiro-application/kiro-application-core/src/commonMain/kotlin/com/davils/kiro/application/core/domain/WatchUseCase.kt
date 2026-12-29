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
package com.davils.kiro.application.core.domain

/**
 * Something a user can see, which changes while it is shown, called like a function: `watchServer(id)`.
 *
 * It is the reading counterpart of [UseCase]. The [LiveValue] it returns is there at once and is followed with its
 * `changes`:
 *
 * ```kotlin
 * class WatchServers(private val servers: ServerRepository) : WatchUseCase<Unit, List<Server>> {
 *     override fun invoke(input: Unit): LiveValue<List<Server>> = servers.all
 * }
 * ```
 *
 * @param I the type of the input, [Unit] for none; several values make a class of their own.
 * @param O the type of the value.
 * @since 1.0.0
 */
public interface WatchUseCase<in I, out O> {
    /**
     * Watches it. Nothing runs until the `changes` of the result are collected.
     *
     * @param input what is watched.
     * @return the value.
     * @since 1.0.0
     */
    public operator fun invoke(input: I): LiveValue<O>
}
