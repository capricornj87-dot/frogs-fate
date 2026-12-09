package com.ryu.frogsfate;
/** Deterministic, hierarchical idle motion in original source pixels. */
final class HeroRigMotion {
 static final double TOSS=1.45;
 static double clamp(double x){return Math.max(0,Math.min(1,x));}
 static double smooth(double x){x=clamp(x);return x*x*(3-2*x);}
 static double cycle(double x,double period){double t=x%period;return t<0?t+period:t;}
 static double wave(double t,double period){return Math.sin(t*2*Math.PI/period);}
 static double blinkAt(double t,double center){double d=Math.abs(t-center);return d>=.12?0:smooth(1-d/.12);}
 static double blink(double t){double p=cycle(t,13.7);return Math.max(blinkAt(p,3.25),Math.max(blinkAt(p,8.4),blinkAt(p,8.72)));}
 static double autoToss(double t){double p=cycle(t,12.8)-5.7;return p>=0&&p<TOSS?p:-1;}
 static double tossProgress(double t){return t<0?0:clamp(t/TOSS);}
 static double flick(double t){double q=tossProgress(t);return Math.sin(Math.PI*q);}
 static double flight(double t){double q=tossProgress(t);if(q<.16||q>.91)return 0;double p=(q-.16)/.75;return 4*p*(1-p);}
 static final class Pose {
  final float bodyY,bodyScale,headAngle,hatAngle,capeAngle,leftAngle,sleeveAngle,handAngle,fingerAngle,nearAngle,farAngle,bowAngle,chainY,mouthY,blink,chipLift,chipX,chipAngle,chipScale;
  Pose(double t,double toss,boolean tap){
   double breath=wave(t,3.55),sway=wave(t,6.4),f=flick(toss),air=flight(toss),q=tossProgress(toss);
   bodyY=(float)(-2.4*breath);bodyScale=(float)(1+.006*breath);
   headAngle=(float)(.85*sway-.8*f);hatAngle=(float)(.75*wave(t-.16,6.4)+.65*f);
   capeAngle=(float)(.65*wave(t-.24,3.55));leftAngle=(float)(.6*wave(t-.1,4.6));
   sleeveAngle=(float)(-.55*sway-1.8*f);handAngle=(float)(1.1*sway-3.2*f);fingerAngle=(float)(5.5*f);
   nearAngle=(float)(.55*wave(t-.28,5.7));farAngle=(float)(-.35*wave(t-.42,5.7));
   bowAngle=(float)(.8*wave(t-.2,3.55));chainY=(float)(.9*wave(t-.33,3.55));mouthY=(float)(-.75*f);
   blink=(float)Math.max(blink(t),tap&&toss>=0?blinkAt(toss,.18):0);
   chipLift=(float)(77*air);chipX=(float)(10*Math.sin(Math.PI*q));chipAngle=(float)(air>0?360*smooth((q-.16)/.75):0);
   chipScale=(float)(1-.7*air*Math.abs(Math.sin(q*Math.PI*4)));
  }
 }
}
