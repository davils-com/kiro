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

#ifndef KIRO_WEB_PROMPTS_H
#define KIRO_WEB_PROMPTS_H

#include "message.h"

#include <webkit2/webkit2.h>

void prompts_connect(WebKitWebView* view);
void prompts_leave(void);
gboolean prompts_print(Reader* reader);
gboolean prompts_answered(Reader* reader);
gboolean prompts_granted(Reader* reader);
gboolean prompts_chosen(Reader* reader);

#endif
