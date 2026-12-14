package com.snap888.control;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.widget.FrameLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class FpsHud extends TextView {
    private final ControlSettings settings;
    private float downX, downY, startX, startY;
    FpsHud(Context c, ControlSettings s) {
        super(c); settings=s; setTextColor(Color.WHITE); setTextSize(12);
        setPadding(12,8,12,8); setGravity(Gravity.START);
        GradientDrawable bg=new GradientDrawable(); bg.setColor(0x99000000); bg.setCornerRadius(9);
        setBackground(bg); setElevation(12);
        setOnTouchListener((v,e)->{
            if(e.getAction()==MotionEvent.ACTION_DOWN){ downX=e.getRawX(); downY=e.getRawY(); startX=getX(); startY=getY(); return true; }
            if(e.getAction()==MotionEvent.ACTION_MOVE){
                float nx=Math.max(0,Math.min(((FrameLayout)getParent()).getWidth()-getWidth(),startX+e.getRawX()-downX));
                float ny=Math.max(0,Math.min(((FrameLayout)getParent()).getHeight()-getHeight(),startY+e.getRawY()-downY));
                setX(nx); setY(ny); return true;
            }
            if(e.getAction()==MotionEvent.ACTION_UP && getParent() instanceof FrameLayout){
                FrameLayout p=(FrameLayout)getParent();
                settings.setHudPosition(p.getWidth()==0?0:getX()/p.getWidth(),p.getHeight()==0?0:getY()/p.getHeight()); return true;
            } return true;
        });
    }
    void restorePosition(FrameLayout root){
        root.post(()->{ setX(settings.hudX()*Math.max(0,root.getWidth()-getWidth())); setY(settings.hudY()*Math.max(0,root.getHeight()-getHeight())); });
    }
    void update(ControlHost.PerformanceSnapshot s){
        if(!settings.hudEnabled() || s==null){ setVisibility(GONE); return; }
        List<String> lines=new ArrayList<>();
        add(lines,"fps",s.fps==null?null:String.format(Locale.US,"FPS: %.1f",s.fps));
        add(lines,"driver",s.driver==null?null:"Driver: "+s.driver);
        add(lines,"renderer",s.renderer==null?null:"Renderer: "+s.renderer);
        add(lines,"cpu_load",s.cpuLoad==null?null:"CPU: "+s.cpuLoad);
        add(lines,"gpu_load",s.gpuLoad==null?null:"GPU: "+s.gpuLoad);
        add(lines,"cpu_temp",s.cpuTemperature==null?null:"CPU temp: "+s.cpuTemperature);
        add(lines,"gpu_temp",s.gpuTemperature==null?null:"GPU temp: "+s.gpuTemperature);
        add(lines,"battery_temp",s.batteryTemperature==null?null:"Battery temp: "+s.batteryTemperature);
        add(lines,"battery",s.batteryLevel==null?null:"Battery: "+s.batteryLevel);
        add(lines,"current",s.batteryCurrent==null?null:"Current: "+s.batteryCurrent);
        setText(android.text.TextUtils.join("\n",lines)); setVisibility(lines.isEmpty()?GONE:VISIBLE);
    }
    private void add(List<String> out,String key,String value){ if(value!=null && settings.metric(key,key.equals("fps"))) out.add(value); }
}
