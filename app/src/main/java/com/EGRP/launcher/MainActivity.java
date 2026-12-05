package com.egrp.launcher;

import android.app.Activity;
import android.app.DownloadManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class MainActivity extends Activity {

    private static final String SERVER_IP = "188.165.192.24";
    private static final int SERVER_PORT = 3505;
    private static final String WHITELIST_URL = "https://egrp-bot.onrender.com/whitelist";
    private static final String GAMEFILES_URL = "https://github.com/muhammadalihishamih-hub/SAMP-Mobile-Launcher-RN/releases/download/v1.0/files.7z";

    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.parseColor("#07140F"));

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#07140F"));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(48, 72, 48, 60);
        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText("EMERALD GRAND ROLEPLAY");
        title.setTextColor(Color.parseColor("#00E676"));
        title.setTextSize(22);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Official Mobile Launcher  •  188.165.192.24:3505");
        sub.setTextColor(Color.parseColor("#95B8A8"));
        sub.setTextSize(13);
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, 8, 0, 40);
        root.addView(sub);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(40, 36, 40, 36);
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(Color.parseColor("#0D2119"));
        cardBg.setCornerRadius(28);
        cardBg.setStroke(2, Color.parseColor("#1B4332"));
        card.setBackground(cardBg);

        TextView cardHdr = new TextView(this);
        cardHdr.setText("SERVER STATUS");
        cardHdr.setTextColor(Color.parseColor("#B7E4C7"));
        cardHdr.setTextSize(12);
        cardHdr.setTypeface(null, Typeface.BOLD);
        card.addView(cardHdr);

        statusText = new TextView(this);
        statusText.setText("Checking server...");
        statusText.setTextColor(Color.WHITE);
        statusText.setTextSize(18);
        statusText.setTypeface(null, Typeface.BOLD);
        statusText.setPadding(0, 12, 0, 20);
        card.addView(statusText);

        Button refreshBtn = makeButton("🔄  REFRESH STATUS", "#1B4332", "#FFFFFF");
        refreshBtn.setOnClickListener(v -> queryServer());
        card.addView(refreshBtn);

        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cardLp.setMargins(0, 0, 0, 36);
        root.addView(card, cardLp);

        Button playBtn = makeButton("▶  PLAY NOW (CONNECT)", "#00C853", "#04150C");
        playBtn.setOnClickListener(v -> openGame());
        root.addView(playBtn, btnLp());

        Button copyBtn = makeButton("📋  COPY SERVER IP", "#0D2119", "#B7E4C7");
        copyBtn.setOnClickListener(v -> {
            copyIp();
            Toast.makeText(this, "Copied: " + SERVER_IP + ":" + SERVER_PORT, Toast.LENGTH_SHORT).show();
        });
        root.addView(copyBtn, btnLp());

        Button wlBtn = makeButton("📝  WHITELIST APPLY", "#0D2119", "#00E676");
        wlBtn.setOnClickListener(v -> startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(WHITELIST_URL))));
        root.addView(wlBtn, btnLp());

        Button filesBtn = makeButton("📦  DOWNLOAD GAME FILES (389 MB)", "#0D2119", "#F1C40F");
        filesBtn.setOnClickListener(v -> startDirectDownload());
        root.addView(filesBtn, btnLp());

        setContentView(scroll);
        queryServer();
    }

    private void openGame() {
        copyIp();
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("samp://" + SERVER_IP + ":" + SERVER_PORT)));
            return;
        } catch (Exception ignored) {}

        PackageManager pm = getPackageManager();
        String[] pkgs = {
                "com.resa.multiplayer",
                "com.unisamp_mobile.game",
                "ru.unisamp_mobile.launcher",
                "com.rockstargames.gtasa"
        };
        for (String pkg : pkgs) {
            Intent launch = pm.getLaunchIntentForPackage(pkg);
            if (launch != null) {
                Toast.makeText(this, "IP Copied! Opening game...", Toast.LENGTH_SHORT).show();
                startActivity(launch);
                return;
            }
        }
        Toast.makeText(this, "IP Copied! Open ReSA / SA-MP Launcher and paste IP.", Toast.LENGTH_LONG).show();
    }

    private void startDirectDownload() {
        try {
            DownloadManager.Request req = new DownloadManager.Request(Uri.parse(GAMEFILES_URL));
            req.setTitle("EGRP Game Files (files.7z)");
            req.setDescription("Downloading Emerald Grand Roleplay files...");
            req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            req.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "EGRP_files.7z");
            DownloadManager dm = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
            if (dm != null) {
                dm.enqueue(req);
                Toast.makeText(this, "Downloading to Downloads/EGRP_files.7z (Check notification bar)", Toast.LENGTH_LONG).show();
                return;
            }
        } catch (Exception ignored) {}
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(GAMEFILES_URL)));
    }

    private LinearLayout.LayoutParams btnLp() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, 24);
        return lp;
    }

    private Button makeButton(String text, String bgHex, String fgHex) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.parseColor(fgHex));
        b.setTextSize(15);
        b.setTypeface(null, Typeface.BOLD);
        b.setPadding(32, 30, 32, 30);
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(Color.parseColor(bgHex));
        gd.setCornerRadius(22);
        b.setBackground(gd);
        return b;
    }

    private void copyIp() {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("EGRP IP", SERVER_IP + ":" + SERVER_PORT));
        }
    }

    private void queryServer() {
        statusText.setText("Checking server...");
        statusText.setTextColor(Color.parseColor("#B7E4C7"));
        new Thread(() -> {
            try {
                InetAddress addr = InetAddress.getByName(SERVER_IP);
                byte[] ipBytes = addr.getAddress();
                ByteBuffer buf = ByteBuffer.allocate(11).order(ByteOrder.LITTLE_ENDIAN);
                buf.put(new byte[]{'S', 'A', 'M', 'P'});
                buf.put(ipBytes);
                buf.putShort((short) SERVER_PORT);
                buf.put((byte) 'i');
                byte[] pkt = buf.array();

                DatagramSocket sock = new DatagramSocket();
                sock.setSoTimeout(3000);
                sock.send(new DatagramPacket(pkt, pkt.length, addr, SERVER_PORT));

                byte[] resp = new byte[2048];
                DatagramPacket rp = new DatagramPacket(resp, resp.length);
                sock.receive(rp);
                sock.close();

                ByteBuffer rb = ByteBuffer.wrap(resp, 0, rp.getLength()).order(ByteOrder.LITTLE_ENDIAN);
                rb.position(12);
                int players = rb.getShort() & 0xFFFF;
                int maxPlayers = rb.getShort() & 0xFFFF;

                runOnUiThread(() -> {
                    statusText.setText("🟢 ONLINE  •  " + players + " / " + maxPlayers + " Players");
                    statusText.setTextColor(Color.parseColor("#00E676"));
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    statusText.setText("🔴 OFFLINE / UNREACHABLE");
                    statusText.setTextColor(Color.parseColor("#FF5252"));
                });
            }
        }).start();
    }
}
