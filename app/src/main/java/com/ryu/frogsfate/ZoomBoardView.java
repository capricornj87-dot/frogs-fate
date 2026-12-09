package com.ryu.frogsfate;
import android.content.Context;
import android.graphics.Canvas;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewParent;
/** Bounded focus-preserving pinch and pan, with explicit tap suppression. */
abstract class ZoomBoardView extends View {
 private final BoardViewport viewport=new BoardViewport();
 private final int slop;
 private boolean moved,multi;
 private int pointer=-1,pinchA=-1,pinchB=-1;
 private float downX,downY,lastX,lastY,span,centerX,centerY;
 ZoomBoardView(Context context){super(context);slop=ViewConfiguration.get(context).getScaledTouchSlop();setClickable(true);}
 protected abstract void drawBoard(Canvas canvas);
 protected abstract boolean onBoardTap(float x,float y);
 @Override protected void onSizeChanged(int w,int h,int oldW,int oldH){super.onSizeChanged(w,h,oldW,oldH);viewport.size(w,h);}
 @Override protected final void onDraw(Canvas c){super.onDraw(c);int save=c.save();try{c.clipRect(0,0,getWidth(),getHeight());c.translate(viewport.x,viewport.y);c.scale(viewport.scale,viewport.scale);drawBoard(c);}finally{c.restoreToCount(save);}}
 void resetZoom(){viewport.reset();invalidate();}
 private void lockParent(boolean lock){ViewParent p=getParent();if(p!=null)p.requestDisallowInterceptTouchEvent(lock);}
 private void beginPinch(MotionEvent e,int skip){
  int a=-1,b=-1;for(int i=0;i<e.getPointerCount();i++){if(i==skip)continue;if(a<0)a=i;else{b=i;break;}}
  pinchA=a<0?-1:e.getPointerId(a);pinchB=b<0?-1:e.getPointerId(b);
  if(b>=0){centerX=(e.getX(a)+e.getX(b))/2;centerY=(e.getY(a)+e.getY(b))/2;span=(float)Math.hypot(e.getX(a)-e.getX(b),e.getY(a)-e.getY(b));}
  else if(a>=0){pointer=e.getPointerId(a);lastX=e.getX(a);lastY=e.getY(a);}
 }
 @Override public final boolean onTouchEvent(MotionEvent e){
  switch(e.getActionMasked()){
   case MotionEvent.ACTION_DOWN:
    pointer=e.getPointerId(0);downX=lastX=e.getX();downY=lastY=e.getY();moved=multi=false;pinchA=pinchB=-1;
    if(viewport.scale>1)lockParent(true);return true;
   case MotionEvent.ACTION_POINTER_DOWN:
    moved=multi=true;lockParent(true);beginPinch(e,-1);return true;
   case MotionEvent.ACTION_MOVE:
    if(e.getPointerCount()>1){moved=multi=true;lockParent(true);int a=e.findPointerIndex(pinchA),b=e.findPointerIndex(pinchB);if(a<0||b<0){beginPinch(e,-1);return true;}
     float cx=(e.getX(a)+e.getX(b))/2,cy=(e.getY(a)+e.getY(b))/2,s=(float)Math.hypot(e.getX(a)-e.getX(b),e.getY(a)-e.getY(b));if(span>=1&&s>=1){viewport.transform(s/span,centerX,centerY,cx,cy);invalidate();}span=s;centerX=cx;centerY=cy;return true;}
    int i=e.findPointerIndex(pointer);if(i<0)return true;float x=e.getX(i),y=e.getY(i);
    if(!moved&&Math.hypot(x-downX,y-downY)>slop)moved=true;
    if(moved&&viewport.scale>1){lockParent(true);viewport.pan(x-lastX,y-lastY);invalidate();}lastX=x;lastY=y;return true;
   case MotionEvent.ACTION_POINTER_UP:
    moved=multi=true;beginPinch(e,e.getActionIndex());return true;
   case MotionEvent.ACTION_UP:
    boolean tap=!moved&&!multi&&Math.hypot(e.getX()-downX,e.getY()-downY)<=slop;lockParent(false);pointer=pinchA=pinchB=-1;
    if(tap)return onBoardTap(viewport.worldX(e.getX()),viewport.worldY(e.getY()));return true;
   case MotionEvent.ACTION_CANCEL:
    moved=multi=true;lockParent(false);pointer=pinchA=pinchB=-1;return true;
   default:return true;
  }
 }
}
