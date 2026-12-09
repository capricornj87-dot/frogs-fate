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
 static final int[] COLORS={0xffb22f43,0xff2870ba,0xffd7a527,0xff187a44};
 static final long[] DENOMS={1,5,10,50,100,500,1000};
 static final String[] LINES={"나 잡아 봐라, 개굴!","뛴다? 안 뛴다?","모자가 먼저 가겠군!","흠, 표정들이 재밌군.","어이쿠, 발이 꼬였네.","이쪽? 아니, 잠깐!"};
 final SecureRandom rng=new SecureRandom();
 final Handler handler=new Handler(Looper.getMainLooper());
 android.content.SharedPreferences pref;
 Game g; boolean single=true,resumed=false; long denom=10,hopStart,settleStart; int focus=60; float facing=1;
 LinearLayout root,players,tray; TextView status,turn,info; Board board;
 Bitmap sprite; RoyalArt art; boolean settingsOpen=false; android.media.ToneGenerator tone;
 final Runnable ticker=new Runnable(){public void run(){
  if(!resumed||g==null||board==null)return;
  if(g.phase==Game.Phase.RUNNING){long now=SystemClock.uptimeMillis();if(now-hopStart>=duration()){g.advance();landingFeedback();if(!save()){toast("저장 실패: 진행 중지");return;}hopStart=now;if(g.phase==Game.Phase.FINISHED){settleStart=now;updateHud();}else updateHud();}board.invalidate();handler.postDelayed(this,16);}
  else if(g.phase==Game.Phase.FINISHED&&settleStart>0&&SystemClock.uptimeMillis()-settleStart<1300){board.invalidate();handler.postDelayed(this,16);}
  else if(g.phase==Game.Phase.FINISHED&&settleStart>0){settleStart=0;renderGame();}
 }};
 @Override public void onCreate(Bundle b){super.onCreate(b);pref=getSharedPreferences("settings_v2",0);art=new RoyalArt(this);sprite=BitmapFactory.decodeResource(getResources(),R.drawable.frog_hop_sprite);home();}
 @Override protected void onResume(){super.onResume();resumed=true;if(g!=null&&board!=null&&g.phase==Game.Phase.RUNNING){hopStart=SystemClock.uptimeMillis();startTicker();}else if(g!=null&&board!=null&&settleStart>0)startTicker();}
 @Override protected void onPause(){resumed=false;handler.removeCallbacks(ticker);if(g!=null)save();super.onPause();}
 int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
 String money(long n){return String.format(Locale.US,"%,dC",n);}
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
 Drawable frame(int color){return new RoyalSkin.Plate(color,dp(2),dp(12));}
 int dark(int c){return Color.rgb(Color.red(c)*2/3,Color.green(c)*2/3,Color.blue(c)*2/3);}
 TextView label(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextColor(CREAM);t.setTextSize(size);t.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));t.setShadowLayer(dp(1.2f),0,dp(1),0xff092018);t.setGravity(Gravity.CENTER);t.setPadding(dp(4),dp(5),dp(4),dp(5));return t;}
 LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER);return l;}
 void base(){handler.removeCallbacks(ticker);board=null;settingsOpen=false;ScrollView sv=new ScrollView(this);sv.setFillViewport(true);sv.setBackground(new RoyalSkin.Forest());root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(9),dp(7),dp(9),dp(12));sv.addView(root);setContentView(sv);if(Build.VERSION.SDK_INT>=35)sv.setOnApplyWindowInsetsListener((v,i)->{android.graphics.Insets b=i.getInsets(WindowInsets.Type.systemBars());v.setPadding(b.left,b.top,b.right,b.bottom);return i;});}
 Button btn(String s,int color,Runnable f){Button b=new Button(this);b.setAllCaps(false);b.setText(s);b.setTextSize(15);b.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));b.setShadowLayer(dp(1),0,dp(1),0xff281a06);b.setTextColor(CREAM);b.setBackground(frame(color));b.setMinHeight(dp(48));b.setMinimumHeight(dp(48));b.setPadding(dp(3),dp(4),dp(3),dp(4));b.setOnClickListener(v->f.run());return b;}
 void add(LinearLayout l,View v){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(3),0,dp(3));l.addView(v,p);}
 void weighted(LinearLayout l,View v){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(dp(2),dp(2),dp(2),dp(2));l.addView(v,p);}
 void header(String title,Runnable back,Runnable settings){LinearLayout r=row();Button b=btn("‹",0xff185649,back);r.addView(b,new LinearLayout.LayoutParams(dp(48),dp(46)));TextView t=label(title,21);t.setTypeface(null,1);t.setTextColor(GOLD);r.addView(t,new LinearLayout.LayoutParams(0,-2,1));if(settings!=null){ImageButton gear=new ImageButton(this);gear.setImageResource(R.drawable.icon_gear);gear.setScaleType(ImageView.ScaleType.FIT_CENTER);gear.setPadding(dp(9),dp(9),dp(9),dp(9));gear.setBackground(frame(0xff185649));gear.setContentDescription("모드 환경설정");gear.setOnClickListener(v->settings.run());r.addView(gear,new LinearLayout.LayoutParams(dp(48),dp(46)));}add(root,r);}
 void home(){if(g!=null&&!save()){toast("저장 실패");return;}g=null;settleStart=0;base();root.setPadding(0,0,0,0);root.setGravity(Gravity.CENTER_VERTICAL);
  artStrip("title_scene",null,null);artStrip("title_single","1인플레이",()->enter(true));artStrip("title_multi","다인전",()->enter(false));artStrip("title_settings","환경설정",()->settings("common"));artStrip("title_footer",null,null);
  TextView ver=label("v0.3.0  ·  무료 가상 칩 / 현금 가치 없음",11);root.addView(ver);
 }
 void artStrip(String name,String desc,Runnable action){ImageView v=art.image(this,name);v.setAdjustViewBounds(true);v.setScaleType(ImageView.ScaleType.FIT_XY);root.addView(v,new LinearLayout.LayoutParams(-1,-2));if(action!=null){v.setContentDescription(desc);v.setOnClickListener(w->action.run());v.setFocusable(true);v.setOnTouchListener((w,e)->{if(e.getAction()==MotionEvent.ACTION_DOWN)w.setAlpha(.84f);else if(e.getAction()==MotionEvent.ACTION_UP||e.getAction()==MotionEvent.ACTION_CANCEL)w.setAlpha(1f);return false;});}}
 void artHeader(String name,Runnable back,Runnable setting){RoyalArt.Header h=new RoyalArt.Header(this,art,name,back,setting);root.addView(h,new LinearLayout.LayoutParams(-1,-2));}
 void landingFeedback(){if(pref.getBoolean("vibrate",true)&&board!=null)board.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);if(pref.getBoolean("sound",true)){try{if(tone==null)tone=new android.media.ToneGenerator(android.media.AudioManager.STREAM_MUSIC,25);tone.startTone(android.media.ToneGenerator.TONE_PROP_BEEP,35);}catch(RuntimeException ignored){}}}
 @Override protected void onDestroy(){handler.removeCallbacks(ticker);if(tone!=null){tone.release();tone=null;}super.onDestroy();}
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
 void renderGame(){base();root.setPadding(dp(5),0,dp(5),dp(5));artHeader(single?"single_header":"multi_header",()->home(),()->settings(single?"s_":"m_"));
  players=new LinearLayout(this);players.setOrientation(1);add(root,players);status=label("",12);status.setBackground(frame(0xff104637));add(root,status);
  turn=label("",15);turn.setBackground(frame(0xff205a92));add(root,turn);board=new Board(this);root.addView(board,new LinearLayout.LayoutParams(-1,-2));
  info=label("",12);info.setBackground(frame(0xff124637));add(root,info);
  tray=row();tray.setBackground(frame(0xff103e32));tray.setPadding(dp(4),dp(4),dp(4),dp(4));long[] denominations=single?new long[]{1,5,10,50,100,500}:new long[]{10,50,250,1000,5000};
  boolean editable=g.phase==Game.Phase.BETTING;if(editable&&!contains(denominations,denom))denom=denominations[0];
  for(long a:denominations){View b=new ChipButton(this,a,a==denom,()->{if(g.phase==Game.Phase.BETTING){denom=a;for(int i=0;i<tray.getChildCount();i++)tray.getChildAt(i).invalidate();}});b.setEnabled(editable);b.setAlpha(editable?1f:.55f);tray.addView(b,new LinearLayout.LayoutParams(0,dp(single?51:57),1));}add(root,tray);
  TextView total=label("",18);total.setId(9913);total.setBackground(frame(0xff15483b));add(root,total);
  if(g.phase==Game.Phase.BETTING){LinearLayout r=row();weighted(r,btn("↶ 실행취소",0xff852e36,()->{if(!g.undo())toast("회수할 칩이 없습니다.");changed();}));weighted(r,btn("전체회수",0xff245a86,()->{g.clear();changed();}));weighted(r,btn(single?"베팅 종료":"턴 종료",0xff286849,()->{g.finishTurn();changed();renderGame();}));add(root,r);Button start=btn(single?"베팅 종료 후 게임 시작":"모든 플레이어 완료 후 게임 시작",0xff565c55,()->{});start.setEnabled(false);add(root,start);}
  else if(g.phase==Game.Phase.READY){if(g.totalBet()==0)add(root,btn("다시 선택",0xff215a93,()->{g.reopen();changed();renderGame();}));else add(root,btn("◆  게임 시작  ◆",0xffc3902a,()->{if(g.start(rng)){if(!save()){toast("저장 실패");return;}hopStart=SystemClock.uptimeMillis();renderGame();}}));}
  else if(g.phase==Game.Phase.RUNNING){TextView pending=label("개구리 도약 중 · 베팅 잠금",16);pending.setBackground(frame(0xff31564a));add(root,pending);hopStart=SystemClock.uptimeMillis();startTicker();}
  else if(g.phase==Game.Phase.FINISHED){for(Game.Player p:g.players){TextView result=label(p.name+"  "+(p.payout-p.stake>=0?"+":"")+money(p.payout-p.stake)+"  ·  반환 "+money(p.payout),14);result.setBackground(frame(0xff174e3c));add(root,result);}add(root,btn("다음 경기",0xff24634d,()->{g.next(rng);focus=60;changed();renderGame();}));}
  else {add(root,label(g.endReason,24));add(root,btn("새 게임",0xff986719,()->{if(single)newGame(new String[]{"PLAYER"});else chooseCount();}));}
  artStrip(single?"single_footer":"multi_footer",null,null);updateHud();
 }
 boolean contains(long[] a,long v){for(long x:a)if(x==v)return true;return false;}
 View assetCard(String name,long balance,String avatar,int color,boolean active,boolean compact){LinearLayout l=row();l.setBackground(frame(color));l.setPadding(dp(4),dp(4),dp(4),dp(4));ImageView pic=art.image(this,avatar);int size=dp(compact?25:46);l.addView(pic,new LinearLayout.LayoutParams(size,size));LinearLayout col=new LinearLayout(this);col.setOrientation(1);TextView n=label(name,compact?10:13),b=label(money(balance),compact?11:17);n.setPadding(0,0,0,0);b.setPadding(0,0,0,0);b.setTextColor(active?0xffffd968:GOLD);n.setSingleLine(true);b.setSingleLine(true);if(Build.VERSION.SDK_INT>=26){b.setAutoSizeTextTypeUniformWithConfiguration(8,compact?13:18,1,android.util.TypedValue.COMPLEX_UNIT_SP);n.setAutoSizeTextTypeUniformWithConfiguration(8,compact?11:14,1,android.util.TypedValue.COMPLEX_UNIT_SP);}col.addView(n);col.addView(b);l.addView(col,new LinearLayout.LayoutParams(0,-2,1));return l;}
  void changed(){if(!save())toast("저장 실패");updateHud();if(board!=null)board.invalidate();}
 void updateHud(){if(g==null||status==null)return;
  players.removeAllViews();LinearLayout r=row();
  if(single){weighted(r,assetCard("플레이어 자산",g.players[0].balance,"player_avatar",0xff123f32,true,false));weighted(r,assetCard("개구리 자산",g.frog,"frog_avatar",0xff123f32,false,false));}
  else for(int j=0;j<g.players.length;j++){Game.Player p=g.players[j];weighted(r,assetCard(p.name,p.balance,"frog_avatar",COLORS[j],g.phase==Game.Phase.BETTING&&g.turn==j,true));}
  players.addView(r);status.setText((single?"":"개구리 자산  "+money(g.frog)+"   ·   ")+"ROUND "+g.round+"  |  도약 "+(g.phase==Game.Phase.RUNNING?g.shown+" / ":"")+g.steps+"회");
  turn.setText(g.phase==Game.Phase.BETTING?(single?"칩 선택 후 타일 터치":"현재 차례: "+g.players[g.turn].name):g.phase==Game.Phase.READY?"모든 선택 확정":g.phase==Game.Phase.RUNNING?"개구리 도약 중":g.phase==Game.Phase.ENDED?g.endReason:"정산 완료");
  int t=focus;info.setText(String.format(Locale.US,"타일 (%d,%d) · 도착 %.3f%% · 반환 %.2f배",t%11+1,t/11+1,g.probs[t]*100,g.odds[t]/100.0));
  TextView total=root.findViewById(9913);if(total!=null)total.setText((g.phase==Game.Phase.BETTING?"이번 턴 베팅  "+money(g.players[g.turn].stake):"전체 베팅  "+money(g.totalBet())));
 }
 void settings(String k){if(g!=null&&g.phase==Game.Phase.RUNNING){toast("도약이 끝난 뒤 설정할 수 있습니다.");return;}settingsPage(k,false);}
 void closeSettings(){if(g==null)home();else renderGame();}
 LinearLayout section(String title,int color){TextView h=label(title,17);h.setBackground(frame(color));add(root,h);LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(9),dp(6),dp(9),dp(6));panel.setBackground(new RoyalArt.Parchment());add(root,panel);return panel;}
 TextView settingLabel(String title){TextView t=new TextView(this);t.setText(title);t.setTextColor(0xff30250f);t.setTypeface(Typeface.DEFAULT_BOLD);t.setTextSize(13);t.setPadding(dp(4),dp(3),dp(2),dp(3));return t;}
 void line(LinearLayout l){View v=new View(this);v.setBackgroundColor(0x488a6c39);l.addView(v,new LinearLayout.LayoutParams(-1,dp(1)));}
 void numberRow(LinearLayout l,LinkedHashMap<String,EditText> fields,String key,String title,long value,long increment,long min,long max){
  LinearLayout r=row();r.addView(settingLabel(title),new LinearLayout.LayoutParams(0,-2,1.65f));EditText e=new EditText(this);e.setInputType(2);e.setSingleLine(true);e.setTextColor(CREAM);e.setTextSize(14);e.setTypeface(Typeface.DEFAULT_BOLD);e.setGravity(Gravity.CENTER);e.setBackground(frame(0xff254335));e.setPadding(dp(3),0,dp(3),0);e.setText(Long.toString(value));fields.put(key,e);
  Button minus=btn("−",0xffa77a2a,()->adjust(e,-increment,min,max)),plus=btn("+",0xffa77a2a,()->adjust(e,increment,min,max));r.addView(minus,new LinearLayout.LayoutParams(dp(31),dp(38)));LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(0,dp(38),1);ep.setMargins(dp(3),0,dp(3),0);r.addView(e,ep);r.addView(plus,new LinearLayout.LayoutParams(dp(31),dp(38)));l.addView(r);line(l);
 }
 void adjust(EditText e,long delta,long min,long max){try{long v=Long.parseLong(e.getText().toString());e.setText(Long.toString(Math.max(min,Math.min(max,v+delta))));}catch(Exception ex){e.setText(Long.toString(min));}}
 void fixedRow(LinearLayout l,String name,String value){LinearLayout r=row();r.addView(settingLabel(name),new LinearLayout.LayoutParams(0,dp(40),1));TextView t=label(value,13);t.setBackground(frame(0xff294337));r.addView(t,new LinearLayout.LayoutParams(0,dp(34),1));l.addView(r);line(l);}
 void toggleRow(LinearLayout l,LinkedHashMap<String,Switch> switches,String key,String title,boolean value){LinearLayout r=row();r.addView(settingLabel(title),new LinearLayout.LayoutParams(0,dp(40),1));Switch sw=new Switch(this);sw.setTextOn("ON");sw.setTextOff("OFF");sw.setShowText(true);sw.setChecked(value);sw.setThumbTintList(android.content.res.ColorStateList.valueOf(GOLD));sw.setTrackTintList(new android.content.res.ColorStateList(new int[][]{new int[]{android.R.attr.state_checked},new int[]{}},new int[]{0xff197747,0xff746e58}));switches.put(key,sw);r.addView(sw,new LinearLayout.LayoutParams(dp(75),dp(40)));l.addView(r);line(l);}
 long field(LinkedHashMap<String,EditText> a,String key,long fallback){return a.containsKey(key)?Long.parseLong(a.get(key).getText().toString()):fallback;}
 void settingsPage(String k,boolean defaults){base();settingsOpen=true;root.setPadding(dp(5),0,dp(5),dp(4));artHeader("settings_header",()->closeSettings(),null);
  boolean common=k.equals("common");LinkedHashMap<String,EditText> fields=new LinkedHashMap<>();LinkedHashMap<String,Switch> switches=new LinkedHashMap<>();
  if(common){LinearLayout l=section("◆  공통 설정",0xff175b43);numberRow(l,fields,"initial","플레이어 기본 초기 자산",defaults?10000:pref.getLong("initial",10000),1000,1,10000000);fixedRow(l,"보드 크기","11 × 11 · 121칸");numberRow(l,fields,"min","최소 도약 횟수",defaults?16:pref.getInt("min",16),1,10,100);numberRow(l,fields,"max","최대 도약 횟수",defaults?20:pref.getInt("max",20),1,10,100);numberRow(l,fields,"stay","제자리 확률 (%)",defaults?20:pref.getInt("stay",20),5,0,50);numberRow(l,fields,"speed","도약 간격 (ms)",defaults?1000:speed(),100,400,2000);toggleRow(l,switches,"sound","효과음",defaults||pref.getBoolean("sound",true));toggleRow(l,switches,"vibrate","진동",defaults||pref.getBoolean("vibrate",true));toggleRow(l,switches,"chatter","개구리 말풍선",defaults||chatter());toggleRow(l,switches,"hesitate","뛰려다 머뭇거림",defaults||hesitate());toggleRow(l,switches,"trail","도약 잔상",defaults||pref.getBoolean("trail",true));}
  for(boolean mode:new boolean[]{true,false}){String prefix=mode?"s_":"m_";if(!common&&!prefix.equals(k))continue;Game.Rules r=rules(mode);LinearLayout l=section(mode?"1인플레이 기본값":"다인전 기본값",mode?0xff234a8d:0xff623a83);
    if(!common)numberRow(l,fields,prefix+"initial","초기 지급액",defaults?pref.getLong("initial",10000):r.initial,1000,1,10000000);
    numberRow(l,fields,prefix+"multiple","개구리 자산 배수",defaults?(mode?20:12):r.multiple,1,1,100);
    numberRow(l,fields,prefix+"margin",mode?"싱글 마진 (%)":"다인 마진 (%)",defaults?(mode?4:6):r.margin,1,0,20);
    numberRow(l,fields,prefix+"cap","최대 지급 책임 (%)",defaults?(mode?3:8):r.cap,1,1,100);
    fixedRow(l,"자동 저장","매 선택 / 매 도약");
    if(mode)fixedRow(l,"이어하기","현재 원장 자동 복구");else{fixedRow(l,"참가 인원","2 ~ 4인");fixedRow(l,"새 게임 시","전원 자산 초기화");}
  }
  add(root,label("초기 자산·이동·배당은 새 게임부터 적용됩니다. 현재 원장은 보존됩니다.",12));
  LinearLayout buttons=row();weighted(buttons,btn("↻ 기본값 복원",0xff196144,()->settingsPage(k,true)));weighted(buttons,btn("✓ 저장",0xffa22636,()->{try{
    long initial=field(fields,"initial",pref.getLong("initial",10000));int min=(int)field(fields,"min",pref.getInt("min",16)),max=(int)field(fields,"max",pref.getInt("max",20)),stay=(int)field(fields,"stay",pref.getInt("stay",20)),sp=(int)field(fields,"speed",speed());if(initial<1||initial>10000000||sp<400||sp>2000)throw new IllegalArgumentException();
    for(boolean mode:new boolean[]{true,false}){String p=mode?"s_":"m_";Game.Rules rr=rules(mode);rr.initial=field(fields,p+"initial",common?pref.getLong(p+"initial",initial):rr.initial);rr.min=min;rr.max=max;rr.stay=stay;rr.margin=(int)field(fields,p+"margin",rr.margin);rr.multiple=(int)field(fields,p+"multiple",rr.multiple);rr.cap=(int)field(fields,p+"cap",rr.cap);rr.validate();}
    android.content.SharedPreferences.Editor ed=pref.edit();for(Map.Entry<String,EditText> x:fields.entrySet()){long v=Long.parseLong(x.getValue().getText().toString());if(x.getKey().endsWith("initial"))ed.putLong(x.getKey(),v);else ed.putInt(x.getKey(),Math.toIntExact(v));}for(Map.Entry<String,Switch> x:switches.entrySet())ed.putBoolean(x.getKey(),x.getValue().isChecked());if(!ed.commit())throw new IllegalStateException();toast("저장되었습니다.");closeSettings();
  }catch(Exception ex){toast("설정 범위를 확인하세요.");}}));add(root,buttons);
  if(!common&&!single)add(root,btn("새 다인전 시작",0xff285b85,()->chooseCount()));artStrip("settings_footer",null,null);
 }
  @Override public void onBackPressed(){if(settingsOpen)closeSettings();else if(g!=null)home();else super.onBackPressed();}
 final class ChipButton extends View {
 final long value;final Paint paint=new Paint(3);
 ChipButton(Context c,long v,boolean sel,Runnable action){super(c);value=v;setOnClickListener(w->action.run());setContentDescription(v+" C 칩");}
 @Override protected void onDraw(Canvas c){float r=Math.min(getWidth(),getHeight())*.43f;art.drawChip(c,paint,getWidth()/2f,getHeight()/2f,r,value,value==denom);}
 }
  final class Board extends View {
  final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);final Drawable body=getDrawable(R.drawable.frog_body),hat=getDrawable(R.drawable.frog_hat),legs=getDrawable(R.drawable.frog_legs);
  Board(Context c){super(c);setContentDescription("11×11 경기장. 칩 선택 후 타일 터치");}
  @Override protected void onMeasure(int w,int h){int a=MeasureSpec.getSize(w);setMeasuredDimension(a,a);}
  float inset(){return dp(20);}float unit(){return (getWidth()-2*inset())/11f;}float xx(int t){return inset()+(t%11+.5f)*unit();}float yy(int t){return inset()+(t/11+.5f)*unit();}
  @Override public boolean onTouchEvent(android.view.MotionEvent e){if(e.getAction()!=MotionEvent.ACTION_UP)return true;if(g.phase!=Game.Phase.BETTING)return true;int x=(int)Math.floor((e.getX()-inset())/unit()),y=(int)Math.floor((e.getY()-inset())/unit());if(x<0||x>=11||y<0||y>=11)return true;focus=y*11+x;if(!g.place(focus,denom))toast("잔액 또는 지급 한도를 확인하세요.");changed();performClick();return true;}
  @Override public boolean performClick(){return super.performClick();}
  void ink(int color){p.setColor(color);p.setStyle(Paint.Style.FILL);p.setShader(null);}
  void text(Canvas c,String s,float x,float y,float size,int color){ink(color);p.setTypeface(Typeface.create("sans-serif-condensed",Typeface.BOLD));p.setTextAlign(Paint.Align.CENTER);p.setTextSize(size);c.drawText(s,x,y,p);}
  void stack(Canvas c,float x,float y,float u,int color,int count,long amount,int id,float alpha){float r=u*(g.players.length==1?.37f:.22f);art.drawStack(c,p,x,y,r,id,count,alpha);text(c,amount>=1000?String.format(Locale.US,"%.1fk",amount/1000.0):Long.toString(amount),x,y+r*.55f,u*(g.players.length==1?.19f:.14f),CREAM);}
   @Override protected void onDraw(Canvas c){super.onDraw(c);float u=unit();RoyalSkin.boardFrame(c,p,getWidth(),getHeight(),inset());for(int i=0;i<11;i++){float a=inset()+(i+.5f)*u;art.coord(c,p,Integer.toString(i+1),a,inset()*.51f,u,true);art.coord(c,p,Integer.toString(i+1),inset()*.50f,a,u,false);art.coord(c,p,Integer.toString(i+1),a,getHeight()-inset()*.48f,u,true);art.coord(c,p,Integer.toString(i+1),getWidth()-inset()*.48f,a,u,false);}
   int landing=g.path==null?60:g.path[Math.min(g.shown,g.steps)];
   float elapsed=settleStart==0?1:Math.min(1,(SystemClock.uptimeMillis()-settleStart)/1200f);
   for(int t=0;t<121;t++){float x=xx(t),y=yy(t);int col=t%11,row=t/11;art.tile(c,p,x,y,u,col,row,single);
    if(t==focus||((g.phase==Game.Phase.FINISHED||g.phase==Game.Phase.RUNNING)&&t==landing)){ink(GOLD);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(u*.055f);c.drawRect(x-u*.46f,y-u*.46f,x+u*.46f,y+u*.46f,p);p.setStyle(Paint.Style.FILL);}
    boolean any=false;for(Game.Player a:g.players)if(a.bets[t]>0)any=true;
    if(!any&&g.phase==Game.Phase.BETTING&&t==focus){String val=g.odds[t]==0?"—":String.format(Locale.US,"%.1f×",g.odds[t]/100.0);ink(0xcc15382c);c.drawRoundRect(x-u*.46f,y+u*.17f,x+u*.46f,y+u*.46f,u*.06f,u*.06f,p);text(c,val,x,y+u*.38f,u*.19f,CREAM);}
    for(int i=0;i<g.players.length;i++){Game.Player a=g.players[i];if(a.bets[t]<=0)continue;float sx=x+(g.players.length==1?0:((i%2==0)?-.20f:.20f)*u),sy=y+(g.players.length==1?0:((i/2==0)?-.09f:.27f)*u);
      if(g.phase==Game.Phase.FINISHED&&settleStart>0){float f=elapsed*elapsed;if(t!=landing){sx+=(xx(landing)-sx)*f;sy+=(yy(landing)-sy)*f;}else{sy-=u*2*f;}stack(c,sx,sy,u,COLORS[i],a.chips[t],a.bets[t],i,1-elapsed);}
      else if(g.phase!=Game.Phase.FINISHED&&g.phase!=Game.Phase.ENDED)stack(c,sx,sy,u,COLORS[i],a.chips[t],a.bets[t],i,g.phase==Game.Phase.RUNNING?.65f:1f);}
   }
   if(g.path!=null&&pref.getBoolean("trail",true)){ink(0x66fff0a0);p.setStrokeWidth(u*.09f);p.setStrokeCap(Paint.Cap.ROUND);p.setPathEffect(new DashPathEffect(new float[]{u*.18f,u*.14f},0));for(int i=Math.max(1,g.shown-5);i<=g.shown;i++)c.drawLine(xx(g.path[i-1]),yy(g.path[i-1]),xx(g.path[i]),yy(g.path[i]),p);p.setPathEffect(null);p.setStrokeCap(Paint.Cap.BUTT);}
   float x=xx(landing),y=yy(landing),lift=0,air=0;boolean pause=false;int pose=0;float px=x,py=y;float t=0;
   if(g.phase==Game.Phase.RUNNING&&g.shown<g.steps){t=Math.min(1,(SystemClock.uptimeMillis()-hopStart)/(float)duration());float wind=fake()?.40f:.20f;pause=fake()&&t<wind;int dest=g.path[g.shown+1];
     if(dest%11!=landing%11)facing=dest%11>landing%11?1:-1;
     float z=Math.max(0,Math.min(1,(t-wind)/(.84f-wind)));air=z;
     if(t<wind){float a=t/wind;if(pause&&a<.58f){float f=a/.58f;pose=(int)(3*Math.sin(Math.PI*f));lift=u*.07f*(float)Math.sin(Math.PI*f);}else{pose=Math.min(3,(int)(a*4));}}
     else if(t<.84f){pose=4+Math.min(6,(int)(z*7));float travel=z*z*(3-2*z);x=px+(xx(dest)-px)*travel;y=py+(yy(dest)-py)*travel;lift=u*.94f*4*z*(1-z);}
     else {pose=11+Math.min(4,(int)((t-.84f)/.16f*5));x=xx(dest);y=yy(dest);}
   }
   if(g.phase==Game.Phase.RUNNING&&air>0&&air<1&&pref.getBoolean("trail",true)){for(int i=3;i>0;i--){float q=Math.max(0,air-i*.08f),e=q*q*(3-2*q);int dest=g.path[g.shown+1];float gx=px+(xx(dest)-px)*e,gy=py+(yy(dest)-py)*e;art.frog(c,p,gx,gy-u*.94f*4*q*(1-q),u*.91f,facing,4+Math.min(6,(int)(q*7)),.10f*(4-i));}}
   ink(0x66000000);float shadow=u*(.34f-.13f*Math.min(1,lift/u));c.drawOval(x-shadow,y+u*.20f-shadow*.36f,x+shadow,y+u*.20f+shadow*.36f,p);
   art.frog(c,p,x,y-lift,u*1.16f,facing,pose,1f);
    if(g.phase==Game.Phase.RUNNING&&chatter()&&(pause||(g.shown%5==2&&air<.32f))){String s=LINES[(g.shown/2)%LINES.length];bubble(c,s,x,y-lift-u*.8f,u);}
   if(g.phase==Game.Phase.FINISHED&&settleStart>0){float f=(float)Math.sin(Math.PI*elapsed);ink(0xffd87591);p.setStrokeWidth(u*.09f);p.setStrokeCap(Paint.Cap.ROUND);c.drawLine(x,y-u*.13f,x+u*.46f*f,y-u*.45f*f,p);p.setStrokeCap(Paint.Cap.BUTT);bubble(c,"개굴!",x,y-u*.9f,u);}
  }
  void bubble(Canvas c,String s,float x,float y,float u){p.setTextSize(u*.36f);p.setTypeface(Typeface.DEFAULT_BOLD);float w=p.measureText(s)+u*.48f;float bx=Math.max(w/2+dp(4),Math.min(getWidth()-w/2-dp(4),x));float by=Math.max(u*.65f,y);RoyalSkin.plate(c,p,new RectF(bx-w/2,by-u*.63f,bx+w/2,by),0xff8d222c,u*.15f,u*.055f);text(c,s,bx,by-u*.19f,u*.36f,CREAM);}
 }
}
