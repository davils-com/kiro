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

#include "composer.h"

#include "channel.h"

#include <string.h>

struct _KiroComposer {
    WebKitInputMethodContext parent;
    char* text;
    guint32 cursor;
};

G_DEFINE_FINAL_TYPE(KiroComposer, kiro_composer, WEBKIT_TYPE_INPUT_METHOD_CONTEXT)

static void composer_tell(gboolean is_writing, const GdkRectangle* area) {
    GByteArray* message = message_new(EVENT_WRITING);
    message_flag(message, is_writing);
    message_number(message, (guint32)area->x);
    message_number(message, (guint32)area->y);
    message_number(message, (guint32)area->width);
    message_number(message, (guint32)area->height);
    channel_send(message);
}

static void composer_preedit(WebKitInputMethodContext* context, char** text, GList** underlines, guint* cursor) {
    const KiroComposer* composer = KIRO_COMPOSER(context);
    const glong length = g_utf8_strlen(composer->text, -1);
    if (text != NULL) {
        *text = g_strdup(composer->text);
    }
    if (underlines != NULL) {
        *underlines = length > 0 ? g_list_prepend(NULL, webkit_input_method_underline_new(0, (guint)length)) : NULL;
    }
    if (cursor != NULL) {
        *cursor = MIN(composer->cursor, (guint)length);
    }
}

static gboolean composer_filter(WebKitInputMethodContext* context, GdkEventKey* event) {
    (void)context;
    (void)event;
    return FALSE;
}

static void composer_focus_in(WebKitInputMethodContext* context) {
    (void)context;
    const GdkRectangle area = {0};
    composer_tell(TRUE, &area);
}

static void composer_focus_out(WebKitInputMethodContext* context) {
    (void)context;
    const GdkRectangle area = {0};
    composer_tell(FALSE, &area);
}

static void composer_area(WebKitInputMethodContext* context, int left, int top, int width, int height) {
    (void)context;
    const GdkRectangle area = {.x = left, .y = top, .width = width, .height = height};
    composer_tell(TRUE, &area);
}

static void composer_reset(WebKitInputMethodContext* context) {
    composer_compose(KIRO_COMPOSER(context), "", 0);
}

static void kiro_composer_finalize(GObject* object) {
    g_free(KIRO_COMPOSER(object)->text);
    G_OBJECT_CLASS(kiro_composer_parent_class)->finalize(object);
}

static void kiro_composer_class_init(KiroComposerClass* type) {
    G_OBJECT_CLASS(type)->finalize = kiro_composer_finalize;
    WebKitInputMethodContextClass* context = WEBKIT_INPUT_METHOD_CONTEXT_CLASS(type);
    context->get_preedit = composer_preedit;
    context->filter_key_event = composer_filter;
    context->notify_focus_in = composer_focus_in;
    context->notify_focus_out = composer_focus_out;
    context->notify_cursor_area = composer_area;
    context->reset = composer_reset;
}

static void kiro_composer_init(KiroComposer* composer) {
    composer->text = g_strdup("");
}

KiroComposer* composer_new(void) {
    return g_object_new(kiro_composer_get_type(), NULL);
}

void composer_compose(KiroComposer* composer, const char* text, guint32 cursor) {
    const gboolean was_composing = strlen(composer->text) > 0;
    const gboolean is_composing = strlen(text) > 0;
    if (!was_composing && !is_composing) {
        return;
    }
    g_free(composer->text);
    composer->text = g_strdup(text);
    composer->cursor = cursor;
    if (!was_composing) {
        g_signal_emit_by_name(composer, "preedit-started");
    }
    g_signal_emit_by_name(composer, "preedit-changed");
    if (!is_composing) {
        g_signal_emit_by_name(composer, "preedit-finished");
    }
}

void composer_write(KiroComposer* composer, const char* text) {
    composer_compose(composer, "", 0);
    if (strlen(text) > 0) {
        g_signal_emit_by_name(composer, "committed", text);
    }
}
