package com.ryu.frogsfate;
import android.content.Context;
import android.graphics.*;
import android.os.Build;
import android.os.SystemClock;
import android.animation.ValueAnimator;
import android.view.View;
import java.util.*;
import java.io.*;
import org.json.*;

/** Independent raster layers, parented transforms, source title and foreground fixed. */
final class TitleStage extends View {
 private final RoyalArt art;private final Bitmap original;
 private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
 private final RectF rect=new RectF();
 private final Path star=new Path();
 private final Map<String,Layer> layers=new HashMap<>();
 private final boolean enabled,chatter;
 private boolean active,ready;
 private long accumulated,started,tapAt=-100000;
 private int tapCount;
 private static final String[] TAP_LINES={"개굴!","준영 제작!"};
 private static final float[][] GLINTS={{431,29,15},{534,412,18},{147,583,13},{94,659,12},{789,684,19},{467,469,8},{155,734,9},{504,854,9},{315,900,10},{269,839,9},{843,186,9}};
 static final class Layer {final Bitmap bitmap;final int x,y;Layer(Bitmap b,int x,int y){bitmap=b;this.x=x;this.y=y;}}
 TitleStage(Context c,RoyalArt a,boolean motion,boolean bubbles){
  super(c);art=a;original=a.bitmap("title_scene");enabled=motion&&(Build.VERSION.SDK_INT<26||ValueAnimator.areAnimatorsEnabled());chatter=bubbles;
  if(enabled)try{load(c);ready=true;}catch(Exception ex){android.util.Log.e("TitleStage","Layer assets unavailable; static fallback",ex);layers.clear();}
  setContentDescription(enabled&&ready?"운명의 도약. 터치하면 개구리가 칩을 튕깁니다.":"운명의 도약 타이틀");
  if(enabled&&ready){setFocusable(true);setOnClickListener(v->{long now=clock();if(now-tapAt>=1600){tapAt=now;tapCount++;invalidate();}});}
 }
 private void load(Context c)throws Exception{
  String folder="royal/title_layers/";
  JSONObject records;
  try(InputStream in=c.getAssets().open(folder+"manifest.json")){ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] buf=new byte[4096];for(int n;(n=in.read(buf))!=-1;)out.write(buf,0,n);records=new JSONObject(out.toString("UTF-8")).getJSONObject("layers");}
  Iterator<String> it=records.keys();while(it.hasNext()){String n=it.next();JSONObject r=records.getJSONObject(n);Bitmap b=art.bitmap("title_layers/"+n);if(b.getWidth()!=r.getInt("w")||b.getHeight()!=r.getInt("h"))throw new IOException("layer size "+n);layers.put(n,new Layer(b,r.getInt("x"),r.getInt("y")));}
  for(String n:new String[]{"background","cape","torso","far_leg","near_leg","right_sleeve","head","hat","mouth","left_arm","chain","bow","chip","hand","finger","front_coins","eye_left","eye_right"})if(!layers.containsKey(n))throw new IOException("missing "+n);
 }
 @Override protected void onMeasure(int w,int h){int width=MeasureSpec.getSize(w);setMeasuredDimension(width,Math.max(1,Math.round(width*original.getHeight()/(float)original.getWidth())));}
 private long clock(){return accumulated+(started==0?0:SystemClock.uptimeMillis()-started);}
 private void updateClock(){boolean run=enabled&&ready&&active&&isAttachedToWindow()&&isShown()&&getWindowVisibility()==VISIBLE&&hasWindowFocus();if(run&&started==0){started=SystemClock.uptimeMillis();invalidate();}else if(!run&&started!=0){accumulated=clock();started=0;}}
 void active(boolean a){active=a;updateClock();}
 @Override protected void onAttachedToWindow(){super.onAttachedToWindow();updateClock();}
 @Override protected void onDetachedFromWindow(){if(started!=0){accumulated=clock();started=0;}super.onDetachedFromWindow();}
 @Override public void onWindowFocusChanged(boolean f){super.onWindowFocusChanged(f);updateClock();}
 @Override protected void onWindowVisibilityChanged(int v){super.onWindowVisibilityChanged(v);updateClock();}
 @Override protected void onVisibilityChanged(View v,int v2){super.onVisibilityChanged(v,v2);updateClock();}
 private void layer(Canvas c,String name){Layer l=layers.get(name);p.setShader(null);p.setColor(Color.WHITE);p.setAlpha(255);p.setStyle(Paint.Style.FILL);c.drawBitmap(l.bitmap,l.x,l.y,p);}
 private void rotate(Canvas c,String name,float angle,float x,float y){c.save();c.rotate(angle,x,y);layer(c,name);c.restore();}
 private void lid(Canvas c,String name,float q){if(q<=.01f)return;Layer l=layers.get(name);c.save();c.scale(1,Math.max(.01f,q),l.x,l.y);layer(c,name);c.restore();}
 private void glint(Canvas c,float x,float y,float r,float alpha){RoyalSkin.fill(p,0xffffe5a0);p.setAlpha((int)(alpha*210));star.reset();star.moveTo(x,y-r);star.lineTo(x+r*.15f,y-r*.15f);star.lineTo(x+r*.68f,y);star.lineTo(x+r*.15f,y+r*.15f);star.lineTo(x,y+r);star.lineTo(x-r*.15f,y+r*.15f);star.lineTo(x-r*.68f,y);star.lineTo(x-r*.15f,y-r*.15f);star.close();c.drawPath(star,p);p.setAlpha(255);}
 @Override protected void onDraw(Canvas c){
  super.onDraw(c);float w=getWidth(),h=getHeight();if(w<=0||h<=0)return;
  if(!enabled||!ready){rect.set(0,0,w,h);p.setColor(Color.WHITE);p.setAlpha(255);p.setShader(null);c.drawBitmap(original,null,rect,p);return;}
  double t=clock()/1000.0,touch=(clock()-tapAt)/1000.0;boolean tap=touch>=0&&touch<HeroRigMotion.TOSS;
  double toss=tap?touch:HeroRigMotion.autoToss(t);HeroRigMotion.Pose a=new HeroRigMotion.Pose(t,toss,tap);
  c.save();c.scale(w/864f,h/945f);layer(c,"background");
  // Parent body breath; every child is drawn as an independent bitmap.
  c.save();c.translate(0,a.bodyY);c.scale(1,a.bodyScale,440,793);
  rotate(c,"cape",a.capeAngle,405,612);
  layer(c,"torso");rotate(c,"far_leg",a.farAngle,569,718);rotate(c,"near_leg",a.nearAngle,456,747);
  c.save();c.rotate(a.sleeveAngle,560,598);layer(c,"right_sleeve");c.restore();
  c.save();c.rotate(a.headAngle,407,585);layer(c,"head");rotate(c,"hat",a.hatAngle,367,464);
  c.save();c.translate(0,a.mouthY);layer(c,"mouth");c.restore();lid(c,"eye_left",a.blink);lid(c,"eye_right",a.blink);c.restore();
  rotate(c,"left_arm",a.leftAngle,223,663);
  c.save();c.translate(0,a.chainY);layer(c,"chain");c.restore();rotate(c,"bow",a.bowAngle,470,616);
  c.save();c.rotate(a.sleeveAngle,560,598);c.rotate(a.handAngle,614,579);
  // The actual red chip leaves the fingertips and returns, with a continuous arc.
  c.save();c.translate(a.chipX,-a.chipLift);c.rotate(a.chipAngle,627,443);c.scale(a.chipScale,1,627,443);layer(c,"chip");c.restore();
  layer(c,"hand");rotate(c,"finger",a.fingerAngle,617,502);c.restore();
  c.restore();layer(c,"front_coins");
  for(int i=0;i<GLINTS.length;i++){float[] g=GLINTS[i];float phase=(float)((t/(2.6+(i%4)*.7)+i*.173)%1);float pulse=(float)Math.pow(Math.max(0,Math.sin(phase*Math.PI)),6);glint(c,g[0],g[1],g[2]*(.48f+.8f*pulse),pulse*.85f);}
  if(a.chipLift>5)glint(c,631+a.chipX,443-a.chipLift,10,Math.min(1,a.chipLift/40));
  for(int i=0;i<9;i++){float f=(float)((t*(.075+i*.004)+i*.131)%1);RoyalSkin.fill(p,0xffffdb8a);p.setAlpha((int)(90*Math.sin(Math.PI*f)));c.drawCircle((i%2==0?39:825)+(float)Math.sin(t*.9+i)*15,945*(.87f-.48f*f),2+i%3,p);p.setAlpha(255);}
  double phase=HeroRigMotion.cycle(t,12.8);
  if(chatter&&(tap&&touch>.45||!tap&&phase>7.3&&phase<9.3)){
   String msg=tap?TAP_LINES[(tapCount-1)&1]:"오늘도 한 판?";p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(25);float tw=p.measureText(msg);
   rect.set(700-tw/2-20,363,700+tw/2+20,410);RoyalSkin.fill(p,0xee10392e);c.drawRoundRect(rect,14,14,p);p.setColor(0xffffda84);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2);c.drawRoundRect(rect,14,14,p);p.setStyle(Paint.Style.FILL);p.setTextAlign(Paint.Align.CENTER);c.drawText(msg,rect.centerX(),rect.centerY()-(p.ascent()+p.descent())/2,p);
  }
  c.restore();if(started!=0)postInvalidateDelayed(33);
 }
}
