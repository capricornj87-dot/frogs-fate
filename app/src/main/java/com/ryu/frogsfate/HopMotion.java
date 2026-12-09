package com.ryu.frogsfate;
final class HopMotion {
 static int direction(int from,int to,int previous){int x=Integer.compare(to%11,from%11),y=Integer.compare(to/11,from/11);if(x==0&&y==0)return previous;if(y<0)return x<0?7:x>0?1:0;if(y>0)return x<0?5:x>0?3:4;return x>0?2:6;}
 static float clamp(float t){return Math.max(0,Math.min(1,t));}
 static float smooth(float t){t=clamp(t);return t*t*(3-2*t);}
 static final class Sample {final float travel,lift,crouch,stretch;final int frame;final float framePosition;final boolean contact;Sample(float a,float b,float c,float d,float e,boolean h){travel=a;lift=b;crouch=c;stretch=d;framePosition=Math.max(0,Math.min(15,e));frame=(int)framePosition;contact=h;}}
 static Sample at(float t,boolean hesitation,boolean stay){t=clamp(t);float wind=hesitation?.49f:.27f;if(stay){float q=(float)Math.sin(Math.PI*t);return new Sample(0,0,q*.2f,0,Math.min(3,q*4),false);}if(t<wind){float a=t/wind,q=hesitation&&a<.58f?.65f*(float)Math.sin(Math.PI*a/.58f):smooth(hesitation?(a-.58f)/.42f:a);return new Sample(0,0,q,0,Math.min(3,(int)(q*4)),false);}if(t<.83f){float a=(t-wind)/(.83f-wind);return new Sample(a,4*a*(1-a),0,(float)Math.sin(Math.PI*a),4+Math.min(6,a*7),false);}float a=(t-.83f)/.17f;return new Sample(1,0,1-smooth(a),0,11+Math.min(4,a*5),true);}
}
