package com.ujjwal.jarvis;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private LinearLayout log;
    private TextView status, transcript;
    private SpeechRecognizer recognizer;
    private TextToSpeech tts;
    private boolean ttsReady = false;
    private final int cyan = Color.rgb(50,210,245);
    private final int bg = Color.rgb(7,13,28);

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        buildUi();
        tts = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) {
                ttsReady = true;
                tts.setLanguage(new Locale("hi","IN"));
            }
        });
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 41);
        addLine("ROBO", "नमस्ते! मैं ROBO AI हूँ। बोलिए, मैं आपकी मदद करूँगा।");
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(1); root.setPadding(22,28,22,18); root.setBackgroundColor(bg);
        ScrollView scroll = new ScrollView(this);
        LinearLayout page = new LinearLayout(this); page.setOrientation(1);
        TextView brand = new TextView(this); brand.setText("✦  ROBO AI");
        brand.setTextColor(cyan); brand.setTextSize(25); brand.setTypeface(null, Typeface.BOLD);
        page.addView(brand);
        TextView sub = new TextView(this); sub.setText("YOUR PHONE • YOUR VOICE • YOUR AI");
        sub.setTextColor(Color.LTGRAY); sub.setTextSize(11); sub.setPadding(0,6,0,20); page.addView(sub);
        TextView orb = new TextView(this); orb.setText("◉"); orb.setTextSize(76);
        orb.setTextColor(cyan); orb.setGravity(Gravity.CENTER); orb.setPadding(0,18,0,8); page.addView(orb);
        status = new TextView(this); status.setText("● READY  |  OFFLINE COMMANDS AVAILABLE");
        status.setTextColor(Color.rgb(100,230,170)); status.setGravity(Gravity.CENTER);
        status.setTextSize(12); status.setPadding(0,0,0,10); page.addView(status);
        transcript = new TextView(this); transcript.setText("अपनी कमांड बोलें");
        transcript.setTextColor(Color.WHITE); transcript.setTextSize(16); transcript.setGravity(Gravity.CENTER);
        transcript.setPadding(8,8,8,18); page.addView(transcript);
        Button mic = button("🎙  बोलकर कमांड दें"); mic.setOnClickListener(v -> listen()); page.addView(mic);
        Button apps = button("▦  मेरे Apps और Games"); apps.setOnClickListener(v -> showApps()); page.addView(apps);
        Button yt = button("▶  YouTube खोलें"); yt.setOnClickListener(v -> openYouTube()); page.addView(yt);
        Button help = button("❔  Voice Commands"); help.setOnClickListener(v -> showHelp()); page.addView(help);
        TextView h = new TextView(this); h.setText("ACTIVITY"); h.setTextColor(cyan); h.setPadding(0,22,0,8); page.addView(h);
        log = new LinearLayout(this); log.setOrientation(1); page.addView(log);
        TextView note = new TextView(this);
        note.setText("Offline: basic commands work locally. Offline speech depends on downloaded language support on your phone. YouTube and online games need internet.");
        note.setTextColor(Color.GRAY); note.setTextSize(11); note.setPadding(0,20,0,12); page.addView(note);
        scroll.addView(page); root.addView(scroll); setContentView(root);
    }

    private Button button(String label) {
        Button b = new Button(this); b.setText(label); b.setTextColor(Color.WHITE);
        b.setTextSize(14); b.setAllCaps(false);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(20,48,72)));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,-2);
        p.setMargins(0,6,0,6); b.setLayoutParams(p); return b;
    }

    private void listen() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},41); return;
        }
        if (!SpeechRecognizer.isRecognitionAvailable(this)) { reply("Speech recognition सेवा उपलब्ध नहीं है।"); return; }
        if (recognizer != null) recognizer.destroy();
        recognizer = SpeechRecognizer.createSpeechRecognizer(this);
        recognizer.setRecognitionListener(new android.speech.RecognitionListener() {
            public void onReadyForSpeech(Bundle p) { status.setText("● LISTENING..."); }
            public void onBeginningOfSpeech() {}
            public void onRmsChanged(float r) {}
            public void onBufferReceived(byte[] b) {}
            public void onEndOfSpeech() { status.setText("● PROCESSING..."); }
            public void onError(int e) { status.setText("● READY"); addLine("SYSTEM","आवाज़ समझ नहीं आई, फिर कोशिश करें।"); }
            public void onResults(Bundle b) {
                ArrayList<String> a=b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                status.setText("● READY"); if(a!=null&&!a.isEmpty()) handle(a.get(0));
            }
            public void onPartialResults(Bundle b) {}
            public void onEvent(int t, Bundle p) {}
        });
        Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,"hi-IN");
        i.putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE,false);
        i.putExtra(RecognizerIntent.EXTRA_PROMPT,"ROBO AI को कमांड दें");
        recognizer.startListening(i);
    }

    private void handle(String raw) {
        String q=raw.toLowerCase(Locale.ROOT).trim();
        transcript.setText("“"+raw+"”"); addLine("YOU",raw);
        if(q.contains("youtube")||q.contains("यूट्यूब")){openYouTube();return;}
        if(q.contains("game")||q.contains("गेम")||q.contains("खेल")){showApps();return;}
        if(q.contains("समय")||q.contains("time")){
            reply("अभी समय है "+new java.text.SimpleDateFormat("hh:mm a",Locale.getDefault()).format(new Date()));return;
        }
        if(q.contains("तारीख")||q.contains("date")){
            reply("आज की तारीख है "+new java.text.SimpleDateFormat("dd MMMM yyyy",new Locale("hi","IN")).format(new Date()));return;
        }
        if(q.contains("wifi")||q.contains("वाईफाई")){openSettings("android.settings.WIFI_SETTINGS");return;}
        if(q.contains("bluetooth")||q.contains("ब्लूटूथ")){openSettings("android.settings.BLUETOOTH_SETTINGS");return;}
        if(q.contains("सेटिंग")||q.contains("settings")){openSettings("android.settings.SETTINGS");return;}
        reply("मैंने सुना: "+raw+". इसके लिए वेब सर्च खोल रहा हूँ।");
        try { Intent s=new Intent(Intent.ACTION_WEB_SEARCH); s.putExtra("query",raw); startActivity(s); } catch(Exception e){}
    }

    private void openYouTube() {
        Intent x=getPackageManager().getLaunchIntentForPackage("com.google.android.youtube");
        try { if(x!=null)startActivity(x); else startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://www.youtube.com"))); }
        catch(Exception e){reply("YouTube नहीं खुल पाया।");}
    }

    private void showApps() {
        Intent intent=new Intent(Intent.ACTION_MAIN,null); intent.addCategory(Intent.CATEGORY_LAUNCHER);
        ArrayList<android.content.pm.ResolveInfo> apps=new ArrayList<>(getPackageManager().queryIntentActivities(intent,0));
        Collections.sort(apps,(a,b)->String.CASE_INSENSITIVE_ORDER.compare(a.loadLabel(getPackageManager()).toString(),b.loadLabel(getPackageManager()).toString()));
        LinearLayout list=new LinearLayout(this); list.setOrientation(1); list.setPadding(20,12,20,12);
        TextView title=new TextView(this); title.setText("आपके Apps और Games"); title.setTextSize(20); title.setTextColor(cyan); list.addView(title);
        for(android.content.pm.ResolveInfo r:apps){
            String label=r.loadLabel(getPackageManager()).toString(), pkg=r.activityInfo.packageName;
            TextView item=new TextView(this); item.setText("▶  "+label); item.setTextColor(Color.WHITE); item.setTextSize(16); item.setPadding(8,12,8,12);
            item.setOnClickListener(v->{Intent launch=getPackageManager().getLaunchIntentForPackage(pkg);if(launch!=null)startActivity(launch);});
            list.addView(item);
        }
        ScrollView sv=new ScrollView(this);sv.addView(list);
        new android.app.AlertDialog.Builder(this).setView(sv).setNegativeButton("बंद करें",null).show();
    }

    private void showHelp() {
        new android.app.AlertDialog.Builder(this).setTitle("ROBO AI Commands")
            .setMessage("• YouTube खोलो\n• मेरे गेम दिखाओ\n• समय बताओ\n• आज की तारीख बताओ\n• Wi-Fi सेटिंग खोलो\n• Bluetooth खोलो\n• Settings खोलो")
            .setPositiveButton("ठीक है",null).show();
    }
    private void openSettings(String a){try{startActivity(new Intent(a));}catch(Exception e){reply("सेटिंग नहीं खुल सकी।");}}
    private void reply(String s){addLine("ROBO",s);if(ttsReady)tts.speak(s,TextToSpeech.QUEUE_FLUSH,null,"robo_reply");}
    private void addLine(String who,String s){
        TextView v=new TextView(this);v.setText(who+"  •  "+s);
        v.setTextColor(who.equals("ROBO")?cyan:Color.WHITE);v.setTextSize(13);v.setPadding(0,5,0,5);
        if(log!=null)log.addView(v,0);
    }
    @Override protected void onDestroy(){if(recognizer!=null)recognizer.destroy();if(tts!=null)tts.shutdown();super.onDestroy();}
}
