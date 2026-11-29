package com.example.android.notepad;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Centralised wrapper around the app's SharedPreferences. Keeps every user-facing
 * setting in one place so Activities don't have to remember key strings.
 */
public final class NotePreferences {

    private static final String PREFS_NAME = "notepad_prefs";

    // Keys
    private static final String KEY_DEFAULT_COLOR = "default_color";
    private static final String KEY_FONT_SIZE = "font_size";
    private static final String KEY_VIEW_MODE = "view_mode";

    // Font size presets (in sp)
    public static final int FONT_SMALL = 14;
    public static final int FONT_MEDIUM = 18;
    public static final int FONT_LARGE = 22;

    // View modes
    public static final int VIEW_GRID = 0;
    public static final int VIEW_LIST = 1;

    private NotePreferences() {}

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /** Default color index for newly created notes. */
    public static int getDefaultColor(Context context) {
        return prefs(context).getInt(KEY_DEFAULT_COLOR, 0);
    }

    public static void setDefaultColor(Context context, int colorIndex) {
        prefs(context).edit().putInt(KEY_DEFAULT_COLOR, colorIndex).apply();
    }

    /** Editor / list font size in sp. */
    public static int getFontSize(Context context) {
        return prefs(context).getInt(KEY_FONT_SIZE, FONT_MEDIUM);
    }

    public static void setFontSize(Context context, int sizeSp) {
        prefs(context).edit().putInt(KEY_FONT_SIZE, sizeSp).apply();
    }

    /** VIEW_GRID (two columns) or VIEW_LIST (single column). */
    public static int getViewMode(Context context) {
        return prefs(context).getInt(KEY_VIEW_MODE, VIEW_GRID);
    }

    public static void setViewMode(Context context, int mode) {
        prefs(context).edit().putInt(KEY_VIEW_MODE, mode).apply();
    }
}
