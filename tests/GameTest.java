package com.ryu.frogsfate;
import java.util.*;
import java.io.*;
public class GameTest {
 static int checks=0;static void ck(boolean b){checks++;if(!b)throw new AssertionError("check "+checks);}
 public static void main(String[] args)throws Exception{
  Random r=new Random(27);
  for(int n=16;n<=20;n++){double[] p=Game.distribution(n,20);ck(Math.abs(Arrays.stream(p).sum()-1)<1e-12);for(int i=0;i<121;i++){ck(p[i]>0);ck(Math.abs(p[i]-p[120-i])<1e-12);}}
  for(int t:new int[]{0,5,60}){int stay=0;for(int i=0;i<100000;i++){int q=Game.step(t,20,r);if(q==t)stay++;else ck(Math.abs(q%11-t%11)+Math.abs(q/11-t/11)==1);}ck(Math.abs(stay/100000.0-.2)<.006);}
  for(int n=1;n<=4;n++){String[] names=new String[n];Arrays.fill(names,"P");Game.Rules rules=new Game.Rules();rules.cap=100;Game g=new Game(names,rules,r);
   for(int k=0;k<200&&g.phase!=Game.Phase.ENDED;k++){ck(g.wealth()==g.totalInitial);while(g.phase==Game.Phase.BETTING){int t=Game.CENTER; if(g.place(t,1)){ck(g.undo());ck(g.place(t,1));}for(int j=0;j<8;j++)g.place(r.nextInt(121),1+r.nextInt(20));g.finishTurn();}if(!g.start(r)){g.reopen();break;}ByteArrayOutputStream b=new ByteArrayOutputStream();new ObjectOutputStream(b).writeObject(g);Game restored=(Game)new ObjectInputStream(new ByteArrayInputStream(b.toByteArray())).readObject();ck(Arrays.equals(g.path,restored.path));g=restored;while(g.phase==Game.Phase.RUNNING)g.advance();ck(g.wealth()==g.totalInitial);ck(g.frog>=0);ck(g.history.size()==k+1);long w=g.wealth();g.advance();ck(g.wealth()==w);g.next(r);}
  }
  Game.Rules rr=new Game.Rules();rr.cap=100;
  Game pvp=new Game(new String[]{"A","B"},rr,r,Game.Mode.CLOSEST);ck(pvp.place(60,pvp.entry()));pvp.finishTurn();ck(!pvp.place(60,pvp.entry()));ck(pvp.place(61,pvp.entry()));pvp.finishTurn();ck(pvp.start(r));while(pvp.phase==Game.Phase.RUNNING)pvp.advance();ck(pvp.wealth()==pvp.totalInitial);ck(pvp.frog==0);ck(pvp.players[0].payout+pvp.players[1].payout==2*pvp.entry());
  for(int i=0;i<30;i++){Game hidden=new Game(new String[]{"A","B"},rr,r,Game.Mode.HIDDEN);ck(hidden.place(60,1));hidden.finishTurn();ck(!hidden.place(60,1));ck(hidden.place(0,1));hidden.finishTurn();ck(hidden.reveal(r));ck(hidden.phase==Game.Phase.REVEALED);ck(hidden.wealth()==hidden.totalInitial);int[] locked=hidden.path.clone();ck(!hidden.place(60,1));ck(hidden.start(r));ck(Arrays.equals(locked,hidden.path));ck(Math.abs(Arrays.stream(hidden.probs).sum()-1)<1e-12);while(hidden.phase==Game.Phase.RUNNING)hidden.advance();ck(hidden.wealth()==hidden.totalInitial);ck(hidden.frog>=0);}
  double[] avg=Game.uniformDistribution(20,20),expected=new double[121];for(int s=0;s<121;s++){double[] p=Game.distribution(20,20,s);for(int t=0;t<121;t++)expected[t]+=p[t]/121;}for(int t=0;t<121;t++)ck(Math.abs(avg[t]-expected[t])<1e-12);
  Game.Rules limited=new Game.Rules();limited.roundLimit=1;limited.entry=37;Game q=new Game(new String[]{"A","B"},limited,r,Game.Mode.CLOSEST);ck(q.place(60,37));q.finishTurn();ck(q.place(61,37));q.finishTurn();ck(q.start(r));while(q.phase==Game.Phase.RUNNING)q.advance();q.next(r);ck(q.phase==Game.Phase.ENDED);ck(q.history.size()==1);ck(q.wealth()==q.totalInitial);
  System.out.println("PASS: "+checks+" assertions");
 }
}
