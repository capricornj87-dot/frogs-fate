package com.ryu.frogsfate;
import java.io.Serializable;
import java.util.*;
import java.math.BigInteger;

public final class Game implements Serializable {
 private static final long serialVersionUID=2L;
 public static final int N=11, CELLS=121, CENTER=60;
 public static final long SCALE=100;
 public enum Mode { CLASSIC, CLOSEST, HIDDEN }
 public Mode mode=Mode.CLASSIC;
 public Mode mode(){return mode==null?Mode.CLASSIC:mode;}
 public long entry(){return Math.min(rules.entry>0?rules.entry:500L,rules.initial);}
 public static final long HIDDEN_MAX=50000;
 public int owner(int t){for(int i=0;i<players.length;i++)if(players[i].bets[t]>0)return i;return -1;}
 public static int distance2(int a,int b){int x=a%N-b%N,y=a/N-b/N;return x*x+y*y;}
 public enum Phase { BETTING, READY, REVEALED, RUNNING, FINISHED, ENDED }
 public static final class Rules implements Serializable {
  private static final long serialVersionUID=2L;
  public long initial=10000,entry=500; public int roundLimit=0;
  public int min=16,max=20,stay=20,margin=4,multiple=20,cap=3;
  public Rules copy(){Rules r=new Rules();r.initial=initial;r.entry=entry;r.roundLimit=roundLimit;r.min=min;r.max=max;r.stay=stay;r.margin=margin;r.multiple=multiple;r.cap=cap;return r;}
  public void validate(){if(entry<0||entry>10000000||roundLimit<0||roundLimit>1000||initial<1||initial>10000000||min<10||max>100||min>max||stay<0||stay>50||margin<0||margin>20||multiple<1||multiple>100||cap<1||cap>100)throw new IllegalArgumentException("설정 범위 확인");}
 }
 public static final class Player implements Serializable {
  private static final long serialVersionUID=2L;
  public final String name;
  public long balance,payout,stake;
  public final long[] bets=new long[CELLS];
  public final int[] chips=new int[CELLS];
  Player(String n,long init){name=n;balance=init;}
 }
 static final class Bet implements Serializable {
  private static final long serialVersionUID=2L;
  final int tile;final long amount;
  Bet(int t,long a){tile=t;amount=a;}
 }
 public static final class Record implements Serializable {
  private static final long serialVersionUID=2L;
  public final int round,steps,tile; public final long frog; public final long[] balances,stakes,payouts; public final int[] path;
  public double[] probabilities; public long[] multipliers; public long recordedAt; public long[] referenceMultipliers; public long[][] selections;
  Record(Game g){round=g.round;steps=g.steps;tile=g.path[steps];frog=g.frog;path=g.path.clone();recordedAt=System.currentTimeMillis();referenceMultipliers=g.referenceOdds==null?null:g.referenceOdds.clone();probabilities=g.probs.clone();multipliers=g.odds.clone();int n=g.players.length;selections=new long[n][];for(int i=0;i<n;i++)selections[i]=g.players[i].bets.clone();balances=new long[n];stakes=new long[n];payouts=new long[n];for(int i=0;i<n;i++){balances[i]=g.players[i].balance;stakes[i]=g.players[i].stake;payouts[i]=g.players[i].payout;}}
 }
 public final boolean single;
 public final Rules rules;
 public final Player[] players;
 public final long totalInitial,initialFrog;
 public long frog;
 public int round=1,first=0,turn=0,completed=0,steps,shown=0;
 public int[] path;
 public double[] probs;
 public long[] odds,referenceOdds;
 public Phase phase=Phase.BETTING;
 public final ArrayList<Record> history=new ArrayList<>();
 private final ArrayList<Bet> undo=new ArrayList<>();
 public String endReason=""; public long createdAt=System.currentTimeMillis();
 public Game(String[] names,Rules r,Random random){this(names,r,random,Mode.CLASSIC);}
 public Game(String[] names,Rules r,Random random,Mode m){
  mode=Objects.requireNonNull(m);
  if(m==Mode.CLOSEST&&names.length<2)throw new IllegalArgumentException();
  if(names.length<1||names.length>4)throw new IllegalArgumentException();
  rules=r.copy();rules.validate();single=names.length==1;
  players=new Player[names.length];for(int i=0;i<names.length;i++)players[i]=new Player(names[i],rules.initial);
  initialFrog=mode()==Mode.CLOSEST?0:rules.initial*names.length*rules.multiple;frog=initialFrog;totalInitial=frog+rules.initial*names.length;prepare(random);
 }
 public static int[] neighbors(int t){int x=t%N,y=t/N;int[] a=new int[4];int n=0;if(x>0)a[n++]=t-1;if(x<N-1)a[n++]=t+1;if(y>0)a[n++]=t-N;if(y<N-1)a[n++]=t+N;return Arrays.copyOf(a,n);}
 public static double[] distribution(int n,int stay){
  return distribution(n,stay,CENTER);
 }
 public static double[] distribution(int n,int stay,int start){
  double[] p=new double[CELLS];p[start]=1;
  for(int s=0;s<n;s++){double[] q=new double[CELLS];for(int t=0;t<CELLS;t++){int[] nb=neighbors(t);q[t]+=p[t]*stay/100.0;double w=p[t]*(100-stay)/100.0/nb.length;for(int v:nb)q[v]+=w;}p=q;}return p;
 }
 public static double[] uniformDistribution(int n,int stay){double[] p=new double[CELLS];Arrays.fill(p,1.0/CELLS);for(int i=0;i<n;i++){double[] q=new double[CELLS];for(int t=0;t<CELLS;t++){int[] nb=neighbors(t);q[t]+=p[t]*stay/100.0;double w=p[t]*(100-stay)/100.0/nb.length;for(int v:nb)q[v]+=w;}p=q;}return p;}
 public static int step(int t,int stay,Random r){if(r.nextInt(100)<stay)return t;int[] nb=neighbors(t);return nb[r.nextInt(nb.length)];}
 public static long multiply(long stake,long odds){return BigInteger.valueOf(stake).multiply(BigInteger.valueOf(odds)).divide(BigInteger.valueOf(SCALE)).longValueExact();}
 private void prepare(Random r){
  steps=rules.min+r.nextInt(rules.max-rules.min+1);probs=distribution(steps,rules.stay);odds=new long[CELLS];
  if(mode()==Mode.HIDDEN)probs=uniformDistribution(steps,rules.stay);
  for(int t=0;t<CELLS;t++)odds[t]=quote(probs[t]);
  referenceOdds=odds.clone();path=null;shown=0;completed=0;undo.clear();turn=first;phase=Phase.BETTING;
  for(Player p:players){Arrays.fill(p.bets,0);Arrays.fill(p.chips,0);p.stake=p.payout=0;}
  if(!hasPlayers()){end("플레이어 파산");return;}
  if(mode()==Mode.CLOSEST){for(Player p:players)if(p.balance<entry()){end("참가 가능 자산 부족");return;}}
  if(mode()!=Mode.CLOSEST&&!canPayMinimum()){end("개구리 지급 능력 소진");return;}
  skipBroke();
 }
 long quote(double p){if(p<=0)return 0;return (long)Math.min(mode()==Mode.HIDDEN?HIDDEN_MAX:Long.MAX_VALUE,Math.floor((100-rules.margin)/p));}
 private boolean hasPlayers(){for(Player p:players)if(p.balance>0)return true;return false;}
 private boolean canPayMinimum(){if(mode()==Mode.HIDDEN)return frog>=HIDDEN_MAX/SCALE-1&&capAmount()>=HIDDEN_MAX/SCALE-1;for(long o:odds)if(o>0&&multiply(1,o)-1<=frog)return true;return false;}
 private void end(String s){phase=Phase.ENDED;endReason=s;}
 public long totalBet(){long v=0;for(Player p:players)v+=p.stake;return v;}
 public long liability(int t){long v=0;for(Player p:players)v+=multiply(p.bets[t],odds[t]);return v;}
 public long capAmount(){long min=Long.MAX_VALUE;for(long o:odds)if(o>0)min=Math.min(min,multiply(1,o)-1);return Math.min(frog,Math.max(frog*rules.cap/100,min));}
 public boolean canPlace(int t,long amount){
  if(phase!=Phase.BETTING||t<0||t>=CELLS||amount<1||amount>players[turn].balance||(mode()!=Mode.CLOSEST&&odds[t]==0))return false;
  Player p=players[turn];
  if(owner(t)>=0&&owner(t)!=turn)return false;
  if(mode()==Mode.CLOSEST)return p.stake==0&&amount==entry();
  if(mode()==Mode.HIDDEN)return multiply(p.bets[t]+amount,HIDDEN_MAX)-(p.bets[t]+amount)<=capAmount();
  long payout=liability(t)-multiply(p.bets[t],odds[t])+multiply(p.bets[t]+amount,odds[t]);
  long net=payout-totalBet()-amount;
  return net<=frog&&net<=capAmount();
 }
 public boolean place(int t,long amount){if(!canPlace(t,amount))return false;Player p=players[turn];p.balance-=amount;p.stake+=amount;p.bets[t]+=amount;p.chips[t]++;undo.add(new Bet(t,amount));return true;}
 // Removing a stake can reduce coverage for another tile; check every outstanding liability before removing.
 public boolean undo(){if(phase!=Phase.BETTING||undo.isEmpty())return false;Bet b=undo.get(undo.size()-1);Player p=players[turn];p.balance+=b.amount;p.stake-=b.amount;p.bets[b.tile]-=b.amount;p.chips[b.tile]--;
  boolean ok=true;for(int t=0;t<CELLS;t++)if(mode()==Mode.CLASSIC&&liability(t)>frog+totalBet()){ok=false;break;}
  if(!ok){p.balance-=b.amount;p.stake+=b.amount;p.bets[b.tile]+=b.amount;p.chips[b.tile]++;return false;}
  undo.remove(undo.size()-1);return true;
 }
 public void clear(){while(undo()){}}
 private void skipBroke(){while(completed<players.length&&players[turn].balance==0&&players[turn].stake==0){completed++;turn=(first+completed)%players.length;}if(completed==players.length)phase=Phase.READY;}
 public void finishTurn(){if(phase!=Phase.BETTING||(mode()==Mode.CLOSEST&&players[turn].stake!=entry()))return;undo.clear();completed++;turn=(first+completed)%players.length;skipBroke();}
 public boolean reveal(Random r){if(mode()!=Mode.HIDDEN||phase!=Phase.READY||!start(r))return false;phase=Phase.REVEALED;return true;}
 public boolean start(Random r){if(phase==Phase.REVEALED){phase=Phase.RUNNING;return true;}if(phase!=Phase.READY||totalBet()==0)return false;if(mode()==Mode.CLASSIC)for(int t=0;t<CELLS;t++)if(liability(t)>frog+totalBet())throw new IllegalStateException("Coverage");
  int origin=mode()==Mode.HIDDEN?r.nextInt(CELLS):CENTER;
  if(mode()==Mode.HIDDEN){probs=distribution(steps,rules.stay,origin);for(int t=0;t<CELLS;t++)odds[t]=quote(probs[t]);}
  path=new int[steps+1];path[0]=origin;for(int i=1;i<path.length;i++)path[i]=step(path[i-1],rules.stay,r);shown=0;phase=Phase.RUNNING;return true;}
 public void reopen(){if(phase==Phase.READY&&totalBet()==0){completed=0;turn=first;phase=Phase.BETTING;skipBroke();}}
 public void advance(){if(phase!=Phase.RUNNING)return;if(++shown>=steps)settle();}
 private void settle(){int t=path[steps];
  if(mode()==Mode.CLOSEST){int best=Integer.MAX_VALUE,winners=0;int[] distances=new int[players.length];
   for(int i=0;i<players.length;i++){distances[i]=Integer.MAX_VALUE;for(int k=0;k<CELLS;k++)if(players[i].bets[k]>0)distances[i]=distance2(t,k);best=Math.min(best,distances[i]);}
   for(int d:distances)if(d==best)winners++;
   long pot=totalBet(),share=pot/winners,rem=pot%winners;
   for(int k=0;k<players.length;k++){int i=(first+k)%players.length;Player p=players[i];p.payout=distances[i]==best?share+(rem>0?1:0):0;if(distances[i]==best&&rem>0)rem--;p.balance+=p.payout;}
  }else{frog+=totalBet();for(Player p:players){p.payout=multiply(p.bets[t],odds[t]);if(mode()==Mode.HIDDEN)for(int k=0;k<CELLS;k++)if(probs[k]==0)p.payout+=p.bets[k];p.balance+=p.payout;frog-=p.payout;}}phase=Phase.FINISHED;if(frog<0||wealth()!=totalInitial)throw new IllegalStateException("Ledger");history.add(new Record(this));}
 public long wealth(){long w=frog;for(Player p:players)w+=p.balance;if(phase==Phase.BETTING||phase==Phase.READY||phase==Phase.REVEALED||phase==Phase.RUNNING)w+=totalBet();return w;}
 public void next(Random r){if(phase!=Phase.FINISHED)return;if(rules.roundLimit>0&&history.size()>=rules.roundLimit){end("설정 라운드 완료");return;}round++;first=(first+1)%players.length;prepare(r);}
}
