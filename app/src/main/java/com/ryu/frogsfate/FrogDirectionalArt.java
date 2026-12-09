package com.ryu.frogsfate;
import android.graphics.*;
/** Experimental articulated illustration. Approved artwork remains default. */
final class FrogDirectionalArt {
 final Paint p=new Paint(3);
 void oval(Canvas c,float l,float t,float r,float b,int a,int z){p.setStyle(Paint.Style.FILL);p.setShader(new LinearGradient(l,t,r,b,a,z,Shader.TileMode.CLAMP));c.drawOval(l,t,r,b,p);p.setShader(null);p.setColor(0xff173329);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.4f);c.drawOval(l,t,r,b,p);p.setStyle(Paint.Style.FILL);}
 void line(Canvas c,float x,float y,float a,float b,float w,int color){p.setShader(null);p.setColor(color);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeWidth(w);c.drawLine(x,y,a,b,p);}
 void poly(Canvas c,int color,float... v){Path q=new Path();q.moveTo(v[0],v[1]);for(int i=2;i<v.length;i+=2)q.lineTo(v[i],v[i+1]);q.close();p.setColor(color);c.drawPath(q,p);}
 void leg(Canvas c,float x,float y,float k,float b,float a,float z){line(c,x,y,k,b,16,0xff173b2a);line(c,x,y,k,b,12,0xff65984d);line(c,k,b,a,z,8,0xff347347);for(int i=-1;i<=1;i++)line(c,a,z,a+i*5,z+4,3,0xff90bc66);}
 void draw(Canvas c,float x,float y,float r,int dir,HopMotion.Sample m){c.save();c.translate(x,y);c.scale(r/50,r/50);boolean rear=dir==0||dir==1||dir==7,side=dir==2||dir==6;if(dir>=5)c.scale(-1,1);float q=m.crouch*9,e=m.stretch*14,o=side?9:dir==0||dir==4?0:5,h=-8+q-e*.25f;
 leg(c,-17,8+q,-28-e*.6f,20+q,-34-e,35);leg(c,17,8+q,28+e*.6f,20+q,34+e,35);oval(c,-26,-12+q,26,29+q*.3f,0xff6d994e,0xff255139);poly(c,0xff17262b,-24,-4+q,-16,26,0,21,16,26,24,-4+q,0,6);if(!rear){poly(c,0xffe3d1a1,-12,-1+q,0,19,12,-1+q);poly(c,0xff952f43,-10,q,0,4+q,10,q,10,10+q,0,6+q,-10,10+q);}else line(c,0,2+q,0,22,1.4f,0xffb19865);
 oval(c,-28+o,h-22,28+o,h+19,0xffa9cc69,0xff397944);if(!rear){oval(c,-17+o,h-25,-1+o,h-7,0xffc7d78a,0xff579047);oval(c,5+o,h-25,21+o,h-7,0xffc7d78a,0xff579047);oval(c,-12+o,h-21,-5+o,h-11,0xff55432b,0xff121a18);oval(c,10+o,h-21,17+o,h-11,0xff55432b,0xff121a18);oval(c,-22+o,h+1,25+o,h+17,0xffe1d19b,0xffa9b16c);p.setColor(0xff263b2a);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.8f);c.drawArc(-19+o,h-2,22+o,h+12,8,158,false,p);p.setStyle(Paint.Style.FILL);}else line(c,-18+o,h+6,17+o,h+7,1,0xff417448);
 oval(c,-35+o,h-28,35+o,h-14,0xff414347,0xff101c22);p.setShader(new LinearGradient(-23+o,h-48,23+o,h-20,0xff4a4c50,0xff10191d,Shader.TileMode.CLAMP));c.drawRoundRect(-23+o,h-48,23+o,h-20,5,5,p);p.setShader(null);p.setColor(0xffc59b46);c.drawRect(-23+o,h-28,23+o,h-23,p);line(c,-19+o,h-45,-19+o,h-31,2,0xff737270);c.restore();}
}
