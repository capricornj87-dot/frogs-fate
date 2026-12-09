package com.ryu.frogsfate;
import java.util.*;
public class GameTest {
 static int checks=0; static void check(boolean b,String m){checks++;if(!b)throw new AssertionError(m);}
 public static void main(String[] args){Random rng=new Random(5);int[] rings=new int[6];int[] colors=new int[4];int[] sp=new int[3];for(int y=-5;y<=5;y++)for(int x=-5;x<=5;x++){Game.Cell c=new Game.Cell(x,y);rings[c.ring()]++;if(c.color()>=0)colors[c.color()]++;if(c.special()>=0)sp[c.special()]++;}
 check(Arrays.equals(rings,new int[]{1,8,16,24,32,40}),"ring counts");check(Arrays.equals(colors,new int[]{20,20,20,20}),"colors");check(Arrays.equals(sp,new int[]{20,20,1}),"special");
 for(Game.Cell c:new Game.Cell[]{new Game.Cell(0,0),new Game.Cell(5,0),new Game.Cell(5,5)}){int stay=0;for(int i=0;i<100000;i++){Game.Cell q=Game.step(c,rng);if(q.x==c.x&&q.y==c.y)stay++;check(Math.abs(q.x-c.x)+Math.abs(q.y-c.y)<=1,"movement");}check(Math.abs(stay/100000.0-.2)<.006,"stay probability");}
 for(int n=1;n<=4;n++){String[] names=new String[n];Arrays.fill(names,"P");Game g=new Game(names,rng);for(int r=0;r<40;r++){long initial=wealth(g);for(int i=0;i<n;i++){check(g.active()==(g.first+i)%n,"turn");long bet=Math.min(10,g.players[g.active()].balance);g.confirm(new int[]{bet==0?-1:2,-1,-1},new long[]{bet,0,0},rng);}check(g.phase==Game.Phase.RUNNING,"locked");for(int i=0;i<g.steps;i++)g.advance();check(g.phase==Game.Phase.FINISHED,"finish");check(wealth(g)==initial,"conservation");long w=wealth(g);g.advance();check(w==wealth(g),"no duplicate settle");g.next(rng);}check(g.claim(0,"2026-12-09"),"claim");check(!g.claim(0,"2026-12-09"),"no duplicate claim");}
 System.out.println("PASS: "+checks+" assertions");}
 static long wealth(Game g){long w=g.house+g.jackpot;for(long c:g.carry)w+=c;for(Game.Player p:g.players)w+=p.balance;return w;}
}
