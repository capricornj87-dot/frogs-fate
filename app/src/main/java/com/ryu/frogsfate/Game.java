package com.ryu.frogsfate;

import java.io.Serializable;
import java.util.*;

/** Local, non-redeemable virtual points only. All decisions are locked before drawing. */
public final class Game implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final int RING=0, COLOR=1, SPECIAL=2;
    public static final String[][] LABELS={{"0","1","2","3","4","5"},{"화염","심연","황혼","초원"},{"심판선","균열선","백색 중심"}};
    public static final long INITIAL=1000, DAILY=300;
    public enum Phase { BETTING, RUNNING, FINISHED }
    public static final class Cell implements Serializable {
        private static final long serialVersionUID=1L;
        public final int x,y;
        public Cell(int x,int y){if(Math.abs(x)>5||Math.abs(y)>5)throw new IllegalArgumentException();this.x=x;this.y=y;}
        public int ring(){return Math.max(Math.abs(x),Math.abs(y));}
        public int special(){return x==0&&y==0?2:x==0||y==0?0:Math.abs(x)==Math.abs(y)?1:-1;}
        public int color(){return special()>=0?-1:x>0?(y<0?0:1):(y>0?2:3);}
        public int value(int category){return category==RING?ring():category==COLOR?color():special();}
    }
    public static final class Player implements Serializable {
        private static final long serialVersionUID=1L;
        public final String name;
        public long balance=INITIAL, payout, stake;
        public String lastClaim="";
        public final int[] picks={-1,-1,-1};
        public final long[] amounts={0,0,0};
        Player(String name){this.name=name;}
    }
    public final Player[] players;
    public final long[] carry={0,0,0};
    public long jackpot=200, house=0;
    public int round=1, first=0, completed=0, steps;
    public Phase phase=Phase.BETTING;
    public Cell[] path;
    public int shown=0;
    public Game(String[] names,Random random){if(names.length<1||names.length>4)throw new IllegalArgumentException(); players=new Player[names.length];for(int i=0;i<names.length;i++)players[i]=new Player(names[i]);steps=16+random.nextInt(5);}
    public int active(){return (first+completed)%players.length;}
    public static Cell step(Cell c,Random random){
        if(random.nextInt(5)==0)return new Cell(c.x,c.y);
        ArrayList<Cell> possible=new ArrayList<>(4);
        if(c.x<5)possible.add(new Cell(c.x+1,c.y));if(c.x>-5)possible.add(new Cell(c.x-1,c.y));
        if(c.y<5)possible.add(new Cell(c.x,c.y+1));if(c.y>-5)possible.add(new Cell(c.x,c.y-1));
        return possible.get(random.nextInt(possible.size()));
    }
    public void confirm(int[] picks,long[] amounts,Random random){
        if(phase!=Phase.BETTING||picks.length!=3||amounts.length!=3)throw new IllegalStateException();
        Player p=players[active()]; long total=0;
        for(int i=0;i<3;i++){if(amounts[i]<0||amounts[i]>p.balance||picks[i]<-1||picks[i]>=LABELS[i].length||(picks[i]==-1)!=(amounts[i]==0))throw new IllegalArgumentException("Invalid choice");total=Math.addExact(total,amounts[i]);}
        if(total>p.balance)throw new IllegalArgumentException("Insufficient points");
        System.arraycopy(picks,0,p.picks,0,3);System.arraycopy(amounts,0,p.amounts,0,3);p.balance-=total;p.stake=total;p.payout=0;
        if(++completed==players.length){path=new Cell[steps+1];path[0]=new Cell(0,0);for(int i=1;i<path.length;i++)path[i]=step(path[i-1],random);shown=0;phase=Phase.RUNNING;}
    }
    public void advance(){if(phase!=Phase.RUNNING)return;if(shown<steps)shown++;if(shown==steps)settle();}
    private void settle(){
        Cell end=path[steps];
        for(int k=0;k<3;k++){
            long total=0, winning=0;int result=end.value(k);
            for(Player p:players){total+=p.amounts[k];if(result>=0&&p.picks[k]==result)winning+=p.amounts[k];}
            long pool=total*93/100+carry[k], add=total*2/100;
            jackpot+=add;house+=total-total*93/100-add;
            if(winning==0){carry[k]=pool;continue;}
            carry[k]=0;long paid=0;
            for(Player p:players)if(p.picks[k]==result&&p.amounts[k]>0){long award=proportion(pool,p.amounts[k],winning);pay(p,award);paid+=award;}
            house+=pool-paid;
        }
        if(end.special()==2){long winning=0;for(Player p:players)if(p.picks[SPECIAL]==2)winning+=p.amounts[SPECIAL];
            if(winning>0){long pool=Math.min(1000,jackpot*70/100),paid=0;for(Player p:players)if(p.picks[SPECIAL]==2){long award=proportion(pool,p.amounts[SPECIAL],winning);pay(p,award);paid+=award;}jackpot-=paid;}
        }
        phase=Phase.FINISHED;
    }
    private static long proportion(long pool,long amount,long total){return java.math.BigInteger.valueOf(pool).multiply(java.math.BigInteger.valueOf(amount)).divide(java.math.BigInteger.valueOf(total)).longValueExact();}
    private static void pay(Player p,long amount){p.balance+=amount;p.payout+=amount;}
    public void next(Random random){if(phase!=Phase.FINISHED)throw new IllegalStateException();round++;first=(first+1)%players.length;completed=0;shown=0;steps=16+random.nextInt(5);path=null;phase=Phase.BETTING;for(Player p:players){Arrays.fill(p.picks,-1);Arrays.fill(p.amounts,0);p.stake=p.payout=0;}}
    public boolean claim(int player,String date){if(phase!=Phase.BETTING||completed!=0)return false;Player p=players[player];if(date.compareTo(p.lastClaim)<=0)return false;p.lastClaim=date;p.balance+=DAILY;return true;}
}
