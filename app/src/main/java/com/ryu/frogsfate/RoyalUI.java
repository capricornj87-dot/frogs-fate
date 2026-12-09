package com.ryu.frogsfate;
import android.app.*;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import java.util.function.IntConsumer;

/** Shared Royal UI controls, independent of the engines and save format. */
final class RoyalUI {
 static final int GREEN=0xff18513e, BLUE=0xff254983, RED=0xff922333, GOLD=0xff93641e, NEUTRAL=0xff294c40, DANGER=0xff793a32;
 static final int CREAM=0xffffefcb;
 static int dp(Context c,float n){return Math.round(n*c.getResources().getDisplayMetrics().density);}
 static int role(String s){
  if(s.equals("취소")||s.equals("닫기")||s.startsWith("‹")||s.contains("돌아가기")||s.equals("리포트로"))return NEUTRAL;
  if(s.contains("새 경기")||s.equals("새 게임")||s.contains("종료 확정"))return DANGER;
  if(s.equals("경기 준비")||s.equals("도약 시작")||s.equals("다음 라운드")||s.equals("이어하기")||s.equals("최종 리포트"))return GOLD;
  if(s.contains("저장")||s.contains("내보내기")||s.contains("리플레이")||s.contains("리포트"))return BLUE;
  return GREEN;
 }
 static Drawable background(Context c,int color){
  StateListDrawable d=new StateListDrawable();
  d.addState(new int[]{-android.R.attr.state_enabled},new Face(c,0xff424e49,2));
  d.addState(new int[]{android.R.attr.state_pressed},new Face(c,RoyalSkin.tint(color,.76f),1));
  d.addState(new int[]{android.R.attr.state_focused},new Face(c,color,3));
  d.addState(new int[]{},new Face(c,color,0));return d;
 }
 static final class Face extends Drawable {
  final Context c;final int color,state;final Paint p=new Paint(3);
  Face(Context c,int color,int state){this.c=c;this.color=color;this.state=state;}
  @Override public void draw(Canvas canvas){
   RectF r=new RectF(getBounds());if(r.width()<8||r.height()<8)return;r.inset(dp(c,1),dp(c,1));
   float border=Math.min(dp(c,2.4f),Math.min(r.width(),r.height())*.095f), radius=Math.min(r.width(),r.height())*.46f;
   RoyalSkin.plate(canvas,p,r,color,radius,border);
   if(r.width()>dp(c,100)){float sz=Math.min(dp(c,4),r.height()*.095f);
    for(int side=0;side<2;side++){float x=side==0?r.left+border*2.4f:r.right-border*2.4f,y=r.centerY();
     Path q=new Path();q.moveTo(x-sz,y);q.lineTo(x,y-sz);q.lineTo(x+sz,y);q.lineTo(x,y+sz);q.close();
     RoyalSkin.fill(p,state==2?0xffaa976f:0xffffe8a6);canvas.drawPath(q,p);}}
   if(state==3){RoyalSkin.fill(p,0xfffff4be);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(c,2));canvas.drawRoundRect(r,radius,radius,p);p.setStyle(Paint.Style.FILL);}
  }
  @Override public void setAlpha(int a){} @Override public void setColorFilter(ColorFilter f){}
  @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
 }
 static Button button(Context c,String s,int color,Runnable r){
  Button b=new Button(c);b.setAllCaps(false);b.setText(s);b.setTextSize(15);b.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));b.setGravity(Gravity.CENTER);
  b.setTextColor(new ColorStateList(new int[][]{new int[]{-android.R.attr.state_enabled},new int[]{}},new int[]{0xffc7c5ad,CREAM}));
  b.setShadowLayer(dp(c,1),0,dp(c,1),0xff261906);b.setBackgroundTintList(null);b.setStateListAnimator(null);b.setBackground(background(c,color));
  b.setMinWidth(0);b.setMinimumWidth(0);b.setMinHeight(dp(c,48));b.setMinimumHeight(dp(c,48));b.setPadding(dp(c,8),dp(c,7),dp(c,8),dp(c,7));b.setOnClickListener(v->r.run());
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(c,3),0,dp(c,3));b.setLayoutParams(lp);return b;
 }
 static LinearLayout column(Context c){LinearLayout l=new LinearLayout(c);l.setOrientation(1);return l;}
 static TextView label(Context c,String s,int size){TextView t=new TextView(c);t.setText(s);t.setTextSize(size);t.setTextColor(CREAM);t.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));t.setGravity(Gravity.CENTER);t.setPadding(dp(c,5),dp(c,5),dp(c,5),dp(c,5));return t;}
 static void add(LinearLayout l,View v){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(l.getContext(),3),0,dp(l.getContext(),3));l.addView(v,p);}
 static void styleName(EditText e){Context c=e.getContext();e.setTextColor(CREAM);e.setTextSize(16);e.setSelectAllOnFocus(true);e.setBackgroundTintList(null);e.setBackground(new RoyalSkin.Plate(0xff254335,dp(c,1.5f),dp(c,9)));e.setPadding(dp(c,14),dp(c,10),dp(c,14),dp(c,10));e.setMinHeight(dp(c,48));}
 static Dialog panel(Activity a,String title,LinearLayout content){
  Dialog d=new Dialog(a);d.requestWindowFeature(Window.FEATURE_NO_TITLE);
  LinearLayout box=column(a);box.setPadding(dp(a,14),dp(a,12),dp(a,14),dp(a,12));box.setBackground(new RoyalSkin.Plate(0xff123e35,dp(a,2),dp(a,16)));box.setFocusableInTouchMode(true);box.requestFocus();
  TextView h=label(a,title,21);h.setTextColor(RoyalSkin.LIGHT);add(box,h);TextView deco=label(a,"━━  ◆  ━━",12);deco.setTextColor(RoyalSkin.GOLD);add(box,deco);
  ScrollView sc=new ScrollView(a){@Override protected void onMeasure(int w,int h){int cap=(int)(a.getResources().getDisplayMetrics().heightPixels*.68f);if(MeasureSpec.getMode(h)!=MeasureSpec.UNSPECIFIED)cap=Math.min(cap,MeasureSpec.getSize(h));super.onMeasure(w,MeasureSpec.makeMeasureSpec(Math.max(0,cap),MeasureSpec.AT_MOST));}};
  sc.addView(content,new ScrollView.LayoutParams(-1,-2));box.addView(sc,new LinearLayout.LayoutParams(-1,-2));d.setContentView(box);
  Window window=d.getWindow();window.setBackgroundDrawableResource(android.R.color.transparent);window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);window.setDimAmount(.64f);window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
  d.show();window.setLayout(Math.min(dp(a,560),(int)(a.getResources().getDisplayMetrics().widthPixels*.92f)),-2);return d;
 }
 static void menu(Activity a,String title,String[] options,IntConsumer select,Runnable cancel){
  LinearLayout l=column(a);Dialog d=panel(a,title,l);
  for(int i=0;i<options.length;i++){final int k=i;add(l,button(a,options[i],role(options[i]),()->{d.dismiss();select.accept(k);}));}
  add(l,button(a,"취소",NEUTRAL,d::cancel));d.setOnCancelListener(x->{if(cancel!=null)cancel.run();});
 }
 static void message(Activity a,String title,String body){LinearLayout l=column(a);add(l,label(a,body,15));Dialog d=panel(a,title,l);add(l,button(a,"닫기",NEUTRAL,d::dismiss));}
 static void confirm(Activity a,String title,String body,String yes,Runnable r){LinearLayout l=column(a);add(l,label(a,body,15));Dialog d=panel(a,title,l);add(l,button(a,yes,DANGER,()->{d.dismiss();r.run();}));add(l,button(a,"취소",NEUTRAL,d::dismiss));}
}
