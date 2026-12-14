package com.zxh.ios26;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private LinearLayout root, appGrid;
    private boolean libraryOpen = false;
    private final int ink = 0xff24364b;
    private final int muted = 0xff66788c;
    private List<ResolveInfo> apps = new ArrayList<>();

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        Window w = getWindow();
        w.setStatusBarColor(Color.TRANSPARENT);
        w.setNavigationBarColor(Color.TRANSPARENT);
        w.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        w.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        loadApps();
        renderHome();
    }

    private void loadApps() {
        Intent query = new Intent(Intent.ACTION_MAIN);
        query.addCategory(Intent.CATEGORY_LAUNCHER);
        apps = getPackageManager().queryIntentActivities(query, 0);
        Collections.sort(apps, (a,b) -> String.CASE_INSENSITIVE_ORDER.compare(
            a.loadLabel(getPackageManager()).toString(), b.loadLabel(getPackageManager()).toString()));
    }

    private GradientDrawable shape(int color, int radius, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        if (stroke != 0) d.setStroke(dp(1), stroke);
        return d;
    }

    private int dp(float value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        t.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        t.setIncludeFontPadding(false);
        return t;
    }

    private LinearLayout.LayoutParams lp(int width, int height) {
        return new LinearLayout.LayoutParams(width < 0 ? width : dp(width), height < 0 ? height : dp(height));
    }

    private void base() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(54), dp(20), dp(16));
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{0xffe7f1fa, 0xffd7e7f4, 0xfff2f0e9, 0xffdce9ed}));
        setContentView(root);
    }

    private void renderHome() {
        libraryOpen = false;
        base();

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView date = text(new SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(new Date()), 13, ink, true);
        date.setGravity(Gravity.CENTER_VERTICAL | Gravity.LEFT);
        top.addView(date, new LinearLayout.LayoutParams(0, dp(34), 1));
        TextView brand = text("◉  ZXH", 12, Color.WHITE, true);
        brand.setBackground(shape(0xee26394d, 30, 0x44ffffff));
        top.addView(brand, lp(82, 34));
        root.addView(top);

        TextView clock = text(new SimpleDateFormat("h:mm", Locale.getDefault()).format(new Date()), 62, ink, false);
        clock.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
        root.addView(clock, lp(-1, 88));

        LinearLayout widget = new LinearLayout(this);
        widget.setPadding(dp(16), dp(10), dp(16), dp(10));
        widget.setGravity(Gravity.CENTER_VERTICAL);
        widget.setBackground(shape(0xbfffffff, 25, 0x77ffffff));
        TextView greeting = text("☀   Good day\n       ZXH Official  ·  Make it yours", 14, ink, true);
        greeting.setGravity(Gravity.CENTER_VERTICAL | Gravity.LEFT);
        widget.addView(greeting, new LinearLayout.LayoutParams(-1, dp(66)));
        root.addView(widget);

        TextView heading = text("Your apps", 17, ink, true);
        heading.setGravity(Gravity.CENTER_VERTICAL | Gravity.LEFT);
        root.addView(heading, lp(-1, 48));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        appGrid = new LinearLayout(this);
        appGrid.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(appGrid);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        addAppRows(Math.min(12, apps.size()));

        TextView hint = text("Swipe up for App Library", 11, muted, false);
        root.addView(hint, lp(-1, 27));

        LinearLayout dock = new LinearLayout(this);
        dock.setGravity(Gravity.CENTER);
        dock.setPadding(dp(6), dp(7), dp(6), dp(7));
        dock.setBackground(shape(0xcfffffff, 30, 0x88ffffff));
        String[] preferred = {"Phone", "Messages", "Chrome", "Camera"};
        int added = 0;
        for (String wanted : preferred) {
            ResolveInfo match = findApp(wanted);
            if (match != null) {
                dock.addView(appTile(match, true), new LinearLayout.LayoutParams(0, dp(66), 1));
                added++;
            }
        }
        if (added == 0) {
            for (int i = 0; i < Math.min(4, apps.size()); i++)
                dock.addView(appTile(apps.get(i), true), new LinearLayout.LayoutParams(0, dp(66), 1));
        }
        root.addView(dock);
    }

    private ResolveInfo findApp(String wanted) {
        for (ResolveInfo info : apps) {
            String label = info.loadLabel(getPackageManager()).toString();
            if (label.equalsIgnoreCase(wanted) || label.toLowerCase(Locale.ROOT).contains(wanted.toLowerCase(Locale.ROOT)))
                return info;
        }
        return null;
    }

    private View appTile(ResolveInfo info, boolean compact) {
        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER);
        ImageView icon = new ImageView(this);
        try { icon.setImageDrawable(info.loadIcon(getPackageManager())); } catch (Exception ignored) { }
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        tile.addView(icon, lp(compact ? 42 : 48, compact ? 42 : 48));
        TextView name = text(info.loadLabel(getPackageManager()).toString(), compact ? 9 : 10, ink, true);
        name.setSingleLine(true);
        name.setMaxLines(1);
        tile.addView(name, lp(-1, 20));
        tile.setContentDescription(info.loadLabel(getPackageManager()).toString());
        tile.setOnClickListener(v -> launch(info));
        return tile;
    }

    private void addAppRows(int count) {
        appGrid.removeAllViews();
        LinearLayout row = null;
        for (int i = 0; i < count; i++) {
            if (i % 4 == 0) {
                row = new LinearLayout(this);
                row.setGravity(Gravity.CENTER);
                appGrid.addView(row, lp(-1, 88));
            }
            row.addView(appTile(apps.get(i), false), new LinearLayout.LayoutParams(0, dp(84), 1));
        }
    }

    private void renderLibrary() {
        libraryOpen = true;
        base();
        TextView title = text("App Library", 28, ink, true);
        title.setGravity(Gravity.CENTER_VERTICAL | Gravity.LEFT);
        root.addView(title, lp(-1, 56));

        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setTextSize(14);
        search.setHint("⌕   Search installed apps");
        search.setHintTextColor(muted);
        search.setTextColor(ink);
        search.setPadding(dp(16), 0, dp(16), 0);
        search.setBackground(shape(0xcfffffff, 24, 0x77ffffff));
        root.addView(search, lp(-1, 48));

        ScrollView scroll = new ScrollView(this);
        appGrid = new LinearLayout(this);
        appGrid.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(appGrid);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        showFilteredApps("");

        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { showFilteredApps(s.toString()); }
            @Override public void afterTextChanged(Editable e) { }
        });
        TextView hint = text("Swipe down to return home", 11, muted, false);
        root.addView(hint, lp(-1, 30));
    }

    private void showFilteredApps(String query) {
        appGrid.removeAllViews();
        LinearLayout row = null;
        int column = 0;
        String q = query.toLowerCase(Locale.ROOT).trim();
        for (ResolveInfo info : apps) {
            String name = info.loadLabel(getPackageManager()).toString();
            if (!name.toLowerCase(Locale.ROOT).contains(q)) continue;
            if (column % 4 == 0) {
                row = new LinearLayout(this);
                row.setGravity(Gravity.CENTER);
                appGrid.addView(row, lp(-1, 88));
            }
            row.addView(appTile(info, false), new LinearLayout.LayoutParams(0, dp(84), 1));
            column++;
        }
        if (column == 0) {
            TextView empty = text("No apps found", 14, muted, false);
            appGrid.addView(empty, lp(-1, 70));
        }
    }

    private void launch(ResolveInfo info) {
        Intent launch = new Intent(Intent.ACTION_MAIN);
        launch.addCategory(Intent.CATEGORY_LAUNCHER);
        launch.setClassName(info.activityInfo.packageName, info.activityInfo.name);
        try { startActivity(launch); } catch (Exception ignored) { }
    }

    @Override public void onBackPressed() {
        if (libraryOpen) renderHome();
        else super.onBackPressed();
    }
}
