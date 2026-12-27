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

#include "page.h"

#include "channel.h"
#include "content.h"
#include "input.h"
#include "navigation.h"
#include "painter.h"
#include "profile.h"
#include "prompts.h"

#define WIDTH 800
#define HEIGHT 600
#define SCALE_LARGEST 32.0
#define TRANSPORT "WebTransport"
#define NOT_DRAGGED "* { -webkit-user-drag: none !important; }"

typedef gboolean (*PageCommand)(Reader* reader);

static const char* const page_closed[] = {"LinkPreconnect", "LinkPreconnectEarlyHints", "ScreenCapture",
                                          "SpeculationRulesPrefetch", NULL};

static Page page = {.zoom = 1, .scale = 1, .lock = -1};

void page_fail(Failure failure, const char* detail) {
    GByteArray* message = message_new(EVENT_FAILED);
    message_byte(message, (guint8)failure);
    message_text(message, detail);
    channel_send(message);
}

static void page_magnify(void) {
    webkit_web_view_set_zoom_level(page.view, page.zoom * page.scale);
}

static gboolean page_is_closed(const char* feature, gboolean is_peering) {
    return g_strv_contains(page_closed, feature) || (!is_peering && g_str_equal(feature, TRANSPORT));
}

static void page_close_features(WebKitSettings* settings, gboolean is_peering) {
    WebKitFeatureList* features = webkit_settings_get_all_features();
    for (gsize place = 0; place < webkit_feature_list_get_length(features); place++) {
        WebKitFeature* feature = webkit_feature_list_get(features, place);
        if (page_is_closed(webkit_feature_get_identifier(feature), is_peering)) {
            webkit_settings_set_feature_enabled(settings, feature, FALSE);
        }
    }
    webkit_feature_list_unref(features);
}

static WebKitSettings* page_settings(guint32 flags) {
    const gboolean is_scripted = (flags & OPEN_SCRIPT) != 0;
    const gboolean is_peering = (flags & OPEN_PEERS) != 0;
    WebKitSettings* settings = webkit_settings_new();
    webkit_settings_set_enable_javascript(settings, is_scripted);
    webkit_settings_set_enable_javascript_markup(settings, is_scripted);
    webkit_settings_set_javascript_can_open_windows_automatically(settings, FALSE);
    webkit_settings_set_allow_file_access_from_file_urls(settings, FALSE);
    webkit_settings_set_allow_universal_access_from_file_urls(settings, FALSE);
    webkit_settings_set_enable_webrtc(settings, is_peering);
    webkit_settings_set_enable_media_stream(settings, (flags & OPEN_CAPTURE) != 0);
    webkit_settings_set_enable_developer_extras(settings, page.is_inspectable);
    webkit_settings_set_enable_back_forward_navigation_gestures(settings, FALSE);
    webkit_settings_set_enable_write_console_messages_to_stdout(settings, FALSE);
    webkit_settings_set_enable_fullscreen(settings, FALSE);
    webkit_settings_set_enable_page_cache(settings, FALSE);
    page_close_features(settings, is_peering);
    return settings;
}

static gboolean page_detached(WebKitWebInspector* inspector, gpointer data) {
    (void)inspector;
    (void)data;
    return TRUE;
}

static void page_create(guint32 flags, const char* script, const char* relay) {
    page.is_inspectable = (flags & OPEN_INSPECTABLE) != 0;
    WebKitUserContentManager* manager = webkit_user_content_manager_new();
    WebKitSettings* settings = page_settings(flags);
    page.view = WEBKIT_WEB_VIEW(g_object_new(WEBKIT_TYPE_WEB_VIEW, "web-context", page.context, "user-content-manager",
                                             manager, "settings", settings, NULL));
    page.composer = composer_new();
    webkit_web_view_set_input_method_context(page.view, WEBKIT_INPUT_METHOD_CONTEXT(page.composer));
    WebKitUserStyleSheet* sheet = webkit_user_style_sheet_new(NOT_DRAGGED, WEBKIT_USER_CONTENT_INJECT_ALL_FRAMES,
                                                              WEBKIT_USER_STYLE_LEVEL_USER, NULL, NULL);
    webkit_user_content_manager_add_style_sheet(manager, sheet);
    webkit_user_style_sheet_unref(sheet);
    g_signal_connect(webkit_web_view_get_inspector(page.view), "attach", G_CALLBACK(page_detached), NULL);
    navigation_connect(page.view, page.context);
    content_connect(page.view, manager, script, relay);
    prompts_connect(page.view);
    page.window = gtk_offscreen_window_new();
    painter_open(page.window);
    painter_resize(WIDTH, HEIGHT);
    input_connect(page.window, GTK_WIDGET(page.view));
    gtk_container_add(GTK_CONTAINER(page.window), GTK_WIDGET(page.view));
    gtk_widget_show_all(page.window);
    page_magnify();
    g_object_unref(settings);
    g_object_unref(manager);
}

static void page_filtered(WebKitUserContentFilter* filter, const char* problem) {
    if (filter == NULL) {
        page_fail(FAILURE_BROKEN, problem);
        return;
    }
    webkit_user_content_manager_add_filter(webkit_web_view_get_user_content_manager(page.view), filter);
    GByteArray* message = message_new(EVENT_READY);
    char* version =
        g_strdup_printf("%u.%u.%u", webkit_get_major_version(), webkit_get_minor_version(), webkit_get_micro_version());
    message_text(message, version);
    g_free(version);
    channel_send(message);
}

