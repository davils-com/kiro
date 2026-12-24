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

#ifndef KIRO_WEB_PAGE_H
#define KIRO_WEB_PAGE_H

#include "composer.h"
#include "message.h"

#include <webkit2/webkit2.h>

typedef enum OpenFlag {
    OPEN_SCRIPT = 1,
    OPEN_INSPECTABLE = 2,
    OPEN_CAPTURE = 4,
    OPEN_PEERS = 8,
} OpenFlag;

typedef enum Failure {
    FAILURE_NOT_LOADED = 0,
    FAILURE_NOT_TRUSTED = 1,
    FAILURE_CRASHED = 2,
    FAILURE_BROKEN = 3,
    FAILURE_IN_USE = 4,
    FAILURE_NOT_ALLOWED = 5,
} Failure;

typedef struct Page {
    GtkWidget* window;
    WebKitWebView* view;
    WebKitWebContext* context;
    KiroComposer* composer;
    gdouble zoom;
    gdouble scale;
    gboolean is_inspectable;
    int lock;
} Page;

gboolean page_handle(guint8 command, Reader* reader);
void page_close(void);
void page_fail(Failure failure, const char* detail);

#endif
