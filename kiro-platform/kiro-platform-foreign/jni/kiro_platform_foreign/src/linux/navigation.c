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

#include "navigation.h"

#include "channel.h"
#include "page.h"
#include "pending.h"
#include "profile.h"

#include <string.h>

#define ATTACHED "attachment"
#define FILTERED 104

typedef enum Stage {
    STAGE_MOVE = 0,
    STAGE_WINDOW = 1,
    STAGE_PAGE = 2,
} Stage;

typedef enum Flag {
    FLAG_PERSONAL = 1,
    FLAG_RETURNING = 2,
    FLAG_REDIRECTED = 4,
} Flag;

static Pending* decisions;
static char* told;
static gboolean has_failed;

static const char* navigation_place(WebKitWebView* view) {
    WebKitBackForwardList* list = webkit_web_view_get_back_forward_list(view);
    WebKitBackForwardListItem* item = webkit_back_forward_list_get_current_item(list);
    return item != NULL ? webkit_back_forward_list_item_get_uri(item) : NULL;
}

static void navigation_place_tell(WebKitWebView* view, Event event) {
    const char* place = navigation_place(view);
    if (event == EVENT_RENAMED && g_strcmp0(told, place) == 0) {
        return;
    }
    g_free(told);
    told = g_strdup(place);
    GByteArray* message = message_new(event);
    message_text(message, place);
    channel_send(message);
}

static void navigation_tell(WebKitWebView* view) {
    navigation_place_tell(view, EVENT_RENAMED);
    GByteArray* title = message_new(EVENT_TITLED);
    message_text(title, webkit_web_view_get_title(view));
    channel_send(title);
    GByteArray* progress = message_new(EVENT_PROGRESSED);
    message_flag(progress, webkit_web_view_is_loading(view));
    message_decimal(progress, webkit_web_view_get_estimated_load_progress(view));
    channel_send(progress);
    GByteArray* history = message_new(EVENT_REMEMBERED);
    message_flag(history, webkit_web_view_can_go_back(view));
    message_flag(history, webkit_web_view_can_go_forward(view));
    channel_send(history);
}

static void navigation_changed(GObject* object, GParamSpec* property, gpointer data) {
    (void)object;
    (void)property;
    navigation_tell(WEBKIT_WEB_VIEW(data));
}

static void navigation_remembered(WebKitBackForwardList* list, WebKitBackForwardListItem* item, gpointer removed,
                                  gpointer data) {
    (void)list;
    (void)item;
    (void)removed;
    navigation_tell(WEBKIT_WEB_VIEW(data));
}

static void navigation_loading(WebKitWebView* view, WebKitLoadEvent stage, gpointer data) {
    (void)data;
    if (stage == WEBKIT_LOAD_STARTED) {
        has_failed = FALSE;
    }
    const gboolean is_shown = stage == WEBKIT_LOAD_COMMITTED;
    const gboolean is_done = stage == WEBKIT_LOAD_FINISHED && !has_failed;
    if (is_shown || is_done) {
        navigation_place_tell(view, is_shown ? EVENT_MOVED : EVENT_LOADED);
        navigation_tell(view);
    }
}

static Failure navigation_reason(const GError* error) {
    return g_error_matches(error, WEBKIT_POLICY_ERROR, FILTERED) ? FAILURE_NOT_ALLOWED : FAILURE_NOT_LOADED;
}

static gboolean navigation_is_harmless(const GError* error) {
    return g_error_matches(error, WEBKIT_NETWORK_ERROR, WEBKIT_NETWORK_ERROR_CANCELLED) ||
           g_error_matches(error, WEBKIT_POLICY_ERROR, WEBKIT_POLICY_ERROR_FRAME_LOAD_INTERRUPTED_BY_POLICY_CHANGE);
}

static gboolean navigation_failed(WebKitWebView* view, WebKitLoadEvent stage, const char* address, GError* error,
                                  gpointer data) {
    (void)stage;
    (void)address;
    (void)data;
    has_failed = TRUE;
    if (!navigation_is_harmless(error)) {
        page_fail(navigation_reason(error), error->message);
    }
    navigation_tell(view);
    return TRUE;
}

