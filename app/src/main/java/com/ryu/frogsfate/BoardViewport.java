package com.ryu.frogsfate;
/** Pure viewport geometry; game coordinates never depend on zoom. */
final class BoardViewport {
 static final float MAX=3f;
 float scale=1,x=0,y=0,width,height;
 void size(float w,float h){if(w!=width||h!=height){width=w;height=h;reset();}}
 void reset(){scale=1;x=y=0;}
 float worldX(float screenX){return (screenX-x)/scale;}
 float worldY(float screenY){return (screenY-y)/scale;}
 void transform(float factor,float oldX,float oldY,float newX,float newY){
  if(!Float.isFinite(factor)||factor<=0)return;
  float wx=worldX(oldX),wy=worldY(oldY);
  scale=Math.max(1,Math.min(MAX,scale*factor));
  x=newX-wx*scale;y=newY-wy*scale;clamp();
 }
 void pan(float dx,float dy){x+=dx;y+=dy;clamp();}
 private void clamp(){x=Math.max(width*(1-scale),Math.min(0,x));y=Math.max(height*(1-scale),Math.min(0,y));if(scale==1)x=y=0;}
}
