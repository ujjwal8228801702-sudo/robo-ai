package com.ujjwal.jarvis;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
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
    private boolean hindiUi = false;
    private boolean wakeMode = false;
    private boolean waitingForCommand = false;
    private boolean manualListening = false;
    private boolean activityVisible = false;
    private final Handler wakeHandler = new Handler(Looper.getMainLooper());
    private final int cyan = Color.rgb(50,210,245);
    private final int bg = Color.rgb(7,13,28);

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        hindiUi = getPreferences(MODE_PRIVATE).getBoolean("hindi_ui", false);
        buildUi();
        tts = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) {
                ttsReady = true;
                tts.setLanguage(hindiUi ? new Locale("hi","IN") : Locale.US);
            }
        });
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 41);
        addLine("ROBO", "Hello! I am ROBO AI. Say Hey Jarvis to wake me.");
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(1); root.setPadding(22,28,22,18); root.setBackgroundColor(bg);
        ScrollView scroll = new ScrollView(this);
        LinearLayout page = new LinearLayout(this); page.setOrientation(1);
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(0); header.setGravity(Gravity.CENTER_VERTICAL);
        TextView brand = new TextView(this); brand.setText("✦  ROBO AI");
        brand.setTextColor(cyan); brand.setTextSize(25); brand.setTypeface(null, Typeface.BOLD);
        header.addView(brand, new LinearLayout.LayoutParams(0,-2,1));
        Button language = new Button(this);
        language.setText(hindiUi ? "हिंदी" : "EN");
        language.setTextColor(Color.WHITE); language.setTextSize(12); language.setAllCaps(false);
        language.setPadding(12,2,12,2);
        language.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(20,48,72)));
        language.setOnClickListener(v -> {
            hindiUi = !hindiUi;
            getPreferences(MODE_PRIVATE).edit().putBoolean("hindi_ui",hindiUi).apply();
            if(ttsReady) tts.setLanguage(hindiUi ? new Locale("hi","IN") : Locale.US);
            buildUi();
        });
        header.addView(language);
        page.addView(header);
        TextView sub = new TextView(this); sub.setText(hindiUi ? "आपका फोन • आपकी आवाज़ • आपका AI" : "YOUR PHONE • YOUR VOICE • YOUR AI");
        sub.setTextColor(Color.LTGRAY); sub.setTextSize(11); sub.setPadding(0,6,0,20); page.addView(sub);
        TextView hudTitle = new TextView(this);
        hudTitle.setText(hindiUi ? "जर्विस-स्टाइल वॉइस इंटरफेस" : "JARVIS-STYLE VOICE INTERFACE");
        hudTitle.setTextColor(Color.rgb(120,190,220)); hudTitle.setTextSize(10);
        hudTitle.setGravity(Gravity.CENTER); hudTitle.setLetterSpacing(0.18f);
        hudTitle.setPadding(0,8,0,0); page.addView(hudTitle);
        JarvisOrb orb = new JarvisOrb(this);
        page.addView(orb, new LinearLayout.LayoutParams(-1, dp(230)));
        TextView hint = new TextView(this);
        hint.setText(hindiUi ? "मुझसे कुछ भी पूछें या कमांड दें" : "ASK ME ANYTHING OR GIVE A COMMAND");
        hint.setTextColor(Color.rgb(135,165,190)); hint.setTextSize(10);
        hint.setGravity(Gravity.CENTER); hint.setPadding(0,0,0,12); page.addView(hint);
        status = new TextView(this); status.setText(hindiUi ? "● तैयार  |  ऑफलाइन कमांड उपलब्ध" : "● READY  |  OFFLINE COMMANDS AVAILABLE");
        status.setTextColor(Color.rgb(100,230,170)); status.setGravity(Gravity.CENTER);
        status.setTextSize(12); status.setPadding(0,0,0,10); page.addView(status);
        transcript = new TextView(this); transcript.setText(hindiUi ? "अपना कमांड बोलें" : "Say your command");
        transcript.setTextColor(Color.WHITE); transcript.setTextSize(16); transcript.setGravity(Gravity.CENTER);
        transcript.setPadding(8,8,8,18); page.addView(transcript);
        Button mic = button(hindiUi ? "🎙  वॉइस कमांड दें" : "🎙  Give a voice command"); mic.setOnClickListener(v -> listen()); page.addView(mic);
        Button apps = button(hindiUi ? "▦  मेरे ऐप्स और गेम्स" : "▦  My Apps & Games"); apps.setOnClickListener(v -> showApps()); page.addView(apps);
        Button yt = button(hindiUi ? "▶  YouTube खोलें" : "▶  Open YouTube"); yt.setOnClickListener(v -> openYouTube()); page.addView(yt);
        Button help = button(hindiUi ? "❔  वॉइस कमांड" : "❔  Voice Commands"); help.setOnClickListener(v -> showHelp()); page.addView(help);
        TextView h = new TextView(this); h.setText(hindiUi ? "गतिविधि" : "ACTIVITY"); h.setTextColor(cyan); h.setPadding(0,22,0,8); page.addView(h);
        log = new LinearLayout(this); log.setOrientation(1); page.addView(log);
        TextView note = new TextView(this);
        note.setText(hindiUi ? "ऑफलाइन: बेसिक कमांड फोन पर काम करते हैं। ऑफलाइन आवाज़ पहचानने के लिए भाषा डाउनलोड होनी चाहिए। YouTube और ऑनलाइन गेम्स के लिए इंटरनेट चाहिए।" : "Offline: basic commands work locally. Offline speech depends on downloaded language support on your phone. YouTube and online games need internet.");
        note.setTextColor(Color.GRAY); note.setTextSize(11); note.setPadding(0,20,0,12); page.addView(note);
        scroll.addView(page); root.addView(scroll); setContentView(root);
    }

    private int dp(int value) { return (int)(value * getResources().getDisplayMetrics().density + 0.5f); }
    private float dpf(float value) { return value * getResources().getDisplayMetrics().density; }

    private class JarvisOrb extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        JarvisOrb(Activity a) { super(a); setLayerType(View.LAYER_TYPE_SOFTWARE, null); }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float cx=getWidth()/2f, cy=getHeight()/2f, scale=Math.min(getWidth(),getHeight())*0.39f;
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dpf(1.2f)); p.setColor(Color.rgb(25,95,130));
            canvas.drawCircle(cx,cy,scale, p);
            p.setStrokeWidth(dp(2)); p.setColor(cyan); canvas.drawCircle(cx,cy,scale*0.78f,p);
            p.setStrokeWidth(dp(1)); p.setColor(Color.rgb(25,105,145)); canvas.drawCircle(cx,cy,scale*0.62f,p);
            p.setColor(Color.rgb(35,145,180)); canvas.drawCircle(cx,cy,scale*0.43f,p);
            p.setStyle(Paint.Style.FILL);
            p.setColor(Color.rgb(8,35,58)); canvas.drawCircle(cx,cy,scale*0.36f,p);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(2)); p.setColor(cyan);
            RectF arc=new RectF(cx-scale*0.92f,cy-scale*0.92f,cx+scale*0.92f,cy+scale*0.92f);
            canvas.drawArc(arc,205,95,false,p); canvas.drawArc(arc,25,95,false,p);
            p.setStyle(Paint.Style.FILL); p.setColor(Color.WHITE); p.setTextAlign(Paint.Align.CENTER);
            p.setTextSize(dp(27)); canvas.drawText("ROBO",cx,cy+dp(5),p);
            p.setColor(cyan); p.setTextSize(dp(8)); canvas.drawText("AI CORE • ONLINE",cx,cy+dp(23),p);
            p.setColor(Color.rgb(90,190,220));
            for(int n=0;n<12;n++){
                double a=Math.PI*2*n/12.0;
                float x=cx+(float)Math.cos(a)*scale*1.08f, y=cy+(float)Math.sin(a)*scale*1.08f;
                canvas.drawCircle(x,y,dpf(n%3==0?2.5f:1.3f),p);
            }
            p.setColor(Color.rgb(70,135,165)); p.setTextSize(dp(8));
            canvas.drawText("VOICE • INTELLIGENCE • CONTROL",cx,cy+scale+dp(20),p);
        }
    }

    private Button button(String label) {
        Button b = new Button(this); b.setText(label); b.setTextColor(Color.WHITE);
        b.setTextSize(14); b.setAllCaps(false);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(20,48,72)));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,-2);
        p.setMargins(0,6,0,6); b.setLayoutParams(p); return b;
    }

    private void listen() {
        manualListening = true; wakeMode = false; waitingForCommand = false; startRecognition();
    }

    private void startWakeListening() {
        if (!activityVisible || isFinishing() || manualListening) return;
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) return;
        wakeMode = true; waitingForCommand = false; startRecognition();
    }

    private void startRecognition() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},41); return;
        }
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            if(status!=null) status.setText("Speech recognition unavailable"); return;
        }
        if(recognizer!=null){recognizer.destroy();recognizer=null;}
        recognizer=SpeechRecognizer.createSpeechRecognizer(this);
        recognizer.setRecognitionListener(new android.speech.RecognitionListener() {
            public void onReadyForSpeech(Bundle p) { if(status!=null) status.setText(wakeMode ? (waitingForCommand ? "● JARVIS ACTIVATED — SPEAK NOW" : "● SAY “HEY JARVIS”") : "● LISTENING..."); }
            public void onBeginningOfSpeech() {}
            public void onRmsChanged(float r) {}
            public void onBufferReceived(byte[] b) {}
            public void onEndOfSpeech() { if(status!=null) status.setText("● PROCESSING..."); }
            public void onError(int e) {
                if(!activityVisible) return;
                if(wakeMode) scheduleWakeRestart();
                else { manualListening=false; if(status!=null) status.setText("● READY"); addLine("SYSTEM","Could not understand. Try again."); }
            }
            public void onResults(Bundle b) {
                ArrayList<String> a=b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if(a!=null&&!a.isEmpty()) {
                    if(wakeMode) processWakeResult(a.get(0));
                    else { manualListening=false; if(status!=null) status.setText("● READY"); handle(a.get(0)); }
                } else if(wakeMode) scheduleWakeRestart();
            }
            public void onPartialResults(Bundle b) {}
            public void onEvent(int t, Bundle p) {}
        });
        Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE,"en-IN");
        i.putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE,false);
        i.putExtra("android.speech.extra.ENABLE_LANGUAGE_DETECTION",true);
        i.putExtra("android.speech.extra.LANGUAGE_DETECTION_ALLOWED_LANGUAGES",new String[]{"en-IN","hi-IN"});
        i.putExtra(RecognizerIntent.EXTRA_PROMPT,"Say Hey Jarvis");
        try { recognizer.startListening(i); } catch(Exception e) { if(wakeMode) scheduleWakeRestart(); else manualListening=false; }
    }

    private void processWakeResult(String heard) {
        String q=heard.toLowerCase(Locale.ROOT).trim();
        String cleaned=q.replace("hey jarvis","").replace("hey jervis","").replace("हे जार्विस","").replace("ए जार्विस","").replace("जार्विस","").trim();
        boolean wake=q.contains("hey jarvis")||q.contains("hey jervis")||q.contains("हे जार्विस")||q.contains("ए जार्विस")||q.equals("जार्विस");
        if(waitingForCommand) {
            waitingForCommand=false; handle(heard); scheduleWakeRestart();
        } else if(wake) {
            addLine("YOU",heard);
            if(!cleaned.isEmpty()) { handle(cleaned); scheduleWakeRestart(); }
            else {
                waitingForCommand=true;
                if(status!=null) status.setText("● JARVIS ACTIVATED — SPEAK NOW");
                if(ttsReady) tts.speak("Yes, how can I help?",TextToSpeech.QUEUE_FLUSH,null,"wake_reply");
                scheduleWakeRestart();
            }
        } else scheduleWakeRestart();
    }

    private void scheduleWakeRestart() {
        wakeHandler.removeCallbacksAndMessages(null);
        if(activityVisible && wakeMode) wakeHandler.postDelayed(() -> startRecognition(),500);
    }

    @Override protected void onResume() {
        super.onResume(); activityVisible=true;
        if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED) {
            manualListening=false; wakeHandler.postDelayed(() -> startWakeListening(),600);
        }
    }

    @Override protected void onPause() {
        activityVisible=false; wakeHandler.removeCallbacksAndMessages(null);
        if(recognizer!=null){recognizer.cancel();recognizer.destroy();recognizer=null;}
        super.onPause();
    }

    @Override public void onRequestPermissionsResult(int requestCode,String[] permissions,int[] grantResults) {
        super.onRequestPermissionsResult(requestCode,permissions,grantResults);
        if(requestCode==41 && grantResults.length>0 && grantResults[0]==PackageManager.PERMISSION_GRANTED) {
            manualListening=false; wakeHandler.postDelayed(() -> startWakeListening(),500);
        }
    }

    private void handle(String raw) {
        String q=raw.toLowerCase(Locale.ROOT).trim();
        transcript.setText("“"+raw+"”"); addLine("YOU",raw);
        if(q.contains("youtube")||q.contains("यूट्यूब")){openYouTube();return;}
        if(q.contains("game")||q.contains("games")||q.contains("play")||q.contains("खेल")||q.contains("गेम")||q.contains("ऐप")||q.contains("app kholo")||q.contains("apps kholo")){showApps();return;}
        if(q.contains("time")||q.contains("samay")||q.contains("समय")||q.contains("वक्त")){
            reply("The current time is "+new java.text.SimpleDateFormat("hh:mm a",Locale.getDefault()).format(new Date()));return;
        }
        if(q.contains("date")||q.contains("tarikh")||q.contains("तारीख")||q.contains("दिनांक")){
            reply("Today is "+new java.text.SimpleDateFormat("dd MMMM yyyy",Locale.US).format(new Date()));return;
        }
        if(q.contains("wifi")||q.contains("wi-fi")||q.contains("वाईफाई")){openSettings("android.settings.WIFI_SETTINGS");return;}
        if(q.contains("bluetooth")||q.contains("ब्लूटूथ")){openSettings("android.settings.BLUETOOTH_SETTINGS");return;}
        if(q.contains("settings")||q.contains("setting")||q.contains("सेटिंग")){openSettings("android.settings.SETTINGS");return;}
        reply("I heard: "+raw+". I am opening a web search.");
        try { Intent s=new Intent(Intent.ACTION_WEB_SEARCH); s.putExtra("query",raw); startActivity(s); } catch(Exception e){}
    }

    private void openYouTube() {
        Intent x=getPackageManager().getLaunchIntentForPackage("com.google.android.youtube");
        try { if(x!=null)startActivity(x); else startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://www.youtube.com"))); }
        catch(Exception e){reply("Could not open YouTube.");}
    }

    private void showApps() {
        Intent intent=new Intent(Intent.ACTION_MAIN,null); intent.addCategory(Intent.CATEGORY_LAUNCHER);
        ArrayList<android.content.pm.ResolveInfo> apps=new ArrayList<>(getPackageManager().queryIntentActivities(intent,0));
        Collections.sort(apps,(a,b)->String.CASE_INSENSITIVE_ORDER.compare(a.loadLabel(getPackageManager()).toString(),b.loadLabel(getPackageManager()).toString()));
        LinearLayout list=new LinearLayout(this); list.setOrientation(1); list.setPadding(20,12,20,12);
        TextView title=new TextView(this); title.setText("Your Apps & Games"); title.setTextSize(20); title.setTextColor(cyan); list.addView(title);
        for(android.content.pm.ResolveInfo r:apps){
            String label=r.loadLabel(getPackageManager()).toString(), pkg=r.activityInfo.packageName;
            TextView item=new TextView(this); item.setText("▶  "+label); item.setTextColor(Color.WHITE); item.setTextSize(16); item.setPadding(8,12,8,12);
            item.setOnClickListener(v->{Intent launch=getPackageManager().getLaunchIntentForPackage(pkg);if(launch!=null)startActivity(launch);});
            list.addView(item);
        }
        ScrollView sv=new ScrollView(this);sv.addView(list);
        new android.app.AlertDialog.Builder(this).setView(sv).setNegativeButton("Close",null).show();
    }

    private void showHelp() {
        new android.app.AlertDialog.Builder(this).setTitle(hindiUi ? "ROBO AI कमांड" : "ROBO AI Commands")
            .setMessage(hindiUi ? "• YouTube खोलें\n• मेरे गेम दिखाएँ\n• समय बताओ\n• आज की तारीख बताओ\n• Wi-Fi सेटिंग खोलें\n• Bluetooth खोलें\n• Settings खोलें" : "• Open YouTube\n• Show my games\n• Tell me the time\n• Tell me today’s date\n• Open Wi-Fi settings\n• Open Bluetooth\n• Open Settings")
            .setPositiveButton(hindiUi ? "ठीक है" : "OK",null).show();
    }
    private void openSettings(String a){try{startActivity(new Intent(a));}catch(Exception e){reply("Could not open Settings.");}}
    private void reply(String s){
        if(hindiUi) {
            if(s.startsWith("The current time is ")) s = "अभी समय है " + s.substring("The current time is ".length());
            else if(s.startsWith("Today is ")) s = "आज तारीख है " + s.substring("Today is ".length());
            else if(s.equals("Could not open YouTube.")) s = "YouTube नहीं खुल पाया।";
            else if(s.equals("Speech recognition is not available.")) s = "वॉइस रिकग्निशन उपलब्ध नहीं है।";
            else if(s.startsWith("I heard: ")) s = "मैंने सुना: " + s.substring(9) + "। वेब पर खोज रहा हूँ।";
        }
        addLine("ROBO",s);if(ttsReady)tts.speak(s,TextToSpeech.QUEUE_FLUSH,null,"robo_reply");
    }
    private void addLine(String who,String s){
        TextView v=new TextView(this);v.setText(who+"  •  "+s);
        v.setTextColor(who.equals("ROBO")?cyan:Color.WHITE);v.setTextSize(13);v.setPadding(0,5,0,5);
        if(log!=null)log.addView(v,0);
    }
    @Override protected void onDestroy(){wakeHandler.removeCallbacksAndMessages(null);if(recognizer!=null)recognizer.destroy();if(tts!=null)tts.shutdown();super.onDestroy();}
}
