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

#include "input.h"

#include "channel.h"

#include <gdk/gdkx.h>
#include <math.h>
#include <webkit2/webkit2.h>

#define FARTHEST 1000000.0

typedef enum Gesture {
    GESTURE_MOVE = 0,
    GESTURE_PRESS = 1,
    GESTURE_RELEASE = 2,
    GESTURE_ENTER = 3,
    GESTURE_LEAVE = 4,
} Gesture;

typedef enum Shape {
    SHAPE_ARROW = 0,
    SHAPE_TEXT = 1,
    SHAPE_HAND = 2,
} Shape;

static GtkWidget* window;
static GtkWidget* view;
static guint buttons;
static gboolean is_entering;
static gboolean is_focused;

static guint32 input_time(void) {
    return (guint32)(g_get_monotonic_time() / G_TIME_SPAN_MILLISECOND);
}

static GdkSeat* input_seat(void) {
    return gdk_display_get_default_seat(gtk_widget_get_display(view));
}

static void input_send(GtkWidget* target, GdkEvent* event, GdkDevice* device) {
    event->any.window = g_object_ref(gtk_widget_get_window(target));
    event->any.send_event = TRUE;
    gdk_event_set_device(event, device);
    gtk_widget_event(target, event);
    gdk_event_free(event);
}

static gboolean input_is_place(gdouble value) {
    return isfinite(value) && fabs(value) <= FARTHEST;
}

static void input_moved(gdouble left, gdouble top, guint state) {
    GdkEvent* event = gdk_event_new(GDK_MOTION_NOTIFY);
    event->motion.time = input_time();
    event->motion.x = left;
    event->motion.y = top;
    event->motion.x_root = left;
    event->motion.y_root = top;
    event->motion.state = state;
    input_send(view, event, gdk_seat_get_pointer(input_seat()));
}

static void input_pressed(gboolean is_down, gdouble left, gdouble top, guint button, guint state) {
    GdkEvent* event = gdk_event_new(is_down ? GDK_BUTTON_PRESS : GDK_BUTTON_RELEASE);
    event->button.time = input_time();
    event->button.x = left;
    event->button.y = top;
    event->button.x_root = left;
    event->button.y_root = top;
    event->button.button = button;
    event->button.state = state;
    input_send(view, event, gdk_seat_get_pointer(input_seat()));
}

static void input_crossed(gboolean is_inside, gdouble left, gdouble top, guint state) {
    GdkEvent* event = gdk_event_new(is_inside ? GDK_ENTER_NOTIFY : GDK_LEAVE_NOTIFY);
    event->crossing.time = input_time();
    event->crossing.x = left;
    event->crossing.y = top;
    event->crossing.x_root = left;
    event->crossing.y_root = top;
    event->crossing.mode = GDK_CROSSING_NORMAL;
    event->crossing.detail = GDK_NOTIFY_ANCESTOR;
    event->crossing.state = state;
    input_send(view, event, gdk_seat_get_pointer(input_seat()));
}

static guint input_mask(guint button) {
    static const guint masks[] = {0, GDK_BUTTON1_MASK, GDK_BUTTON2_MASK, GDK_BUTTON3_MASK};
    return button < G_N_ELEMENTS(masks) ? masks[button] : 0;
}

gboolean input_point(Reader* reader) {
    const Gesture gesture = (Gesture)reader_byte(reader);
    const gdouble left = reader_decimal(reader);
    const gdouble top = reader_decimal(reader);
    const guint32 button = reader_number(reader);
    const guint state = (reader_number(reader) & GDK_MODIFIER_MASK) | buttons;
    if (!input_is_place(left) || !input_is_place(top)) {
        return FALSE;
    }
    switch (gesture) {
    case GESTURE_MOVE:
        input_moved(left, top, state);
        return TRUE;
    case GESTURE_PRESS:
        input_pressed(TRUE, left, top, button, state);
        buttons |= input_mask(button);
        return TRUE;
    case GESTURE_RELEASE:
        input_pressed(FALSE, left, top, button, state);
        buttons &= ~input_mask(button);
        return TRUE;
    case GESTURE_ENTER:
    case GESTURE_LEAVE:
        input_crossed(gesture == GESTURE_ENTER, left, top, state);
        return TRUE;
    }
    return FALSE;
}

