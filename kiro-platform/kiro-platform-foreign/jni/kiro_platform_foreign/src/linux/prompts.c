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

#include "prompts.h"

#include "channel.h"
#include "pending.h"

#define OPTIONS_MOST 4096
#define LABEL_LONGEST 1000
#define NOTHING G_MAXUINT32

typedef enum Wish {
    WISH_CAMERA = 1,
    WISH_MICROPHONE = 2,
    WISH_LOCATION = 4,
    WISH_NOTIFICATIONS = 8,
} Wish;

typedef enum OptionFlag {
    OPTION_ENABLED = 1,
    OPTION_SELECTED = 2,
    OPTION_TITLE = 4,
    OPTION_INNER = 8,
} OptionFlag;

static WebKitWebView* page;
static Pending* dialogs;
static Pending* wishes;
static WebKitOptionMenu* menu;
static guint32 menus;
static gboolean is_leaving;

static void prompts_dismiss(gpointer data) {
    WebKitScriptDialog* dialog = data;
    webkit_script_dialog_close(dialog);
    webkit_script_dialog_unref(dialog);
}

static gboolean prompts_asked(WebKitWebView* view, WebKitScriptDialog* dialog, gpointer data) {
    (void)view;
    (void)data;
    const WebKitScriptDialogType type = webkit_script_dialog_get_dialog_type(dialog);
    if (type == WEBKIT_SCRIPT_DIALOG_BEFORE_UNLOAD_CONFIRM) {
        webkit_script_dialog_confirm_set_confirmed(dialog, TRUE);
        return TRUE;
    }
    webkit_script_dialog_ref(dialog);
    const guint32 id = pending_keep(dialogs, dialog);
    if (id == 0) {
        prompts_dismiss(dialog);
        return TRUE;
    }
    const gboolean is_input = type == WEBKIT_SCRIPT_DIALOG_PROMPT;
    GByteArray* message = message_new(EVENT_ASKED);
    message_number(message, id);
    message_byte(message, (guint8)type);
    message_text(message, NULL);
    message_text(message, webkit_script_dialog_get_message(dialog));
    message_text(message, is_input ? webkit_script_dialog_prompt_get_default_text(dialog) : NULL);
    channel_send(message);
    return TRUE;
}

gboolean prompts_answered(Reader* reader) {
    WebKitScriptDialog* dialog = pending_take(dialogs, reader_number(reader));
    const gboolean is_confirmed = reader_byte(reader) != 0;
    g_autofree char* text = reader_text(reader);
    if (dialog == NULL) {
        return FALSE;
    }
    const WebKitScriptDialogType type = webkit_script_dialog_get_dialog_type(dialog);
    if (type == WEBKIT_SCRIPT_DIALOG_CONFIRM) {
        webkit_script_dialog_confirm_set_confirmed(dialog, is_confirmed);
    }
    if (type == WEBKIT_SCRIPT_DIALOG_PROMPT && is_confirmed) {
        webkit_script_dialog_prompt_set_text(dialog, text);
    }
    prompts_dismiss(dialog);
    return TRUE;
}

static guint8 prompts_wish(WebKitPermissionRequest* request) {
    if (WEBKIT_IS_GEOLOCATION_PERMISSION_REQUEST(request)) {
        return WISH_LOCATION;
    }
    if (WEBKIT_IS_NOTIFICATION_PERMISSION_REQUEST(request)) {
        return WISH_NOTIFICATIONS;
    }
    if (!WEBKIT_IS_USER_MEDIA_PERMISSION_REQUEST(request)) {
        return 0;
    }
    WebKitUserMediaPermissionRequest* media = WEBKIT_USER_MEDIA_PERMISSION_REQUEST(request);
    if (webkit_user_media_permission_is_for_display_device(media)) {
        return 0;
    }
    const int camera = webkit_user_media_permission_is_for_video_device(media) ? WISH_CAMERA : 0;
    const int microphone = webkit_user_media_permission_is_for_audio_device(media) ? WISH_MICROPHONE : 0;
    return (guint8)(camera | microphone);
}

static gboolean prompts_wished(WebKitWebView* view, WebKitPermissionRequest* request, gpointer data) {
    (void)view;
    (void)data;
    const guint8 wish = prompts_wish(request);
    const guint32 id = wish != 0 ? pending_keep(wishes, g_object_ref(request)) : 0;
    if (id == 0) {
        webkit_permission_request_deny(request);
        return TRUE;
    }
    GByteArray* message = message_new(EVENT_WISHED);
    message_number(message, id);
    message_byte(message, wish);
    message_text(message, NULL);
    channel_send(message);
    return TRUE;
}

gboolean prompts_granted(Reader* reader) {
    WebKitPermissionRequest* request = pending_take(wishes, reader_number(reader));
    const gboolean is_granted = reader_byte(reader) != 0;
    if (request == NULL) {
        return FALSE;
    }
    if (is_granted) {
        webkit_permission_request_allow(request);
    } else {
        webkit_permission_request_deny(request);
    }
    g_object_unref(request);
    return TRUE;
}

