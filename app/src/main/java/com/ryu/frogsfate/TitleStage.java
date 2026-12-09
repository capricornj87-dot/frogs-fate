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
 private final TitleMotion motion=new TitleMotion();
 private final float[] verts=new float[(TitleMotion.COLS+1)*(TitleMotion.ROWS+1)*2];
 private final Path star=new Path();
 private final boolean enabled,chatter;
 private boolean active;
 private long accumulated,started;
 private long tapAt=-100000;
 private static final float[][] GLINTS={{431,29,15},{534,412,18},{147,583,13},{94,659,12},{789,684,19},{626,438,12},{333,491,8},{467,469,8},{484,620,8},{155,734,9},{504,854,9},{315,900,10},{269,839,9},{685,520,7},{843,186,9}};
 TitleStage(Context c,RoyalArt a,boolean motion,boolean bubbles){
  super(c);art=a;backdrop=a.bitmap("title_scene");
  enabled=motion&&(Build.VERSION.SDK_INT<26||ValueAnimator.areAnimatorsEnabled());chatter=bubbles;
  setContentDescription(enabled?"운명의 도약 타이틀. 터치하면 개구리가 도약합니다.":"운명의 도약 타이틀");
  if(enabled){setFocusable(true);setOnClickListener(v->{long now=clock();if(now-tapAt>=1850)tapAt=now;invalidate();});}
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
  RoyalSkin.fill(p,0xffffe5a0);p.setAlpha((int)(alpha*210));Path s=star;s.reset();
  s.moveTo(x,y-r);s.lineTo(x+r*.15f,y-r*.15f);s.lineTo(x+r*.68f,y);s.lineTo(x+r*.15f,y+r*.15f);
  s.lineTo(x,y+r);s.lineTo(x-r*.15f,y+r*.15f);s.lineTo(x-r*.68f,y);s.lineTo(x-r*.15f,y-r*.15f);s.close();c.drawPath(s,p);p.setAlpha(255);
 }
 @Override protected void onDraw(Canvas c){
  super.onDraw(c);float w=getWidth(),h=getHeight();if(w<=0||h<=0)return;
  rect.set(0,0,w,h);p.setShader(null);p.setColor(Color.WHITE);p.setAlpha(255);p.setStyle(Paint.Style.FILL);
  if(!enabled){c.drawBitmap(backdrop,null,rect,p);return;}
  long ms=clock();float t=ms/1000f;
  double touch=(ms-tapAt)/1000.0;
  double toss=touch>=0&&touch<=TitleMotion.TOSS_LENGTH?touch:TitleMotion.autoToss(t);
  // The original hero now moves locally; title lettering and frame stay fixed.
  motion.mesh(verts,w,h,t,toss);c.drawBitmapMesh(backdrop,TitleMotion.COLS,TitleMotion.ROWS,verts,0,null,0,p);
  // Independent, low-amplitude light and drifting particles. Never zoom the poster.
  for(int i=0;i<GLINTS.length;i++){float[] g=GLINTS[i];float phase=(t/(2.6f+(i%4)*.7f)+i*.173f)%1f;float pulse=(float)Math.pow(Math.max(0,Math.sin(phase*Math.PI)),6);glint(c,g[0]*w/864f,g[1]*h/945f,g[2]*w/864f*(.48f+.8f*pulse),pulse*.85f);}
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
  // A separate gold coin springs from the raised hand, rotates and disappears in a trail.
  if(toss>=0){double q=TitleMotion.unit(toss/TitleMotion.TOSS_LENGTH);float opacity2=(float)Math.min(1,Math.min(q*12,(1-q)*9));
   float cx=(630+112*(float)q)*w/864f,cy=(438-143*(float)TitleMotion.arc(q)+56*(float)q)*h/945f;
   for(int i=1;i<=7;i++){double u=q-i*.024;if(u>0){float xx=(630+112*(float)u)*w/864f,yy=(438-143*(float)TitleMotion.arc(u)+56*(float)u)*h/945f;glint(c,xx,yy,(5+i*.35f)*w/864f,opacity2*(1-i/8f)*.56f);}}
   c.save();c.translate(cx,cy);c.rotate((float)(q*360));c.scale(.22f+.78f*(float)Math.abs(Math.cos(q*Math.PI*4)),1);art.coin(c,p,0,0,w*.025f,opacity2);c.restore();
   if(q>.82)for(int i=0;i<6;i++){double a=i*Math.PI/3;float r2=(float)((q-.82)*125)*w/864f;glint(c,cx+(float)Math.cos(a)*r2,cy+(float)Math.sin(a)*r2,w*.009f,opacity2);}
  }
  if(chatter&&opacity>.75f&&cycle>=4400&&cycle<6800){String msg=(ms/10000)%2==0?"오늘도 한 판?":"어디로 뛸까?";
   p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(w*.034f);float tw=p.measureText(msg),bx=Math.max(w*.04f,Math.min(w-tw-w*.11f,x-tw/2-w*.035f)),by=h*.745f;
   RectF bubble=new RectF(bx,by,bx+tw+w*.07f,by+w*.066f);RoyalSkin.fill(p,0xee10392e);c.drawRoundRect(bubble,w*.018f,w*.018f,p);p.setColor(0xffffda84);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(w*.002f);c.drawRoundRect(bubble,w*.018f,w*.018f,p);p.setStyle(Paint.Style.FILL);p.setTextAlign(Paint.Align.CENTER);c.drawText(msg,bubble.centerX(),bubble.centerY()-(p.ascent()+p.descent())/2,p);}
  if(started!=0)postInvalidateDelayed(33);
 }
}