gboolean input_scroll(Reader* reader) {
    const gdouble left = reader_decimal(reader);
    const gdouble top = reader_decimal(reader);
    const gdouble across = reader_decimal(reader);
    const gdouble down = reader_decimal(reader);
    const guint state = (reader_number(reader) & GDK_MODIFIER_MASK) | buttons;
    const gboolean is_place = input_is_place(left) && input_is_place(top);
    if (!is_place || !input_is_place(across) || !input_is_place(down)) {
        return FALSE;
    }
    GdkEvent* event = gdk_event_new(GDK_SCROLL);
    event->scroll.time = input_time();
    event->scroll.x = left;
    event->scroll.y = top;
    event->scroll.x_root = left;
    event->scroll.y_root = top;
    event->scroll.state = state;
    event->scroll.direction = GDK_SCROLL_SMOOTH;
    event->scroll.delta_x = across;
    event->scroll.delta_y = down;
    input_send(view, event, gdk_seat_get_pointer(input_seat()));
    return TRUE;
}

static guint16 input_code(guint32 key) {
    GdkKeymap* keymap = gdk_keymap_get_for_display(gtk_widget_get_display(view));
    GdkKeymapKey* keys = NULL;
    gint count = 0;
    const gboolean is_known = key != 0 && gdk_keymap_get_entries_for_keyval(keymap, key, &keys, &count) && count > 0;
    const guint16 code = is_known ? (guint16)keys[0].keycode : 0;
    g_free(keys);
    return code;
}

void input_type(gboolean is_down, guint32 key, guint32 modifiers) {
    GdkEvent* event = gdk_event_new(is_down ? GDK_KEY_PRESS : GDK_KEY_RELEASE);
    event->key.time = input_time();
    event->key.state = modifiers & GDK_MODIFIER_MASK;
    event->key.keyval = key;
    event->key.hardware_keycode = input_code(key);
    input_send(view, event, gdk_seat_get_keyboard(input_seat()));
}

static void input_focused(GtkWidget* target) {
    GdkEvent* event = gdk_event_new(GDK_FOCUS_CHANGE);
    event->focus_change.in = is_focused ? 1 : 0;
    input_send(target, event, gdk_seat_get_keyboard(input_seat()));
}

gboolean input_focus(Reader* reader) {
    is_focused = reader_byte(reader) != 0;
    if (is_focused) {
        is_entering = TRUE;
        gtk_widget_grab_focus(view);
        is_entering = FALSE;
    }
    GdkDisplay* display = gtk_widget_get_display(window);
    gdk_x11_display_error_trap_push(display);
    input_focused(window);
    gdk_x11_display_error_trap_pop_ignored(display);
    input_focused(view);
    return TRUE;
}

static gboolean input_left(GtkWidget* widget, GtkDirectionType direction, gpointer data) {
    (void)widget;
    (void)data;
    if (is_entering || !is_focused) {
        return FALSE;
    }
    GByteArray* message = message_new(EVENT_LEFT);
    message_flag(message, direction == GTK_DIR_TAB_BACKWARD);
    channel_send(message);
    return TRUE;
}

static void input_hovered(WebKitWebView* page, WebKitHitTestResult* hit, guint modifiers, gpointer data) {
    (void)page;
    (void)modifiers;
    (void)data;
    static Shape last = SHAPE_ARROW;
    const gboolean is_link = webkit_hit_test_result_context_is_link(hit);
    const gboolean is_text =
        webkit_hit_test_result_context_is_editable(hit) || webkit_hit_test_result_context_is_selection(hit);
    const Shape shape = is_link ? SHAPE_HAND : is_text ? SHAPE_TEXT : SHAPE_ARROW;
    if (shape == last) {
        return;
    }
    last = shape;
    GByteArray* message = message_new(EVENT_POINTED);
    message_byte(message, (guint8)shape);
    channel_send(message);
}

void input_connect(GtkWidget* owner, GtkWidget* target) {
    window = owner;
    view = target;
    g_signal_connect(owner, "focus", G_CALLBACK(input_left), NULL);
    g_signal_connect(target, "mouse-target-changed", G_CALLBACK(input_hovered), NULL);
}