static gboolean navigation_untrusted(WebKitWebView* view, const char* address, GTlsCertificate* certificate,
                                     GTlsCertificateFlags errors, gpointer data) {
    (void)view;
    (void)address;
    (void)certificate;
    (void)errors;
    (void)data;
    has_failed = TRUE;
    page_fail(FAILURE_NOT_TRUSTED, NULL);
    return TRUE;
}

static void navigation_gone(WebKitWebView* view, WebKitWebProcessTerminationReason reason, gpointer data) {
    (void)view;
    (void)reason;
    (void)data;
    has_failed = TRUE;
    page_fail(FAILURE_CRASHED, NULL);
}

static guint8 navigation_flags(WebKitNavigationAction* action) {
    const WebKitNavigationType type = webkit_navigation_action_get_navigation_type(action);
    const gboolean is_returning = type == WEBKIT_NAVIGATION_TYPE_BACK_FORWARD || type == WEBKIT_NAVIGATION_TYPE_RELOAD;
    const int personal = webkit_navigation_action_is_user_gesture(action) ? FLAG_PERSONAL : 0;
    const int returning = is_returning ? FLAG_RETURNING : 0;
    const int redirected = webkit_navigation_action_is_redirect(action) ? FLAG_REDIRECTED : 0;
    return (guint8)(personal | returning | redirected);
}

static Stage navigation_stage(WebKitWebView* view, WebKitPolicyDecisionType type, guint8 flags, const char* address) {
    if (type == WEBKIT_POLICY_DECISION_TYPE_NEW_WINDOW_ACTION) {
        return STAGE_WINDOW;
    }
    const gboolean is_redirected = (flags & FLAG_REDIRECTED) != 0;
    return is_redirected && g_strcmp0(webkit_web_view_get_uri(view), address) == 0 ? STAGE_PAGE : STAGE_MOVE;
}

static void navigation_ask(WebKitPolicyDecision* decision, Stage stage, guint8 flags, const char* address) {
    const guint32 id = pending_keep(decisions, g_object_ref(decision));
    if (id == 0) {
        webkit_policy_decision_ignore(decision);
        g_object_unref(decision);
        return;
    }
    GByteArray* message = message_new(EVENT_DECIDE);
    message_number(message, id);
    message_byte(message, (guint8)stage);
    message_byte(message, flags);
    message_text(message, address);
    channel_send(message);
}

static void navigation_offer(const char* address, const char* name, gboolean is_page) {
    GByteArray* message = message_new(EVENT_OFFERED);
    message_text(message, address);
    message_text(message, name);
    message_flag(message, is_page);
    channel_send(message);
}

static gboolean navigation_is_attached(WebKitURIResponse* response) {
    SoupMessageHeaders* headers = webkit_uri_response_get_http_headers(response);
    const char* value = headers != NULL ? soup_message_headers_get_one(headers, "Content-Disposition") : NULL;
    if (value == NULL) {
        return FALSE;
    }
    g_autofree char* kind = g_strstrip(g_strdup(value));
    return g_ascii_strncasecmp(kind, ATTACHED, strlen(ATTACHED)) == 0;
}

static gboolean navigation_is_file(WebKitResponsePolicyDecision* decision) {
    return navigation_is_attached(webkit_response_policy_decision_get_response(decision)) ||
           !webkit_response_policy_decision_is_mime_type_supported(decision);
}

static gboolean navigation_is_inline(WebKitResponsePolicyDecision* decision, const char* address) {
    const gboolean is_inline = g_str_has_prefix(address, "data:") || g_str_has_prefix(address, "blob:");
    return is_inline && webkit_response_policy_decision_is_main_frame_main_resource(decision);
}

