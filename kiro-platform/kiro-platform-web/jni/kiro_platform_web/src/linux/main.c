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

#include "channel.h"
#include "page.h"
#include "prompts.h"

#include <fcntl.h>
#include <glib-unix.h>
#include <gtk/gtk.h>
#include <sys/prctl.h>
#include <unistd.h>

#define NAME "kiro-web-view"
#define USUAL_DPI (96 * 1024)

static GMainLoop* loop;

static void main_leave(void) {
    prompts_leave();
    g_main_loop_quit(loop);
}

static gboolean main_told(gpointer data) {
    (void)data;
    main_leave();
    return G_SOURCE_REMOVE;
}

int main(int count, char** values) {
    const int output = fcntl(STDOUT_FILENO, F_DUPFD_CLOEXEC, STDERR_FILENO + 1);
    const int input = fcntl(STDIN_FILENO, F_DUPFD_CLOEXEC, STDERR_FILENO + 1);
    const int nothing = open("/dev/null", O_RDONLY | O_CLOEXEC);
    const gboolean is_connected = output >= 0 && input >= 0 && nothing >= 0;
    if (!is_connected || dup2(nothing, STDIN_FILENO) < 0 || dup2(STDERR_FILENO, STDOUT_FILENO) < 0) {
        return EXIT_FAILURE;
    }
    prctl(PR_SET_NAME, NAME);
    g_set_prgname(NAME);
    g_setenv("GDK_BACKEND", "x11", TRUE);
    g_setenv("GDK_SCALE", "1", TRUE);
    g_setenv("GDK_DPI_SCALE", "1", TRUE);
    g_setenv("NO_AT_BRIDGE", "1", TRUE);
    g_setenv("WEBKIT_DMABUF_RENDERER_FORCE_SHM", "1", TRUE);
    if (!gtk_init_check(&count, &values)) {
        g_printerr(NAME ": There is no screen\n");
        return EXIT_FAILURE;
    }
    g_object_set(gtk_settings_get_default(), "gtk-xft-dpi", USUAL_DPI, NULL);
    loop = g_main_loop_new(NULL, FALSE);
    g_unix_signal_add(SIGTERM, main_told, NULL);
    g_unix_signal_add(SIGINT, main_told, NULL);
    channel_open(input, output, page_handle, main_leave);
    g_main_loop_run(loop);
    page_close();
    g_main_loop_unref(loop);
    return EXIT_SUCCESS;
}
