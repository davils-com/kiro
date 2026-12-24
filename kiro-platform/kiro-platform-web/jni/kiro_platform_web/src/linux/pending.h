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

#ifndef KIRO_WEB_PENDING_H
#define KIRO_WEB_PENDING_H

#include <glib.h>

typedef struct Pending Pending;

Pending* pending_new(GDestroyNotify release);
guint32 pending_keep(Pending* pending, gpointer value);
gpointer pending_take(Pending* pending, guint32 id);
void pending_free(Pending* pending);

#endif
