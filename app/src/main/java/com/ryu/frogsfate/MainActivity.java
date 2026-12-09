package com.ryu.frogsfate;
import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import android.util.AtomicFile;
import java.io.*;
import java.security.SecureRandom;
import java.util.*;

public final class MainActivity extends Activity {
 static final int GOLD=0xffe9c46b, CREAM=0xffffefcb, BG=0xff062c28;
 static final int[] COLORS={0xffb22f43,0xff2870ba,0xffd7a527,0xff7853b6};
 static final long[] DENOMS={1,5,10,50,100,500,1000};
 static final String[] LINES={"나 잡아 봐라, 개굴!","뛴다? 안 뛴다?","모자가 먼저 가겠군!","흠, 표정들이 재밌군.","어이쿠, 발이 꼬였네.","이쪽? 아니, 잠깐!"};
 final SecureRandom rng=new SecureRandom();
 final Handler handler=new Handler(Looper.getMainLooper());
 android.content.SharedPreferences pref;
 Game g; boolean single=true,resumed=false; long denom=10,hopStart,settleStart; int focus=60; float facing=1;
 LinearLayout root,players,tray; TextView status,turn,info; Board board;
 Bitmap sprite;
 final Runnable ticker=new Runnable(){public void run(){
  if(!resumed||g==null||board==null)return;
  if(g.phase==Game.Phase.RUNNING){long now=SystemClock.uptimeMillis();if(now-hopStart>=duration()){g.advance();if(!save()){toast("저장 실패: 진행 중지");return;}hopStart=now;if(g.phase==Game.Phase.FINISHED){settleStart=now;updateHud();}else updateHud();}board.invalidate();handler.postDelayed(this,16);}
  else if(g.phase==Game.Phase.FINISHED&&settleStart>0&&SystemClock.uptimeMillis()-settleStart<1300){board.invalidate();handler.postDelayed(this,16);}
  else if(g.phase==Game.Phase.FINISHED&&settleStart>0){settleStart=0;renderGame();}
 }};
 @Override public void onCreate(Bundle b){super.onCreate(b);pref=getSharedPreferences("settings_v2",0);sprite=BitmapFactory.decodeResource(getResources(),R.drawable.frog_hop_sprite);home();}
 @Override protected void onResume(){super.onResume();resumed=true;if(g!=null&&board!=null&&g.phase==Game.Phase.RUNNING){hopStart=SystemClock.uptimeMillis();startTicker();}}
 @Override protected void onPause(){resumed=false;handler.removeCallbacks(ticker);if(g!=null)save();super.onPause();}
 int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
 String money(long n){return String.format(Locale.US,"%,dC",n);}
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
 Drawable frame(int color){return new RoyalSkin.Plate(color,dp(2),dp(12));}
 int dark(int c){return Color.rgb(Color.red(c)*2/3,Color.green(c)*2/3,Color.blue(c)*2/3);}
 TextView label(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextColor(CREAM);t.setTextSize(size);t.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));t.setShadowLayer(dp(1.2f),0,dp(1),0xff092018);t.setGravity(Gravity.CENTER);t.setPadding(dp(4),dp(5),dp(4),dp(5));return t;}
 LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER);return l;}
 void base(){handler.removeCallbacks(ticker);board=null;ScrollView sv=new ScrollView(this);sv.setFillViewport(true);sv.setBackground(new RoyalSkin.Forest());root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(9),dp(7),dp(9),dp(12));sv.addView(root);setContentView(sv);if(Build.VERSION.SDK_INT>=35)sv.setOnApplyWindowInsetsListener((v,i)->{android.graphics.Insets b=i.getInsets(WindowInsets.Type.systemBars());v.setPadding(b.left,b.top,b.right,b.bottom);return i;});}
 Button btn(String s,int color,Runnable f){Button b=new Button(this);b.setAllCaps(false);b.setText(s);b.setTextSize(15);b.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));b.setShadowLayer(dp(1),0,dp(1),0xff281a06);b.setTextColor(CREAM);b.setBackground(frame(color));b.setMinHeight(dp(48));b.setMinimumHeight(dp(48));b.setPadding(dp(3),dp(4),dp(3),dp(4));b.setOnClickListener(v->f.run());return b;}
 void add(LinearLayout l,View v){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(3),0,dp(3));l.addView(v,p);}
 void weighted(LinearLayout l,View v){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(dp(2),dp(2),dp(2),dp(2));l.addView(v,p);}
 void header(String title,Runnable back,Runnable settings){LinearLayout r=row();Button b=btn("‹",0xff185649,back);r.addView(b,new LinearLayout.LayoutParams(dp(48),dp(46)));TextView t=label(title,21);t.setTypeface(null,1);t.setTextColor(GOLD);r.addView(t,new LinearLayout.LayoutParams(0,-2,1));if(settings!=null){ImageButton gear=new ImageButton(this);gear.setImageResource(R.drawable.icon_gear);gear.setScaleType(ImageView.ScaleType.FIT_CENTER);gear.setPadding(dp(9),dp(9),dp(9),dp(9));gear.setBackground(frame(0xff185649));gear.setContentDescription("모드 환경설정");gear.setOnClickListener(v->settings.run());r.addView(gear,new LinearLayout.LayoutParams(dp(48),dp(46)));}add(root,r);}
 void home(){if(g!=null&&!save()){toast("저장 실패");return;}g=null;settleStart=0;base();
 int actual=getResources().getIdentifier("title_scene","drawable",getPackageName());ImageView hero=new ImageView(this);hero.setScaleType(ImageView.ScaleType.FIT_CENTER);
 if(actual!=0){hero.setImageResource(actual);hero.setAdjustViewBounds(true);root.addView(hero,new LinearLayout.LayoutParams(-1,-2));}
 else {TextView t=label("운명의 도약",36);t.setTextColor(GOLD);t.setShadowLayer(dp(3),0,dp(2),0xff6b400d);add(root,t);add(root,label("◆  F R O G ' S   F A T E  ◆",16));hero.setImageResource(R.drawable.frog_title);root.addView(hero,new LinearLayout.LayoutParams(-1,dp(290)));}
 homeButton("1인플레이",0xffa02032,R.drawable.icon_single,()->enter(true));homeButton("다인전",0xff204c9a,R.drawable.icon_multi,()->enter(false));homeButton("환경설정",0xff126447,R.drawable.icon_gear,()->settings("common"));add(root,label("무료 가상 칩 · 현금 가치 없음  |  v0.2.1",12));}
 void homeButton(String title,int color,int icon,Runnable f){Button b=btn(title,color,f);b.setTextSize(22);Drawable d=getDrawable(icon);d.setBounds(0,0,dp(30),dp(30));b.setCompoundDrawables(d,null,null,null);b.setCompoundDrawablePadding(dp(10));b.setPadding(dp(30),dp(8),dp(30),dp(8));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(59));p.setMargins(dp(15),dp(5),dp(15),dp(5));root.addView(b,p);}
 AtomicFile file(){return new AtomicFile(new File(getFilesDir(),single?"single-v2.bin":"multi-v2.bin"));}
 boolean save(){if(g==null)return true;AtomicFile f=file();FileOutputStream stream=null;try{stream=f.startWrite();ObjectOutputStream o=new ObjectOutputStream(stream);o.writeObject(g);o.flush();f.finishWrite(stream);return true;}catch(Exception e){if(stream!=null)f.failWrite(stream);return false;}}
 Game load(){try(ObjectInputStream o=new ObjectInputStream(file().openRead())){return (Game)o.readObject();}catch(Exception e){return null;}}
 Game.Rules rules(boolean s){String k=s?"s_":"m_";Game.Rules r=new Game.Rules();r.initial=pref.getLong(k+"initial",pref.getLong("initial",10000));r.min=pref.getInt("min",16);r.max=pref.getInt("max",20);r.stay=pref.getInt("stay",20);r.margin=pref.getInt(k+"margin",s?4:6);r.multiple=pref.getInt(k+"multiple",s?20:12);r.cap=pref.getInt(k+"cap",s?3:8);return r;}
 void enter(boolean s){single=s;g=load();if(g==null){if(s)newGame(new String[]{"PLAYER"});else chooseCount();return;}if(s){renderGame();return;}new AlertDialog.Builder(this).setTitle("다인전").setItems(new String[]{"이어하기","새 게임"},(d,w)->{if(w==0)renderGame();else chooseCount();}).setOnCancelListener(d->home()).show();}
 void chooseCount(){new AlertDialog.Builder(this).setTitle("참가 인원").setItems(new String[]{"2인","3인","4인"},(d,w)->names(w+2)).setOnCancelListener(d->home()).show();}
 void names(int n){LinearLayout l=new LinearLayout(this);l.setOrientation(1);EditText[] e=new EditText[n];for(int i=0;i<n;i++){e[i]=new EditText(this);e[i].setSingleLine(true);e[i].setText("PLAYER "+(i+1));l.addView(e[i]);}new AlertDialog.Builder(this).setTitle("참가자 이름").setView(l).setNegativeButton("취소",(d,w)->home()).setPositiveButton("시작",(d,w)->{String[] a=new String[n];for(int i=0;i<n;i++){a[i]=e[i].getText().toString().trim();if(a[i].isEmpty())a[i]="PLAYER "+(i+1);}newGame(a);}).show();}
 void newGame(String[] names){if(g!=null&&single&&g.phase!=Game.Phase.ENDED){renderGame();return;}if(g!=null){try(FileOutputStream f=new FileOutputStream(new File(getFilesDir(),(single?"single-":"multi-")+System.currentTimeMillis()+".archive"));ObjectOutputStream o=new ObjectOutputStream(f)){o.writeObject(g);}catch(Exception e){toast("기존 원장 보존 실패");return;}}g=new Game(names,rules(single),rng);if(!save())toast("저장 실패");focus=60;settleStart=0;renderGame();}
 int speed(){return pref.getInt("speed",1000);}
 boolean chatter(){return pref.getBoolean("chatter",true);}
 boolean hesitate(){return pref.getBoolean("hesitate",true);}
 boolean fake(){return hesitate()&&g!=null&&g.phase==Game.Phase.RUNNING&&g.shown>1&&(g.shown%5==3||g.shown==g.steps-1);}
 long duration(){return speed()+(fake()?speed()*45/100:0);}
 void startTicker(){handler.removeCallbacks(ticker);if(resumed)handler.post(ticker);}
 void renderGame(){base();header("운명의 도약",()->home(),()->settings(single?"s_":"m_"));TextView badge=label(single?"◆  1인플레이  ◆":"◆  다인전  ◆",19);badge.setBackground(frame(single?0xff972c3b:0xff245b96));add(root,badge);status=label("",16);status.setBackground(frame(0xff114639));add(root,status);players=new LinearLayout(this);players.setOrientation(1);add(root,players);turn=label("",16);turn.setTypeface(null,1);add(root,turn);board=new Board(this);root.addView(board,new LinearLayout.LayoutParams(-1,-2));info=label("",12);add(root,info);
 if(g.phase==Game.Phase.BETTING){tray=row();for(long v:DENOMS){final long a=v;View b=new ChipButton(this,v,v==denom,()->{denom=a;renderGame();});LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,dp(52),1);cp.setMargins(dp(1),0,dp(1),0);tray.addView(b,cp);}add(root,tray);LinearLayout r=row();weighted(r,btn("실행취소",0xff852e36,()->{if(!g.undo())toast("회수할 칩이 없습니다.");changed();}));weighted(r,btn("전체회수",0xff245a86,()->{g.clear();changed();}));weighted(r,btn("턴 종료",0xff286849,()->{g.finishTurn();changed();renderGame();}));add(root,r);Button start=btn("모든 참가자 완료 후 게임 시작",0xff565c55,()->{});start.setEnabled(false);add(root,start);}
 else if(g.phase==Game.Phase.READY){if(g.totalBet()==0)add(root,btn("다시 선택",0xff215a93,()->{g.reopen();changed();renderGame();}));else add(root,btn("게임 시작",0xff986719,()->{if(g.start(rng)){if(!save()){toast("저장 실패");return;}hopStart=SystemClock.uptimeMillis();renderGame();}}));}
 else if(g.phase==Game.Phase.RUNNING){add(root,label("도약 진행 중 · 선택 잠금",15));LinearLayout locked=row();for(long v:DENOMS){View chip=new ChipButton(this,v,false,()->{});chip.setAlpha(.48f);locked.addView(chip,new LinearLayout.LayoutParams(0,dp(49),1));}add(root,locked);TextView pending=label("◆  정산 대기  ◆",20);pending.setBackground(frame(0xff31564a));add(root,pending);hopStart=SystemClock.uptimeMillis();startTicker();}
 else if(g.phase==Game.Phase.FINISHED){for(Game.Player p:g.players)add(root,label(p.name+"  "+(p.payout-p.stake>=0?"+":"")+money(p.payout-p.stake)+"   반환 "+money(p.payout),15));add(root,btn("다음 경기",0xff24634d,()->{g.next(rng);focus=60;changed();renderGame();}));}
 else {add(root,label(g.endReason,24));add(root,btn("새 게임",0xff986719,()->{if(single)newGame(new String[]{"PLAYER"});else chooseCount();}));}
 updateHud();}
 void changed(){if(!save())toast("저장 실패");updateHud();if(board!=null)board.invalidate();}
 void updateHud(){if(g==null||status==null)return;status.setText("개구리 자산  "+money(g.frog)+"  |  ROUND "+g.round+"\n도약 "+(g.phase==Game.Phase.RUNNING?g.shown+" / ":"")+g.steps+"회");players.removeAllViews();for(int i=0;i<g.players.length;i+=2){LinearLayout r=row();for(int j=i;j<Math.min(i+2,g.players.length);j++){Game.Player p=g.players[j];TextView v=label(p.name+"\n"+money(p.balance),14);v.setBackground(frame(COLORS[j]));v.setTextSize(16);if(g.phase==Game.Phase.BETTING&&j==g.turn)v.setTextColor(0xffffda74);weighted(r,v);}players.addView(r);}
 turn.setText(g.phase==Game.Phase.BETTING?g.players[g.turn].name+" 차례  ·  배치 "+money(g.players[g.turn].stake):g.phase==Game.Phase.READY?"모든 선택 확정":g.phase==Game.Phase.RUNNING?"개구리 도약 중":g.phase==Game.Phase.ENDED?g.endReason:"정산 완료");
 int t=focus;info.setText(String.format(Locale.US,"(%d,%d)  도착 %.3f%% · 반환 %.2f배\n전체 배치 %s",t%11+1,t/11+1,g.probs[t]*100,g.odds[t]/100.0,money(g.totalBet())));}
 EditText number(LinearLayout l,String title,long value){l.addView(label(title,14));EditText e=new EditText(this);e.setSingleLine(true);e.setInputType(2);e.setText(Long.toString(value));l.addView(e);return e;}
 int intVal(EditText e){return Integer.parseInt(e.getText().toString());}
 void settings(String k){boolean common=k.equals("common");if(g!=null&&g.phase==Game.Phase.RUNNING){toast("도약이 끝난 뒤 설정할 수 있습니다.");return;}Game.Rules r=rules(k.equals("s_"));LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(dp(12),0,dp(12),0);ScrollView sv=new ScrollView(this);sv.addView(l);
 EditText initial=number(l,"새 게임 초기 지급액",common?pref.getLong("initial",10000):r.initial);
 EditText min=common?number(l,"최소 도약 (10~100)",r.min):null,max=common?number(l,"최대 도약 (10~100)",r.max):null,stay=common?number(l,"제자리 확률 % (0~50)",r.stay):null;
 EditText speed=common?number(l,"도약 간격 ms (400~2000)",speed()):null;
 EditText margin=!common?number(l,"마진 % (0~20)",r.margin):null,multiple=!common?number(l,"개구리 자산 배수 (1~100)",r.multiple):null,cap=!common?number(l,"최대 책임 % (1~100)",r.cap):null;
 Switch speech=new Switch(this);speech.setText("개구리 말풍선");speech.setChecked(chatter());Switch fake=new Switch(this);fake.setText("머뭇거림 연출");fake.setChecked(hesitate());if(common){l.addView(speech);l.addView(fake);}
 l.addView(label("자산·이동·배당 설정은 새 게임부터 적용됩니다. 진행 원장은 유지됩니다.",13));
 AlertDialog.Builder b=new AlertDialog.Builder(this).setTitle(common?"공통 환경설정":k.equals("s_")?"1인 전용 설정":"다인전 전용 설정").setView(sv).setNegativeButton("취소",null).setPositiveButton("저장",null);
 if(!common&&!single)b.setNeutralButton("새 다인전",(d,w)->chooseCount());
 AlertDialog dialog=b.create();dialog.setOnShowListener(d->dialog.getButton(-1).setOnClickListener(v->{try{r.initial=Long.parseLong(initial.getText().toString());android.content.SharedPreferences.Editor ed=pref.edit();if(common){r.min=intVal(min);r.max=intVal(max);r.stay=intVal(stay);int sp=intVal(speed);if(sp<400||sp>2000)throw new IllegalArgumentException();r.validate();ed.putLong("initial",r.initial).putInt("min",r.min).putInt("max",r.max).putInt("stay",r.stay).putInt("speed",sp).putBoolean("chatter",speech.isChecked()).putBoolean("hesitate",fake.isChecked());}else{r.margin=intVal(margin);r.multiple=intVal(multiple);r.cap=intVal(cap);r.validate();ed.putLong(k+"initial",r.initial).putInt(k+"margin",r.margin).putInt(k+"multiple",r.multiple).putInt(k+"cap",r.cap);}ed.commit();dialog.dismiss();}catch(Exception e){toast("설정 범위를 확인하세요.");}}));dialog.show();}
 @Override public void onBackPressed(){if(g!=null)home();else super.onBackPressed();}
 final class ChipButton extends View {
 final long value;final boolean selected;final Paint paint=new Paint(3);
 ChipButton(Context c,long v,boolean sel,Runnable action){super(c);value=v;selected=sel;setOnClickListener(w->action.run());setContentDescription(v+" C 칩"+(sel?", 선택됨":""));}
 @Override protected void onDraw(Canvas c){float r=Math.min(getWidth(),getHeight())*.43f;int index=0;for(int i=0;i<DENOMS.length;i++)if(DENOMS[i]==value)index=i;
 int color=RoyalSkin.CHIP_COLORS[index];if(selected){paint.setColor(0xfff7df80);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(dp(2));c.drawCircle(getWidth()/2f,getHeight()/2f,r+dp(2),paint);paint.setStyle(Paint.Style.FILL);}
 RoyalSkin.chip(c,paint,getWidth()/2f,getHeight()/2f,r,color,value>=1000?"1k":Long.toString(value),1,false);}
 }
 final class Board extends View {
  final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);final Drawable body=getDrawable(R.drawable.frog_body),hat=getDrawable(R.drawable.frog_hat),legs=getDrawable(R.drawable.frog_legs);
  Board(Context c){super(c);setContentDescription("11×11 경기장. 칩 선택 후 타일 터치");}
  @Override protected void onMeasure(int w,int h){int a=MeasureSpec.getSize(w);setMeasuredDimension(a,a);}
  float inset(){return dp(17);}float unit(){return (getWidth()-2*inset())/11f;}float xx(int t){return inset()+(t%11+.5f)*unit();}float yy(int t){return inset()+(t/11+.5f)*unit();}
  @Override public boolean onTouchEvent(android.view.MotionEvent e){if(e.getAction()!=MotionEvent.ACTION_UP)return true;if(g.phase!=Game.Phase.BETTING)return true;int x=(int)Math.floor((e.getX()-inset())/unit()),y=(int)Math.floor((e.getY()-inset())/unit());if(x<0||x>=11||y<0||y>=11)return true;focus=y*11+x;if(!g.place(focus,denom))toast("잔액 또는 지급 한도를 확인하세요.");changed();performClick();return true;}
  @Override public boolean performClick(){return super.performClick();}
  void ink(int color){p.setColor(color);p.setStyle(Paint.Style.FILL);p.setShader(null);}
  void text(Canvas c,String s,float x,float y,float size,int color){ink(color);p.setTypeface(Typeface.create("sans-serif-condensed",Typeface.BOLD));p.setTextAlign(Paint.Align.CENTER);p.setTextSize(size);c.drawText(s,x,y,p);}
  void stack(Canvas c,float x,float y,float u,int color,int count,long amount,int id,float alpha){int n=Math.min(5,count);for(int i=0;i<n;i++)RoyalSkin.chip(c,p,x,y-i*u*.063f,u*.205f,color,"",alpha,true);text(c,amount>=1000?String.format(Locale.US,"%.1fk",amount/1000.0):Long.toString(amount),x,y-(n-1)*u*.063f+u*.045f,u*.14f,CREAM);}
  @Override protected void onDraw(Canvas c){super.onDraw(c);float u=unit();RoyalSkin.boardFrame(c,p,getWidth(),getHeight(),inset());for(int i=0;i<11;i++){float a=inset()+(i+.5f)*u;RoyalSkin.coord(c,p,Integer.toString(i+1),a,inset()*.51f,u);RoyalSkin.coord(c,p,Integer.toString(i+1),inset()*.50f,a,u);RoyalSkin.coord(c,p,Integer.toString(i+1),a,getHeight()-inset()*.48f,u);RoyalSkin.coord(c,p,Integer.toString(i+1),getWidth()-inset()*.48f,a,u);}
   int landing=g.path==null?60:g.path[Math.min(g.shown,g.steps)];
   float elapsed=settleStart==0?1:Math.min(1,(SystemClock.uptimeMillis()-settleStart)/1200f);
   for(int t=0;t<121;t++){float x=xx(t),y=yy(t);int col=t%11,row=t/11;int motif=(t==60?0:Math.floorMod(col*7+row*11+col*row,5));int color=t==60?0xffd4aa42:single?RoyalSkin.TILE_COLORS[motif]:((col+row)%2==0?0xffd8d2b6:0xff789884);RoyalSkin.tile(c,p,x,y,u,color,single?motif:-1,t==60);
    if(t==focus||((g.phase==Game.Phase.FINISHED||g.phase==Game.Phase.RUNNING)&&t==landing)){ink(GOLD);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(u*.055f);c.drawRect(x-u*.46f,y-u*.46f,x+u*.46f,y+u*.46f,p);p.setStyle(Paint.Style.FILL);}
    boolean any=false;for(Game.Player a:g.players)if(a.bets[t]>0)any=true;
    if(!any&&g.phase==Game.Phase.BETTING&&t!=60){String val=g.odds[t]==0?"—":String.format(Locale.US,"%.0f×",g.odds[t]/100.0);ink(0x990b2723);c.drawRoundRect(x-u*.43f,y+u*.20f,x+u*.43f,y+u*.43f,u*.06f,u*.06f,p);text(c,val,x,y+u*.37f,u*.17f,CREAM);}
    for(int i=0;i<g.players.length;i++){Game.Player a=g.players[i];if(a.bets[t]<=0)continue;float sx=x+(g.players.length==1?0:((i%2==0)?-.20f:.20f)*u),sy=y+(g.players.length==1?0:((i/2==0)?-.09f:.27f)*u);
      if(g.phase==Game.Phase.FINISHED&&settleStart>0){float f=elapsed*elapsed;if(t!=landing){sx+=(xx(landing)-sx)*f;sy+=(yy(landing)-sy)*f;}else{sy-=u*2*f;}stack(c,sx,sy,u,COLORS[i],a.chips[t],a.bets[t],i,1-elapsed);}
      else if(g.phase!=Game.Phase.FINISHED&&g.phase!=Game.Phase.ENDED)stack(c,sx,sy,u,COLORS[i],a.chips[t],a.bets[t],i,g.phase==Game.Phase.RUNNING?.65f:1f);}
   }
   if(g.path!=null){ink(0x99f5e1a5);p.setStrokeWidth(u*.05f);for(int i=1;i<=g.shown;i++)c.drawLine(xx(g.path[i-1]),yy(g.path[i-1]),xx(g.path[i]),yy(g.path[i]),p);}
   float x=xx(landing),y=yy(landing),lift=0,sq=1,air=0,hatTilt=0,legScale=1;boolean pause=false;
   if(g.phase==Game.Phase.RUNNING&&g.shown<g.steps){float t=Math.min(1,(SystemClock.uptimeMillis()-hopStart)/(float)duration());float wind=fake()?.43f:.19f;pause=t<wind&&fake();
     if(pause){sq=.85f+.1f*(float)Math.sin(t*34);hatTilt=5*(float)Math.sin(t*30);x+=u*.04f*(float)Math.sin(t*35);lift=u*.075f*(float)Math.pow(Math.sin(t*Math.PI/wind),2);}
     else if(t<wind){sq=1-.21f*t/wind;}
     float z=Math.max(0,Math.min(1,(t-wind)/(.88f-wind)));air=z;float ease=z*z*(3-2*z);int dest=g.path[g.shown+1];x+=(xx(dest)-xx(landing))*ease;y+=(yy(dest)-yy(landing))*ease;lift=u*.72f*4*z*(1-z);if(dest%11!=landing%11&&z>0)facing=dest%11>landing%11?1:-1;
     if(z>0&&z<1){sq=1+.13f*(float)Math.sin(z*Math.PI);legScale=1+.24f*(float)Math.sin(z*Math.PI);hatTilt=8*(float)Math.sin(z*Math.PI);}
     if(t>.88f)sq=1-.20f*(float)Math.sin((t-.88f)/.12f*Math.PI);
   }
   ink(0x66000000);float shadow=u*(.34f-.13f*lift/u);c.drawOval(x-shadow,y+u*.20f-shadow*.36f,x+shadow,y+u*.20f+shadow*.36f,p);
   c.save();c.translate(x,y-lift);c.scale(facing/sq,sq);
   int r=(int)(u*.94f);if(sprite!=null){ink(0xffffffff);c.rotate(hatTilt-7*(float)Math.sin(air*Math.PI));float shape=1+.10f*(float)Math.sin(air*Math.PI);c.scale(shape,1/shape);c.drawBitmap(sprite,null,new RectF(-r,-r*.9f,r,r*.77f),p);}
   else {legs.setBounds((int)(-r*legScale),-r,(int)(r*legScale),r);legs.draw(c);body.setBounds(-r,-r,r,r);body.draw(c);c.save();c.rotate(hatTilt,0,-r*.3f);hat.setBounds(-r,-r,r,r);hat.draw(c);c.restore();}c.restore();
   if(g.phase==Game.Phase.RUNNING&&chatter()&&(pause||(g.shown%5==2&&air<.32f))){String s=LINES[(g.shown/2)%LINES.length];bubble(c,s,x,y-lift-u*.8f,u);}
   if(g.phase==Game.Phase.FINISHED&&settleStart>0){float f=(float)Math.sin(Math.PI*elapsed);ink(0xffd87591);p.setStrokeWidth(u*.09f);p.setStrokeCap(Paint.Cap.ROUND);c.drawLine(x,y-u*.13f,x+u*.46f*f,y-u*.45f*f,p);p.setStrokeCap(Paint.Cap.BUTT);bubble(c,"개굴!",x,y-u*.9f,u);}
  }
  void bubble(Canvas c,String s,float x,float y,float u){p.setTextSize(u*.31f);float w=p.measureText(s)+u*.38f;float bx=Math.max(w/2+dp(4),Math.min(getWidth()-w/2-dp(4),x));float by=Math.max(u*.65f,y);ink(0xffffefcf);c.drawRoundRect(bx-w/2,by-u*.53f,bx+w/2,by,u*.13f,u*.13f,p);text(c,s,bx,by-u*.15f,u*.31f,0xff183b2e);}
 }
}
