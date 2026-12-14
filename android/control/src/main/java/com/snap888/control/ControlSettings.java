package com.snap888.control;

import android.content.Context;
import android.content.SharedPreferences;

public final class ControlSettings {
    private final SharedPreferences p;
    public ControlSettings(Context c) { p=c.getSharedPreferences("control_overlay", Context.MODE_PRIVATE); }
    public boolean hudEnabled(){ return p.getBoolean("hud_enabled", true); }
    public void setHudEnabled(boolean v){ p.edit().putBoolean("hud_enabled",v).apply(); }
    public boolean metric(String key, boolean fallback){ return p.getBoolean("metric_"+key,fallback); }
    public void setMetric(String key, boolean v){ p.edit().putBoolean("metric_"+key,v).apply(); }
    public boolean controlsVisible(){ return p.getBoolean("controls_visible",true); }
    public void setControlsVisible(boolean v){ p.edit().putBoolean("controls_visible",v).apply(); }
    public float sensitivity(String stick){ return p.getFloat("sensitivity_"+stick,1f); }
    public void setSensitivity(String stick,float v){ p.edit().putFloat("sensitivity_"+stick,Math.max(.25f,Math.min(3f,v))).apply(); }
    public float deadzone(String stick){ return p.getFloat("deadzone_"+stick,.12f); }
    public void setDeadzone(String stick,float v){ p.edit().putFloat("deadzone_"+stick,Math.max(0f,Math.min(.35f,v))).apply(); }
    public float hudX(){ return p.getFloat("hud_x",.02f); }
    public float hudY(){ return p.getFloat("hud_y",.08f); }
    public void setHudPosition(float x,float y){ p.edit().putFloat("hud_x",x).putFloat("hud_y",y).apply(); }
    public boolean toggleMode(String action){ return p.getBoolean("toggle_"+action,false); }
    public void setToggleMode(String action,boolean v){ p.edit().putBoolean("toggle_"+action,v).apply(); }
    public float controlOpacity(){ return p.getFloat("control_opacity",.72f); }
    public void setControlOpacity(float v){ p.edit().putFloat("control_opacity",Math.max(.08f,Math.min(1f,v))).apply(); }
    public float controlScale(){ return p.getFloat("control_scale",1f); }
    public void setControlScale(float v){ p.edit().putFloat("control_scale",Math.max(.5f,Math.min(1.8f,v))).apply(); }
}
