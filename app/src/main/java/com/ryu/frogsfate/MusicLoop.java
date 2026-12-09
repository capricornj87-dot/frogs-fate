package com.ryu.frogsfate;
import android.media.*;
import java.util.Random;
/** Original 16-bar instrumental: swing piano, plucked bass and brushed percussion. */
final class MusicLoop {
 private AudioTrack track;
 MusicLoop(){try{int rate=22050,beat=rate*60/112,n=beat*64;short[] pcm=new short[n];int[][] chords={{60,64,67,71},{57,60,64,67},{62,65,69,72},{55,59,62,65},{60,64,67,71},{60,63,67,69},{62,65,69,72},{55,59,62,65}};int[] bass={48,45,50,43,48,48,50,43};Random rng=new Random(317);for(int i=0;i<n;i++){int b=i/beat,bar=b/4,idx=bar%8;double t=(i%beat)/(double)rate,d=beat/(double)rate;double env=Math.min(1,t*150)*Math.exp(-t*6);double off=t-d*.65;double swing=off>=0?Math.min(1,off*120)*Math.exp(-off*12):0;int[] chord=chords[idx];double melody=note(chord[(b+bar)%4]+12,t)*env*.12;double harmony=0;for(int c:chord)harmony+=note(c,t)*env*.019+note(c,Math.max(0,off))*swing*.013;double low=note(bass[idx]+(b%4==2?7:0),t)*Math.min(1,t*120)*Math.exp(-t*4)*.20;double noise=(rng.nextDouble()*2-1)*(.055*Math.exp(-t*35)+(off>=0?.035*Math.exp(-off*50):0));pcm[i]=(short)Math.max(-32767,Math.min(32767,(melody+harmony+low+noise)*15000));}track=new AudioTrack.Builder().setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()).setAudioFormat(new AudioFormat.Builder().setSampleRate(rate).setEncoding(AudioFormat.ENCODING_PCM_16BIT).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build()).setTransferMode(AudioTrack.MODE_STATIC).setBufferSizeInBytes(n*2).build();if(track.write(pcm,0,n)!=n||track.setLoopPoints(0,n,-1)!=AudioTrack.SUCCESS)release();}catch(RuntimeException e){release();}}
 private double note(int midi,double t){double f=440*Math.pow(2,(midi-69)/12.0);return Math.sin(2*Math.PI*f*t)+.21*Math.sin(4*Math.PI*f*t)*Math.exp(-t*8)+.07*Math.sin(6*Math.PI*f*t)*Math.exp(-t*13);}
 void volume(float v){if(track!=null)try{track.setVolume(v);}catch(RuntimeException ignored){}}
 void play(){try{if(track!=null&&track.getPlayState()!=AudioTrack.PLAYSTATE_PLAYING)track.play();}catch(RuntimeException ignored){}}
 void pause(){try{if(track!=null&&track.getPlayState()==AudioTrack.PLAYSTATE_PLAYING)track.pause();}catch(RuntimeException ignored){}}
 void release(){if(track!=null){track.release();track=null;}}
}