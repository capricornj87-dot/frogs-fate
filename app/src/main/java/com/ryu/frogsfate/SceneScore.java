package com.ryu.frogsfate;
import java.util.Random;
final class SceneScore {
 static final int HOME=0,CLASSIC=1,CLOSEST=2,HIDDEN=3,REPORT=4,SETTINGS=5,ARENA=6,RATE=22050;
 static final int[] BPM={104,116,122,88,76,92,124,96,132,108,100};
 static final int[][] ROOT={{60,57,62,55},{60,65,62,55},{62,59,64,57},{57,53,62,52},{60,55,57,53},{65,62,67,60},{67,64,69,62},{57,62,55,60},{62,65,57,60},{60,64,57,55},{65,60,62,67}};
 static short[] generate(int scene){int beat=RATE*60/BPM[scene],n=beat*32;short[] pcm=new short[n];Random rng=new Random(713+scene);double[][] notes=new double[4][4];for(int b=0;b<4;b++)for(int k=0;k<4;k++)notes[b][k]=440*Math.pow(2,(ROOT[scene][b]+new int[]{0,scene==3?3:4,7,scene==2?10:11}[k]-69)/12.0);
 for(int i=0;i<n;i++){if((i&8191)==0&&Thread.currentThread().isInterrupted())return null;int b=i/beat,bar=b/4%4;double t=(i%beat)/(double)RATE,d=beat/(double)RATE,off=t-d*(scene==2?.50:.66);double e=Math.min(1,t*100)*Math.exp(-t*(scene==4?3:6)),s=off>0?Math.min(1,off*100)*Math.exp(-off*10):0,h=0;for(int k=0;k<4;k++){double f=notes[bar][k];h+=tone(f,t)*e*.045+tone(f,Math.max(0,off))*s*.016;}double bass=tone(notes[bar][0]/2,t)*Math.min(1,t*120)*Math.exp(-t*4)*.24,lead=tone(notes[bar][(b+bar)%4]*2,t)*e*(scene==3?.08:.12),noise=(rng.nextDouble()*2-1)*Math.min(1,t*160)*(.035*Math.exp(-t*32)+(off>0?.02*Math.exp(-off*45):0));double fade=Math.min(1,Math.min(i,n-1-i)/(RATE*.025));pcm[i]=(short)Math.max(-32767,Math.min(32767,(h+bass+lead+noise)*fade*21000));}return pcm;}
 static double tone(double f,double t){double a=2*Math.PI*f*t;return Math.sin(a)+.19*Math.sin(2*a)*Math.exp(-t*7)+.05*Math.sin(3*a)*Math.exp(-t*12);}
}
