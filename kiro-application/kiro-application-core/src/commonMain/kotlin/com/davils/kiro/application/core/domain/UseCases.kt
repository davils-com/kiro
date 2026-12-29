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
 * Does this without an input, as `reset()`.
 *
 * @param O the type of the result.
 * @return the result.
 * @since 1.0.0
 */
public suspend operator fun <O> UseCase<Unit, O>.invoke(): O = invoke(Unit)

/**
 * Watches this without an input, as `watchServers()`.
 *
 * @param O the type of the value.
 * @return the value.
 * @since 1.0.0
 */
public operator fun <O> WatchUseCase<Unit, O>.invoke(): LiveValue<O> = invoke(Unit)
