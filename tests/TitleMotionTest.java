package com.ryu.frogsfate;
public final class TitleMotionTest {
 public static void main(String[] args){
  TitleMotion m=new TitleMotion();int n=(TitleMotion.COLS+1)*(TitleMotion.ROWS+1)*2;
  float[] a=new float[n],b=new float[n];m.mesh(a,864,945,0,-1);m.mesh(b,864,945,1.2,.9);
  int changed=0;
  for(int j=0,k=0;j<=TitleMotion.ROWS;j++)for(int i=0;i<=TitleMotion.COLS;i++,k+=2){
   float x=i*864f/TitleMotion.COLS,y=j*945f/TitleMotion.ROWS;
   if(!Float.isFinite(b[k])||!Float.isFinite(b[k+1]))throw new AssertionError("finite");
   if(Math.abs(b[k]-x)>20||Math.abs(b[k+1]-y)>20)throw new AssertionError("displacement");
   if(i==0||i==TitleMotion.COLS||j==0||j==TitleMotion.ROWS||y<=350){
    if(Math.abs(b[k]-x)>.001||Math.abs(b[k+1]-y)>.001)throw new AssertionError("fixed title and border");
   }
   if(Math.abs(a[k]-b[k])+Math.abs(a[k+1]-b[k+1])>.05)changed++;
  }
  if(changed<80)throw new AssertionError("localized movement");
  if(TitleMotion.autoToss(0)!=-1||TitleMotion.autoToss(6)<0||TitleMotion.autoToss(18)<0||TitleMotion.autoToss(8)!=-1)throw new AssertionError("loop");
  if(TitleMotion.arc(0)!=0||TitleMotion.arc(1)!=0||TitleMotion.arc(.5)!=1)throw new AssertionError("arc");
  System.out.println("TitleMotionTest PASS: localized mesh, fixed edges/title, loop and arc");
 }
}
