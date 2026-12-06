package com.frontier.guardian;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;

public class BlockedActivity extends Activity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(11,13,12)); getWindow().setNavigationBarColor(Color.rgb(11,13,12));
        LinearLayout root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setGravity(Gravity.CENTER); root.setPadding(28,30,28,30); root.setBackgroundColor(Color.rgb(11,13,12));
        TextView tag=new TextView(this); tag.setText("FRONTIER // GUARDIAN ALERT"); tag.setTextColor(Color.rgb(194,160,99)); tag.setTextSize(11); root.addView(tag);
        TextView title=new TextView(this); title.setText("MISSION FIRST."); title.setTextColor(Color.rgb(235,230,215)); title.setTextSize(42); title.setTypeface(Typeface.create("sans-serif-condensed",Typeface.BOLD)); title.setPadding(0,18,0,10); root.addView(title);
        TextView desc=new TextView(this); desc.setText("This application is on your focus block list. Return to the task you chose. You can end the focus session from Frontier Guardian."); desc.setTextColor(Color.rgb(159,169,157)); desc.setTextSize(14); desc.setGravity(Gravity.CENTER); root.addView(desc);
        Button back=new Button(this); back.setText("RETURN TO HOME"); back.setTextColor(Color.rgb(242,230,205)); GradientDrawable bg=new GradientDrawable(); bg.setColor(Color.rgb(78,63,40)); bg.setCornerRadius(14); bg.setStroke(1,Color.rgb(180,143,82)); back.setBackground(bg); back.setOnClickListener(v->finish()); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,56);p.setMargins(0,30,0,0);root.addView(back,p);
        setContentView(root);
    }
}
