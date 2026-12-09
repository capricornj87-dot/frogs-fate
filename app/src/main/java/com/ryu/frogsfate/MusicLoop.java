package com.ryu.frogsfate;
import android.media.*;
import android.os.*;
import java.util.concurrent.*;
final class MusicLoop {
 private final Handler ui=new Handler(Looper.getMainLooper());private final ExecutorService worker=Executors.newSingleThreadExecutor();private AudioTrack track;private Future<?> task;private int scene=-1,version;private boolean wanted,closed;private float gain=.5f;
 void scene(int v){if(closed||scene==v)return;scene=v;int token=++version;if(task!=null)task.cancel(true);task=worker.submit(()->{short[] pcm=SceneScore.generate(v);if(pcm!=null&&!Thread.currentThread().isInterrupted())ui.post(()->install(token,pcm));});}
 private void install(int token,short[] pcm){if(closed||token!=version)return;AudioTrack next=null;try{next=new AudioTrack.Builder().setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()).setAudioFormat(new AudioFormat.Builder().setSampleRate(SceneScore.RATE).setEncoding(AudioFormat.ENCODING_PCM_16BIT).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build()).setTransferMode(AudioTrack.MODE_STATIC).setBufferSizeInBytes(pcm.length*2).build();if(next.write(pcm,0,pcm.length)!=pcm.length||next.setLoopPoints(0,pcm.length,-1)!=AudioTrack.SUCCESS){next.release();return;}next.setVolume(gain);if(track!=null)track.release();track=next;next=null;if(wanted)play();}catch(RuntimeException ex){if(next!=null)next.release();}}
 void volume(float v){gain=Math.max(0,Math.min(1,v));if(track!=null)try{track.setVolume(gain);}catch(RuntimeException ignored){}}
 void play(){wanted=true;if(track!=null)try{if(track.getPlayState()!=AudioTrack.PLAYSTATE_PLAYING)track.play();}catch(RuntimeException ignored){}}
 void pause(){wanted=false;if(track!=null)try{if(track.getPlayState()==AudioTrack.PLAYSTATE_PLAYING)track.pause();}catch(RuntimeException ignored){}}
 void release(){closed=true;wanted=false;version++;if(task!=null)task.cancel(true);worker.shutdownNow();ui.removeCallbacksAndMessages(null);if(track!=null){track.release();track=null;}}
}
