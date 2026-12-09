package com.ryu.frogsfate;
import java.util.*;
/** Derived solely from recorded events and positions. Never consumes RNG. */
final class ArenaReport {
 final Arena a;final int[][] visits,attempts,gains,blocked;final int[] target=new int[121],moves,stays;final boolean complete;
 ArenaReport(Arena a){this.a=a;complete=!a.incompleteEvents;visits=new int[a.count][121];attempts=new int[a.count][121];gains=new int[a.count][121];blocked=new int[a.count][121];moves=new int[a.count];stays=new int[a.count];if(!a.history.isEmpty()){if(a.mode!=Arena.Mode.COINS)target[a.history.get(0)[0]]++;if(a.multiFrog())for(int i=0;i<a.count;i++)if(a.start[i]>=0)visits[i][a.start[i]]++;}
 if(complete){for(Arena.Event e:a.events){if(e.tacticalPlayer>=0){int i=e.tacticalPlayer;if(e.after[i]!=e.before[i])visits[i][e.after[i]]++;continue;}if(a.mode!=Arena.Mode.COINS)target[e.targetAfter]++;for(int i=0;i<a.count;i++){if(a.multiFrog()){attempts[i][e.proposed[i]]++;visits[i][e.after[i]]++;if(e.blocked[i])blocked[i][e.proposed[i]]++;if(e.before[i]==e.after[i])stays[i]++;else moves[i]++;}if(e.delta[i]>0)gains[i][a.multiFrog()?e.after[i]:e.targetAfter]+=e.delta[i];}}}else{for(int k=1;k<a.history.size();k++){int[] h=a.history.get(k);if(a.mode!=Arena.Mode.COINS)target[h[0]]++;if(a.multiFrog())for(int i=0;i<a.count;i++)visits[i][h[i+1]]++;}}}
 int rank(int i){int r=1;for(int x:a.score)if(x>a.score[i])r++;return r;}
 int unique(int i){int n=0;for(int x:visits[i])if(x>0)n++;return n;}
 static String csv(String s){if(!s.isEmpty()&&"=+-@\t\r".indexOf(s.charAt(0))>=0)s="'"+s;return "\""+s.replace("\""," \"\"".trim())+"\"";}
 String csv(){StringBuilder b=new StringBuilder("\uFEFFstep,event,player,from,attempt,landing,blocked,delta,total,target_before,target_after\n");for(Arena.Event e:a.events)for(int i=0;i<a.count;i++){if(e.tacticalPlayer>=0&&e.tacticalPlayer!=i)continue;b.append(e.step).append(',').append(e.tacticalPlayer>=0?"tactic":"hop").append(',').append(csv(a.names[i])).append(',').append(e.before[i]).append(',').append(e.proposed[i]).append(',').append(e.after[i]).append(',').append(e.blocked[i]).append(',').append(e.delta[i]).append(',').append(e.points[i]).append(',').append(e.targetBefore).append(',').append(e.targetAfter).append('\n');}return b.toString();}
}
