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
 * One thing a user can do, called like a function: `chooseLanguage(tag)`.
 *
 * A use case holds the rule of that one action and works on repositories. A page or a controller calls use cases only,
 * so what an application can do stands in one place and is tested without a page.
 *
 * ```kotlin
 * class RenameServer(private val servers: ServerRepository) : UseCase<RenameServerInput, Boolean> {
 *     override suspend fun invoke(input: RenameServerInput): Boolean {
 *         val name = input.name.trim()
 *         return name.isNotEmpty() && servers.rename(id = input.id, name = name)
 *     }
 * }
 * ```
 *
 * @param I the type of the input, [Unit] for none; several values make a class of their own, such as
 *   `RenameServerInput`.
 * @param O the type of the result.
 * @since 1.0.0
 */
public interface UseCase<in I, out O> {
    /**
     * Does it.
     *
     * @param input what it is done with.
     * @return the result.
     * @since 1.0.0
     */
    public suspend operator fun invoke(input: I): O
}
