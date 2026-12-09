package com.ryu.frogsfate;
import java.util.*;
import java.io.*;
public final class ArenaItemTest {
 static void ok(boolean b,String s){if(!b)throw new AssertionError(s);}
 public static void main(String[] args)throws Exception{
  int[] effects=new int[5];
  for(int seed=0;seed<300;seed++){
   Arena a=new Arena(Arena.Mode.VARIABLE,new String[]{"A","B","C","D"},20,seed);
   ok(a.itemGame()&&a.limit==30&&a.tickMillis()==1000,"30 seconds");
   for(int t=0;t<20;t++)ok(a.choose(t),"choose");
   ok(a.turn==4&&!a.choose(30),"five cap");
   ok(a.choose(2)&&a.turn==0&&a.pickCount(0)==4,"cancel");
   ok(a.choose(60)&&a.turn==4,"replace");
   ok(a.start()&&!a.cancelLast()&&!a.choose(25),"locked");
   int events=0;
   while(!a.done()){
    int old=a.target;int[] prev=a.score.clone();ok(a.advance(),"advance");
    Arena.Event e=a.events.get(a.events.size()-1);
    ok(e.item==a.item&&e.nextItem==a.nextItem,"event");
    if(e.item!=0){events++;effects[e.item]++;ok(e.step%3==0,"cadence");}
    int d=Arena.dist(old,a.target);
    ok(e.item==Arena.WARP?d>=4:e.item==Arena.SPRING?d>=1&&d<=3:d==1,"move");
    int owner=a.pickedOwner(a.target);
    for(int i=0;i<a.count;i++)ok(a.score[i]-prev[i]==(i==owner?(e.item==Arena.GOLD?2:1)+(a.done()?3:0):0),"score");
   }
   ok(events==10&&a.events.size()==30,"exact item cadence");
   ByteArrayOutputStream b=new ByteArrayOutputStream();new ObjectOutputStream(b).writeObject(a);Arena loaded=(Arena)new ObjectInputStream(new ByteArrayInputStream(b.toByteArray())).readObject();ok(loaded.done()&&loaded.itemGame()&&Arrays.equals(loaded.score,a.score),"save");
  }
  for(int i=1;i<5;i++)ok(effects[i]>0,"item coverage");
  System.out.println("ArenaItemTest PASS: 300 seeded rounds, 3000 items, scoring, cancel, movement and serialization");
 }
}
