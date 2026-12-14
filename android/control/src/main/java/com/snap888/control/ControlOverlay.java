package com.snap888.control;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

/** Attach this view above the game's renderer inside its root FrameLayout. */
public final class ControlOverlay extends FrameLayout {
    private final Activity activity; private final ControlHost host; private final ControlSettings settings;
    private final FpsHud hud; private final TouchControlsView controls;
    private final TextView gamepadButton,settingsButton,keyboardButton;
    private boolean gameRunning=true;
    private final android.os.Handler hudHandler=new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable hudTicker=new Runnable(){ @Override public void run(){ if(gameRunning){ updatePerformance(); hudHandler.postDelayed(this,500); } } };
    public ControlOverlay(Activity activity,ControlHost host){
        super(activity); this.activity=activity;this.host=host;settings=new ControlSettings(activity);
        setClipChildren(false); setClipToPadding(false);
        controls=new TouchControlsView(activity,host,settings); addView(controls,new LayoutParams(-1,-1));
        hud=new FpsHud(activity,settings); LayoutParams hp=new LayoutParams(-2,-2,Gravity.TOP|Gravity.LEFT);
        addView(hud,hp); hud.restorePosition(this);
        LinearLayout actions=new LinearLayout(activity); actions.setOrientation(LinearLayout.VERTICAL);
        actions.setGravity(Gravity.CENTER); LayoutParams ap=new LayoutParams(dp(48),-2,Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        ap.rightMargin=dp(8); addView(actions,ap);
        gamepadButton=action("🎮",()->toggleControls(),actions);
        settingsButton=action("⚙️",this::showSettings,actions);
        keyboardButton=action("⌨️",this::toggleKeyboard,actions);
        refresh();
        hudHandler.post(hudTicker);
    }
    @Override protected void onDetachedFromWindow(){ hudHandler.removeCallbacks(hudTicker); super.onDetachedFromWindow(); }
    @Override protected void onAttachedToWindow(){ super.onAttachedToWindow(); hudHandler.removeCallbacks(hudTicker); hudHandler.post(hudTicker); }
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    private TextView action(String label,Runnable click,LinearLayout parent){
        TextView v=new TextView(activity);v.setText(label);v.setTextSize(22);v.setGravity(Gravity.CENTER);
        v.setFocusable(true);v.setBackground(round(0xCC20242B));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(46),dp(46));p.bottomMargin=dp(8);
        parent.addView(v,p);v.setOnClickListener(w->click.run());return v;
    }
    private GradientDrawable round(int color){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(14));d.setStroke(dp(1),0x66FFFFFF);return d;}
    public void setGameRunning(boolean running){gameRunning=running;hudHandler.removeCallbacks(hudTicker);refresh();if(running&&isAttachedToWindow())hudHandler.post(hudTicker);}
    public void updatePerformance(){hud.update(host.getPerformanceSnapshot());}
    public void setHudVisible(boolean visible){settings.setHudEnabled(visible);refresh();}
    public void setControlsVisible(boolean visible){settings.setControlsVisible(visible);refresh();}
    public void setEditorMode(boolean editing){controls.setEditing(editing);refresh();}
    private void refresh(){gamepadButton.setAlpha(settings.controlsVisible()?1f:.65f);hud.setVisibility(gameRunning&&settings.hudEnabled()?VISIBLE:GONE);controls.setVisibility(gameRunning?VISIBLE:GONE);if(!gameRunning){settingsButton.setVisibility(GONE);keyboardButton.setVisibility(GONE);gamepadButton.setVisibility(GONE);}}
    private void toggleControls(){settings.setControlsVisible(!settings.controlsVisible());controls.invalidate();gamepadButton.setAlpha(settings.controlsVisible()?1f:.65f);}
    private void toggleKeyboard(){
        View anchor=host.getKeyboardAnchor();if(anchor==null)anchor=activity.getWindow().getDecorView();
        InputMethodManager imm=(InputMethodManager)activity.getSystemService(Context.INPUT_METHOD_SERVICE);
        if(imm!=null){anchor.requestFocus();imm.toggleSoftInput(InputMethodManager.SHOW_FORCED,0);}
    }
    private void showSettings(){
        String[] items={activity.getString(R.string.control_touch_editor),activity.getString(R.string.control_hud_settings),
                activity.getString(R.string.control_analog_settings),activity.getString(R.string.control_exit)};
        new AlertDialog.Builder(activity).setTitle(R.string.control_settings).setItems(items,(d,w)->{
            if(w==0)showTouchEditor();else if(w==1)showHudSettings();else if(w==2)showAnalogSettings();else confirmExit();
        }).show();
    }
    private void showHudSettings(){
        String[] keys={"fps","driver","renderer","cpu_load","gpu_load","cpu_temp","gpu_temp","battery_temp","battery","current"};
        String[] labels={activity.getString(R.string.metric_fps),activity.getString(R.string.metric_driver),activity.getString(R.string.metric_renderer),
                activity.getString(R.string.metric_cpu_load),activity.getString(R.string.metric_gpu_load),activity.getString(R.string.metric_cpu_temp),
                activity.getString(R.string.metric_gpu_temp),activity.getString(R.string.metric_battery_temp),activity.getString(R.string.metric_battery),activity.getString(R.string.metric_current)};
        boolean[] checked=new boolean[keys.length];for(int i=0;i<keys.length;i++)checked[i]=settings.metric(keys[i],i==0);
        new AlertDialog.Builder(activity).setTitle(R.string.control_hud_settings).setMultiChoiceItems(labels,checked,(dlg,which,on)->settings.setMetric(keys[which],on))
                .setPositiveButton(android.R.string.ok,(d,w)->updatePerformance()).setNeutralButton(R.string.control_hud_toggle,(d,w)->{settings.setHudEnabled(!settings.hudEnabled());refresh();}).show();
    }
    private void showAnalogSettings(){
        LinearLayout box=new LinearLayout(activity);box.setPadding(dp(20),dp(8),dp(20),0);box.setOrientation(LinearLayout.VERTICAL);
        addSlider(box,R.string.control_left_sensitivity,"left_sensitivity",25,300,Math.round(settings.sensitivity("left")*100),v->settings.setSensitivity("left",v/100f));
        addSlider(box,R.string.control_left_deadzone,"left_deadzone",0,35,Math.round(settings.deadzone("left")*100),v->settings.setDeadzone("left",v/100f));
        addSlider(box,R.string.control_camera_sensitivity,"right_sensitivity",25,300,Math.round(settings.sensitivity("right")*100),v->settings.setSensitivity("right",v/100f));
        addSlider(box,R.string.control_camera_deadzone,"right_deadzone",0,35,Math.round(settings.deadzone("right")*100),v->settings.setDeadzone("right",v/100f));
        addSlider(box,R.string.control_opacity,"opacity",8,100,Math.round(settings.controlOpacity()*100),v->settings.setControlOpacity(v/100f));
        addSlider(box,R.string.control_scale,"scale",50,180,Math.round(settings.controlScale()*100),v->settings.setControlScale(v/100f));
        new AlertDialog.Builder(activity).setTitle(R.string.control_analog_settings).setView(box).setPositiveButton(android.R.string.ok,(d,w)->controls.invalidate()).show();
    }
    private interface SliderValueListener { void onValue(int value); }
    private void addSlider(LinearLayout box,int title,String tag,int min,int max,int value,SliderValueListener save){
        TextView label=new TextView(activity);label.setText(title);box.addView(label);SeekBar seek=new SeekBar(activity);seek.setMax(max-min);seek.setProgress(Math.max(0,Math.min(max-min,value-min)));box.addView(seek);seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar b,int p,boolean u){if(u)save.onValue(p+min);}
            public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}
        });
    }
    private void showTouchEditor(){
        controls.setEditing(true);
        new AlertDialog.Builder(activity).setTitle(R.string.control_touch_editor)
                .setMessage(R.string.control_editor_note)
                .setPositiveButton(R.string.control_editor_done,(d,w)->controls.setEditing(false))
                .setNegativeButton(R.string.control_editor_toggle,(d,w)->{settings.setControlsVisible(!settings.controlsVisible());controls.invalidate();showTouchEditor();}).show();
    }
    private void confirmExit(){new AlertDialog.Builder(activity).setTitle(R.string.control_exit)
        .setMessage(R.string.control_exit_confirm).setNegativeButton(android.R.string.cancel,null)
        .setPositiveButton(R.string.control_exit,(d,w)->{try{host.pauseGame();}finally{host.exitGame();}}).show();}
}