static void navigation_show(WebKitPolicyDecision* decision, WebKitResponsePolicyDecision* shown) {
    WebKitURIResponse* response = webkit_response_policy_decision_get_response(shown);
    const char* address = webkit_uri_response_get_uri(response);
    if (navigation_is_file(shown)) {
        navigation_offer(address, webkit_uri_response_get_suggested_filename(response),
                         webkit_response_policy_decision_is_main_frame_main_resource(shown));
        webkit_policy_decision_ignore(decision);
        return;
    }
    if (navigation_is_inline(shown, address)) {
        navigation_ask(decision, STAGE_PAGE, 0, address);
        return;
    }
    webkit_policy_decision_use(decision);
}

static gboolean navigation_decide(WebKitWebView* view, WebKitPolicyDecision* decision, WebKitPolicyDecisionType type,
                                  gpointer data) {
    (void)data;
    if (!profile_is_locked_up()) {
        webkit_policy_decision_ignore(decision);
        page_fail(FAILURE_BROKEN, "WebKit does not lock up its pages here");
        return TRUE;
    }
    if (type == WEBKIT_POLICY_DECISION_TYPE_RESPONSE) {
        navigation_show(decision, WEBKIT_RESPONSE_POLICY_DECISION(decision));
        return TRUE;
    }
    WebKitNavigationPolicyDecision* navigation = WEBKIT_NAVIGATION_POLICY_DECISION(decision);
    WebKitNavigationAction* action = webkit_navigation_policy_decision_get_navigation_action(navigation);
    const char* address = webkit_uri_request_get_uri(webkit_navigation_action_get_request(action));
    const guint8 flags = navigation_flags(action);
    navigation_ask(decision, navigation_stage(view, type, flags, address), flags, address);
    return TRUE;
}

static GtkWidget* navigation_window(WebKitWebView* view, WebKitNavigationAction* action, gpointer data) {
    (void)view;
    (void)action;
    (void)data;
    return NULL;
}

static void navigation_downloaded(WebKitWebContext* context, WebKitDownload* download, gpointer data) {
    (void)context;
    (void)data;
    const char* address = webkit_uri_request_get_uri(webkit_download_get_request(download));
    navigation_offer(address, NULL, FALSE);
    webkit_download_cancel(download);
}

static gboolean navigation_signed(WebKitWebView* view, WebKitAuthenticationRequest* request, gpointer data) {
    (void)view;
    (void)data;
    webkit_authentication_request_cancel(request);
    return TRUE;
}

void navigation_connect(WebKitWebView* view, WebKitWebContext* context) {
    decisions = pending_new(g_object_unref);
    g_signal_connect(view, "load-changed", G_CALLBACK(navigation_loading), NULL);
    g_signal_connect(view, "load-failed", G_CALLBACK(navigation_failed), NULL);
    g_signal_connect(view, "load-failed-with-tls-errors", G_CALLBACK(navigation_untrusted), NULL);
    g_signal_connect(view, "web-process-terminated", G_CALLBACK(navigation_gone), NULL);
    g_signal_connect(view, "decide-policy", G_CALLBACK(navigation_decide), NULL);
    g_signal_connect(view, "create", G_CALLBACK(navigation_window), NULL);
    g_signal_connect(view, "authenticate", G_CALLBACK(navigation_signed), NULL);
    g_signal_connect(view, "notify::uri", G_CALLBACK(navigation_changed), view);
    g_signal_connect(view, "notify::title", G_CALLBACK(navigation_changed), view);
    g_signal_connect(view, "notify::is-loading", G_CALLBACK(navigation_changed), view);
    g_signal_connect(view, "notify::estimated-load-progress", G_CALLBACK(navigation_changed), view);
    g_signal_connect(webkit_web_view_get_back_forward_list(view), "changed", G_CALLBACK(navigation_remembered), view);
    g_signal_connect(context, "download-started", G_CALLBACK(navigation_downloaded), NULL);
}

gboolean navigation_decided(Reader* reader) {
    WebKitPolicyDecision* decision = pending_take(decisions, reader_number(reader));
    const gboolean is_allowed = reader_byte(reader) != 0;
    if (decision == NULL) {
        return FALSE;
    }
    if (is_allowed) {
        webkit_policy_decision_use(decision);
    } else {
        webkit_policy_decision_ignore(decision);
    }
    g_object_unref(decision);
    return TRUE;
}
