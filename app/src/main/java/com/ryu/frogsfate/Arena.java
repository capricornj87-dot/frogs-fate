package com.ryu.frogsfate;
import java.io.Serializable;
import java.util.*;
/** Separate non-wagering point games. Never changes Game or its saved ledger. */
final class Arena implements Serializable {
 private static final long serialVersionUID=1L;
 enum Mode { COINS, VARIABLE, PURSUIT, FOOTPRINT, TERRITORY }
 final Mode mode; final int count,limit,weather; final String[] names; final int[] start,pos,score,collisions; final int[][] picks; final boolean[] coins=new boolean[121],visited=new boolean[121]; final Random rng;
 int step,turn,chosen,target=60,tactics; boolean started; int[] before,proposed; boolean[] bounce; final ArrayList<int[]> history=new ArrayList<>();
 Arena(Mode m,String[] names,int limit,long seed){mode=m;this.names=names.clone();count=names.length;if(count<2||count>4||limit<10||limit>100)throw new IllegalArgumentException();this.limit=limit;rng=new Random(seed);weather=rng.nextInt(3);start=new int[count];pos=new int[count];score=new int[count];collisions=new int[count];picks=new int[count][3];Arrays.fill(start,-1);Arrays.fill(pos,-1);for(int[] p:picks)Arrays.fill(p,-1);if(m==Mode.COINS)Arrays.fill(coins,true);}
 boolean multiFrog(){return mode==Mode.COINS||mode==Mode.PURSUIT;}
 boolean done(){return step>=limit;}
 boolean choose(int tile){if(tile<0||tile>=121||started||turn>=count)return false;for(int i=0;i<count;i++)for(int t:picks[i])if(t==tile)return false;if(mode==Mode.PURSUIT&&tile==60)return false;picks[turn][chosen++]=tile;if(chosen==(mode==Mode.FOOTPRINT?3:1)){start[turn]=tile;pos[turn]=tile;turn++;chosen=0;}return true;}
 boolean start(){if(turn!=count||started)return false;started=true;visited[target]=true;history.add(snapshot());return true;}
 int[] snapshot(){int[] a=new int[count+1];a[0]=target;System.arraycopy(pos,0,a,1,count);return a;}
 static int dist(int a,int b){return Math.abs(a%11-b%11)+Math.abs(a/11-b/11);}
 static int closest(int t,int[] choices){int best=Integer.MAX_VALUE,owner=-1;for(int i=0;i<choices.length;i++){int d=Game.distance2(t,choices[i]);if(d<best){best=d;owner=i;}else if(d==best)owner=-1;}return owner;}
 static boolean[] resolve(int[] old,int[] next){boolean[] blocked=new boolean[old.length];for(int i=0;i<old.length;i++)for(int j=i+1;j<old.length;j++)if(next[i]==next[j]){blocked[i]=true;blocked[j]=true;}boolean change;do{change=false;for(int i=0;i<old.length;i++)if(!blocked[i])for(int j=0;j<old.length;j++)if(i!=j&&(blocked[j]||old[j]==next[j])&&next[i]==old[j]){blocked[i]=true;change=true;break;}}while(change);return blocked;}
 int randomNeighbor(int p){int[] n=Game.neighbors(p);return n[rng.nextInt(n.length)];}
 int targetMove(){int[] n=Game.neighbors(target);if(mode==Mode.VARIABLE){if(weather==1&&rng.nextInt(100)<35)return target;if(weather==2&&rng.nextInt(100)<60){int desired=target%11<10?target+1:target-1;return desired;}}return n[rng.nextInt(n.length)];}
 boolean tacticalWindow(){return started&&mode==Mode.PURSUIT&&!done()&&(step==5||step==10)&&tactics<(step==5?count:count*2);}
 int tacticalPlayer(){return tactics%count;}
 boolean tactic(int tile){if(!tacticalWindow())return false;int p=tacticalPlayer();if(tile>=0){if(tile>=121||dist(pos[p],tile)!=1)return false;for(int v:pos)if(v==tile)return false;pos[p]=tile;}tactics++;return true;}
 boolean advance(){if(!started||done()||tacticalWindow())return false;before=pos.clone();proposed=pos.clone();bounce=new boolean[count];int oldTarget=target;
 if(mode!=Mode.COINS)target=targetMove();
 if(multiFrog()){for(int i=0;i<count;i++){if(mode==Mode.COINS)proposed[i]=randomNeighbor(pos[i]);else{int[] n=Game.neighbors(pos[i]);int best=999;ArrayList<Integer> cand=new ArrayList<>();for(int v:n){int d=dist(v,target);if(d<best){best=d;cand.clear();}if(d==best)cand.add(v);}proposed[i]=dist(pos[i],target)==0?pos[i]:cand.get(rng.nextInt(cand.size()));}}bounce=resolve(before,proposed);for(int i=0;i<count;i++){if(bounce[i]){collisions[i]++;continue;}pos[i]=proposed[i];if(mode==Mode.COINS&&pos[i]!=before[i]&&coins[pos[i]]){coins[pos[i]]=false;score[i]++;}if(mode==Mode.PURSUIT&&pos[i]==target)score[i]+=2;}}
 else if(mode==Mode.FOOTPRINT&&!visited[target]){for(int i=0;i<count;i++)for(int p:picks[i])if(p==target)score[i]+=1;}
 else if(mode==Mode.TERRITORY&&target!=oldTarget){int i=closest(target,start);if(i>=0)score[i]++;}
 visited[target]=true;step++;if(done()&&mode==Mode.VARIABLE)for(int i=0;i<count;i++)score[i]=Math.max(0,20-dist(start[i],target));history.add(snapshot());return true;}
 int remaining(){int n=0;for(boolean b:coins)if(b)n++;return n;}
}
