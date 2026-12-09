package com.ryu.frogsfate;
import android.content.Context;
import android.graphics.*;
import android.os.Build;
import android.os.SystemClock;
import android.animation.ValueAnimator;
import android.view.View;

/** Decorative title stage. Its clock never touches gameplay, saved data or RNG. */
final class TitleStage extends View {
 private final RoyalArt art;
 private final Bitmap backdrop;
 private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
 private final RectF rect=new RectF();
 private final boolean enabled,chatter;
 private boolean active;
 private long accumulated,started;
 private long tapAt=-100000;
 private static final float[] SX={.09f,.22f,.79f,.93f,.67f,.12f,.85f};
 private static final float[] SY={.27f,.52f,.24f,.63f,.72f,.83f,.43f};
 TitleStage(Context c,RoyalArt a,boolean motion,boolean bubbles){
  super(c);art=a;backdrop=a.bitmap("title_scene");
  enabled=motion&&(Build.VERSION.SDK_INT<26||ValueAnimator.areAnimatorsEnabled());chatter=bubbles;
  setContentDescription(enabled?"운명의 도약 타이틀. 터치하면 개구리가 도약합니다.":"운명의 도약 타이틀");
  if(enabled){setFocusable(true);setOnClickListener(v->{tapAt=clock();invalidate();});}
 }
 @Override protected void onMeasure(int w,int h){int width=MeasureSpec.getSize(w);setMeasuredDimension(width,Math.max(1,Math.round(width*backdrop.getHeight()/(float)backdrop.getWidth())));}
 private long clock(){return accumulated+(started==0?0:SystemClock.uptimeMillis()-started);}
 private void updateClock(){
  boolean run=enabled&&active&&isAttachedToWindow()&&isShown()&&getWindowVisibility()==VISIBLE&&hasWindowFocus();
  if(run&&started==0){started=SystemClock.uptimeMillis();invalidate();}
  else if(!run&&started!=0){accumulated=clock();started=0;}
 }
 void active(boolean a){active=a;updateClock();}
 @Override protected void onAttachedToWindow(){super.onAttachedToWindow();updateClock();}
 @Override protected void onDetachedFromWindow(){if(started!=0){accumulated=clock();started=0;}super.onDetachedFromWindow();}
 @Override public void onWindowFocusChanged(boolean f){super.onWindowFocusChanged(f);updateClock();}
 @Override protected void onWindowVisibilityChanged(int v){super.onWindowVisibilityChanged(v);updateClock();}
 @Override protected void onVisibilityChanged(View v,int visibility){super.onVisibilityChanged(v,visibility);updateClock();}
 private void glint(Canvas c,float x,float y,float r,float alpha){
  RoyalSkin.fill(p,0xffffe5a0);p.setAlpha((int)(alpha*210));Path s=new Path();
  s.moveTo(x,y-r);s.lineTo(x+r*.15f,y-r*.15f);s.lineTo(x+r*.68f,y);s.lineTo(x+r*.15f,y+r*.15f);
  s.lineTo(x,y+r);s.lineTo(x-r*.15f,y+r*.15f);s.lineTo(x-r*.68f,y);s.lineTo(x-r*.15f,y-r*.15f);s.close();c.drawPath(s,p);p.setAlpha(255);
 }
 @Override protected void onDraw(Canvas c){
  super.onDraw(c);float w=getWidth(),h=getHeight();if(w<=0||h<=0)return;
  rect.set(0,0,w,h);p.setShader(null);p.setColor(Color.WHITE);p.setAlpha(255);c.drawBitmap(backdrop,null,rect,p);
  if(!enabled)return;
  long ms=clock();float t=ms/1000f;
  // Independent, low-amplitude light and drifting particles. Never zoom the poster.
  for(int i=0;i<SX.length;i++){float phase=(t*.38f+i*.173f)%1f;float pulse=(float)Math.pow(Math.max(0,Math.sin(phase*Math.PI)),6);glint(c,SX[i]*w,SY[i]*h,w*(.008f+.017f*pulse),pulse);}
  for(int i=0;i<9;i++){float phase=(t*(.075f+i*.004f)+i*.131f)%1f;float x=(i%2==0?.045f:.955f)*w+(float)Math.sin(t*.9f+i)*w*.018f;
   float y=h*(.87f-.48f*phase);RoyalSkin.fill(p,0xffffdb8a);p.setAlpha((int)(100*Math.sin(Math.PI*phase)));c.drawCircle(x,y,w*(.0025f+(i%3)*.0009f),p);p.setAlpha(255);}
  // A single animated mascot crosses the foreground, separately from the printed hero.
  long cycle=ms%10000;boolean right=(ms/10000)%2==0;float phase=cycle<1450?cycle/1450f:cycle<2450?1:cycle<3750?(cycle-2450)/1300f:1;
  boolean hop=cycle<1450||cycle>=2450&&cycle<3750;
  float from=cycle<2450?.14f:.29f,to=cycle<2450?.29f:.43f;
  if(cycle>=3750){from=to=.43f;}
  // Hold across the gap; alternate the next pass from the opposite side.
  float baseX=from+(to-from)*HopMotion.at(phase,false,false).travel;
  if(!right)baseX=1-baseX;
  // Fade in/out at each end to avoid a visible teleport between passes.
  float opacity=Math.min(1,Math.min(cycle/300f,(10000-cycle)/600f));
  if(cycle>7300)opacity=Math.min(opacity,Math.max(0,(8200-cycle)/900f));
  float lift=hop?HopMotion.at(phase,false,false).lift:0,frame=hop?HopMotion.at(phase,false,false).framePosition:0;
  if(ms-tapAt>=0&&ms-tapAt<1100){HopMotion.Sample s=HopMotion.at((ms-tapAt)/1100f,false,false);lift=s.lift;frame=s.framePosition;opacity=1;}
  float y=h*.90f,r=w*.077f,x=baseX*w;
  if(opacity>.01f){art.shadow(c,p,x,y,r*2,lift,0xff14281c);art.frog(c,p,x,y-lift*h*.115f,r,right?1f:-1f,frame,opacity);}
  // A coin spins at the edge of the scene, using its own transform rather than moving the poster.
  float cp=(ms%6500)/6500f;float fade=(float)Math.sin(Math.PI*cp);
  if(cp<.65f){float q=cp/.65f;float cx=w*(.91f-.055f*q),cy=h*(.79f-.19f*q+.13f*q*q);
   c.save();c.translate(cx,cy);c.scale(Math.max(.16f,Math.abs((float)Math.cos(q*Math.PI*3))),1);art.coin(c,p,0,0,w*.022f,fade);c.restore();}
  if(chatter&&opacity>.75f&&cycle>=4400&&cycle<6800){String msg=(ms/10000)%2==0?"오늘도 한 판?":"어디로 뛸까?";
   p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(w*.034f);float tw=p.measureText(msg),bx=Math.max(w*.04f,Math.min(w-tw-w*.11f,x-tw/2-w*.035f)),by=h*.745f;
   RectF bubble=new RectF(bx,by,bx+tw+w*.07f,by+w*.066f);RoyalSkin.fill(p,0xee10392e);c.drawRoundRect(bubble,w*.018f,w*.018f,p);p.setColor(0xffffda84);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(w*.002f);c.drawRoundRect(bubble,w*.018f,w*.018f,p);p.setStyle(Paint.Style.FILL);p.setTextAlign(Paint.Align.CENTER);c.drawText(msg,bubble.centerX(),bubble.centerY()-(p.ascent()+p.descent())/2,p);}
  if(started!=0)postInvalidateDelayed(33);
 }
}
