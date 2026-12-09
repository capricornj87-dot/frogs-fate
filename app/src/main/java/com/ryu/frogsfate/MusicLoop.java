package com.ryu.frogsfate;
import android.media.*;
/** Original synthesized instrumental loop, no external samples. */
final class MusicLoop {
 private AudioTrack track;
 MusicLoop(){try{int rate=22050,beat=11025;short[] pcm=new short[beat*16];int[] melody={72,76,79,76,74,77,81,77,71,74,79,74,72,76,79,76};int[] bass={48,48,55,55,50,50,57,57,47,47,55,55,48,48,55,55};for(int i=0;i<pcm.length;i++){int b=i/beat;double t=(i%beat)/(double)rate;double env=Math.min(1,t*120)*Math.exp(-t*7);double v=note(melody[b],t)*env*.19+note(bass[b],t)*Math.min(1,t*60)*Math.exp(-t*4)*.24;pcm[i]=(short)(v*8000);}track=new AudioTrack.Builder().setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()).setAudioFormat(new AudioFormat.Builder().setSampleRate(rate).setEncoding(AudioFormat.ENCODING_PCM_16BIT).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build()).setTransferMode(AudioTrack.MODE_STATIC).setBufferSizeInBytes(pcm.length*2).build();if(track.write(pcm,0,pcm.length)!=pcm.length||track.setLoopPoints(0,pcm.length,-1)!=AudioTrack.SUCCESS){release();}}catch(RuntimeException e){release();}}
 private double note(int midi,double t){double f=440*Math.pow(2,(midi-69)/12.0);return Math.sin(2*Math.PI*f*t)+.18*Math.sin(4*Math.PI*f*t);}
 void play(){try{if(track!=null&&track.getPlayState()!=AudioTrack.PLAYSTATE_PLAYING)track.play();}catch(RuntimeException ignored){}}
 void pause(){try{if(track!=null&&track.getPlayState()==AudioTrack.PLAYSTATE_PLAYING)track.pause();}catch(RuntimeException ignored){}}
 void release(){if(track!=null){track.release();track=null;}}
}