package com.g96turbo.launcher;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MainActivity extends Activity {
    private LinearLayout gameList;
    private final int bg = Color.rgb(16,20,29);
    private final int panel = Color.rgb(30,38,52);
    private final int cyan = Color.rgb(56,217,255);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);

        ScrollView scroll = new ScrollView(this);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(24), dp(20), dp(24));
        page.setBackgroundColor(bg);
        scroll.addView(page);

        TextView brand = text("G96 TURBO", 25, Color.WHITE, true);
        page.addView(brand);
        TextView sub = text("GAME LAUNCHER  •  HELIO G96 EDITION", 11, cyan, true);
        sub.setPadding(0, dp(5), 0, dp(20));
        page.addView(sub);

        LinearLayout hero = card();
        hero.setOrientation(LinearLayout.VERTICAL);
        TextView turbo = text("GAMING MODE", 13, cyan, true);
        hero.addView(turbo);
        TextView title = text("Your games. One place.", 22, Color.WHITE, true);
        title.setPadding(0, dp(8), 0, dp(5));
        hero.addView(title);
        TextView note = text("Pilih game di bawah untuk menjalankannya.", 13, Color.LTGRAY, false);
        hero.addView(note);
        page.addView(hero);

        TextView heading = text("GAME LIBRARY", 15, Color.WHITE, true);
        heading.setPadding(0, dp(24), 0, dp(12));
        page.addView(heading);

        gameList = new LinearLayout(this);
        gameList.setOrientation(LinearLayout.VERTICAL);
        page.addView(gameList);

        TextView foot = text("Catatan: Android membatasi aplikasi pihak ketiga untuk menghapus cache aplikasi lain. Versi awal ini fokus pada launcher yang berfungsi; fitur pembersihan otomatis akan ditambahkan tanpa laporan MB palsu.", 11, Color.GRAY, false);
        foot.setPadding(0, dp(22), 0, dp(8));
        page.addView(foot);

        setContentView(scroll);
        loadGames();
    }

    private void loadGames() {
        PackageManager pm = getPackageManager();
        Intent query = new Intent(Intent.ACTION_MAIN, null);
        query.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ApplicationInfo> apps = pm.getInstalledApplications(PackageManager.GET_META_DATA);
        List<ApplicationInfo> launchable = new ArrayList<>();
        for (ApplicationInfo app : apps) {
            if (pm.getLaunchIntentForPackage(app.packageName) != null &&
                !app.packageName.equals(getPackageName())) launchable.add(app);
        }
        Collections.sort(launchable, new Comparator<ApplicationInfo>() {
            public int compare(ApplicationInfo a, ApplicationInfo b) {
                return pm.getApplicationLabel(a).toString().compareToIgnoreCase(
                    pm.getApplicationLabel(b).toString());
            }
        });

        int shown = 0;
        for (final ApplicationInfo app : launchable) {
            // Include launchable apps; user can choose games from this library.
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(12), dp(10), dp(12), dp(10));
            row.setBackground(round(panel, 14));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.bottomMargin = dp(8);
            gameList.addView(row, lp);

            ImageView icon = new ImageView(this);
            try { icon.setImageDrawable(pm.getApplicationIcon(app)); } catch (Exception ignored) {}
            row.addView(icon, new LinearLayout.LayoutParams(dp(42), dp(42)));

            TextView name = text(pm.getApplicationLabel(app).toString(), 14, Color.WHITE, true);
            LinearLayout.LayoutParams nameLp = new LinearLayout.LayoutParams(0, -2, 1);
            nameLp.leftMargin = dp(12);
            row.addView(name, nameLp);

            TextView open = text("PLAY  ›", 12, cyan, true);
            row.addView(open);
            row.setOnClickListener(v -> {
                Intent launch = pm.getLaunchIntentForPackage(app.packageName);
                if (launch != null) {
                    try { startActivity(launch); }
                    catch (Exception e) { Toast.makeText(this, "Game tidak bisa dibuka.", Toast.LENGTH_SHORT).show(); }
                }
            });
            shown++;
        }
        if (shown == 0) {
            TextView empty = text("Belum ada aplikasi yang bisa dibuka.", 13, Color.LTGRAY, false);
            gameList.addView(empty);
        }
    }

    private LinearLayout card() {
        LinearLayout box = new LinearLayout(this);
        box.setPadding(dp(16), dp(18), dp(16), dp(18));
        box.setBackground(round(panel, 18));
        return box;
    }
    private GradientDrawable round(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }
    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
}
