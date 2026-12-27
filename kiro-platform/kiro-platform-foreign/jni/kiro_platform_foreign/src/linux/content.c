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

#include "content.h"

#include "channel.h"
#include "pending.h"

#include <string.h>

#define SCHEME "kiro"
#define CHANNEL "kiro"
#define WORLD "kiro"
#define LINE "\r\n"
#define BETWEEN ": "
#define FOUND 200
#define MISSING 404

static WebKitWebView* page;
static Pending* requests;
static guint32 searched;

static void content_wanted(WebKitURISchemeRequest* request, gpointer data) {
    (void)data;
    const guint32 id = pending_keep(requests, g_object_ref(request));
    if (id == 0) {
        g_autoptr(GError) error = g_error_new_literal(G_IO_ERROR, G_IO_ERROR_BUSY, "Too many requests");
        webkit_uri_scheme_request_finish_error(request, error);
        g_object_unref(request);
        return;
    }
    GByteArray* message = message_new(EVENT_WANTED);
    message_number(message, id);
    message_text(message, webkit_uri_scheme_request_get_uri(request));
    channel_send(message);
}

void content_serve(WebKitWebContext* context) {
    requests = pending_new(g_object_unref);
    WebKitSecurityManager* security = webkit_web_context_get_security_manager(context);
    webkit_security_manager_register_uri_scheme_as_secure(security, SCHEME);
    webkit_security_manager_register_uri_scheme_as_cors_enabled(security, SCHEME);
    webkit_web_context_register_uri_scheme(context, SCHEME, content_wanted, NULL, NULL);
}

static SoupMessageHeaders* content_headers(const char* written) {
    SoupMessageHeaders* headers = soup_message_headers_new(SOUP_MESSAGE_HEADERS_RESPONSE);
    g_auto(GStrv) lines = g_strsplit(written, LINE, -1);
    for (char** line = lines; *line != NULL; line++) {
        char* end = strstr(*line, BETWEEN);
        if (end != NULL && end != *line) {
            *end = '\0';
            soup_message_headers_append(headers, *line, end + strlen(BETWEEN));
        }
    }
    return headers;
}

gboolean content_served(Reader* reader) {
    WebKitURISchemeRequest* request = pending_take(requests, reader_number(reader));
    const gboolean is_found = reader_byte(reader) != 0;
    g_autofree char* written = reader_text(reader);
    GBytes* bytes = reader_bytes(reader);
    if (request == NULL) {
        g_bytes_unref(bytes);
        return FALSE;
    }
    GInputStream* stream = g_memory_input_stream_new_from_bytes(bytes);
    WebKitURISchemeResponse* response = webkit_uri_scheme_response_new(stream, (gint64)g_bytes_get_size(bytes));
    SoupMessageHeaders* headers = content_headers(written);
    webkit_uri_scheme_response_set_status(response, is_found ? FOUND : MISSING, NULL);
    webkit_uri_scheme_response_set_content_type(response, soup_message_headers_get_one(headers, "Content-Type"));
    webkit_uri_scheme_response_set_http_headers(response, headers);
    webkit_uri_scheme_request_finish_with_response(request, response);
    g_object_unref(response);
    g_object_unref(stream);
    g_object_unref(request);
    g_bytes_unref(bytes);
    return TRUE;
}

static void content_called(WebKitUserContentManager* manager, WebKitJavascriptResult* result, gpointer data) {
    (void)manager;
    (void)data;
    JSCValue* value = webkit_javascript_result_get_js_value(result);
    g_autoptr(GBytes) said = jsc_value_is_string(value) ? jsc_value_to_string_as_bytes(value) : NULL;
    gsize size = 0;
    const char* text = said != NULL ? g_bytes_get_data(said, &size) : NULL;
    const char* end = text != NULL && size < MESSAGE_LARGEST ? memchr(text, '\n', size) : NULL;
    if (end == NULL) {
        return;
    }
    const gsize source = (gsize)(end - text);
    GByteArray* message = message_new(EVENT_CALLED);
    message_part(message, text, source);
    message_part(message, end + 1, size - source - 1);
    channel_send(message);
}

