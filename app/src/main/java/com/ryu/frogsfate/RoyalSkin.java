package com.ryu.frogsfate;
import android.graphics.*;
import android.graphics.drawable.Drawable;
public final class RoyalSkin {
 static final int GOLD=0xffe6b857, SHADOW=0xff4c2b0d, LIGHT=0xffffe9aa;
 static final int[] TILE_COLORS={0xffb98127,0xff277043,0xffd7c6a0,0xff245c93,0xff794783};
 static final int[] CHIP_COLORS={0xffb62532,0xff1b559c,0xff167342,0xff753f98,0xffbf8620,0xff28313c,0xff257a75};
 static int tint(int a,float f){return Color.rgb(Math.min(255,(int)(Color.red(a)*f)),Math.min(255,(int)(Color.green(a)*f)),Math.min(255,(int)(Color.blue(a)*f)));}
 static void fill(Paint p,int color){p.setShader(null);p.setColor(color);p.setStyle(Paint.Style.FILL);}
 static void gradient(Paint p,RectF r,int a,int b,int d){p.setColor(Color.WHITE);p.setStyle(Paint.Style.FILL);p.setShader(new LinearGradient(r.left,r.top,r.left,r.bottom,new int[]{a,b,d},new float[]{0,.38f,1},Shader.TileMode.CLAMP));}
 static void plate(Canvas c,Paint p,RectF r,int color,float radius,float border){
  fill(p,SHADOW);c.drawRoundRect(r,radius,radius,p);
  RectF a=new RectF(r);a.inset(border*.35f,border*.35f);gradient(p,a,0xffffedaa,0xffd69b38,0xff895118);c.drawRoundRect(a,radius,radius,p);
  a.inset(border,border);gradient(p,a,0xff794c1c,0xfff7d578,0xffb77e2d);c.drawRoundRect(a,radius*.85f,radius*.85f,p);
  a.inset(border*.75f,border*.75f);gradient(p,a,tint(color,1.38f),color,tint(color,.55f));c.drawRoundRect(a,radius*.75f,radius*.75f,p);
  c.save();Path clip=new Path();clip.addRoundRect(a,radius*.75f,radius*.75f,Path.Direction.CW);c.clipPath(clip);fill(p,0x10ffffff);float h=a.height()/2;for(float x=a.left-h;x<a.right+h;x+=h*2){Path q=new Path();q.moveTo(x,a.top);q.lineTo(x+h,a.top+h);q.lineTo(x,a.bottom);q.lineTo(x-h,a.top+h);q.close();c.drawPath(q,p);}c.restore();
  fill(p,0x70fff1c3);p.setStrokeWidth(Math.max(1,border*.45f));c.drawLine(a.left+radius*.5f,a.top+1,a.right-radius*.5f,a.top+1,p);
 }
 public static final class Plate extends Drawable {
  final int color;final float border,radius;final Paint p=new Paint(3);
  public Plate(int color,float border,float radius){this.color=color;this.border=border;this.radius=radius;}
  @Override public void draw(Canvas c){plate(c,p,new RectF(getBounds()),color,radius,border);}
  @Override public void setAlpha(int a){} @Override public void setColorFilter(ColorFilter f){} @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
 }
 public static final class Forest extends Drawable {
  final Paint p=new Paint(3);
  @Override public void draw(Canvas c){RectF r=new RectF(getBounds());gradient(p,r,0xff143f37,0xff062923,0xff021614);c.drawRect(r,p);p.setShader(new RadialGradient(r.centerX(),r.top+r.height()*.24f,Math.max(1,r.width()*.72f),new int[]{0x663c886b,0x00123b30},null,Shader.TileMode.CLAMP));c.drawRect(r,p);fill(p,0x66387954);for(int side=0;side<2;side++){float x=side==0?r.left:r.right;for(int i=0;i<8;i++){float y=r.bottom-i*r.height()*.09f;float w=r.width()*(.14f+(i%2)*.04f);Path leaf=new Path();leaf.moveTo(x,y);leaf.quadTo(x+(side==0?w:-w),y-r.height()*.08f,x+(side==0?w:-w),y-r.height()*.025f);leaf.quadTo(x+(side==0?w*.36f:-w*.36f),y+r.height()*.02f,x,y);c.drawPath(leaf,p);}}}
  @Override public void setAlpha(int a){} @Override public void setColorFilter(ColorFilter f){} @Override public int getOpacity(){return PixelFormat.OPAQUE;}
 }
 static void boardFrame(Canvas c,Paint p,int w,int h,float inset){plate(c,p,new RectF(0,0,w,h),0xff103c32,inset*.15f,inset*.53f);RectF a=new RectF(inset*.8f,inset*.8f,w-inset*.8f,h-inset*.8f);fill(p,0xff162b20);c.drawRect(a,p);}
 static void coord(Canvas c,Paint p,String s,float x,float y,float u){fill(p,LIGHT);p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));p.setTextSize(u*.30f);c.drawText(s,x,y+u*.105f,p);}
 static void tile(Canvas c,Paint p,float x,float y,float u,int color,int motif,boolean center){float r=u*.479f;RectF a=new RectF(x-r,y-r,x+r,y+r);fill(p,0xff20392d);c.drawRoundRect(a,u*.09f,u*.09f,p);a.inset(u*.024f,u*.024f);gradient(p,a,tint(color,1.5f),color,tint(color,.54f));c.drawRoundRect(a,u*.075f,u*.075f,p);a.inset(u*.043f,u*.043f);gradient(p,a,tint(color,1.22f),color,tint(color,.82f));c.drawRoundRect(a,u*.045f,u*.045f,p);
  fill(p,0x55fff7ce);p.setStrokeWidth(u*.022f);c.drawLine(a.left+u*.045f,a.top+u*.02f,a.right-u*.045f,a.top+u*.02f,p);fill(p,0x49232917);c.drawLine(a.left+u*.045f,a.bottom-u*.02f,a.right-u*.045f,a.bottom-u*.02f,p);
  if(center||motif>=0){float rr=u*.29f;float cy=y-u*.055f;fill(p,motif==2?0xff594d3a:0xfff3d58b);if(motif==0||center){crown(c,p,x,cy,rr);}else if(motif==1){for(int i=0;i<3;i++){double ang=-Math.PI/2+i*2*Math.PI/3;c.drawCircle(x+(float)Math.cos(ang)*rr*.45f,cy+(float)Math.sin(ang)*rr*.45f,rr*.48f,p);}p.setStrokeWidth(u*.04f);c.drawLine(x,cy,x,cy+rr,p);}else if(motif==2){for(int i=-1;i<=1;i++)c.drawCircle(x+i*rr*.60f,cy-i*rr*.60f,rr*.23f,p);}else if(motif==3){Path star=new Path();for(int i=0;i<10;i++){double an=-Math.PI/2+i*Math.PI/5;float rad=(i%2==0?rr:rr*.45f);float px=x+(float)Math.cos(an)*rad,py=cy+(float)Math.sin(an)*rad;if(i==0)star.moveTo(px,py);else star.lineTo(px,py);}star.close();c.drawPath(star,p);}else{p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(u*.53f);c.drawText("?",x,cy+u*.18f,p);}}
  else {fill(p,0x30f4ebc9);Path d=new Path();d.moveTo(x,y-u*.24f);d.lineTo(x+u*.24f,y);d.lineTo(x,y+u*.24f);d.lineTo(x-u*.24f,y);d.close();c.drawPath(d,p);}
 }
 static void crown(Canvas c,Paint p,float x,float y,float r){Path path=new Path();path.moveTo(x-r,y-r*.45f);path.lineTo(x-r*.45f,y+r*.05f);path.lineTo(x,y-r*.78f);path.lineTo(x+r*.45f,y+r*.05f);path.lineTo(x+r,y-r*.45f);path.lineTo(x+r*.67f,y+r*.66f);path.lineTo(x-r*.67f,y+r*.66f);path.close();c.drawPath(path,p);}
 static void chip(Canvas c,Paint p,float x,float y,float r,int color,String label,float alpha,boolean flat){c.save();c.translate(x,y);if(flat)c.scale(1,.70f);p.setShader(null);int opacity=(int)(255*alpha);
  fill(p,0x78000000);p.setAlpha((int)(120*alpha));c.drawOval(-r,-r*.58f,r,r*1.2f,p);
  fill(p,tint(color,.47f));p.setAlpha(opacity);c.drawCircle(0,r*.12f,r,p);
  fill(p,GOLD);p.setAlpha(opacity);c.drawCircle(0,0,r,p);fill(p,color);p.setAlpha(opacity);c.drawCircle(0,0,r*.91f,p);
  for(int i=0;i<8;i++){c.save();c.rotate(i*45);fill(p,LIGHT);p.setAlpha(opacity);c.drawRoundRect(-r*.14f,-r*.89f,r*.14f,-r*.67f,r*.035f,r*.035f,p);c.restore();}
  fill(p,GOLD);p.setAlpha(opacity);c.drawCircle(0,0,r*.65f,p);fill(p,tint(color,.72f));p.setAlpha(opacity);c.drawCircle(0,0,r*.58f,p);
  fill(p,LIGHT);p.setAlpha(opacity);if(label.isEmpty())crown(c,p,0,0,r*.34f);else{p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(r*(label.length()>3?.58f:.78f));c.drawText(label,0,r*.25f,p);}c.restore();p.setAlpha(255);
 }
}