static void prompts_closed(WebKitOptionMenu* closed, gpointer data) {
    (void)data;
    if (closed != menu) {
        return;
    }
    g_clear_object(&menu);
    channel_send(message_new(EVENT_MENU_CLOSED));
}

static void prompts_option(GByteArray* message, WebKitOptionMenuItem* item) {
    const int enabled = webkit_option_menu_item_is_enabled(item) ? OPTION_ENABLED : 0;
    const int selected = webkit_option_menu_item_is_selected(item) ? OPTION_SELECTED : 0;
    const int title = webkit_option_menu_item_is_group_label(item) ? OPTION_TITLE : 0;
    const int inner = webkit_option_menu_item_is_group_child(item) ? OPTION_INNER : 0;
    message_words(message, webkit_option_menu_item_get_label(item), LABEL_LONGEST);
    message_byte(message, (guint8)(enabled | selected | title | inner));
}

static gboolean prompts_opened(WebKitWebView* view, WebKitOptionMenu* opened, GdkEvent* event, GdkRectangle* area,
                               gpointer data) {
    (void)view;
    (void)event;
    (void)data;
    if (menu != NULL) {
        webkit_option_menu_close(menu);
    }
    g_set_object(&menu, opened);
    g_signal_connect(opened, "close", G_CALLBACK(prompts_closed), NULL);
    const guint count = MIN(webkit_option_menu_get_n_items(opened), OPTIONS_MOST);
    menus += 1;
    GByteArray* message = message_new(EVENT_MENU);
    message_number(message, menus);
    message_number(message, (guint32)area->x);
    message_number(message, (guint32)area->y);
    message_number(message, (guint32)area->width);
    message_number(message, (guint32)area->height);
    message_number(message, count);
    for (guint index = 0; index < count; index++) {
        prompts_option(message, webkit_option_menu_get_item(opened, index));
    }
    channel_send(message);
    return TRUE;
}

gboolean prompts_chosen(Reader* reader) {
    const guint32 id = reader_number(reader);
    const guint32 index = reader_number(reader);
    if (menu == NULL || id != menus) {
        return TRUE;
    }
    if (index != NOTHING && index < webkit_option_menu_get_n_items(menu)) {
        webkit_option_menu_activate_item(menu, index);
    }
    if (menu != NULL) {
        webkit_option_menu_close(menu);
    }
    return TRUE;
}

static gboolean prompts_refuse_files(WebKitWebView* view, WebKitFileChooserRequest* request, gpointer data) {
    (void)view;
    (void)data;
    webkit_file_chooser_request_cancel(request);
    return TRUE;
}

static gboolean prompts_refuse_color(WebKitWebView* view, WebKitColorChooserRequest* request, gpointer data) {
    (void)view;
    (void)data;
    webkit_color_chooser_request_cancel(request);
    return TRUE;
}

static gboolean prompts_refuse_print(WebKitWebView* view, WebKitPrintOperation* operation, gpointer data) {
    (void)view;
    (void)operation;
    (void)data;
    return TRUE;
}

static gboolean prompts_refuse_menu(WebKitWebView* view, WebKitContextMenu* offered, GdkEvent* event,
                                    WebKitHitTestResult* hit, gpointer data) {
    (void)view;
    (void)offered;
    (void)event;
    (void)hit;
    (void)data;
    return TRUE;
}

static gboolean prompts_printed(gpointer data) {
    (void)data;
    if (is_leaving) {
        return G_SOURCE_REMOVE;
    }
    WebKitPrintOperation* operation = webkit_print_operation_new(page);
    webkit_print_operation_run_dialog(operation, NULL);
    g_object_unref(operation);
    return G_SOURCE_REMOVE;
}

gboolean prompts_print(Reader* reader) {
    (void)reader;
    g_idle_add(prompts_printed, NULL);
    return TRUE;
}

void prompts_leave(void) {
    is_leaving = TRUE;
    GList* windows = gtk_window_list_toplevels();
    for (GList* place = windows; place != NULL; place = place->next) {
        if (GTK_IS_DIALOG(place->data)) {
            gtk_dialog_response(GTK_DIALOG(place->data), GTK_RESPONSE_CANCEL);
        }
    }
    g_list_free(windows);
}

void prompts_connect(WebKitWebView* view) {
    page = view;
    dialogs = pending_new(prompts_dismiss);
    wishes = pending_new(g_object_unref);
    g_signal_connect(view, "script-dialog", G_CALLBACK(prompts_asked), NULL);
    g_signal_connect(view, "permission-request", G_CALLBACK(prompts_wished), NULL);
    g_signal_connect(view, "show-option-menu", G_CALLBACK(prompts_opened), NULL);
    g_signal_connect(view, "run-file-chooser", G_CALLBACK(prompts_refuse_files), NULL);
    g_signal_connect(view, "run-color-chooser", G_CALLBACK(prompts_refuse_color), NULL);
    g_signal_connect(view, "print", G_CALLBACK(prompts_refuse_print), NULL);
    g_signal_connect(view, "context-menu", G_CALLBACK(prompts_refuse_menu), NULL);
}
