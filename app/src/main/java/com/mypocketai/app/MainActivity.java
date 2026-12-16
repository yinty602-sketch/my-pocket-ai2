package com.mypocketai.app;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.graphics.Color;

public class MainActivity extends Activity {
    EditText token, chat;
    TextView status;
    SharedPreferences prefs;

    int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density); }

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("mypocket", MODE_PRIVATE);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(28), dp(22), dp(20));
        root.setBackgroundColor(Color.rgb(16,20,38));

        TextView title = new TextView(this);
        title.setText("MyPocket AI");
        title.setTextColor(Color.WHITE); title.setTextSize(28); title.setGravity(Gravity.CENTER);
        title.setTypeface(null, 1);
        root.addView(title, new LinearLayout.LayoutParams(-1, dp(54)));

        TextView sub = new TextView(this);
        sub.setText("Your personal files, one Telegram command away.");
        sub.setTextColor(Color.LTGRAY); sub.setGravity(Gravity.CENTER); sub.setTextSize(13);
        root.addView(sub, new LinearLayout.LayoutParams(-1, dp(38)));

        TextView h = new TextView(this);
        h.setText("TELEGRAM CONNECTION");
        h.setTextColor(Color.rgb(170,160,255)); h.setTextSize(12); h.setPadding(0,dp(24),0,dp(8));
        root.addView(h);

        token = new EditText(this); token.setSingleLine(true); token.setHint("Telegram Bot Token");
        token.setTextColor(Color.WHITE); token.setHintTextColor(Color.GRAY);
        token.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(120,120,150)));
        token.setText(prefs.getString("token",""));
        root.addView(token, new LinearLayout.LayoutParams(-1, dp(52)));

        chat = new EditText(this); chat.setSingleLine(true); chat.setHint("Your Telegram Chat ID");
        chat.setInputType(2); chat.setTextColor(Color.WHITE); chat.setHintTextColor(Color.GRAY);
        chat.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(120,120,150)));
        chat.setText(prefs.getString("chat",""));
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, dp(52)); cp.topMargin=dp(10);
        root.addView(chat, cp);

        TextView note = new TextView(this);
        note.setText("Create a bot with @BotFather, then enter its token and your numeric Telegram chat ID. Keep the token private.");
        note.setTextColor(Color.LTGRAY); note.setTextSize(12); note.setPadding(0,dp(8),0,dp(12));
        root.addView(note);

        Button start = new Button(this); start.setText("CONNECT & START BOT");
        root.addView(start, new LinearLayout.LayoutParams(-1, dp(52)));
        start.setOnClickListener(v -> connect());

        Button stop = new Button(this); stop.setText("STOP BOT");
        root.addView(stop, new LinearLayout.LayoutParams(-1, dp(48)));
        stop.setOnClickListener(v -> { stopService(new Intent(this, BotService.class)); setStatus("Bot stopped."); });

        status = new TextView(this); status.setTextColor(Color.rgb(150,220,180));
        status.setTextSize(13); status.setPadding(0,dp(20),0,0);
        status.setText("Ready. Grant photo permission to begin.");
        root.addView(status);

        TextView cmds = new TextView(this);
        cmds.setText("\nSUPPORTED COMMANDS\n/photos — list recent photos\n/search keyword — search photo filenames\n/get ID — send a photo\n/status — check bot status");
        cmds.setTextColor(Color.LTGRAY); cmds.setTextSize(13);
        root.addView(cmds);
        setContentView(root);

        if (Build.VERSION.SDK_INT >= 23 && checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 41);
    }

    void setStatus(String s) { status.setText(s); }

    void connect() {
        String t = token.getText().toString().trim(), c = chat.getText().toString().trim();
        if (t.isEmpty() || c.isEmpty()) { setStatus("Please enter Bot Token and Chat ID."); return; }
        if (Build.VERSION.SDK_INT >= 23 && checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 41);
            setStatus("Please grant photo permission, then tap connect again."); return;
        }
        prefs.edit().putString("token",t).putString("chat",c).apply();
        Intent i = new Intent(this, BotService.class);
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(i); else startService(i);
        setStatus("Bot service started. Send /status to your bot in Telegram.");
    }

    @Override public void onRequestPermissionsResult(int r, String[] p, int[] g) {
        super.onRequestPermissionsResult(r,p,g);
        if (r == 41 && g.length > 0 && g[0] == PackageManager.PERMISSION_GRANTED)
            setStatus("Photo permission granted. Enter Telegram details and connect.");
        else if (r == 41) setStatus("Photo permission denied. Photo search will not work.");
    }
}
