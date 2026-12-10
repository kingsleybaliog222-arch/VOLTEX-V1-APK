package com.voltex.booster;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

public class MainActivity extends Activity {

    private final int BLUE = Color.rgb(0, 190, 255);
    private final int BG = Color.rgb(5, 8, 16);
    private final int CARD = Color.rgb(14, 22, 36);
    private LinearLayout content;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(20, 28, 20, 28);

        scroll.addView(content);
        setContentView(scroll);

        buildHome();
    }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setPadding(4, 8, 4, 8);
        return t;
    }

    private GradientDrawable shape(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(22);
        d.setStroke(1, BLUE);
        return d;
    }

    private void addCard(String title, String description) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(16, 12, 16, 12);
        card.setBackground(shape(CARD));

        TextView heading = text(title, 19, BLUE);
        TextView details = text(description, 14, Color.LTGRAY);

        card.addView(heading);
        card.addView(details);

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(
                -1, -2);
        params.setMargins(0, 10, 0, 10);

        content.addView(card, params);
    }

    private void addButton(String label, Runnable action) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(Color.WHITE);
        button.setBackground(shape(Color.rgb(12, 55, 85)));

        button.setOnClickListener(v -> action.run());

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, 8, 0, 8);

        content.addView(button, params);
    }

    private void buildHome() {
        content.removeAllViews();

        TextView logo = text("V O L T E X", 30, BLUE);
        logo.setGravity(Gravity.CENTER);
        content.addView(logo);

        TextView subtitle = text(
            "GAMING CONTROL CENTER",
            12, Color.LTGRAY);
        subtitle.setGravity(Gravity.CENTER);
        content.addView(subtitle);

        addCard("DEVICE STATUS",
            "VOLTEX is running.\n"
            + "Device monitoring is ready.");

        addCard("GAMING MODE",
            "Choose your game and launch it.\n"
            + "VOLTEX does not promise artificial FPS boosts.");

        addButton("MY GAMES", this::showGames);

        addButton("DEVICE INFORMATION", () -> {
            android.os.BatteryManager battery =
                (android.os.BatteryManager)
                getSystemService(BATTERY_SERVICE);

            int level = battery.getIntProperty(
                android.os.BatteryManager
                .BATTERY_PROPERTY_CAPACITY);

            Toast.makeText(this,
                "Battery: " + level + "%",
                Toast.LENGTH_LONG).show();
        });

        addButton("ABOUT VOLTEX", () ->
            Toast.makeText(this,
                "VOLTEX V1 | Built for gamers",
                Toast.LENGTH_LONG).show());
    }

    private void showGames() {
        content.removeAllViews();

        content.addView(text(
            "YOUR GAMES", 26, BLUE));

        addButton("BACK TO HOME", this::buildHome);

        Intent intent = new Intent(
            Intent.ACTION_MAIN, null);
        intent.addCategory(
            Intent.CATEGORY_LAUNCHER);

        PackageManager pm = getPackageManager();
        List<ResolveInfo> apps =
            pm.queryIntentActivities(intent, 0);

        if (apps.isEmpty()) {
            content.addView(text(
                "No launchable apps found.",
                15, Color.WHITE));
            return;
        }

        for (ResolveInfo app : apps) {
            String name = app.loadLabel(pm).toString();
            String packageName =
                app.activityInfo.packageName;

            if (packageName.equals(getPackageName())) {
                continue;
            }

            addButton(name, () -> {
                Intent launch =
                    pm.getLaunchIntentForPackage(packageName);

                if (launch != null) {
                    startActivity(launch);
                } else {
                    Toast.makeText(this,
                        "Cannot launch this app.",
                        Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}
