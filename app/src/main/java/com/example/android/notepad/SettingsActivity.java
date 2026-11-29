package com.example.android.notepad;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.GridView;
import android.widget.Spinner;
import android.widget.TextView;

/**
 * Simple settings screen: default note color, font size and list view mode.
 * Values are persisted via {@link NotePreferences} and applied the next time
 * the user returns to the note list or opens an editor.
 */
public class SettingsActivity extends Activity {

    private GridView mColorGrid;
    private Spinner mFontSpinner;
    private Spinner mViewSpinner;
    private TextView mColorPreview;

    private int mSelectedColor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        mColorGrid = (GridView) findViewById(R.id.settings_color_grid);
        mColorPreview = (TextView) findViewById(R.id.settings_color_preview);
        mFontSpinner = (Spinner) findViewById(R.id.settings_font_spinner);
        mViewSpinner = (Spinner) findViewById(R.id.settings_view_spinner);

        setupColorPicker();
        setupFontSpinner();
        setupViewSpinner();
    }

    private void setupColorPicker() {
        mSelectedColor = NotePreferences.getDefaultColor(this);
        updateColorPreview();

        final ColorAdapter adapter = new ColorAdapter(this);
        mColorGrid.setAdapter(adapter);
        mColorGrid.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                mSelectedColor = position;
                NotePreferences.setDefaultColor(SettingsActivity.this, position);
                updateColorPreview();
                adapter.notifyDataSetChanged();
            }
        });
    }

    private void updateColorPreview() {
        mColorPreview.setBackgroundColor(NoteColors.background(mSelectedColor));
    }

    private void setupFontSpinner() {
        String[] labels = {"小 (14sp)", "中 (18sp)", "大 (22sp)"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, labels);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        mFontSpinner.setAdapter(adapter);

        int current = NotePreferences.getFontSize(this);
        mFontSpinner.setSelection(current == NotePreferences.FONT_SMALL ? 0
                : current == NotePreferences.FONT_LARGE ? 2 : 1);

        mFontSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int size = position == 0 ? NotePreferences.FONT_SMALL
                        : position == 2 ? NotePreferences.FONT_LARGE : NotePreferences.FONT_MEDIUM;
                NotePreferences.setFontSize(SettingsActivity.this, size);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupViewSpinner() {
        String[] labels = {"网格（两列）", "列表（单列）"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, labels);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        mViewSpinner.setAdapter(adapter);

        mViewSpinner.setSelection(NotePreferences.getViewMode(this));

        mViewSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                NotePreferences.setViewMode(SettingsActivity.this, position);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }
}
