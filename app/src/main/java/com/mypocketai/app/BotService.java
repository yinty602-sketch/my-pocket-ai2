package com.mypocketai.app;

import android.app.*;
import android.content.*;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.IBinder;
import android.provider.MediaStore;
import java.io.*;
import java.net.*;
import org.json.*;

public class BotService extends Service {
    volatile boolean running = false;
    Thread worker;
    String token, chatId;
    int offset = 0;
    final String channel = "mypocket_bot";

    @Override public void onCreate() {
        super.onCreate();
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(channel, "MyPocket Bot", NotificationManager.IMPORTANCE_LOW);
            ((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(ch);
        }
        Notification.Builder nb = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, channel) : new Notification.Builder(this);
        nb.setContentTitle("MyPocket AI is active").setContentText("Listening for your Telegram commands")
          .setSmallIcon(android.R.drawable.stat_notify_sync);
        startForeground(7, nb.build());
    }

    @Override public int onStartCommand(Intent i, int flags, int id) {
        SharedPreferences p = getSharedPreferences("mypocket", MODE_PRIVATE);
        token = p.getString("token",""); chatId = p.getString("chat","");
        if (!running) {
            running = true;
            worker = new Thread(this::poll, "MyPocketBotPoller");
            worker.start();
        }
        return START_STICKY;
    }

    void poll() {
        while (running) {
            try {
                String u = "https://api.telegram.org/bot" + token + "/getUpdates?timeout=20&offset=" + offset;
                JSONObject result = new JSONObject(request(u));
                JSONArray arr = result.optJSONArray("result");
                if (arr != null) for (int n=0;n<arr.length();n++) {
                    JSONObject update = arr.getJSONObject(n);
                    offset = update.optInt("update_id") + 1;
                    JSONObject msg = update.optJSONObject("message");
                    if (msg == null) continue;
                    JSONObject fromChat = msg.optJSONObject("chat");
                    if (fromChat == null || !chatId.equals(String.valueOf(fromChat.optLong("id")))) continue;
                    String text = msg.optString("text","").trim();
                    handle(text);
                }
            } catch (Exception e) {
                try { Thread.sleep(5000); } catch (Exception ignored) {}
            }
        }
    }

    void handle(String command) throws Exception {
        if (command.equals("/start") || command.equals("/help")) {
            sendText("MyPocket AI v0.1\n/photos - list recent photos\n/search word - search filenames\n/get ID - send photo\n/status - bot status");
        } else if (command.equals("/status")) {
            sendText("MyPocket AI is connected. Photo access is available if Android permission is granted.");
        } else if (command.equals("/photos")) {
            sendText(listPhotos(""));
        } else if (command.startsWith("/search ")) {
            sendText(listPhotos(command.substring(8).trim()));
        } else if (command.startsWith("/get ")) {
            sendPhoto(command.substring(5).trim());
        } else {
            sendText("Unknown command. Send /help.");
        }
    }

    String listPhotos(String keyword) {
        StringBuilder out = new StringBuilder("Matching photos:\n");
        Uri uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
        String[] proj = {MediaStore.Images.Media._ID, MediaStore.Images.Media.DISPLAY_NAME, MediaStore.Images.Media.DATE_ADDED};
        String order = MediaStore.Images.Media.DATE_ADDED + " DESC";
        int count = 0;
        try (Cursor c = getContentResolver().query(uri, proj, null, null, order)) {
            if (c != null) while (c.moveToNext() && count < 15) {
                String name = c.getString(1);
                if (!keyword.isEmpty() && !name.toLowerCase().contains(keyword.toLowerCase())) continue;
                out.append("/get ").append(c.getLong(0)).append(" — ").append(name).append("\n");
                count++;
            }
        } catch (Exception e) { return "Could not read photos. Check Android photo/storage permission."; }
        if (count == 0) return "No matching photos found.";
        out.append("\nUse /get ID to receive a photo.");
        return out.toString();
    }

    void sendPhoto(String id) throws Exception {
        long imageId;
        try { imageId = Long.parseLong(id); } catch (Exception e) { sendText("Invalid photo ID."); return; }
        Uri uri = Uri.withAppendedPath(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, String.valueOf(imageId));
        String boundary = "----MyPocketBoundary" + System.currentTimeMillis();
        URL url = new URL("https://api.telegram.org/bot" + token + "/sendPhoto");
        HttpURLConnection conn = (HttpURLConnection)url.openConnection();
        conn.setRequestMethod("POST"); conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type","multipart/form-data; boundary="+boundary);
        try (OutputStream os = conn.getOutputStream()) {
            writeField(os,boundary,"chat_id",chatId);
            os.write(("--"+boundary+"\r\nContent-Disposition: form-data; name=\"photo\"; filename=\"photo.jpg\"\r\nContent-Type: application/octet-stream\r\n\r\n").getBytes("UTF-8"));
            try (InputStream in = getContentResolver().openInputStream(uri)) {
                if (in == null) throw new IOException("Cannot open image");
                byte[] buf = new byte[8192]; int len;
                while ((len=in.read(buf))>0) os.write(buf,0,len);
            }
            os.write(("\r\n--"+boundary+"--\r\n").getBytes("UTF-8"));
        }
        int code = conn.getResponseCode();
        if (code >= 400) sendText("Telegram could not send this photo. HTTP " + code);
        conn.disconnect();
    }

    void writeField(OutputStream os, String b, String name, String value) throws Exception {
        os.write(("--"+b+"\r\nContent-Disposition: form-data; name=\""+name+"\"\r\n\r\n"+value+"\r\n").getBytes("UTF-8"));
    }

    void sendText(String text) throws Exception {
        URL url = new URL("https://api.telegram.org/bot" + token + "/sendMessage");
        HttpURLConnection c = (HttpURLConnection)url.openConnection();
        c.setRequestMethod("POST"); c.setDoOutput(true);
        c.setRequestProperty("Content-Type","application/x-www-form-urlencoded; charset=UTF-8");
        String body = "chat_id="+URLEncoder.encode(chatId,"UTF-8")+"&text="+URLEncoder.encode(text,"UTF-8");
        try (OutputStream o=c.getOutputStream()) { o.write(body.getBytes("UTF-8")); }
        c.getResponseCode(); c.disconnect();
    }

    String request(String u) throws Exception {
        HttpURLConnection c = (HttpURLConnection)new URL(u).openConnection();
        c.setConnectTimeout(25000); c.setReadTimeout(30000);
        try (InputStream in=c.getInputStream(); ByteArrayOutputStream b=new ByteArrayOutputStream()) {
            byte[] buf=new byte[4096]; int n; while((n=in.read(buf))>0)b.write(buf,0,n);
            return b.toString("UTF-8");
        } finally { c.disconnect(); }
    }

    @Override public void onDestroy() {
        running=false;
        if (worker != null) worker.interrupt();
        stopForeground(true);
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent i) { return null; }
}
