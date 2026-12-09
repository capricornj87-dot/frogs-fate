package com.ryu.frogsfate;

/** Localized motion field in source-art coordinates, with a fixed border and title. */
final class TitleMotion {
 static final int COLS=36, ROWS=40;
 static final float W=864f,H=945f;
 static final double LOOP=12.0, TOSS_LENGTH=1.85;
 private final float[] x,y,head,body,hand,foot;
 TitleMotion(){
  int n=(COLS+1)*(ROWS+1);x=new float[n];y=new float[n];head=new float[n];body=new float[n];hand=new float[n];foot=new float[n];
  for(int j=0,i=0;j<=ROWS;j++)for(int k=0;k<=COLS;k++,i++){
   float px=k*W/COLS,py=j*H/ROWS;x[i]=px;y[i]=py;
   float edge=Math.min(1,Math.min(Math.min(px,W-px),Math.min(py,H-py))/42f);
   float gate=Math.max(0,Math.min(1,(py-350)/45f))*edge;
   head[i]=gate*weight(px,py,357,465,202,150);
   body[i]=gate*weight(px,py,447,696,193,145);
   hand[i]=gate*weight(px,py,622,480,105,126);
   foot[i]=gate*weight(px,py,682,765,130,97);
  }
 }
 static float weight(float x,float y,float cx,float cy,float rx,float ry){
  float a=(x-cx)/rx,b=(y-cy)/ry,r=a*a+b*b;if(r>=1)return 0;float v=1-r;return v*v;
 }
 static double unit(double v){return Math.max(0,Math.min(1,v));}
 static double phase(double t){double p=t%LOOP;return p<0?p+LOOP:p;}
 static double autoToss(double t){double p=phase(t)-5.5;return p>=0&&p<=TOSS_LENGTH?p:-1;}
 static double envelope(double p){return p<0||p>1?0:Math.sin(Math.PI*p);}
 static double arc(double p){p=unit(p);return 4*p*(1-p);}
 void mesh(float[] dst,float width,float height,double t,double toss){
  if(dst.length!=(COLS+1)*(ROWS+1)*2)throw new IllegalArgumentException("mesh");
  double breath=Math.sin(t*2*Math.PI/4.8), sway=Math.sin(t*2*Math.PI/6.5), flick=envelope(toss/TOSS_LENGTH);
  float sx=width/W,sy=height/H;
  for(int i=0;i<x.length;i++){
   double hx=(y[i]-465)*.013*sway,hy=-(x[i]-357)*.013*sway;
   double dx=head[i]*(hx+2.0*sway+1.4*flick)+body[i]*2.0*breath+hand[i]*(3*sway+9*flick)+foot[i]*2.8*sway;
   double dy=head[i]*(hy+3.4*breath-3*flick)-body[i]*5.2*breath+hand[i]*(4*sway-11*flick)+foot[i]*3.4*breath;
   dst[i*2]=(float)(x[i]+dx)*sx;dst[i*2+1]=(float)(y[i]+dy)*sy;
  }
 }
}
