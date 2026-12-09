package com.ryu.frogsfate;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.*;

public final class MainActivity extends Activity {
    private final SecureRandom random=new SecureRandom();
    private final Handler handler=new Handler(Looper.getMainLooper());
    private Game game; private LinearLayout root, panel; private TextView status;
    private Board board; private long hopStart; private boolean resumed;
    private static final int BG=0xff101d22, INK=0xffeaf3eb, MUTED=0xffa9beb8;
    private final Runnable ticker=new Runnable(){public void run(){
        if(!resumed||game==null||game.phase!=Game.Phase.RUNNING)return;
        long elapsed=SystemClock.uptimeMillis()-hopStart;
        if(elapsed>=1000){game.advance();save();hopStart=SystemClock.uptimeMillis();if(game.phase==Game.Phase.FINISHED){render();return;}updateStatus();}
        board.invalidate();handler.postDelayed(this,16);
    }};
    @Override public void onCreate(Bundle state){super.onCreate(state);game=load();render();}
    @Override public void onResume(){super.onResume();resumed=true;startTicker();}
    @Override public void onPause(){resumed=false;handler.removeCallbacks(ticker);save();super.onPause();}
    private void startTicker(){handler.removeCallbacks(ticker);if(resumed&&game!=null&&game.phase==Game.Phase.RUNNING){hopStart=SystemClock.uptimeMillis();handler.post(ticker);}}
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    private TextView text(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(INK);t.setPadding(dp(3),dp(6),dp(3),dp(6));return t;}
    private Button button(String s,Runnable r){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setOnClickListener(v->r.run());return b;}
    private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);return l;}
    private void base(){ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(BG);root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(12),dp(12),dp(12),dp(20));scroll.addView(root);setContentView(scroll);
        if(Build.VERSION.SDK_INT>=35)scroll.setOnApplyWindowInsetsListener((v,insets)->{android.graphics.Insets i=insets.getInsets(WindowInsets.Type.systemBars());v.setPadding(i.left,i.top,i.right,i.bottom);return insets;});
        TextView title=text("운명의 도약  /  FROG'S FATE",22);title.setTypeface(null,Typeface.BOLD);root.addView(title);}
    private void render(){handler.removeCallbacks(ticker);base();if(game==null){setup();return;}
        status=text("",15);root.addView(status);updateStatus();
        board=new Board(this);root.addView(board,new LinearLayout.LayoutParams(-1,-2));
        panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);root.addView(panel);
        if(game.phase==Game.Phase.BETTING){betting();}else if(game.phase==Game.Phase.RUNNING){panel.addView(text("도약 중 · 모든 선택이 확정되었습니다.",15));startTicker();}else{results();}
        root.addView(button("게임 규칙",()->new AlertDialog.Builder(this).setTitle("게임 규칙").setMessage("중앙에서 16~20회 도약합니다. 링, 색상, 특수구역마다 한 가지를 선택할 수 있습니다. 검은 십자는 심판선, 보라 대각선은 균열선, 흰색 중앙은 백색 중심입니다. 특수 타일은 색상에 포함되지 않습니다. 각 분류의 점수는 적중자가 나누며 적중자가 없으면 이월합니다. 모든 코인은 무료이며 현금 가치가 없습니다.").setPositiveButton("닫기",null).show()));
        if(game.phase!=Game.Phase.RUNNING)root.addView(button("새 게임",()->new AlertDialog.Builder(this).setMessage("현재 참가자와 기록을 초기화할까요?").setNegativeButton("취소",null).setPositiveButton("초기화",(d,w)->{game=null;save();render();}).show()));
    }
    private void setup(){root.addView(text("한 대의 스마트폰으로 1~4명이 순서대로 플레이합니다.",16));
        for(int n=1;n<=4;n++){final int count=n;root.addView(button(n+"인 게임",()->names(count)));}
        root.addView(text("인터넷 불필요 · 무료 가상 코인 · 현금 환전 없음",13));}
    private void names(int count){LinearLayout layout=new LinearLayout(this);layout.setOrientation(LinearLayout.VERTICAL);EditText[] fields=new EditText[count];for(int i=0;i<count;i++){fields[i]=new EditText(this);fields[i].setSingleLine(true);fields[i].setText("참가자 "+(i+1));layout.addView(fields[i]);}
        new AlertDialog.Builder(this).setTitle("참가자 이름").setView(layout).setNegativeButton("취소",null).setPositiveButton("시작",(d,w)->{String[] names=new String[count];for(int i=0;i<count;i++){names[i]=fields[i].getText().toString().trim();if(names[i].isEmpty())names[i]="참가자 "+(i+1);}game=new Game(names,random);save();render();}).show();}
    private void updateStatus(){if(status==null)return;status.setText("ROUND "+game.round+"   ·   도약 "+(game.phase==Game.Phase.RUNNING?game.shown+" / ":"")+game.steps+"회\n중앙 적중 보너스 풀 "+game.jackpot+" C");}
    private void betting(){Game.Player p=game.players[game.active()];panel.addView(text(p.name+" 님의 차례   •   "+(game.completed+1)+" / "+game.players.length,20));panel.addView(text("보유 "+p.balance+" C",16));
        if(game.completed==0){LinearLayout claims=row();for(int i=0;i<game.players.length;i++){final int idx=i;Button b=button(game.players[i].name+" 무료 충전",()->{String date=new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date());if(game.claim(idx,date)){save();render();}else Toast.makeText(this,"오늘은 이미 받았습니다.",Toast.LENGTH_SHORT).show();});claims.addView(b,new LinearLayout.LayoutParams(0,-2,1));}panel.addView(claims);}
        Spinner[] select=new Spinner[3];EditText[] amount=new EditText[3];String[] titles={"링","색상","특수"};
        for(int k=0;k<3;k++){panel.addView(text(titles[k]+"  ·  이월 "+game.carry[k]+" C",14));LinearLayout l=row();ArrayList<String> choices=new ArrayList<>();choices.add("선택 안 함");choices.addAll(Arrays.asList(Game.LABELS[k]));select[k]=new Spinner(this);select[k].setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,choices));l.addView(select[k],new LinearLayout.LayoutParams(0,dp(52),2));amount[k]=new EditText(this);amount[k].setSingleLine(true);amount[k].setInputType(2);amount[k].setHint("코인");l.addView(amount[k],new LinearLayout.LayoutParams(0,dp(52),1));panel.addView(l);}
        panel.addView(button("선택 확정 / 다음 참가자",()->{try{int[] picks=new int[3];long[] a=new long[3];for(int k=0;k<3;k++){picks[k]=select[k].getSelectedItemPosition()-1;if(picks[k]>=0)a[k]=Long.parseLong(amount[k].getText().toString());else if(!amount[k].getText().toString().isEmpty()&&!amount[k].getText().toString().equals("0"))throw new IllegalArgumentException();}game.confirm(picks,a,random);save();render();}catch(RuntimeException e){Toast.makeText(this,"선택과 코인 수량을 확인하세요.",Toast.LENGTH_SHORT).show();}}));
        panel.addView(button("이번 차례 건너뛰기",()->{game.confirm(new int[]{-1,-1,-1},new long[3],random);save();render();}));}
    private void results(){Game.Cell end=game.path[game.steps];String color=end.color()<0?"해당 없음":Game.LABELS[1][end.color()];String special=end.special()<0?"해당 없음":Game.LABELS[2][end.special()];panel.addView(text("도착  ("+end.x+", "+end.y+")   ·   링 "+end.ring()+"\n"+color+" / "+special,18));for(Game.Player p:game.players){long net=p.payout-p.stake;panel.addView(text(p.name+"  ·  "+(net>=0?"+":"")+net+" C\n정산 "+p.payout+" C  /  잔액 "+p.balance+" C",16));}panel.addView(button("다음 경기",()->{game.next(random);save();render();}));}
    private File data(){return new File(getFilesDir(),"session.bin");}
    private void save(){File file=data(),temp=new File(getFilesDir(),"session.tmp");if(game==null){file.delete();temp.delete();return;}try(FileOutputStream fs=new FileOutputStream(temp);ObjectOutputStream o=new ObjectOutputStream(fs)){o.writeObject(game);o.flush();fs.getFD().sync();}catch(IOException e){return;}if(!temp.renameTo(file))android.util.Log.e("FrogsFate","Save rename failed");}
    private Game load(){try(ObjectInputStream in=new ObjectInputStream(new FileInputStream(data()))){return (Game)in.readObject();}catch(Exception e){return null;}}
    private final class Board extends View {
        final Paint p=new Paint(3);final Drawable body=getDrawable(R.drawable.frog_body),legs=getDrawable(R.drawable.frog_legs);final int[] colors={0xff9b5146,0xff396b92,0xffae914a,0xff47795a};
        Board(Context context){super(context);setContentDescription("11 곱하기 11 개구리 경기장");}
        @Override protected void onMeasure(int w,int h){int width=MeasureSpec.getSize(w);setMeasuredDimension(width,width);}
        private float x(float x,float cell){return (x+5.5f)*cell;}
        @Override protected void onDraw(Canvas c){super.onDraw(c);float cell=getWidth()/11f;for(int y=-5;y<=5;y++)for(int x=-5;x<=5;x++){Game.Cell a=new Game.Cell(x,y);int sp=a.special();p.setColor(sp==2?0xffe5e9d9:sp==0?0xff293339:sp==1?0xff6c4e82:colors[a.color()]);float xx=(x+5)*cell,yy=(y+5)*cell;c.drawRoundRect(xx+1,yy+1,xx+cell-1,yy+cell-1,cell*.11f,cell*.11f,p);p.setColor(0x22ffffff);c.drawLine(xx+3,yy+3,xx+cell-3,yy+3,p);}
            if(game.path!=null){p.setColor(0x99e2e7b7);p.setStrokeWidth(cell*.055f);for(int i=1;i<=game.shown;i++){Game.Cell a=game.path[i-1],b=game.path[i];c.drawLine(x(a.x,cell),x(a.y,cell),x(b.x,cell),x(b.y,cell),p);}}
            float xx=0,yy=0,lift=0,squash=1,angle=0,stretch=1;
            if(game.path!=null){Game.Cell a=game.path[game.shown];xx=a.x;yy=a.y;
                if(game.phase==Game.Phase.RUNNING&&game.shown<game.steps){Game.Cell b=game.path[game.shown+1];float t=Math.min(1,(SystemClock.uptimeMillis()-hopStart)/1000f);float u=Math.max(0,Math.min(1,(t-.15f)/.68f));float ease=u*u*(3-2*u);xx=a.x+(b.x-a.x)*ease;yy=a.y+(b.y-a.y)*ease;lift=(float)Math.sin(Math.PI*u)*cell*.64f;squash=t<.15f?1-.24f*t/.15f:t>.83f?1-.22f*(float)Math.sin(Math.PI*(t-.83f)/.17f):1+.13f*(float)Math.sin(Math.PI*u);stretch=1+.2f*(float)Math.sin(Math.PI*u);if(a.x!=b.x||a.y!=b.y)angle=(float)Math.toDegrees(Math.atan2(b.y-a.y,b.x-a.x))+90;}}
            float cx=x(xx,cell),cy=x(yy,cell);p.setColor(0x67000000);float shadow=cell*(.32f-.12f*lift/cell);c.drawOval(cx-shadow,cy+cell*.19f-shadow*.42f,cx+shadow,cy+cell*.19f+shadow*.42f,p);
            if(game.phase==Game.Phase.FINISHED){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(cell*.065f);p.setColor(0xffffe5a2);c.drawRect(cx-cell*.48f,cy-cell*.48f,cx+cell*.48f,cy+cell*.48f,p);p.setStyle(Paint.Style.FILL);}
            c.save();c.translate(cx,cy-lift);c.rotate(angle);c.scale(1/squash,squash);int r=(int)(cell*.47f);legs.setBounds(-r,-r,(int)(r*stretch),(int)(r*stretch));legs.draw(c);body.setBounds(-r,-r,r,r);body.draw(c);c.restore();
        }
    }
}
