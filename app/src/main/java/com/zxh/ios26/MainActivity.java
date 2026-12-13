package com.zxh.ios26;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private LinearLayout root, appGrid;
    private boolean libraryOpen = false;
    private float downY;
    private final int ink = Color.rgb(37, 49, 65);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        renderHome();
    }

    private GradientDrawable glass(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(radius);
        d.setStroke(1, 0x88ffffff);
        return d;
    }

    private TextView label(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        t.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        return t;
    }

    private void base() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(20, 58, 20, 22);
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{0xffdceaf7,0xffc9dced,0xffe8e6e1,0xffd5e4e8}));
        setContentView(root);
        root.setOnTouchListener((v,e) -> {
            if (e.getAction()==MotionEvent.ACTION_DOWN) { downY=e.getY(); return true; }
            if (e.getAction()==MotionEvent.ACTION_UP) {
                float delta=e.getY()-downY;
                if (!libraryOpen && delta < -55) renderLibrary();
                else if (libraryOpen && delta > 55) renderHome();
                return true;
            }
            return true;
        });
    }

    private void renderHome() {
        libraryOpen=false; base();
        LinearLayout top=new LinearLayout(this); top.setGravity(Gravity.CENTER_VERTICAL);
        TextView date=label(new SimpleDateFormat("EEEE, d MMMM",Locale.getDefault()).format(new Date()),14,ink,true);
        date.setGravity(Gravity.CENTER_VERTICAL|Gravity.LEFT);
        top.addView(date,new LinearLayout.LayoutParams(0,42,1));
        TextView island=label("●  ZXH",12,Color.WHITE,true);
        island.setBackground(glass(0xee18232e,50));
        top.addView(island,new LinearLayout.LayoutParams(88,34));
        root.addView(top);

        TextView clock=label(new SimpleDateFormat("h:mm",Locale.getDefault()).format(new Date()),58,ink,true);
        clock.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
        root.addView(clock,new LinearLayout.LayoutParams(-1,94));

        LinearLayout widget=new LinearLayout(this);
        widget.setPadding(16,10,16,10); widget.setGravity(Gravity.CENTER_VERTICAL);
        widget.setBackground(glass(0xaaffffff,28));
        TextView wt=label("☀   Good day\n       ZXH Official • Make it yours",15,ink,true);
        wt.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
        widget.addView(wt,new LinearLayout.LayoutParams(-1,72));
        root.addView(widget);

        TextView heading=label("Your apps",17,ink,true);
        heading.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
        root.addView(heading,new LinearLayout.LayoutParams(-1,50));
        ScrollView scroll=new ScrollView(this);
        appGrid=new LinearLayout(this); appGrid.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(appGrid);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        addApps(false);

        TextView swipe=label("Swipe up for App Library",12,0xff526174,false);
        root.addView(swipe,new LinearLayout.LayoutParams(-1,30));
        LinearLayout dock=new LinearLayout(this);
        dock.setGravity(Gravity.CENTER); dock.setPadding(6,8,6,8);
        dock.setBackground(glass(0xbfffffff,34));
        String[] icons={"☎","✉","🌐","◎"};
        String[] names={"Phone","Messages","Browser","Camera"};
        for(int i=0;i<names.length;i++)
            dock.addView(tile(icons[i],names[i],true),new LinearLayout.LayoutParams(0,68,1));
        root.addView(dock);
    }

    private View tile(String icon,String name,boolean compact) {
        LinearLayout box=new LinearLayout(this);
        box.setGravity(Gravity.CENTER); box.setOrientation(LinearLayout.VERTICAL);
        TextView glyph=label(icon,compact?25:28,ink,true);
        glyph.setBackground(glass(0xcaffffff,22));
        box.addView(glyph,new LinearLayout.LayoutParams(compact?50:56,compact?46:52));
        TextView caption=label(name,compact?9:10,ink,true);
        box.addView(caption,new LinearLayout.LayoutParams(-1,21));
        box.setOnClickListener(v->openApp(name));
        return box;
    }

    private List<ResolveInfo> installedApps() {
        Intent i=new Intent(Intent.ACTION_MAIN); i.addCategory(Intent.CATEGORY_LAUNCHER);
        return getPackageManager().queryIntentActivities(i,0);
    }

    private void addApps(boolean all) {
        appGrid.removeAllViews();
        List<ResolveInfo> apps=installedApps();
        int limit=all?apps.size():Math.min(12,apps.size());
        LinearLayout row=null;
        for(int i=0;i<limit;i++) {
            if(i%4==0) {
                row=new LinearLayout(this); row.setGravity(Gravity.CENTER);
                appGrid.addView(row,new LinearLayout.LayoutParams(-1,88));
            }
            ResolveInfo info=apps.get(i);
            String name=info.loadLabel(getPackageManager()).toString();
            String icon="◈";
            row.addView(tile(icon,name,false),new LinearLayout.LayoutParams(0,84,1));
        }
    }

    private void renderLibrary() {
        libraryOpen=true; base();
        TextView title=label("App Library",29,ink,true);
        title.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
        root.addView(title,new LinearLayout.LayoutParams(-1,62));
        TextView search=label("⌕   All installed apps",15,ink,false);
        search.setBackground(glass(0xaaffffff,25));
        root.addView(search,new LinearLayout.LayoutParams(-1,46));
        ScrollView scroll=new ScrollView(this);
        appGrid=new LinearLayout(this); appGrid.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(appGrid);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        addApps(true);
        root.addView(label("Swipe down to return home",12,ink,true),new LinearLayout.LayoutParams(-1,32));
    }

    private void openApp(String name) {
        for(ResolveInfo info:installedApps()) {
            if(info.loadLabel(getPackageManager()).toString().equals(name)) {
                Intent i=new Intent(Intent.ACTION_MAIN);
                i.addCategory(Intent.CATEGORY_LAUNCHER);
                i.setClassName(info.activityInfo.packageName,info.activityInfo.name);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                try { startActivity(i); } catch(Exception ex) { }
                return;
            }
        }
    }

    @Override public void onBackPressed() {
        if(libraryOpen) renderHome(); else super.onBackPressed();
    }
}
