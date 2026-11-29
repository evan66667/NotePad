package com.example.android.notepad;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;

/**
 * Adapter that paints one colour swatch per palette entry, used by both the
 * note-context colour picker and the settings screen.
 */
public class ColorAdapter extends BaseAdapter {

    private final Context mContext;

    public ColorAdapter(Context context) {
        mContext = context;
    }

    @Override
    public int getCount() {
        return NoteColors.VALUES.length;
    }

    @Override
    public Object getItem(int position) {
        return NoteColors.VALUES[position];
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View swatch = convertView;
        if (swatch == null) {
            swatch = new View(mContext);
            swatch.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dpToPx(48)));
        }
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(NoteColors.background(position));
        bg.setCornerRadius(dpToPx(8));
        bg.setStroke(dpToPx(1), NoteColors.stroke(position));
        swatch.setBackground(bg);
        return swatch;
    }

    private int dpToPx(int dp) {
        return (int) (dp * mContext.getResources().getDisplayMetrics().density);
    }
}
