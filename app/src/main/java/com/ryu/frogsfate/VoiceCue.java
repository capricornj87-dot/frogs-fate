package com.ryu.frogsfate;
import android.content.Context;
import android.speech.tts.*;
final class VoiceCue {
 private TextToSpeech engine;private boolean ready,closed;
 VoiceCue(Context c){engine=new TextToSpeech(c.getApplicationContext(),status->{if(closed||status!=TextToSpeech.SUCCESS||engine==null)return;try{for(Voice v:engine.getVoices())if(!v.isNetworkConnectionRequired()&&"ko".equals(v.getLocale().getLanguage())){ready=engine.setVoice(v)==TextToSpeech.SUCCESS;if(ready){engine.setPitch(1.18f);engine.setSpeechRate(.96f);break;}}}catch(RuntimeException ignored){ready=false;}});}
 void say(String s){if(ready&&!closed)engine.speak(s,TextToSpeech.QUEUE_FLUSH,null,"frog");}
 void stop(){if(engine!=null)engine.stop();}
 void release(){closed=true;if(engine!=null){engine.stop();engine.shutdown();engine=null;}}
}