static gboolean page_open(Reader* reader) {
    const guint32 flags = reader_number(reader);
    g_autofree char* folder = reader_text(reader);
    g_autofree char* filter = reader_text(reader);
    g_autofree char* script = reader_text(reader);
    g_autofree char* relay = reader_text(reader);
    if (!reader_is_done(reader) || page.view != NULL) {
        return FALSE;
    }
    const char* problem = NULL;
    page.lock = profile_lock(folder, &problem);
    if (problem != NULL) {
        page_fail(page.lock == PROFILE_IN_USE ? FAILURE_IN_USE : FAILURE_NOT_LOADED, problem);
        return TRUE;
    }
    page.context = profile_context(folder);
    content_serve(page.context);
    page_create(flags, script, relay);
    profile_filter(filter, page_filtered);
    return TRUE;
}

static gboolean page_load(Reader* reader) {
    g_autofree char* address = reader_text(reader);
    webkit_web_view_load_uri(page.view, address);
    return TRUE;
}

static gboolean page_reload(Reader* reader) {
    (void)reader;
    webkit_web_view_reload(page.view);
    return TRUE;
}

static gboolean page_stop(Reader* reader) {
    (void)reader;
    webkit_web_view_stop_loading(page.view);
    return TRUE;
}

static gboolean page_move(Reader* reader) {
    const gboolean is_back = reader_byte(reader) != 0;
    if (is_back) {
        webkit_web_view_go_back(page.view);
        return TRUE;
    }
    webkit_web_view_go_forward(page.view);
    return TRUE;
}

static gboolean page_is_size(gdouble value) {
    return value > 0 && value <= SCALE_LARGEST;
}

static gboolean page_zoom(Reader* reader) {
    const gdouble zoom = reader_decimal(reader);
    if (!page_is_size(zoom)) {
        return FALSE;
    }
    page.zoom = zoom;
    page_magnify();
    return TRUE;
}

static gboolean page_resize(Reader* reader) {
    const guint32 width = reader_number(reader);
    const guint32 height = reader_number(reader);
    const gdouble scale = reader_decimal(reader);
    if (!page_is_size(scale) || !painter_resize(width, height)) {
        return FALSE;
    }
    if (scale != page.scale) {
        page.scale = scale;
        page_magnify();
    }
    return TRUE;
}

static gboolean page_show(Reader* reader) {
    gtk_widget_set_visible(GTK_WIDGET(page.view), reader_byte(reader) != 0);
    return TRUE;
}

static gboolean page_continue(Reader* reader) {
    (void)reader;
    painter_continue();
    return TRUE;
}

static gboolean page_compose(Reader* reader) {
    g_autofree char* text = reader_text(reader);
    composer_compose(page.composer, text, reader_number(reader));
    return TRUE;
}

static gboolean page_write(Reader* reader) {
    g_autofree char* text = reader_text(reader);
    composer_write(page.composer, text);
    return TRUE;
}

static gboolean page_type(Reader* reader) {
    const gboolean is_down = reader_byte(reader) != 0;
    const guint32 key = reader_number(reader);
    const guint32 modifiers = reader_number(reader);
    if (page.is_inspectable && key == GDK_KEY_F12) {
        if (is_down) {
            webkit_web_inspector_show(webkit_web_view_get_inspector(page.view));
        }
        return TRUE;
    }
    input_type(is_down, key, modifiers);
    return TRUE;
}

static const PageCommand page_commands[] = {
    [COMMAND_LOAD] = page_load,
    [COMMAND_RELOAD] = page_reload,
    [COMMAND_STOP] = page_stop,
    [COMMAND_MOVE] = page_move,
    [COMMAND_ZOOM] = page_zoom,
    [COMMAND_PRINT] = prompts_print,
    [COMMAND_SEND] = content_send,
    [COMMAND_EVALUATE] = content_evaluate,
    [COMMAND_FIND] = content_find,
    [COMMAND_RESIZE] = page_resize,
    [COMMAND_SHOW] = page_show,
    [COMMAND_READ] = page_continue,
    [COMMAND_POINT] = input_point,
    [COMMAND_SCROLL] = input_scroll,
    [COMMAND_TYPE] = page_type,
    [COMMAND_COMPOSE] = page_compose,
    [COMMAND_WRITE] = page_write,
    [COMMAND_FOCUS] = input_focus,
    [COMMAND_DECIDED] = navigation_decided,
    [COMMAND_ANSWERED] = prompts_answered,
    [COMMAND_SERVED] = content_served,
    [COMMAND_GRANTED] = prompts_granted,
    [COMMAND_CHOSEN] = prompts_chosen,
};

gboolean page_handle(guint8 command, Reader* reader) {
    if (command == COMMAND_OPEN) {
        return page_open(reader);
    }
    const gboolean is_known = command < G_N_ELEMENTS(page_commands) && page_commands[command] != NULL;
    if (!is_known || page.view == NULL) {
        return FALSE;
    }
    return page_commands[command](reader) && reader_is_done(reader);
}

void page_close(void) {
    painter_close();
    if (page.window != NULL) {
        gtk_widget_destroy(page.window);
    }
    g_clear_object(&page.composer);
    g_clear_object(&page.context);
}
