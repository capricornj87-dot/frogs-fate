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
 Game.Mode selectedMode=Game.Mode.CLASSIC; Game lastReported; int reportedRound=-1; boolean reportedEnd=false;
 Game g; boolean single=true,resumed=false; long denom=10,hopStart,settleStart; int focus=60; float facing=1;
 LinearLayout root,players,tray; TextView status,turn,info; Board board;
 MusicLoop music; int lastCroak=-99,croakRound=-1,reportAudio=0,direction=4; ExportStore exports; Bitmap sprite; RoyalArt art; boolean settingsOpen=false; android.media.ToneGenerator tone;
 final Runnable ticker=new Runnable(){public void run(){
  if(!resumed||g==null||board==null)return;
  if(g.phase==Game.Phase.RUNNING){long now=SystemClock.uptimeMillis();if(croakRound!=g.round){croakRound=g.round;lastCroak=-99;}if(pref.getBoolean("croak",true)&&g.shown-lastCroak>=3&&((chatter()&&(fake()||g.shown%5==2))||g.shown%4==1)){lastCroak=g.shown;if(pref.getBoolean("sound",true)){if(effects==null)effects=new GameAudio(MainActivity.this);effects.play(2,pref.getInt("sfxVolume",50)/100f);}}if(now-hopStart>=duration()){boolean moved=g.path[g.shown]!=g.path[g.shown+1];g.advance();if(moved)landingFeedback();if(!save()){toast("저장 실패: 진행 중지");return;}hopStart=now;if(g.phase==Game.Phase.FINISHED){settleStart=now;updateHud();}else updateHud();}board.invalidate();handler.postDelayed(this,16);}
  else if(g.phase==Game.Phase.FINISHED&&settleStart>0&&SystemClock.uptimeMillis()-settleStart<1300){board.invalidate();handler.postDelayed(this,16);}
  else if(g.phase==Game.Phase.FINISHED&&settleStart>0){settleStart=0;renderGame();}
 }};
 @Override public void onCreate(Bundle b){super.onCreate(b);exports=new ExportStore(this,"classic-export",740,b);pref=getSharedPreferences("settings_v2",0);art=new RoyalArt(this);sprite=BitmapFactory.decodeResource(getResources(),R.drawable.frog_hop_sprite);home();}
 @Override protected void onResume(){super.onResume();resumed=true;if(titleStage!=null)titleStage.active(true);syncMusic();if(g!=null&&board!=null&&g.phase==Game.Phase.RUNNING){hopStart=SystemClock.uptimeMillis();startTicker();}else if(g!=null&&board!=null&&settleStart>0)startTicker();}
 @Override protected void onPause(){resumed=false;if(titleStage!=null)titleStage.active(false);if(music!=null)music.pause();if(effects!=null)effects.stopAll();handler.removeCallbacks(ticker);if(g!=null)save();super.onPause();}
 int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
 String money(long n){return String.format(Locale.US,"%,dC",n);}
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
 Drawable frame(int color){return new RoyalSkin.Plate(color,dp(2),dp(12));}
 int dark(int c){return Color.rgb(Color.red(c)*2/3,Color.green(c)*2/3,Color.blue(c)*2/3);}
 TextView label(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextColor(CREAM);t.setTextSize(size);t.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));t.setShadowLayer(dp(1.2f),0,dp(1),0xff092018);t.setGravity(Gravity.CENTER);t.setPadding(dp(4),dp(5),dp(4),dp(5));return t;}
 LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER);return l;}
 TitleStage titleStage;
 void base(){if(titleStage!=null){titleStage.active(false);titleStage=null;}handler.removeCallbacks(ticker);board=null;settingsOpen=false;ScrollView sv=new ScrollView(this);sv.setFillViewport(true);sv.setBackground(new RoyalSkin.Forest());root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(9),dp(7),dp(9),dp(12));sv.addView(root);setContentView(sv);if(Build.VERSION.SDK_INT>=35)sv.setOnApplyWindowInsetsListener((v,i)->{android.graphics.Insets b=i.getInsets(WindowInsets.Type.systemBars());v.setPadding(b.left,b.top,b.right,b.bottom);return i;});}
 Button btn(String s,int color,Runnable f){return RoyalUI.button(this,s,color,f);}
 void add(LinearLayout l,View v){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(3),0,dp(3));l.addView(v,p);}
 void weighted(LinearLayout l,View v){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(dp(2),dp(2),dp(2),dp(2));l.addView(v,p);}
 void header(String title,Runnable back,Runnable settings){LinearLayout r=row();Button b=btn("‹",0xff185649,back);r.addView(b,new LinearLayout.LayoutParams(dp(48),dp(46)));TextView t=label(title,21);t.setTypeface(null,1);t.setTextColor(GOLD);r.addView(t,new LinearLayout.LayoutParams(0,-2,1));if(settings!=null){ImageButton gear=new ImageButton(this);gear.setImageResource(R.drawable.icon_gear);gear.setScaleType(ImageView.ScaleType.FIT_CENTER);gear.setPadding(dp(9),dp(9),dp(9),dp(9));gear.setBackground(RoyalUI.background(this,RoyalUI.GREEN));gear.setContentDescription("모드 환경설정");gear.setOnClickListener(v->settings.run());r.addView(gear,new LinearLayout.LayoutParams(dp(48),dp(46)));}add(root,r);}
 void syncMusic(){if(!resumed)return;if(!pref.getBoolean("music",true)){if(music!=null)music.pause();return;}if(music==null)music=new MusicLoop(this);music.scene(reportAudio>0?SceneScore.REPORT:settingsOpen?SceneScore.SETTINGS:board==null?SceneScore.HOME:g.mode()==Game.Mode.CLOSEST?SceneScore.CLOSEST:g.mode()==Game.Mode.HIDDEN?SceneScore.HIDDEN:SceneScore.CLASSIC);music.volume(pref.getInt("musicVolume",50)/100f);music.play();}
 void home(){if(g!=null&&!save()){toast("저장 실패");return;}g=null;settleStart=0;base();root.setPadding(0,0,0,0);root.setGravity(Gravity.TOP);
  titleStage=new TitleStage(this,art,pref.getBoolean("titleMotion",true),chatter());root.addView(titleStage,new LinearLayout.LayoutParams(-1,-2));titleStage.active(resumed);
  homeButton("1인플레이",RoyalUI.RED,()->chooseMode(true));
  homeButton("다인전",RoyalUI.BLUE,()->chooseMode(false));
  homeButton("추가 게임 · 개구리 대전",RoyalUI.GOLD,()->extraModes());
  homeButton("환경설정",RoyalUI.GREEN,()->settings("common"));
  homeButton("경기 기록 · 리포트",RoyalUI.BLUE,()->historyBrowser());
  homeButton("게임 방법",RoyalUI.GREEN,()->help());
  homeButton("제작 및 음원 정보",RoyalUI.GREEN,()->audioCredits());
  TextView ornament=label("━━  ◆  ━━",18);ornament.setTextColor(GOLD);add(root,ornament);
  TextView ver=label("v0.6.4  ·  무료 가상 칩 / 현금 가치 없음",11);root.addView(ver);syncMusic();
 }
 void homeButton(String title,int color,Runnable action){Button b=btn(title,color,action);b.setTextSize(18);b.setMinHeight(dp(54));b.setMinimumHeight(dp(54));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(dp(24),dp(4),dp(24),dp(4));root.addView(b,p);}
 void audioCredits(){LinearLayout l=column();TextView creator=label("제작 · 조준영",20);creator.setTextColor(GOLD);add(l,creator);add(l,label("Instagram @krj_s",15));String s="원본 일러스트 및 자체 작곡 · FROG'S FATE";try(InputStream in=getAssets().open("audio/credits.txt")){ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] b=new byte[4096];for(int n;(n=in.read(b))!=-1;)out.write(b,0,n);s+="\n\n"+out.toString("UTF-8");}catch(Exception ignored){}add(l,label(s,13));Dialog d=panel("제작 및 음원 정보",l);add(l,btn("닫기",0xff24594a,d::dismiss));}
 void extraModes(){ModeGuide.select(this,"추가 게임 · 개구리 대전",new int[]{3,4,5,6,7},i->{Intent intent=new Intent(this,ArenaActivity.class);intent.putExtra("mode",i-3);startActivity(intent);});}
 void artStrip(String name,String desc,Runnable action){ImageView v=art.image(this,name);v.setAdjustViewBounds(true);v.setScaleType(ImageView.ScaleType.FIT_XY);root.addView(v,new LinearLayout.LayoutParams(-1,-2));if(action!=null){v.setContentDescription(desc);v.setOnClickListener(w->action.run());v.setFocusable(true);v.setOnTouchListener((w,e)->{if(e.getAction()==MotionEvent.ACTION_DOWN)w.animate().scaleX(.97f).scaleY(.94f).alpha(.88f).setDuration(90).start();else if(e.getAction()==MotionEvent.ACTION_UP||e.getAction()==MotionEvent.ACTION_CANCEL)w.animate().scaleX(1).scaleY(1).alpha(1).setDuration(100).start();return false;});}}
 void artHeader(String name,Runnable back,Runnable setting){RoyalArt.Header h=new RoyalArt.Header(this,art,name,back,setting);root.addView(h,new LinearLayout.LayoutParams(-1,-2));}
 GameAudio effects;void playCue(int id,int ms){if(!pref.getBoolean("sound",true))return;if(effects==null)effects=new GameAudio(MainActivity.this);effects.play(id==android.media.ToneGenerator.TONE_PROP_ACK?0:1,pref.getInt("sfxVolume",50)/100f);}
 void landingFeedback(){if(pref.getBoolean("vibrate",true)&&board!=null)board.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);playCue(android.media.ToneGenerator.TONE_PROP_BEEP,35);}
 @Override protected void onDestroy(){handler.removeCallbacks(ticker);if(tone!=null){tone.release();tone=null;}if(music!=null){music.release();music=null;}if(effects!=null){effects.release();effects=null;}super.onDestroy();}
  AtomicFile file(){return new AtomicFile(new File(getFilesDir(),(single?"single":"multi")+(selectedMode==Game.Mode.CLASSIC?"-v2.bin":"-"+selectedMode.name()+".bin")));}
 boolean save(){if(g==null)return true;AtomicFile f=file();FileOutputStream stream=null;try{stream=f.startWrite();ObjectOutputStream o=new ObjectOutputStream(stream);o.writeObject(g);o.flush();f.finishWrite(stream);return true;}catch(Exception e){if(stream!=null)f.failWrite(stream);return false;}}
 Game load(){try(ObjectInputStream o=new ObjectInputStream(file().openRead())){return (Game)o.readObject();}catch(Exception e){return null;}}
 Game.Rules rules(boolean s){String k=s?"s_":"m_";Game.Rules r=new Game.Rules();r.initial=pref.getLong(k+"initial",pref.getLong("initial",10000));r.min=pref.getInt("min",16);r.max=pref.getInt("max",20);r.stay=pref.getInt("stay",20);r.margin=pref.getInt(k+"margin",s?4:6);r.multiple=pref.getInt(k+"multiple",s?20:12);r.cap=pref.getInt(k+"cap",s?3:8);r.entry=pref.getInt("entry",500);r.roundLimit=pref.getInt("roundLimit",0);return r;}
 String modeName(){return selectedMode==Game.Mode.CLOSEST?"운명의 한 점":selectedMode==Game.Mode.HIDDEN?"운명의 등장":"클래식";}
 Dialog panel(String title,LinearLayout content){return RoyalUI.panel(this,title,content);}
 LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
 void menu(String title,String[] options,java.util.function.IntConsumer action,Runnable cancel){RoyalUI.menu(this,title,options,action,cancel);}
 void chooseMode(boolean s){ModeGuide.select(this,s?"1인 플레이":"다인전",s?new int[]{0,2}:new int[]{0,1,2},i->{selectedMode=Game.Mode.values()[i];enter(s);});}
 void enter(boolean s){single=s;g=load();if(g==null){if(s)newGame(new String[]{"PLAYER"});else chooseCount();return;}menu(modeName(),new String[]{"이어하기","새 게임"},w->{if(w==0)renderGame();else if(s){if(g.phase!=Game.Phase.ENDED){menu("새 게임 시작",new String[]{"현재 경기 보관 후 새 게임"},i->newGame(new String[]{"PLAYER"}),()->renderGame());}else newGame(new String[]{"PLAYER"});}else chooseCount();},()->home());}
 void chooseCount(){menu("참가 인원",new String[]{"2인","3인","4인"},w->names(w+2),()->home());}
 void names(int n){LinearLayout l=new LinearLayout(this);l.setOrientation(1);EditText[] e=new EditText[n];for(int i=0;i<n;i++){e[i]=new EditText(this);e[i].setSingleLine(true);e[i].setText("PLAYER "+(i+1));RoyalUI.styleName(e[i]);RoyalUI.add(l,e[i]);}Dialog d=panel("참가자 이름",l);add(l,btn("취소",0xff694035,()->{d.dismiss();home();}));add(l,btn("시작",0xff286849,()->{d.dismiss();String[] a=new String[n];for(int i=0;i<n;i++){a[i]=e[i].getText().toString().trim();if(a[i].isEmpty())a[i]="PLAYER "+(i+1);}newGame(a);}));}
 void newGame(String[] names){if(g!=null){try(FileOutputStream f=new FileOutputStream(new File(getFilesDir(),(single?"single-":"multi-")+System.currentTimeMillis()+".archive"));ObjectOutputStream o=new ObjectOutputStream(f)){o.writeObject(g);}catch(Exception e){toast("기존 원장 보존 실패");return;}}g=new Game(names,rules(single),rng,selectedMode);if(!save())toast("저장 실패");focus=60;settleStart=0;direction=4;croakRound=-1;lastCroak=-99;renderGame();}
 int speed(){return pref.getInt("speed",1000);}
 boolean chatter(){return pref.getBoolean("chatter",true);}
 boolean hesitate(){return pref.getBoolean("hesitate",true);}
 boolean fake(){return hesitate()&&g!=null&&g.phase==Game.Phase.RUNNING&&g.shown>1&&(g.shown%5==3||g.shown==g.steps-1);}
 long duration(){return speed()+(fake()?speed()*45/100:0);}
 void startTicker(){handler.removeCallbacks(ticker);if(resumed)handler.post(ticker);}
 void renderGame(){base();root.setPadding(dp(5),0,dp(5),dp(5));artHeader(single?"single_header":"multi_header",()->home(),()->settings(single?"s_":"m_"));if(g.mode()!=Game.Mode.CLASSIC)add(root,label(modeName(),14));if(g.mode()==Game.Mode.HIDDEN&&g.path==null)add(root,label("등장 전 참고 배율 · 최대 500배 · 불가능한 선택은 환급",12));
  LinearLayout boardTools=row();boardTools.addView(btn("게임 규칙",RoyalUI.NEUTRAL,()->ModeGuide.detail(this,g.mode().ordinal(),null)),new LinearLayout.LayoutParams(0,-2,1));boardTools.addView(btn("보드 확대 초기화",RoyalUI.NEUTRAL,()->{if(board!=null)board.resetZoom();}),new LinearLayout.LayoutParams(0,-2,1));add(root,boardTools);
  players=new LinearLayout(this);players.setOrientation(1);add(root,players);status=label("",12);status.setBackground(frame(0xff104637));add(root,status);
  turn=label("",15);turn.setBackground(frame(0xff205a92));add(root,turn);board=new Board(this);root.addView(board,new LinearLayout.LayoutParams(-1,-2));syncMusic();
  info=label("",12);info.setBackground(frame(0xff124637));add(root,info);
  tray=row();tray.setBackground(frame(0xff103e32));tray.setPadding(dp(4),dp(4),dp(4),dp(4));long[] denominations=g.mode()==Game.Mode.CLOSEST?new long[]{g.entry()}:single?new long[]{1,5,10,50,100,500}:new long[]{1,10,50,250,1000,5000};
  boolean editable=g.phase==Game.Phase.BETTING;if(editable&&!contains(denominations,denom))denom=denominations[0];
  for(long a:denominations){View b=new ChipButton(this,a,a==denom,()->{if(g.phase==Game.Phase.BETTING){denom=a;for(int i=0;i<tray.getChildCount();i++)tray.getChildAt(i).invalidate();}});b.setEnabled(editable);b.setAlpha(editable?1f:.55f);tray.addView(b,new LinearLayout.LayoutParams(0,dp(single?51:57),1));}add(root,tray);
  TextView total=label("",18);total.setId(9913);total.setBackground(frame(0xff15483b));add(root,total);
  if(g.phase==Game.Phase.BETTING){LinearLayout r=row();weighted(r,btn("↶ 실행취소",0xff852e36,()->{if(!g.undo())toast("회수할 칩이 없습니다.");changed();}));weighted(r,btn("전체회수",0xff245a86,()->{g.clear();changed();}));weighted(r,btn(single?"베팅 종료":"턴 종료",0xff286849,()->{if(g.mode()==Game.Mode.CLOSEST&&g.players[g.turn].stake!=g.entry()){toast("먼저 타일 하나를 선택하세요.");return;}g.finishTurn();changed();renderGame();}));add(root,r); }
  else if(g.phase==Game.Phase.READY){if(g.totalBet()==0)add(root,btn("다시 선택",0xff215a93,()->{g.reopen();changed();renderGame();}));else add(root,btn(g.mode()==Game.Mode.HIDDEN?"개구리 등장 · 배율 확정":"◆  게임 시작  ◆",0xffc3902a,()->{if(g.mode()==Game.Mode.HIDDEN?g.reveal(rng):g.start(rng)){if(!save()){toast("저장 실패");return;}hopStart=SystemClock.uptimeMillis();renderGame();}}));}
  else if(g.phase==Game.Phase.REVEALED){add(root,label("등장 위치 "+coord(g.path[0])+" · 배율 확정 · 최대 500배 · 도착 불가 선택 환급",13));add(root,btn("도약 시작",0xff286849,()->{if(g.start(rng)){changed();renderGame();}}));}
  else if(g.phase==Game.Phase.RUNNING){TextView pending=label("개구리 도약 중 · 베팅 잠금",16);pending.setBackground(frame(0xff31564a));add(root,pending);hopStart=SystemClock.uptimeMillis();startTicker();}
  else if(g.phase==Game.Phase.FINISHED){for(Game.Player p:g.players){TextView result=label(p.name+"  "+(p.payout-p.stake>=0?"+":"")+money(p.payout-p.stake)+"  ·  반환 "+money(p.payout),14);result.setBackground(frame(0xff174e3c));add(root,result);}add(root,btn("라운드 리포트",0xff24634d,()->report(false)));add(root,btn("다음 라운드",0xff24634d,()->nextRound()));add(root,btn("경기 종료 · 종합 리포트",0xff694035,()->report(true)));}
  else {add(root,label(g.endReason,24));add(root,btn("종합 리포트",0xff24634d,()->report(true)));add(root,btn("새 게임",0xff986719,()->{if(single)newGame(new String[]{"PLAYER"});else chooseCount();}));}
  updateHud();if(g!=lastReported){lastReported=g;reportedRound=-1;reportedEnd=false;}if(g.phase==Game.Phase.FINISHED&&reportedRound!=g.round&&pref.getBoolean("roundReport",true)){reportedRound=g.round;handler.post(()->{if(g!=null&&g.phase==Game.Phase.FINISHED&&board!=null)report(false);});}else if(g.phase==Game.Phase.ENDED&&!reportedEnd&&pref.getBoolean("endReport",true)){reportedEnd=true;handler.post(()->{if(g!=null&&g.phase==Game.Phase.ENDED&&board!=null)report(true);});}
 }
 void nextRound(){g.next(rng);focus=60;changed();renderGame();}
 String coord(int t){return "("+(t%11+1)+","+(t/11+1)+")";}
 void report(boolean all){if(g==null)return;new ReportUI(this,g).show(all?null:g.history.isEmpty()?null:g.history.get(g.history.size()-1),true);}
 void oldReport(boolean all){if(g==null)return;LinearLayout l=column();Game.Record r=g.history.isEmpty()?null:g.history.get(g.history.size()-1);
  if(all){add(l,label("완료 라운드 "+g.history.size()+"회",18));for(Game.Player p:g.players){int i=Arrays.asList(g.players).indexOf(p);long stake=0,payout=0,peak=g.rules.initial;double mdd=0;for(Game.Record a:g.history){stake+=a.stakes[i];payout+=a.payouts[i];peak=Math.max(peak,a.balances[i]);mdd=Math.max(mdd,(peak-a.balances[i])/(double)Math.max(1,peak));}add(l,label(p.name+" · "+money(p.balance)+"\n누적 순손익 "+money(payout-stake)+" · 최대 낙폭 "+String.format(Locale.US,"%.1f%%",100*mdd),15));}
   if(!g.history.isEmpty()){add(l,new EquityView(this));}
  }else if(r!=null){int stay=0;Set<Integer> visited=new HashSet<>();for(int j=0;j<r.path.length;j++){visited.add(r.path[j]);if(j>0&&r.path[j]==r.path[j-1])stay++;}add(l,label("출발 "+coord(r.path[0])+"  →  착지 "+coord(r.tile)+"\n이동 "+(r.steps-stay)+" · 정지 "+stay+" · 방문 "+visited.size(),16));if(g.mode()!=Game.Mode.CLOSEST)add(l,label(String.format(Locale.US,"도착 %.3f%% · 반환 %.2f배",g.probs[r.tile]*100,g.odds[r.tile]/100.0),14));for(int i=0;i<g.players.length;i++){String extra="";if(g.mode()==Game.Mode.CLOSEST){for(int t=0;t<Game.CELLS;t++)if(g.players[i].bets[t]>0)extra=" · 거리 "+String.format(Locale.US,"%.2f",Math.sqrt(Game.distance2(t,r.tile)));}add(l,label(g.players[i].name+extra+"\n참가 "+money(r.stakes[i])+" / 반환 "+money(r.payouts[i])+" / 순손익 "+money(r.payouts[i]-r.stakes[i]),14));}add(l,new PathView(this,r.path));}
  Dialog d=panel(all?"전체 경기 리포트":"ROUND "+g.round+" 리포트",l);
  add(l,btn("닫기",0xff24594a,()->d.dismiss()));
  if(!all&&g.phase==Game.Phase.FINISHED)add(l,btn("다음 라운드",0xff286849,()->{d.dismiss();nextRound();}));
  if(all&&g.phase==Game.Phase.FINISHED)add(l,btn("경기 종료 확정",0xff694035,()->{d.dismiss();g.phase=Game.Phase.ENDED;g.endReason="플레이어 종료";reportedEnd=true;changed();renderGame();}));
 }
 final class EquityView extends View{Paint p=new Paint(3);EquityView(Context c){super(c);setMinimumHeight(dp(150));}protected void onDraw(Canvas c){if(g==null||g.history.isEmpty())return;long max=g.rules.initial;for(Game.Record a:g.history)for(long v:a.balances)max=Math.max(max,v);float w=getWidth()-dp(16),h=getHeight()-dp(16);for(int i=0;i<g.players.length;i++){p.setColor(COLORS[i]);p.setStrokeWidth(dp(2));float x=dp(8),y=dp(8)+h*(1-g.rules.initial/(float)max);int j=0;for(Game.Record a:g.history){float nx=dp(8)+w*(++j)/(float)g.history.size(),ny=dp(8)+h*(1-a.balances[i]/(float)max);c.drawLine(x,y,nx,ny,p);x=nx;y=ny;}}}}
 final class PathView extends View{Paint p=new Paint(3);int[] path;PathView(Context c,int[] a){super(c);path=a.clone();setMinimumHeight(dp(190));}protected void onDraw(Canvas c){float u=Math.min(getWidth(),getHeight())/11f,o=(getWidth()-u*11)/2; p.setColor(0xff346352);p.setStrokeWidth(1);for(int k=0;k<=11;k++){c.drawLine(o+k*u,0,o+k*u,11*u,p);c.drawLine(o,k*u,o+11*u,k*u,p);}p.setColor(GOLD);p.setStrokeWidth(dp(2));for(int k=1;k<path.length;k++){int a=path[k-1],b=path[k];c.drawLine(o+(a%11+.5f)*u,(a/11+.5f)*u,o+(b%11+.5f)*u,(b/11+.5f)*u,p);}int t=path[path.length-1];c.drawCircle(o+(t%11+.5f)*u,(t/11+.5f)*u,u*.3f,p);}}
 boolean contains(long[] a,long v){for(long x:a)if(x==v)return true;return false;}
 View assetCard(String name,long balance,String avatar,int color,boolean active,boolean compact){LinearLayout l=row();l.setBackground(frame(color));l.setPadding(dp(4),dp(4),dp(4),dp(4));ImageView pic=art.image(this,avatar);int size=dp(compact?25:46);if(compact){pic.setColorFilter(color,PorterDuff.Mode.MULTIPLY);pic.setContentDescription(name);}l.addView(pic,new LinearLayout.LayoutParams(size,size));LinearLayout col=new LinearLayout(this);col.setOrientation(1);TextView n=label(name,compact?10:13),b=label(money(balance),compact?11:17);n.setPadding(0,0,0,0);b.setPadding(0,0,0,0);b.setTextColor(active?0xffffd968:GOLD);n.setSingleLine(true);b.setSingleLine(true);if(Build.VERSION.SDK_INT>=26){b.setAutoSizeTextTypeUniformWithConfiguration(8,compact?13:18,1,android.util.TypedValue.COMPLEX_UNIT_SP);n.setAutoSizeTextTypeUniformWithConfiguration(8,compact?11:14,1,android.util.TypedValue.COMPLEX_UNIT_SP);}col.addView(n);col.addView(b);l.addView(col,new LinearLayout.LayoutParams(0,-2,1));return l;}
  void changed(){if(!save())toast("저장 실패");updateHud();if(board!=null)board.invalidate();}
 void updateHud(){if(g==null||status==null)return;
  players.removeAllViews();LinearLayout r=row();
  if(single){weighted(r,assetCard("플레이어 자산",g.players[0].balance,"player_avatar",0xff123f32,true,false));weighted(r,assetCard("개구리 자산",g.frog,"frog_avatar",0xff123f32,false,false));}
  else for(int j=0;j<g.players.length;j++){Game.Player p=g.players[j];weighted(r,assetCard(p.name,p.balance,"player_avatar",COLORS[j],g.phase==Game.Phase.BETTING&&g.turn==j,true));}
  players.addView(r);status.setText((single?"":g.mode()==Game.Mode.CLOSEST?"공동 상금 "+money(g.totalBet())+" · ":"개구리 자산  "+money(g.frog)+"   ·   ")+"ROUND "+g.round+"  |  도약 "+(g.phase==Game.Phase.RUNNING?g.shown+" / ":"")+g.steps+"회");
  turn.setText(g.phase==Game.Phase.BETTING?(single?"칩 선택 후 타일 터치":"현재 차례: "+g.players[g.turn].name):g.phase==Game.Phase.READY?"모든 선택 확정":g.phase==Game.Phase.REVEALED?"개구리 등장 · 확정 배율":g.phase==Game.Phase.RUNNING?"개구리 도약 중":g.phase==Game.Phase.ENDED?g.endReason:"정산 완료");
  int t=focus;info.setText(g.mode()==Game.Mode.CLOSEST?"타일 "+coord(t)+" · 동일 참가액 "+money(g.entry()):String.format(Locale.US,"타일 (%d,%d) · %.3f%% · %s %.2f배",t%11+1,t/11+1,g.probs[t]*100,g.mode()==Game.Mode.HIDDEN&&g.path==null?"참고":"반환",g.odds[t]/100.0));
  TextView total=root.findViewById(9913);if(total!=null)total.setText((g.phase==Game.Phase.BETTING?"이번 턴 베팅  "+money(g.players[g.turn].stake):"전체 베팅  "+money(g.totalBet())));
 }
 void historyBrowser(){menu("경기 기록",new String[]{"기존 게임 리포트","추가 게임 리포트"},i->{if(i==0)new ReportUI(this,null).browse();else{Intent intent=new Intent(this,ArenaActivity.class);intent.putExtra("history",true);startActivity(intent);}},null);}
 void help(){ModeGuide.index(this);}
 void exportFile(String name,String mime,byte[] bytes){if(!exports.begin(name,mime,bytes))toast("진행 중인 저장이 있거나 저장 앱 실행 실패");}
 @Override protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);exports.state(b);}
 @Override protected void onActivityResult(int req,int result,Intent data){super.onActivityResult(req,result,data);int status=exports.finish(req,result,data);if(status>=0)toast(status==1?"파일 저장 완료":"파일 저장 실패");}
 void settings(String k){if(g!=null&&g.phase==Game.Phase.RUNNING){toast("도약이 끝난 뒤 설정할 수 있습니다.");return;}settingsPage(k,false);}
 void closeSettings(){if(g==null)home();else renderGame();}
 LinearLayout section(String title,int color){TextView h=label(title,17);h.setBackground(frame(color));add(root,h);LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(9),dp(6),dp(9),dp(6));panel.setBackground(new RoyalArt.Parchment());add(root,panel);return panel;}
 TextView settingLabel(String title){TextView t=new TextView(this);t.setText(title);t.setTextColor(0xff30250f);t.setTypeface(Typeface.DEFAULT_BOLD);t.setTextSize(13);t.setPadding(dp(4),dp(3),dp(2),dp(3));return t;}
 void line(LinearLayout l){View v=new View(this);v.setBackgroundColor(0x488a6c39);l.addView(v,new LinearLayout.LayoutParams(-1,dp(1)));}
 void numberRow(LinearLayout l,LinkedHashMap<String,EditText> fields,String key,String title,long value,long increment,long min,long max){
  LinearLayout r=row();r.addView(settingLabel(title),new LinearLayout.LayoutParams(0,-2,1.65f));EditText e=new EditText(this);e.setInputType(2);e.setSingleLine(true);e.setTextColor(CREAM);e.setTextSize(14);e.setTypeface(Typeface.DEFAULT_BOLD);e.setGravity(Gravity.CENTER);e.setBackground(frame(0xff254335));e.setPadding(dp(3),0,dp(3),0);e.setText(Long.toString(value));fields.put(key,e);
  Button minus=btn("−",0xffa77a2a,()->adjust(e,-increment,min,max)),plus=btn("+",0xffa77a2a,()->adjust(e,increment,min,max));r.addView(minus,new LinearLayout.LayoutParams(dp(48),dp(48)));LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(0,dp(48),1);ep.setMargins(dp(3),0,dp(3),0);r.addView(e,ep);r.addView(plus,new LinearLayout.LayoutParams(dp(48),dp(48)));l.addView(r);line(l);
 }
 void adjust(EditText e,long delta,long min,long max){try{long v=Long.parseLong(e.getText().toString());e.setText(Long.toString(Math.max(min,Math.min(max,v+delta))));}catch(Exception ex){e.setText(Long.toString(min));}}
 void fixedRow(LinearLayout l,String name,String value){LinearLayout r=row();r.addView(settingLabel(name),new LinearLayout.LayoutParams(0,dp(40),1));TextView t=label(value,13);t.setBackground(frame(0xff294337));r.addView(t,new LinearLayout.LayoutParams(0,dp(34),1));l.addView(r);line(l);}
 void toggleRow(LinearLayout l,LinkedHashMap<String,Switch> switches,String key,String title,boolean value){LinearLayout r=row();r.addView(settingLabel(title),new LinearLayout.LayoutParams(0,dp(40),1));Switch sw=new Switch(this);sw.setTextOn("ON");sw.setTextOff("OFF");sw.setShowText(true);sw.setChecked(value);sw.setThumbTintList(android.content.res.ColorStateList.valueOf(GOLD));sw.setTrackTintList(new android.content.res.ColorStateList(new int[][]{new int[]{android.R.attr.state_checked},new int[]{}},new int[]{0xff197747,0xff746e58}));switches.put(key,sw);r.addView(sw,new LinearLayout.LayoutParams(dp(75),dp(40)));l.addView(r);line(l);}
 long field(LinkedHashMap<String,EditText> a,String key,long fallback){return a.containsKey(key)?Long.parseLong(a.get(key).getText().toString()):fallback;}
 void settingsPage(String k,boolean defaults){base();settingsOpen=true;syncMusic();root.setPadding(dp(5),0,dp(5),dp(4));artHeader("settings_header",()->closeSettings(),null);
  boolean common=k.equals("common");LinkedHashMap<String,EditText> fields=new LinkedHashMap<>();LinkedHashMap<String,Switch> switches=new LinkedHashMap<>();
  if(common){LinearLayout l=section("◆  공통 설정",0xff175b43);numberRow(l,fields,"initial","플레이어 기본 초기 자산",defaults?10000:pref.getLong("initial",10000),1000,1,10000000);fixedRow(l,"보드 크기","11 × 11 · 121칸");numberRow(l,fields,"min","최소 도약 횟수",defaults?16:pref.getInt("min",16),1,10,100);numberRow(l,fields,"max","최대 도약 횟수",defaults?20:pref.getInt("max",20),1,10,100);numberRow(l,fields,"stay","제자리 확률 (%)",defaults?20:pref.getInt("stay",20),5,0,50);numberRow(l,fields,"speed","도약 간격 (ms)",defaults?1000:speed(),100,400,2000);numberRow(l,fields,"entry","한 점 모드 참가액",defaults?500:pref.getInt("entry",500),50,1,10000000);numberRow(l,fields,"roundLimit","경기 라운드 수 (0=제한 없음)",defaults?0:pref.getInt("roundLimit",0),5,0,1000);numberRow(l,fields,"musicVolume","배경음악 음량 (%)",defaults?50:pref.getInt("musicVolume",50),10,0,100);numberRow(l,fields,"sfxVolume","효과음 음량 (%)",defaults?50:pref.getInt("sfxVolume",50),10,0,100);toggleRow(l,switches,"roundReport","라운드 리포트 자동 표시",defaults||pref.getBoolean("roundReport",true));toggleRow(l,switches,"endReport","종합 리포트 자동 표시",defaults||pref.getBoolean("endReport",true));toggleRow(l,switches,"music","배경음악",defaults||pref.getBoolean("music",true));toggleRow(l,switches,"sound","효과음",defaults||pref.getBoolean("sound",true));toggleRow(l,switches,"vibrate","진동",defaults||pref.getBoolean("vibrate",true));toggleRow(l,switches,"chatter","개구리 말풍선",defaults||chatter());toggleRow(l,switches,"hesitate","뛰려다 머뭇거림",defaults||hesitate());toggleRow(l,switches,"trail","도약 잔상",defaults||pref.getBoolean("trail",true));toggleRow(l,switches,"croak","개구리 울음소리",defaults||pref.getBoolean("croak",true));toggleRow(l,switches,"titleMotion","메인 화면 애니메이션",defaults||pref.getBoolean("titleMotion",true));}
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
    long initial=field(fields,"initial",pref.getLong("initial",10000));int min=(int)field(fields,"min",pref.getInt("min",16)),max=(int)field(fields,"max",pref.getInt("max",20)),stay=(int)field(fields,"stay",pref.getInt("stay",20)),sp=(int)field(fields,"speed",speed());if(field(fields,"entry",500)<1||field(fields,"entry",500)>10000000||field(fields,"roundLimit",0)<0||field(fields,"roundLimit",0)>1000||field(fields,"musicVolume",50)<0||field(fields,"musicVolume",50)>100||field(fields,"sfxVolume",50)<0||field(fields,"sfxVolume",50)>100||initial<1||initial>10000000||sp<400||sp>2000)throw new IllegalArgumentException();
    for(boolean mode:new boolean[]{true,false}){String p=mode?"s_":"m_";Game.Rules rr=rules(mode);rr.initial=field(fields,p+"initial",common?pref.getLong(p+"initial",initial):rr.initial);rr.min=min;rr.max=max;rr.stay=stay;rr.margin=(int)field(fields,p+"margin",rr.margin);rr.multiple=(int)field(fields,p+"multiple",rr.multiple);rr.cap=(int)field(fields,p+"cap",rr.cap);rr.validate();}
    android.content.SharedPreferences.Editor ed=pref.edit();for(Map.Entry<String,EditText> x:fields.entrySet()){long v=Long.parseLong(x.getValue().getText().toString());if(x.getKey().endsWith("initial"))ed.putLong(x.getKey(),v);else ed.putInt(x.getKey(),Math.toIntExact(v));}for(Map.Entry<String,Switch> x:switches.entrySet())ed.putBoolean(x.getKey(),x.getValue().isChecked());if(!ed.commit())throw new IllegalStateException();syncMusic();toast("저장되었습니다.");closeSettings();
  }catch(Exception ex){toast("설정 범위를 확인하세요.");}}));add(root,buttons);
  if(!common&&!single)add(root,btn("새 다인전 시작",0xff285b85,()->chooseCount()));artStrip("settings_footer",null,null);
 }
  @Override public void onBackPressed(){if(settingsOpen)closeSettings();else if(g!=null)home();else super.onBackPressed();}
 final class ChipButton extends View {
 final long value;final Paint paint=new Paint(3);
 ChipButton(Context c,long v,boolean sel,Runnable action){super(c);value=v;setOnClickListener(w->action.run());setContentDescription(v+" C 칩");}
 @Override protected void onDraw(Canvas c){float r=Math.min(getWidth(),getHeight())*.43f;art.drawChip(c,paint,getWidth()/2f,getHeight()/2f,r,value,value==denom);}
 }
  final class Board extends ZoomBoardView {
  long chipTime;int chipTile=-1;final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);final Drawable body=getDrawable(R.drawable.frog_body),hat=getDrawable(R.drawable.frog_hat),legs=getDrawable(R.drawable.frog_legs);
  Board(Context c){super(c);setContentDescription("11×11 경기장. 타일 터치로 선택. 두 손가락 확대, 확대 후 드래그.");}
  @Override protected void onMeasure(int w,int h){int a=MeasureSpec.getSize(w);setMeasuredDimension(a,a);}
  float inset(){return dp(20);}float unit(){return (getWidth()-2*inset())/11f;}float xx(int t){return inset()+(t%11+.5f)*unit();}float yy(int t){return inset()+(t/11+.5f)*unit();}
  @Override protected boolean onBoardTap(float boardX,float boardY){if(g.phase!=Game.Phase.BETTING&&g.phase!=Game.Phase.REVEALED)return true;int x=(int)Math.floor((boardX-inset())/unit()),y=(int)Math.floor((boardY-inset())/unit());if(x<0||x>=11||y<0||y>=11)return true;focus=y*11+x;if(g.phase==Game.Phase.REVEALED){updateHud();invalidate();return true;}if(!g.place(focus,denom))toast(g.owner(focus)>=0&&g.owner(focus)!=g.turn?"다른 플레이어가 선택한 타일입니다.":"선택 조건 또는 지급 한도를 확인하세요.");else {chipTile=focus;chipTime=SystemClock.uptimeMillis();postInvalidateOnAnimation();if(pref.getBoolean("vibrate",true))performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);if(pref.getBoolean("sound",true))playCue(android.media.ToneGenerator.TONE_PROP_ACK,55);}changed();performClick();return true;}
  @Override public boolean performClick(){return super.performClick();}
  void ink(int color){p.setColor(color);p.setStyle(Paint.Style.FILL);p.setShader(null);}
  void text(Canvas c,String s,float x,float y,float size,int color){ink(color);p.setTypeface(Typeface.create("sans-serif-condensed",Typeface.BOLD));p.setTextAlign(Paint.Align.CENTER);p.setTextSize(size);c.drawText(s,x,y,p);}
  void stack(Canvas c,float x,float y,float u,int color,int count,long amount,int id,float alpha){float r=u*.29f;art.drawStack(c,p,x,y,r,id,count,alpha);text(c,amount>=1000?String.format(Locale.US,"%.1fk",amount/1000.0):Long.toString(amount),x,y+r*.55f,u*(g.players.length==1?.19f:.14f),CREAM);}
   @Override protected void drawBoard(Canvas c){float u=unit();RoyalSkin.boardFrame(c,p,getWidth(),getHeight(),inset());for(int i=0;i<11;i++){float a=inset()+(i+.5f)*u;art.coord(c,p,Integer.toString(i+1),a,inset()*.51f,u,true);art.coord(c,p,Integer.toString(i+1),inset()*.50f,a,u,false);art.coord(c,p,Integer.toString(i+1),a,getHeight()-inset()*.48f,u,true);art.coord(c,p,Integer.toString(i+1),getWidth()-inset()*.48f,a,u,false);}
   int landing=g.path==null?60:g.path[Math.min(g.shown,g.steps)];
   float elapsed=settleStart==0?1:Math.min(1,(SystemClock.uptimeMillis()-settleStart)/1200f);
   for(int t=0;t<121;t++){float x=xx(t),y=yy(t);long o=g.odds[t];int color=g.mode()==Game.Mode.CLOSEST?0xff34604d:o==0?0xff4e5350:o<3000?0xff277043:o<7500?0xff245c93:o<15000?0xff794783:o<50000?0xff963e47:0xffa47625;RoyalSkin.tile(c,p,x,y,u,color,-1,false);int owner=g.owner(t);if(owner>=0){ink(COLORS[owner]);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(u*.07f);c.drawRect(x-u*.43f,y-u*.43f,x+u*.43f,y+u*.43f,p);p.setStyle(Paint.Style.FILL);text(c,"P"+(owner+1),x,y-u*.20f,u*.22f,CREAM);}
    if(t==focus||((g.phase==Game.Phase.FINISHED||g.phase==Game.Phase.RUNNING)&&t==landing)){ink(GOLD);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(u*.055f);c.drawRect(x-u*.46f,y-u*.46f,x+u*.46f,y+u*.46f,p);p.setStyle(Paint.Style.FILL);}
    boolean any=false;for(Game.Player a:g.players)if(a.bets[t]>0)any=true;
    if(g.mode()!=Game.Mode.CLOSEST){String val=o==0?"—":o>=100000?String.format(Locale.US,"%.1fk×",o/100000.0):String.format(Locale.US,"%.1f×",o/100.0);ink(0xcc15382c);c.drawRoundRect(x-u*.46f,y+u*.17f,x+u*.46f,y+u*.46f,u*.06f,u*.06f,p);text(c,val,x,y+u*.38f,u*.19f,CREAM);}
    for(int i=0;i<g.players.length;i++){Game.Player a=g.players[i];if(a.bets[t]<=0)continue;float sx=x,sy=y-u*.06f;
      if(g.phase==Game.Phase.FINISHED&&settleStart>0){float f=elapsed*elapsed;if(t!=landing){sx+=(xx(landing)-sx)*f;sy+=(yy(landing)-sy)*f;}else{sy-=u*2*f;}stack(c,sx,sy,u,COLORS[i],a.chips[t],a.bets[t],i,1-elapsed);}
      else if(g.phase!=Game.Phase.FINISHED&&g.phase!=Game.Phase.ENDED)stack(c,sx,sy,u,COLORS[i],a.chips[t],a.bets[t],i,g.phase==Game.Phase.RUNNING?.65f:1f);}
   }
   if(g.path!=null&&pref.getBoolean("trail",true)){ink(0x66fff0a0);p.setStrokeWidth(u*.09f);p.setStrokeCap(Paint.Cap.ROUND);p.setPathEffect(new DashPathEffect(new float[]{u*.18f,u*.14f},0));for(int i=Math.max(1,g.shown-5);i<=g.shown;i++)c.drawLine(xx(g.path[i-1]),yy(g.path[i-1]),xx(g.path[i]),yy(g.path[i]),p);p.setPathEffect(null);p.setStrokeCap(Paint.Cap.BUTT);}
   float x=xx(landing),y=yy(landing),lift=0,air=0;boolean pause=false;float pose=0;float px=x,py=y;float t=0;
   if(chipTile>=0){float a=(SystemClock.uptimeMillis()-chipTime)/280f;if(a<1){float cx=xx(chipTile),cy=yy(chipTile);for(int k=0;k<7;k++){double angle=k*Math.PI*2/7;ink(GOLD);p.setAlpha((int)(150*(1-a)));c.drawCircle(cx+(float)Math.cos(angle)*u*a*.6f,cy+(float)Math.sin(angle)*u*a*.6f,u*.045f,p);}p.setAlpha(255);postInvalidateOnAnimation();}else chipTile=-1;}if(g.mode()==Game.Mode.HIDDEN&&g.path==null)return;
   HopMotion.Sample motion=HopMotion.at(1,false,true);boolean moving=false;
 if(g.phase==Game.Phase.RUNNING&&g.shown<g.steps){t=Math.min(1,(SystemClock.uptimeMillis()-hopStart)/(float)duration());int dest=g.path[g.shown+1];moving=dest!=landing;direction=HopMotion.direction(landing,dest,direction);facing=direction>=5?-1:1;motion=HopMotion.at(t,fake(),!moving);pause=fake()&&t<.49f;air=motion.travel;pose=motion.framePosition;x=px+(xx(dest)-px)*motion.travel;y=py+(yy(dest)-py)*motion.travel;lift=u*.94f*motion.lift;}
 else if(g.phase==Game.Phase.BETTING||g.phase==Game.Phase.READY||g.phase==Game.Phase.REVEALED){float cycle=(SystemClock.uptimeMillis()%3600)/3600f;motion=HopMotion.at(cycle,false,true);pose=cycle>.83f?Math.max(0,3-(int)((cycle-.83f)/.17f*4)):0;postInvalidateDelayed(80);}
 if(moving&&motion.lift>0&&pref.getBoolean("trail",true)){for(int i=3;i>0;i--){HopMotion.Sample old=HopMotion.at(t-i*.045f,fake(),false);int dest=g.path[g.shown+1];float gx=px+(xx(dest)-px)*old.travel,gy=py+(yy(dest)-py)*old.travel;art.frog(c,p,gx,gy-u*.94f*old.lift,u*.72f,facing,old.framePosition,.08f*(4-i));}}
 ink(0x66000000);float shadow=u*(.34f-.13f*Math.min(1,lift/u));c.drawOval(x-shadow,y+u*.20f-shadow*.36f,x+shadow,y+u*.20f+shadow*.36f,p);
 art.frog(c,p,x,y-lift,u*.72f,facing,pose,1f);
 if(moving&&motion.contact){float a=HopMotion.clamp((t-.83f)/.17f);ink(0x88fff0a0);p.setAlpha((int)(110*(1-a)));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(u*.035f);c.drawOval(x-u*(.2f+.32f*a),y+u*.13f-u*.1f*a,x+u*(.2f+.32f*a),y+u*.13f+u*.1f*a,p);p.setStyle(Paint.Style.FILL);p.setAlpha(255);}
 if(g.phase==Game.Phase.RUNNING&&chatter()&&(pause||(g.shown%5==2&&air<.32f))){String s=LINES[(g.shown/2)%LINES.length];bubble(c,s,x,y-lift-u*.8f,u);}
   if(g.phase==Game.Phase.FINISHED&&settleStart>0){float f=(float)Math.sin(Math.PI*elapsed);ink(0xffd87591);p.setStrokeWidth(u*.09f);p.setStrokeCap(Paint.Cap.ROUND);c.drawLine(x,y-u*.13f,x+u*.46f*f,y-u*.45f*f,p);p.setStrokeCap(Paint.Cap.BUTT);bubble(c,"개굴!",x,y-u*.9f,u);}
  }
  void bubble(Canvas c,String s,float x,float y,float u){p.setTextSize(u*.30f);p.setTypeface(Typeface.DEFAULT_BOLD);float w=p.measureText(s)+u*.48f;float bx=Math.max(w/2+dp(4),Math.min(getWidth()-w/2-dp(4),x));float by=Math.max(u*.65f,y);RoyalSkin.plate(c,p,new RectF(bx-w/2,by-u*.63f,bx+w/2,by),0xff8d222c,u*.15f,u*.055f);text(c,s,bx,by-u*.19f,u*.30f,CREAM);}
 }
}