static void content_searched(gboolean is_found) {
    if (searched == 0) {
        return;
    }
    GByteArray* message = message_new(EVENT_SEARCHED);
    message_number(message, searched);
    message_flag(message, is_found);
    searched = 0;
    channel_send(message);
}

static void content_hit(WebKitFindController* finder, guint count, gpointer data) {
    (void)finder;
    (void)count;
    (void)data;
    content_searched(TRUE);
}

static void content_missed(WebKitFindController* finder, gpointer data) {
    (void)finder;
    (void)data;
    content_searched(FALSE);
}

static void content_add(WebKitUserContentManager* manager, WebKitUserScript* script) {
    webkit_user_content_manager_add_script(manager, script);
    webkit_user_script_unref(script);
}

void content_connect(WebKitWebView* view, WebKitUserContentManager* manager, const char* script, const char* relay) {
    page = view;
    const WebKitUserContentInjectedFrames frames = WEBKIT_USER_CONTENT_INJECT_TOP_FRAME;
    const WebKitUserScriptInjectionTime start = WEBKIT_USER_SCRIPT_INJECT_AT_DOCUMENT_START;
    content_add(manager, webkit_user_script_new_for_world(relay, frames, start, WORLD, NULL, NULL));
    content_add(manager, webkit_user_script_new(script, frames, start, NULL, NULL));
    g_signal_connect(manager, "script-message-received::" CHANNEL, G_CALLBACK(content_called), NULL);
    webkit_user_content_manager_register_script_message_handler_in_world(manager, CHANNEL, WORLD);
    WebKitFindController* finder = webkit_web_view_get_find_controller(view);
    g_signal_connect(finder, "found-text", G_CALLBACK(content_hit), NULL);
    g_signal_connect(finder, "failed-to-find-text", G_CALLBACK(content_missed), NULL);
}

gboolean content_send(Reader* reader) {
    g_autofree char* script = reader_text(reader);
    webkit_web_view_evaluate_javascript(page, script, -1, NULL, NULL, NULL, NULL, NULL);
    return TRUE;
}

static void content_evaluated(GObject* source, GAsyncResult* result, gpointer data) {
    g_autoptr(GError) error = NULL;
    JSCValue* value = webkit_web_view_call_async_javascript_function_finish(WEBKIT_WEB_VIEW(source), result, &error);
    g_autofree char* text = value != NULL ? jsc_value_to_string(value) : NULL;
    const gboolean is_fitting = text != NULL && strlen(text) < MESSAGE_LARGEST;
    GByteArray* message = message_new(EVENT_EVALUATED);
    message_number(message, GPOINTER_TO_UINT(data));
    message_flag(message, is_fitting);
    message_words(message,
                  is_fitting      ? text
                  : error != NULL ? error->message
                                  : NULL,
                  is_fitting ? MESSAGE_LARGEST : G_MAXUINT16);
    channel_send(message);
    g_clear_object(&value);
}

gboolean content_evaluate(Reader* reader) {
    const guint32 id = reader_number(reader);
    g_autofree char* script = reader_text(reader);
    webkit_web_view_call_async_javascript_function(page, script, -1, NULL, NULL, NULL, NULL, content_evaluated,
                                                   GUINT_TO_POINTER(id));
    return TRUE;
}

gboolean content_find(Reader* reader) {
    content_searched(FALSE);
    searched = reader_number(reader);
    const gboolean is_backward = reader_byte(reader) != 0;
    g_autofree char* text = reader_text(reader);
    const guint32 direction = is_backward ? WEBKIT_FIND_OPTIONS_BACKWARDS : WEBKIT_FIND_OPTIONS_NONE;
    const guint32 options = direction | WEBKIT_FIND_OPTIONS_CASE_INSENSITIVE | WEBKIT_FIND_OPTIONS_WRAP_AROUND;
    webkit_find_controller_search(webkit_web_view_get_find_controller(page), text, options, 1);
    return TRUE;
}
