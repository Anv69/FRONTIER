package com.frontier.guardian;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.text.Editable;
import android.text.TextWatcher;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MainActivity extends Activity {
    private static final String PREFS = "frontier_guardian";
    private static final String KEY_BLOCKED = "blocked_packages";
    private final ArrayList<AppEntry> allApps = new ArrayList<>();
    private final ArrayList<AppEntry> visibleApps = new ArrayList<>();
    private final Set<String> blocked = new HashSet<>();
    private AppAdapter adapter;
    private TextView status;
    private EditText search;
    private Button modeButton;
    private TextView modeInfo;

    static class AppEntry {
        String label, pkg;
        AppEntry(String label, String pkg) { this.label = label; this.pkg = pkg; }
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(11,13,12));
        getWindow().setNavigationBarColor(Color.rgb(11,13,12));
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        blocked.addAll(prefs.getStringSet(KEY_BLOCKED, new HashSet<>()));
        buildUi(); loadApps();
    }

    private GradientDrawable bg(int color, int stroke) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(16); d.setStroke(1, stroke); return d;
    }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD));
        return t;
    }
    private Button button(String value) {
        Button b = new Button(this); b.setText(value); b.setTextColor(Color.rgb(239,229,207)); b.setTextSize(11);
        b.setAllCaps(false); b.setBackground(bg(Color.rgb(49,55,43), Color.rgb(135,116,76))); return b;
    }
    private void buildUi() {
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(18, 22, 18, 12); root.setBackgroundColor(Color.rgb(11,13,12));
        TextView kicker = text("FRONTIER // NIGHT OPS // ANDROID", 11, Color.rgb(196,163,106), true);
        root.addView(kicker);
        TextView title = text("APP GUARDIAN", 34, Color.rgb(232,229,219), true); title.setPadding(0,7,0,2); root.addView(title);
        TextView description = text("Select the apps that pull you away from your mission. The Guardian sends a selected app back to Home while a focus session is armed.", 13, Color.rgb(158,168,155), false);
        root.addView(description);
        status = text("GUARDIAN: DISARMED", 12, Color.rgb(202,174,119), true); status.setPadding(0,14,0,10); root.addView(status);
        LinearLayout actions = new LinearLayout(this); actions.setOrientation(LinearLayout.HORIZONTAL);
        Button access = button("ENABLE ACCESSIBILITY"); access.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        Button refresh = button("REFRESH APPS"); refresh.setOnClickListener(v -> loadApps());
        actions.addView(access, new LinearLayout.LayoutParams(0, -2, 1)); LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(0,-2,1); rp.setMargins(8,0,0,0); actions.addView(refresh,rp); root.addView(actions);
        modeButton = button("MODE: BLOCK SELECTED"); modeButton.setOnClickListener(v -> {
            SharedPreferences p = getSharedPreferences(PREFS,MODE_PRIVATE); boolean allow = p.getBoolean("allow_mode",false);
            p.edit().putBoolean("allow_mode",!allow).apply(); updateStatus();
        });
        LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(-1,50); mp.setMargins(0,9,0,0); root.addView(modeButton,mp);
        modeInfo = text("Checked apps will be sent to Home while Guardian is armed.", 11, Color.rgb(148,158,145), false);
        modeInfo.setPadding(0,6,0,0); root.addView(modeInfo);
        search = new EditText(this); search.setSingleLine(true); search.setTextColor(Color.WHITE); search.setHintTextColor(Color.GRAY); search.setHint("Search installed apps…");
        search.setTextSize(13); search.setPadding(14,5,14,5); search.setBackground(bg(Color.rgb(20,25,21), Color.rgb(60,70,58)));
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, 48); sp.setMargins(0,14,0,9); root.addView(search,sp);
        search.addTextChangedListener(new TextWatcher(){ public void beforeTextChanged(CharSequence s,int st,int c,int a){} public void onTextChanged(CharSequence s,int st,int before,int count){filter(s.toString());} public void afterTextChanged(Editable e){} });
        ListView list = new ListView(this); list.setDivider(null); list.setCacheColorHint(Color.TRANSPARENT); list.setBackgroundColor(Color.TRANSPARENT);
        adapter = new AppAdapter(); list.setAdapter(adapter); root.addView(list, new LinearLayout.LayoutParams(-1,0,1));
        TextView foot = text("SESSION CONTROL: use the FOREGROUND ON/OFF switch below. Keep system settings and emergency controls available.", 10, Color.rgb(127,139,126), false); foot.setPadding(0,10,0,8); root.addView(foot);
        Button toggle = button("TOGGLE FOCUS GUARDIAN"); toggle.setOnClickListener(v -> {
            boolean active = getSharedPreferences(PREFS,MODE_PRIVATE).getBoolean("active",false);
            getSharedPreferences(PREFS,MODE_PRIVATE).edit().putBoolean("active",!active).apply(); updateStatus();
        }); root.addView(toggle);
        setContentView(root); updateStatus();
    }

    private void loadApps() {
        allApps.clear(); PackageManager pm = getPackageManager();
        try {
            List<ApplicationInfo> apps = pm.getInstalledApplications(PackageManager.GET_META_DATA);
            for (ApplicationInfo info : apps) {
                if (info.packageName.equals(getPackageName())) continue;
                String label = pm.getApplicationLabel(info).toString();
                allApps.add(new AppEntry(label, info.packageName));
            }
        } catch (Exception e) { status.setText("APP SCAN ERROR: " + e.getMessage()); }
        Collections.sort(allApps, Comparator.comparing(a -> a.label.toLowerCase()));
        filter(search == null ? "" : search.getText().toString());
    }
    private void filter(String q) {
        visibleApps.clear(); String needle=q.toLowerCase();
        for(AppEntry a:allApps) if(a.label.toLowerCase().contains(needle)||a.pkg.toLowerCase().contains(needle)) visibleApps.add(a);
        if(adapter!=null) adapter.notifyDataSetChanged();
    }
    private void save() { getSharedPreferences(PREFS,MODE_PRIVATE).edit().putStringSet(KEY_BLOCKED,new HashSet<>(blocked)).apply(); }
    private void updateStatus() {
        if(status==null)return;
        SharedPreferences p = getSharedPreferences(PREFS,MODE_PRIVATE);
        boolean active=p.getBoolean("active",false); boolean allow=p.getBoolean("allow_mode",false);
        if (modeButton != null) modeButton.setText(allow ? "MODE: ALLOW ONLY — SELECTED APPS PASS" : "MODE: BLOCK SELECTED — SELECTED APPS STOP");
        if (modeInfo != null) modeInfo.setText(allow ? "Checked apps are allowed. Other non-system apps are sent to Home. Add your study tools before arming." : "Checked apps will be sent to Home while Guardian is armed.");
        status.setText(active?"GUARDIAN: ARMED // "+blocked.size()+" APP(S) IN CURRENT RULE SET":"GUARDIAN: DISARMED // "+blocked.size()+" APP(S) SELECTED");
    }

    private class AppAdapter extends BaseAdapter {
        @Override public int getCount(){return visibleApps.size();}
        @Override public Object getItem(int p){return visibleApps.get(p);}
        @Override public long getItemId(int p){return p;}
        @Override public View getView(int position, View convert, android.view.ViewGroup parent) {
            final AppEntry app=visibleApps.get(position);
            LinearLayout row=new LinearLayout(MainActivity.this); row.setOrientation(LinearLayout.HORIZONTAL); row.setGravity(Gravity.CENTER_VERTICAL); row.setPadding(12,8,12,8); row.setBackground(bg(Color.rgb(20,25,21),Color.rgb(48,58,48)));
            LinearLayout.LayoutParams rowp=new LinearLayout.LayoutParams(-1,64); rowp.setMargins(0,0,0,6); row.setLayoutParams(rowp);
            LinearLayout info=new LinearLayout(MainActivity.this); info.setOrientation(LinearLayout.VERTICAL);
            TextView name=text(app.label,15,Color.rgb(231,229,220),true); TextView pkg=text(app.pkg,9,Color.rgb(130,142,130),false); info.addView(name); info.addView(pkg);
            row.addView(info,new LinearLayout.LayoutParams(0,-2,1));
            CheckBox check=new CheckBox(MainActivity.this); check.setButtonTintList(android.content.res.ColorStateList.valueOf(Color.rgb(195,160,99))); check.setChecked(blocked.contains(app.pkg));
            check.setOnCheckedChangeListener((button,isChecked)->{if(isChecked)blocked.add(app.pkg);else blocked.remove(app.pkg);save();updateStatus();}); row.addView(check);
            return row;
        }
    }
}
