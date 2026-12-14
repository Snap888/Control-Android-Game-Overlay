package com.snap888.control;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import java.util.HashMap;
import java.util.Map;

/** Minimal generic touch gamepad. Coordinates are normalized; host translates actions to native input. */
final class TouchControlsView extends View {
    private final ControlHost host; private final ControlSettings settings;
    private final Paint paint=new Paint(3); private final Map<Integer,String> active=new HashMap<>();
    private boolean editing;
    TouchControlsView(Context c,ControlHost h,ControlSettings s){ super(c); host=h; settings=s; setLayerType(View.LAYER_TYPE_HARDWARE,null); }
    void setEditing(boolean v){ editing=v; invalidate(); }
    @Override protected void onDraw(Canvas c){
        super.onDraw(c); if(!settings.controlsVisible()&&!editing)return;
        paint.setColor(0x55FFFFFF); paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(3);
        float w=getWidth(),h=getHeight(),r=34*settings.controlScale();
        drawButton(c,w*.82f,h*.70f,r,"A"); drawButton(c,w*.90f,h*.58f,r,"B");
        drawButton(c,w*.74f,h*.58f,r,"X"); drawButton(c,w*.82f,h*.46f,r,"Y");
        drawButton(c,w*.12f,h*.72f,r*1.35f,"L3"); drawButton(c,w*.12f,h*.22f,r,"LB");
        drawButton(c,w*.88f,h*.22f,r,"RB"); drawButton(c,w*.50f,h*.90f,r*.7f,"START");
    }
    private void drawButton(Canvas c,float x,float y,float r,String label){
        paint.setAlpha(Math.round(255*settings.controlOpacity())); c.drawCircle(x,y,r,paint);
        paint.setStyle(Paint.Style.FILL); paint.setTextSize(22); paint.setTextAlign(Paint.Align.CENTER);
        c.drawText(label,x,y+8,paint); paint.setStyle(Paint.Style.STROKE);
    }
    @Override public boolean onTouchEvent(MotionEvent e){
        if(editing)return true;
        if(!settings.controlsVisible())return false;
        int id=e.getPointerId(e.getActionIndex()); float x=e.getX(e.getActionIndex()),y=e.getY(e.getActionIndex());
        if(e.getActionMasked()==MotionEvent.ACTION_DOWN||e.getActionMasked()==MotionEvent.ACTION_POINTER_DOWN){
            String a=hit(x,y); if(a!=null){active.put(id,a);host.sendButton(a,true);return true;}
        } else if(e.getActionMasked()==MotionEvent.ACTION_UP||e.getActionMasked()==MotionEvent.ACTION_POINTER_UP||e.getActionMasked()==MotionEvent.ACTION_CANCEL){
            String a=active.remove(id); if(a!=null){host.sendButton(a,false);return true;}
        }
        return !active.isEmpty();
    }
    private String hit(float x,float y){
        float w=getWidth(),h=getHeight();
        if(x>w*.68f&&y>h*.38f&&y<h*.80f)return y<h*.54f?"Y":(x>w*.86f?"B":(x<w*.78f?"X":"A"));
        if(x<w*.24f&&y>h*.55f)return "L3";
        if(x<w*.25f&&y<h*.32f)return "LB";
        if(x>w*.75f&&y<h*.32f)return "RB";
        if(x>w*.40f&&x<w*.60f&&y>h*.82f)return "START";
        return null;
    }
}
