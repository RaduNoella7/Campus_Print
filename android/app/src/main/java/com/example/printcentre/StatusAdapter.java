package com.example.printcentre;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.List;

/** Displays each request as a compact card with a readable status badge. */
public class StatusAdapter extends ArrayAdapter<String> {
    private final Context context;

    public StatusAdapter(Context context, List<String> rows) {
        super(context, android.R.layout.simple_list_item_1, rows);
        this.context = context;
    }

    @Override public View getView(int position, View convertView, ViewGroup parent) {
        String[] parts = getItem(position).split("\\s*\\|\\s*");
        String title = parts.length > 0 ? parts[0] : "Print request";
        String status = parts.length > 1 ? parts[1].replace('_', ' ') : "pending";
        StringBuilder summary = new StringBuilder();
        for (int i = 2; i < parts.length; i++) {
            if (summary.length() > 0) summary.append("  ·  ");
            summary.append(parts[i]);
        }

        int density = (int) context.getResources().getDisplayMetrics().density;
        int statusColor = statusColor(status);
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(14 * density, 12 * density, 14 * density, 12 * density);
        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.WHITE);
        background.setCornerRadius(16 * density);
        background.setStroke(Math.max(1, density), Color.rgb(231, 236, 243));
        card.setBackground(background);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardParams.bottomMargin = 9 * density;
        card.setLayoutParams(cardParams);

        View accent = new View(context);
        accent.setBackgroundColor(statusColor);
        LinearLayout.LayoutParams accentParams = new LinearLayout.LayoutParams(4 * density, 42 * density);
        accentParams.rightMargin = 12 * density;
        card.addView(accent, accentParams);

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        card.addView(content, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        LinearLayout titleRow = new LinearLayout(context);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        content.addView(titleRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView titleView = new TextView(context);
        titleView.setText(title);
        titleView.setTextColor(Color.rgb(23, 36, 58));
        titleView.setTextSize(16);
        titleView.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        titleView.setMaxLines(2);
        titleRow.addView(titleView, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        TextView badge = new TextView(context);
        badge.setText(status.toUpperCase());
        badge.setTextColor(statusColor);
        badge.setTextSize(10);
        badge.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        badge.setLetterSpacing(0.04f);
        badge.setPadding(8 * density, 5 * density, 8 * density, 5 * density);
        GradientDrawable badgeBackground = new GradientDrawable();
        badgeBackground.setColor(tintColor(status));
        badgeBackground.setCornerRadius(20 * density);
        badge.setBackground(badgeBackground);
        LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        badgeParams.leftMargin = 8 * density;
        titleRow.addView(badge, badgeParams);

        if (summary.length() > 0) {
            TextView summaryView = new TextView(context);
            summaryView.setText(summary.toString());
            summaryView.setTextColor(Color.rgb(82, 98, 122));
            summaryView.setTextSize(13);
            summaryView.setMaxLines(2);
            LinearLayout.LayoutParams summaryParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            summaryParams.topMargin = 5 * density;
            content.addView(summaryView, summaryParams);
        }
        return card;
    }

    private int statusColor(String status) {
        String value = status.toLowerCase();
        if (value.contains("cancel")) return Color.rgb(100, 116, 139);
        if (value.contains("ready")) return Color.rgb(4, 120, 87);
        if (value.contains("progress")) return Color.rgb(29, 78, 216);
        return Color.rgb(180, 83, 9);
    }

    private int tintColor(String status) {
        String value = status.toLowerCase();
        if (value.contains("cancel")) return Color.rgb(241, 245, 249);
        if (value.contains("ready")) return Color.rgb(209, 250, 229);
        if (value.contains("progress")) return Color.rgb(219, 234, 254);
        return Color.rgb(255, 247, 237);
    }
}
