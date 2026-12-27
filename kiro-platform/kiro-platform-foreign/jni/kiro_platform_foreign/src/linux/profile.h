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

#ifndef KIRO_WEB_PROFILE_H
#define KIRO_WEB_PROFILE_H

#include <webkit2/webkit2.h>

#define PROFILE_NONE (-1)
#define PROFILE_IN_USE (-2)
#define PROFILE_BROKEN (-3)

typedef void (*ProfileFiltered)(WebKitUserContentFilter* filter, const char* problem);

int profile_lock(const char* folder, const char** problem);
gboolean profile_is_locked_up(void);
WebKitWebContext* profile_context(const char* folder);
void profile_filter(const char* rules, ProfileFiltered done);

#endif
