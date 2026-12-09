package com.ryu.frogsfate;
import java.util.*;
public final class ArenaRebuildTest {
 static void ok(boolean x,String s){if(!x)throw new AssertionError(s);}
 public static void main(String[] args){
  String[] names={"A","B"};
  Arena t=new Arena(Arena.Mode.TERRITORY,names,20,9);
  ok(t.choose(0)&&t.choose(120)&&t.turn==2,"pick");ok(t.choose(0)&&t.turn==0&&t.start[1]==120,"cancel earlier");ok(t.choose(60)&&t.turn==2,"replace");
  double[] e=t.expectedVisits();ok(e[0]>e[1]&&t.visitValue(0)<t.visitValue(1),"fair inverse probability");
  ok(Math.abs(e[0]*t.visitValue(0)-100)<1e-9&&Math.abs(e[1]*t.visitValue(1)-100)<1e-9,"expected equal");
  ok(t.start()&&!t.cancelLast(),"locked");
  while(!t.done())t.advance();for(int i=0;i<t.count;i++)ok(t.score[i]==Math.round(t.territoryHits[i]*t.visitValue(i)),"rounding");
  int[] p=new int[121];Arrays.fill(p,-1);p[0]=p[1]=p[2]=p[12]=p[120]=0;ok(Arrays.equals(Arena.paintStats(p,0),new int[]{3,5,4,2}),"components");p[1]=1;ok(Arena.paintStats(p,0)[0]==0,"cut bridge");
  for(int seed=0;seed<100;seed++){Arena a=new Arena(Arena.Mode.FOOTPRINT,names,20,seed);ok(a.choose(0)&&a.choose(120)&&a.start()&&a.limit==60,"60 hops");while(!a.done()){a.advance();for(int i=0;i<a.count;i++)ok(a.score[i]==Arena.paintStats(a.paint,i)[0],"paint score");}ok(a.events.size()==60,"events");
   Arena v=new Arena(Arena.Mode.VARIABLE,names,20,seed,1);ok(v.choose(0)&&v.choose(120)&&v.start(),"variable");ok(v.limit==2||v.limit==3,"short round");v.advance();ok(v.bias>=1&&v.bias<=4,"shift");while(!v.done())v.advance();}
  System.out.println("ArenaRebuildTest PASS");
 }
}
