package com.ryu.frogsfate;
import android.media.*;
import java.util.Random;
/** Local synthesized effects, independent of game outcomes. */
final class GameAudio {
 final AudioTrack[] tracks=new AudioTrack[3];
 GameAudio(){for(int k=0;k<3;k++){try{int rate=22050,n=rate*(k==0?130:k==1?170:390)/1000;short[] samples=new short[n];Random r=new Random(42+k);for(int i=0;i<n;i++){double t=i/(double)rate;double env=Math.exp(-t*(k==0?36:23));double wave=k==0?(.45*r.nextDouble()-.225+.33*Math.sin(2*Math.PI*2100*t)+.24*Math.sin(2*Math.PI*1440*t)):.5*Math.sin(2*Math.PI*(180*t-400*t*t))+.13*(r.nextDouble()-.5);if(k==2){double phase=2*Math.PI*(118*t-55*t*t+4*Math.sin(2*Math.PI*8*t)/50);double pulse=.65+.35*Math.sin(2*Math.PI*26*t);wave=(Math.sin(phase)*.50+Math.sin(phase*2)*.24+Math.sin(phase*3)*.13+.10*(r.nextDouble()-.5))*pulse;env=Math.min(1,t*50)*Math.exp(-t*6)*Math.min(1,(.39-t)*45);}samples[i]=(short)(wave*env*18000);}AudioTrack a=new AudioTrack.Builder().setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).setAudioFormat(new AudioFormat.Builder().setSampleRate(rate).setEncoding(AudioFormat.ENCODING_PCM_16BIT).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build()).setTransferMode(AudioTrack.MODE_STATIC).setBufferSizeInBytes(n*2).build();tracks[k]=a;a.write(samples,0,n);}catch(RuntimeException ex){if(tracks[k]!=null){tracks[k].release();tracks[k]=null;}}}}
 void play(int k,float volume){AudioTrack a=tracks[k];if(a==null)return;try{a.stop();a.reloadStaticData();a.setVolume(volume);a.play();}catch(RuntimeException ignored){}}
 void release(){for(AudioTrack a:tracks)if(a!=null)a.release();}
}