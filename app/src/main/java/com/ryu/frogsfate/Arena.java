package com.ryu.frogsfate;
import java.io.Serializable;
import java.util.*;
/** Separate non-wagering point games. Never changes Game or its saved ledger. */
final class Arena implements Serializable {
 private static final long serialVersionUID=1L;
 enum Mode { COINS, VARIABLE, PURSUIT, FOOTPRINT, TERRITORY }
 final Mode mode; final int count,limit,weather; final String[] names; final int[] start,pos,score,collisions; final int[][] picks; final boolean[] coins=new boolean[121],visited=new boolean[121]; final Random rng;
 int rules=1,bias,nextShift=1,lastSelected=-1,item,nextItem; int[] paint,territoryHits; double[] territoryExpected; int step,turn,chosen,target=60,tactics; boolean started; int[] before,proposed; boolean[] bounce; final ArrayList<int[]> history=new ArrayList<>(); ArrayList<Event> events=new ArrayList<>(); boolean incompleteEvents; long createdAt=System.currentTimeMillis();
 static final class Event implements Serializable {private static final long serialVersionUID=1L;int direction,nextDirection,item,nextItem; final int step,targetBefore,targetAfter,tacticalPlayer;final int[] before,proposed,after,points,delta;final boolean[] blocked;Event(int s,int tb,int ta,int tp,int[] b,int[] p,int[] a,int[] score,int[] old,boolean[] hit){step=s;targetBefore=tb;targetAfter=ta;tacticalPlayer=tp;before=b.clone();proposed=p.clone();after=a.clone();points=score.clone();delta=new int[score.length];for(int i=0;i<score.length;i++)delta[i]=score[i]-old[i];blocked=hit.clone();}}
 private void readObject(java.io.ObjectInputStream in)throws java.io.IOException,ClassNotFoundException{in.defaultReadObject();if(events==null){events=new ArrayList<>();incompleteEvents=step>0;}if(createdAt==0)createdAt=System.currentTimeMillis();}
 Arena(Mode m,String[] names,int limit,long seed){this(m,names,limit,seed,2);}
 Arena(Mode m,String[] names,int limit,long seed,int rules){this.rules=rules;mode=m;this.names=names.clone();count=names.length;if(count<2||count>4||limit<10||limit>100)throw new IllegalArgumentException();rng=new Random(seed);weather=rng.nextInt(3);this.limit=rules>0&&m==Mode.FOOTPRINT?60:rules>=2&&m==Mode.VARIABLE?30:rules>0&&m==Mode.VARIABLE?2+rng.nextInt(2):limit;start=new int[count];pos=new int[count];score=new int[count];collisions=new int[count];picks=new int[count][itemGame()?5:3];Arrays.fill(start,-1);Arrays.fill(pos,-1);for(int[] p:picks)Arrays.fill(p,-1);if(m==Mode.COINS)Arrays.fill(coins,true);if(paintGame()){paint=new int[121];Arrays.fill(paint,-1);}if(weightedTerritory())territoryHits=new int[count];}
 boolean paintGame(){return rules>0&&mode==Mode.FOOTPRINT;}
 boolean weightedTerritory(){return rules>0&&mode==Mode.TERRITORY;}
 boolean itemGame(){return rules>=2&&mode==Mode.VARIABLE;}
 boolean timed(){return paintGame()||itemGame();}
 int tickMillis(){return paintGame()?500:1000;}
 static final int NONE=0,GUST=1,SPRING=2,WARP=3,GOLD=4;
 static String itemName(int k){return new String[]{"일반 도약","돌풍","슈퍼 도약","워프","황금 착지"}[k];}
 static String itemIcon(int k){return new String[]{"·","➤","↑↑","◎","×2"}[k];}
 static int itemColor(int k){return new int[]{0xffe9c46b,0xff68d5fa,0xff83f18c,0xffc69aff,0xffffd05b}[k];}
 int pickCount(int player){int n=0;for(int t:picks[player])if(t>=0)n++;return n;}
 int pickedOwner(int tile){for(int i=0;i<count;i++)for(int p:picks[i])if(p==tile)return i;return -1;}
 void updateItemTurn(){turn=0;while(turn<count&&pickCount(turn)==5)turn++;chosen=turn<count?pickCount(turn):0;}
 boolean removeItemPick(int player,int tile){int[] row=picks[player];for(int i=0;i<row.length;i++)if(row[i]==tile){System.arraycopy(row,i+1,row,i,row.length-i-1);row[row.length-1]=-1;start[player]=pos[player]=row[0];updateItemTurn();return true;}return false;}
 boolean dynamicVariable(){return rules>0&&mode==Mode.VARIABLE;}
 boolean multiFrog(){return mode==Mode.COINS||mode==Mode.PURSUIT||paintGame();}
 boolean sharedFrog(){return mode!=Mode.COINS&&!paintGame();}
 boolean editable(){return !started&&(weightedTerritory()||paintGame()||itemGame());}
 void updateTurn(){turn=0;while(turn<count&&start[turn]>=0)turn++;}
 boolean cancelChoice(int player){if(!editable()||player<0||player>=count||start[player]<0)return false;Arrays.fill(picks[player],-1);start[player]=pos[player]=-1;lastSelected=-1;territoryExpected=null;updateTurn();return true;}
 boolean cancelLast(){if(itemGame()){if(started)return false;int p=lastSelected;if(p<0||pickCount(p)==0){p=count-1;while(p>=0&&pickCount(p)==0)p--;}return p>=0&&removeItemPick(p,picks[p][pickCount(p)-1]);}if(lastSelected>=0&&cancelChoice(lastSelected))return true;for(int i=count-1;i>=0;i--)if(cancelChoice(i))return true;return false;}
 int area(int player){if(turn!=count)return 0;int n=0;for(int t=0;t<121;t++)if(closest(t,start)==player)n++;return n;}
 double[] expectedVisits(){if(territoryExpected!=null)return territoryExpected;double[] mass=new double[121],ev=new double[count];mass[60]=1;for(int s=0;s<limit;s++){double[] next=new double[121];for(int t=0;t<121;t++){int[] nb=Game.neighbors(t);for(int v:nb)next[v]+=mass[t]/nb.length;}for(int t=0;t<121;t++){int i=closest(t,start);if(i>=0)ev[i]+=next[t];}mass=next;}return territoryExpected=ev;}
 double visitValue(int player){if(!weightedTerritory()||turn!=count)return 0;double e=expectedVisits()[player];return e>0?100.0/e:0;}
 static int[] paintStats(int[] tiles,int player){boolean[] seen=new boolean[121];int total=0,groups=0,max=0;int[] queue=new int[121];for(int t=0;t<121;t++){if(tiles[t]!=player||seen[t])continue;int head=0,tail=1;queue[0]=t;seen[t]=true;while(head<tail){int v=queue[head++];for(int n:Game.neighbors(v))if(!seen[n]&&tiles[n]==player){seen[n]=true;queue[tail++]=n;}}total+=tail;groups++;max=Math.max(max,tail);}return new int[]{total-groups,total,max,groups};}
 void updatePaint(){for(int i=0;i<count;i++)score[i]=paintStats(paint,i)[0];}
 static String directionName(int b){return new String[]{"균등","상향","하향","좌향","우향"}[b];}
 static int weight(int from,int to,int b){int d=to-from;return (b==1&&d==-11||b==2&&d==11||b==3&&d==-1||b==4&&d==1)?3:1;}
 String directionProbabilities(){int[] n=Game.neighbors(target),w=new int[5];int total=0;for(int v:n){int d=v-target,k=d==-11?1:d==11?2:d==-1?3:4;total+=w[k]=weight(target,v,bias)==3&&itemGame()&&nextItem==GUST?7:weight(target,v,bias);}return String.format(Locale.KOREA,"↑ %.0f%%  ↓ %.0f%%  ← %.0f%%  → %.0f%%",100.0*w[1]/total,100.0*w[2]/total,100.0*w[3]/total,100.0*w[4]/total);}
 boolean done(){return step>=limit;}
 boolean choose(int tile){if(tile<0||tile>=121||started)return false;if(itemGame()){int owner=pickedOwner(tile);if(owner>=0)return removeItemPick(owner,tile);if(turn>=count)return false;int p=turn;picks[p][pickCount(p)]=tile;start[p]=pos[p]=picks[p][0];lastSelected=p;updateItemTurn();return true;}if(editable()){for(int i=0;i<count;i++)if(start[i]==tile)return cancelChoice(i);if(turn>=count)return false;picks[turn][0]=start[turn]=pos[turn]=tile;lastSelected=turn;territoryExpected=null;updateTurn();return true;}if(turn>=count)return false;for(int i=0;i<count;i++)for(int t:picks[i])if(t==tile)return false;if(mode==Mode.PURSUIT&&tile==60)return false;picks[turn][chosen++]=tile;if(chosen==(mode==Mode.FOOTPRINT?3:1)){start[turn]=tile;pos[turn]=tile;turn++;chosen=0;}return true;}
 boolean start(){if(turn!=count||started)return false;started=true;visited[target]=true;if(itemGame()){item=nextItem=NONE;}if(weightedTerritory())expectedVisits();if(paintGame()){for(int i=0;i<count;i++)paint[start[i]]=i;updatePaint();}history.add(snapshot());return true;}
 int[] snapshot(){int[] a=new int[count+1];a[0]=target;System.arraycopy(pos,0,a,1,count);return a;}
 static int dist(int a,int b){return Math.abs(a%11-b%11)+Math.abs(a/11-b/11);}
 static int closest(int t,int[] choices){int best=Integer.MAX_VALUE,owner=-1;for(int i=0;i<choices.length;i++){int d=Game.distance2(t,choices[i]);if(d<best){best=d;owner=i;}else if(d==best)owner=-1;}return owner;}
 static boolean[] resolve(int[] old,int[] next){boolean[] blocked=new boolean[old.length];for(int i=0;i<old.length;i++)for(int j=i+1;j<old.length;j++)if(next[i]==next[j]){blocked[i]=true;blocked[j]=true;}boolean change;do{change=false;for(int i=0;i<old.length;i++)if(!blocked[i])for(int j=0;j<old.length;j++)if(i!=j&&(blocked[j]||old[j]==next[j])&&next[i]==old[j]){blocked[i]=true;change=true;break;}}while(change);return blocked;}
 int randomNeighbor(int p){int[] n=Game.neighbors(p);return n[rng.nextInt(n.length)];}
 int weightedNeighbor(int from,int b,int strength){int[] n=Game.neighbors(from);int total=0;for(int v:n)total+=weight(from,v,b)==3?strength:1;int r=rng.nextInt(total);for(int v:n){r-=weight(from,v,b)==3?strength:1;if(r<0)return v;}return n[0];}
 int itemMove(){if(item==WARP){ArrayList<Integer> candidates=new ArrayList<>();for(int t=0;t<121;t++)if(dist(t,target)>=4)candidates.add(t);return candidates.get(rng.nextInt(candidates.size()));}int dest=weightedNeighbor(target,bias,item==GUST?7:3);if(item==SPRING){int d=dest-target;for(int k=0;k<2;k++){int candidate=dest+d;boolean valid=false;for(int v:Game.neighbors(dest))if(v==candidate)valid=true;if(!valid)break;dest=candidate;}}return dest;}
 int targetMove(){if(itemGame())return itemMove();int[] n=Game.neighbors(target);if(dynamicVariable()){int total=0;for(int v:n)total+=weight(target,v,bias);int r=rng.nextInt(total);for(int v:n){r-=weight(target,v,bias);if(r<0)return v;}}if(mode==Mode.VARIABLE){if(weather==1&&rng.nextInt(100)<35)return target;if(weather==2&&rng.nextInt(100)<60){int desired=target%11<10?target+1:target-1;return desired;}}return n[rng.nextInt(n.length)];}
 boolean tacticalWindow(){return started&&mode==Mode.PURSUIT&&!done()&&(step==5||step==10)&&tactics<(step==5?count:count*2);}
 int tacticalPlayer(){return tactics%count;}
 boolean tactic(int tile){if(!tacticalWindow())return false;int p=tacticalPlayer();int[] old=pos.clone();if(tile>=0){if(tile>=121||dist(pos[p],tile)!=1)return false;for(int v:pos)if(v==tile)return false;pos[p]=tile;}tactics++;events.add(new Event(step,target,target,p,old,pos,pos,score,score,new boolean[count]));return true;}
 boolean advance(){if(!started||done()||tacticalWindow())return false;int[] previousScore=score.clone();before=pos.clone();proposed=pos.clone();bounce=new boolean[count];int oldTarget=target,oldBias=bias;
 if(itemGame())item=nextItem;
 if(sharedFrog())target=targetMove();
 if(multiFrog()){for(int i=0;i<count;i++){if(mode==Mode.COINS||paintGame())proposed[i]=randomNeighbor(pos[i]);else{int[] n=Game.neighbors(pos[i]);int best=999;ArrayList<Integer> cand=new ArrayList<>();for(int v:n){int d=dist(v,target);if(d<best){best=d;cand.clear();}if(d==best)cand.add(v);}proposed[i]=dist(pos[i],target)==0?pos[i]:cand.get(rng.nextInt(cand.size()));}}bounce=resolve(before,proposed);for(int i=0;i<count;i++){if(bounce[i]){collisions[i]++;continue;}pos[i]=proposed[i];if(mode==Mode.COINS&&pos[i]!=before[i]&&coins[pos[i]]){coins[pos[i]]=false;score[i]++;}if(mode==Mode.PURSUIT&&pos[i]==target)score[i]+=2;if(paintGame())paint[pos[i]]=i;}if(paintGame())updatePaint();}
 else if(mode==Mode.FOOTPRINT&&!visited[target]){for(int i=0;i<count;i++)for(int p:picks[i])if(p==target)score[i]+=1;}
 else if(mode==Mode.TERRITORY&&target!=oldTarget){int i=closest(target,start);if(i>=0){if(weightedTerritory()){territoryHits[i]++;score[i]=(int)Math.round(territoryHits[i]*visitValue(i));}else score[i]++;}}
 if(itemGame()){int owner=pickedOwner(target);if(owner>=0)score[owner]+=(item==GOLD?2:1)+(step+1==limit?3:0);}
 visited[target]=true;step++;if(dynamicVariable()&&!done()&&step==nextShift){int b;do{b=1+rng.nextInt(4);}while(b==bias);bias=b;nextShift=step+1+rng.nextInt(2);}if(itemGame()){nextItem=NONE;if(!done()&&(step+1)%3==0){nextItem=1+rng.nextInt(4);if(nextItem==GUST&&bias==0)bias=1+rng.nextInt(4);}}if(done()&&mode==Mode.VARIABLE&&!itemGame())for(int i=0;i<count;i++)score[i]=Math.max(0,20-dist(start[i],target));history.add(snapshot());Event e=new Event(step,oldTarget,target,-1,before,proposed,pos,score,previousScore,bounce);e.direction=oldBias;e.nextDirection=bias;if(itemGame()){e.item=item;e.nextItem=nextItem;}events.add(e);return true;}
 int remaining(){int n=0;for(boolean b:coins)if(b)n++;return n;}
}
