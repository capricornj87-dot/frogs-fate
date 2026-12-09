package com.ryu.frogsfate;
import java.io.*;
import java.util.*;
public final class ArenaReportTest {
 static void ok(boolean b,String s){if(!b)throw new AssertionError(s);}
 public static void main(String[] args)throws Exception{for(Arena.Mode mode:Arena.Mode.values()){Arena a=new Arena(mode,new String[]{"A","B","C"},16,12);int tile=0;while(a.turn<a.count)ok(a.choose(tile++),"select");ok(a.start(),"start");while(!a.done()){if(a.tacticalWindow()){ok(a.tactic(-1),"tactic");continue;}ok(a.advance(),"advance");}ArenaReport r=new ArenaReport(a);ok(r.complete,"complete");for(int i=0;i<a.count;i++){int total=0;for(int n:r.gains[i])total+=n;ok(total==a.score[i],"score totals");if(a.multiFrog()){ok(r.moves[i]+r.stays[i]==a.limit,"movement");int b=0;for(int n:r.blocked[i])b+=n;ok(b==a.collisions[i],"collision totals");}}ArenaSeries s=new ArenaSeries(a,2);s.record();s.record();ok(s.rounds.size()==1,"idempotent");ok(s.next(44,16),"next");ByteArrayOutputStream b=new ByteArrayOutputStream();new ObjectOutputStream(b).writeObject(s);ArenaSeries loaded=(ArenaSeries)new ObjectInputStream(new ByteArrayInputStream(b.toByteArray())).readObject();ok(loaded.rounds.size()==1&&loaded.current.step==0,"restore");ok(r.csv().contains("target_after"),"CSV");}for(int i=0;i<11;i++)ok(SceneScore.generate(i).length>0,"music "+i);System.out.println("ArenaReportTest PASS");}
}
