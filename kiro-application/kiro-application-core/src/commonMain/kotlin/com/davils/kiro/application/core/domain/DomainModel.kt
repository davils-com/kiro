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
 * Something the application is about, as its rules and its pages know it: an immutable value that knows nothing of
 * files, servers or formats.
 *
 * What a [com.davils.kiro.application.core.data.DataSource] delivers is a
 * [com.davils.kiro.application.core.data.DataTransferObject] instead, and only a mapper turns one into the other. A
 * change of a format therefore ends at the mapper and never reaches a page.
 *
 * @since 1.0.0
 */
public interface DomainModel
