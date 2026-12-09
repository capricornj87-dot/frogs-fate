package com.ryu.frogsfate;
import java.io.Serializable;
import java.util.*;
final class ArenaSeries implements Serializable {
 private static final long serialVersionUID=1L;
 final long id;final int limit;final ArrayList<Arena> rounds=new ArrayList<>();Arena current;boolean ended;
 ArenaSeries(Arena a,int limit){id=a.createdAt;this.limit=Math.max(0,Math.min(1000,limit));current=a;}
 void record(){if(current.done()&&!rounds.contains(current))rounds.add(current);if(limit>0&&rounds.size()>=limit)ended=true;}
 boolean next(long seed,int jumps){record();if(ended||!current.done())return false;current=new Arena(current.mode,current.names,jumps,seed,current.rules);return true;}
 int[] wins(){int[] w=new int[current.count];for(Arena a:rounds){int best=0;for(int x:a.score)best=Math.max(best,x);for(int i=0;i<w.length;i++)if(a.score[i]==best)w[i]++;}return w;}
 int[] totals(){int[] v=new int[current.count];for(Arena a:rounds)for(int i=0;i<v.length;i++)v[i]+=a.score[i];return v;}
}
