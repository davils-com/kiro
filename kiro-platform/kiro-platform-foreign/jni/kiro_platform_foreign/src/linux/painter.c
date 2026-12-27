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

#include "painter.h"

#include "channel.h"

#include <fcntl.h>
#include <string.h>
#include <sys/mman.h>
#include <unistd.h>

#define SIDE_LARGEST 16384
#define AREA_LARGEST ((gsize)64 * 1024 * 1024)
#define PIXEL ((gsize)4)
#define STEP ((gsize)1024 * 1024)

typedef struct Painter {
    GtkWidget* window;
    cairo_region_t* dirty;
    guint8* memory;
    gsize size;
    int descriptor;
    int width;
    int height;
    guint idle;
    gboolean is_waiting;
} Painter;

static Painter painter = {.descriptor = -1};

static void painter_forget(void) {
    if (painter.memory != NULL) {
        munmap(painter.memory, painter.size);
        close(painter.descriptor);
    }
    painter.memory = NULL;
    painter.descriptor = -1;
    painter.size = 0;
    painter.width = 0;
}

static gboolean painter_share(gsize needed) {
    if (needed <= painter.size) {
        return TRUE;
    }
    painter_forget();
    const gsize size = (needed + STEP - 1) / STEP * STEP;
    const int descriptor = memfd_create("kiro-web-view-pixels", MFD_CLOEXEC | MFD_ALLOW_SEALING);
    if (descriptor < 0) {
        return FALSE;
    }
    const gboolean is_sized = ftruncate(descriptor, (off_t)size) == 0;
    const gboolean is_sealed =
        is_sized && fcntl(descriptor, F_ADD_SEALS, F_SEAL_SHRINK | F_SEAL_GROW | F_SEAL_SEAL) == 0;
    void* memory = is_sealed ? mmap(NULL, size, PROT_READ | PROT_WRITE, MAP_SHARED, descriptor, 0) : MAP_FAILED;
    if (memory == MAP_FAILED) {
        close(descriptor);
        return FALSE;
    }
    painter.descriptor = descriptor;
    painter.memory = memory;
    painter.size = size;
    GByteArray* message = message_new(EVENT_SHARED);
    message_number(message, (guint32)descriptor);
    message_wide(message, size);
    return channel_send(message);
}

static void painter_copy(cairo_surface_t* image, const cairo_rectangle_int_t* area, gsize stride) {
    const guint8* source = cairo_image_surface_get_data(image);
    const gsize step = (gsize)cairo_image_surface_get_stride(image);
    const gsize count = (gsize)area->width * PIXEL;
    guint8* target = painter.memory + ((gsize)area->y * stride) + ((gsize)area->x * PIXEL);
    for (int row = 0; row < area->height; row++) {
        memcpy(target + ((gsize)row * stride), source + ((gsize)row * step), count);
    }
}

static gboolean painter_read(cairo_surface_t* surface, const cairo_rectangle_int_t* area, gsize stride) {
    cairo_surface_t* image = cairo_surface_map_to_image(surface, area);
    const cairo_format_t format = cairo_image_surface_get_format(image);
    const gboolean is_known = format == CAIRO_FORMAT_ARGB32 || format == CAIRO_FORMAT_RGB24;
    const gboolean is_good = cairo_surface_status(image) == CAIRO_STATUS_SUCCESS && is_known;
    if (is_good) {
        painter_copy(image, area, stride);
    }
    cairo_surface_unmap_image(surface, image);
    return is_good;
}

static gboolean painter_paint(gpointer data) {
    (void)data;
    painter.idle = 0;
    cairo_surface_t* surface = gtk_offscreen_window_get_surface(GTK_OFFSCREEN_WINDOW(painter.window));
    const int width = gtk_widget_get_allocated_width(painter.window);
    const int height = gtk_widget_get_allocated_height(painter.window);
    const gboolean is_fitting = width > 0 && height > 0 && width <= SIDE_LARGEST && height <= SIDE_LARGEST;
    if (surface == NULL || !is_fitting) {
        return G_SOURCE_REMOVE;
    }
    const gsize stride = (gsize)width * PIXEL;
    const cairo_rectangle_int_t whole = {.x = 0, .y = 0, .width = width, .height = height};
    if (!painter_share(stride * (gsize)height)) {
        return G_SOURCE_REMOVE;
    }
    if (width != painter.width || height != painter.height) {
        cairo_region_union_rectangle(painter.dirty, &whole);
    }
    painter.width = width;
    painter.height = height;
    cairo_region_intersect_rectangle(painter.dirty, &whole);
    cairo_rectangle_int_t area = {0};
    cairo_region_get_extents(painter.dirty, &area);
    if (area.width == 0 || area.height == 0 || !painter_read(surface, &area, stride)) {
        return G_SOURCE_REMOVE;
    }
    cairo_region_subtract_rectangle(painter.dirty, &area);
    painter.is_waiting = TRUE;
    GByteArray* message = message_new(EVENT_PAINTED);
    message_number(message, (guint32)width);
    message_number(message, (guint32)height);
    message_number(message, (guint32)stride);
    channel_send(message);
    return G_SOURCE_REMOVE;
}

static void painter_plan(void) {
    const gboolean is_needed = !painter.is_waiting && !cairo_region_is_empty(painter.dirty);
    if (is_needed && painter.idle == 0) {
        painter.idle = g_idle_add_full(GDK_PRIORITY_REDRAW + 1, painter_paint, NULL, NULL);
    }
}

static gboolean painter_damaged(GtkWidget* window, GdkEventExpose* event, gpointer data) {
    (void)window;
    (void)data;
    cairo_region_union_rectangle(painter.dirty, &event->area);
    painter_plan();
    return FALSE;
}

void painter_open(GtkWidget* window) {
    painter.window = window;
    painter.dirty = cairo_region_create();
    g_signal_connect_after(window, "damage-event", G_CALLBACK(painter_damaged), NULL);
}

gboolean painter_resize(guint32 width, guint32 height) {
    const gboolean is_fitting = width > 0 && height > 0 && width <= SIDE_LARGEST && height <= SIDE_LARGEST;
    if (!is_fitting || (gsize)width * height > AREA_LARGEST) {
        return FALSE;
    }
    gtk_widget_set_size_request(painter.window, (int)width, (int)height);
    return TRUE;
}

void painter_continue(void) {
    painter.is_waiting = FALSE;
    painter_plan();
}

void painter_close(void) {
    if (painter.idle != 0) {
        g_source_remove(painter.idle);
        painter.idle = 0;
    }
    painter.is_waiting = TRUE;
    painter_forget();
}
