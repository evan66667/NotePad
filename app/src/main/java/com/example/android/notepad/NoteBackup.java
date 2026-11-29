package com.example.android.notepad;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;

/**
 * Serialises all notes to / from a JSON array. Used by the list-screen
 * "备份到文件" and "从文件恢复" menu actions.
 *
 * Format:
 * [
 *   {"title":"...","note":"...","created":123,"modified":456,
 *    "pinned":0,"color":2,"category":"工作","is_todo":1,"completed":0,"due_date":789},
 *   ...
 * ]
 */
public final class NoteBackup {

    private static final String TAG = "NoteBackup";

    private NoteBackup() {}

    /** Writes every note in the provider to the given output stream as UTF-8 JSON. */
    public static void exportToStream(Context context, OutputStream out) throws IOException {
        String[] projection = {
                NotePad.Notes.COLUMN_NAME_TITLE,
                NotePad.Notes.COLUMN_NAME_NOTE,
                NotePad.Notes.COLUMN_NAME_CREATE_DATE,
                NotePad.Notes.COLUMN_NAME_MODIFICATION_DATE,
                NotePad.Notes.COLUMN_NAME_PINNED,
                NotePad.Notes.COLUMN_NAME_COLOR,
                NotePad.Notes.COLUMN_NAME_CATEGORY,
                NotePad.Notes.COLUMN_NAME_IS_TODO,
                NotePad.Notes.COLUMN_NAME_COMPLETED,
                NotePad.Notes.COLUMN_NAME_DUE_DATE,
        };

        JSONArray array = new JSONArray();
        Cursor c = context.getContentResolver().query(
                NotePad.Notes.CONTENT_URI, projection, null, null,
                NotePad.Notes.DEFAULT_SORT_ORDER);
        try {
            if (c != null) {
                while (c.moveToNext()) {
                    JSONObject obj = new JSONObject();
                    try {
                        obj.put("title", c.getString(0));
                        obj.put("note", c.getString(1));
                        obj.put("created", c.getLong(2));
                        obj.put("modified", c.getLong(3));
                        obj.put("pinned", c.getInt(4));
                        obj.put("color", c.getInt(5));
                        obj.put("category", c.getString(6));
                        obj.put("is_todo", c.getInt(7));
                        obj.put("completed", c.getInt(8));
                        obj.put("due_date", c.getLong(9));
                        array.put(obj);
                    } catch (JSONException e) {
                        Log.w(TAG, "Skip malformed row", e);
                    }
                }
            }
        } finally {
            if (c != null) c.close();
        }

        OutputStreamWriter writer = new OutputStreamWriter(out, "UTF-8");
        try {
            writer.write(array.toString(2));
        } catch (JSONException e) {
            throw new IOException("Failed to serialize notes", e);
        }
        writer.flush();
    }

    /**
     * Reads a JSON backup from the given input stream and inserts the notes
     * into the provider. Existing notes are NOT deleted — restored notes are
     * appended so the user never loses data by accident.
     *
     * @return number of notes successfully restored
     */
    public static int importFromStream(Context context, InputStream in) throws IOException {
        StringBuilder sb = new StringBuilder();
        BufferedReader reader = new BufferedReader(new InputStreamReader(in, "UTF-8"));
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line).append('\n');
        }

        int restored = 0;
        try {
            JSONArray array = new JSONArray(sb.toString());
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.optJSONObject(i);
                if (obj == null) continue;

                ContentValues values = new ContentValues();
                values.put(NotePad.Notes.COLUMN_NAME_TITLE, obj.optString("title", ""));
                values.put(NotePad.Notes.COLUMN_NAME_NOTE, obj.optString("note", ""));
                values.put(NotePad.Notes.COLUMN_NAME_CREATE_DATE, obj.optLong("created", System.currentTimeMillis()));
                values.put(NotePad.Notes.COLUMN_NAME_MODIFICATION_DATE, obj.optLong("modified", System.currentTimeMillis()));
                values.put(NotePad.Notes.COLUMN_NAME_PINNED, obj.optInt("pinned", 0));
                values.put(NotePad.Notes.COLUMN_NAME_COLOR, obj.optInt("color", 0));
                values.put(NotePad.Notes.COLUMN_NAME_CATEGORY, obj.optString("category", ""));
                values.put(NotePad.Notes.COLUMN_NAME_IS_TODO, obj.optInt("is_todo", 0));
                values.put(NotePad.Notes.COLUMN_NAME_COMPLETED, obj.optInt("completed", 0));
                values.put(NotePad.Notes.COLUMN_NAME_DUE_DATE, obj.optLong("due_date", 0));

                Uri result = context.getContentResolver().insert(NotePad.Notes.CONTENT_URI, values);
                if (result != null) restored++;
            }
        } catch (JSONException e) {
            throw new IOException("Backup file is not valid JSON", e);
        }
        return restored;
    }
}
