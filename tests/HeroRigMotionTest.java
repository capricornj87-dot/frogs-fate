package com.ryu.frogsfate;
public final class HeroRigMotionTest {
 public static void main(String[] args){
  if(HeroRigMotion.autoToss(0)!=-1||HeroRigMotion.autoToss(6)<0||HeroRigMotion.autoToss(8)!=-1)throw new AssertionError("auto event");
  if(HeroRigMotion.blink(3.25)<.99||HeroRigMotion.blink(0)!=0)throw new AssertionError("blink");
  HeroRigMotion.Pose start=new HeroRigMotion.Pose(0,0,false),mid=new HeroRigMotion.Pose(0,.75,false),end=new HeroRigMotion.Pose(0,HeroRigMotion.TOSS,false);
  if(start.chipLift!=0||end.chipLift!=0||mid.chipLift<60||Math.abs(end.fingerAngle)>.001)throw new AssertionError("chip returns");
  for(int i=0;i<4000;i++){double t=i*.013;HeroRigMotion.Pose p=new HeroRigMotion.Pose(t,HeroRigMotion.autoToss(t),false);if(!Float.isFinite(p.bodyY)||Math.abs(p.bodyY)>3||Math.abs(p.headAngle)>2||p.blink<0||p.blink>1||p.chipScale<.29||p.chipScale>1.001||p.chipLift<0||p.chipLift>78)throw new AssertionError("bounded pose");}
  System.out.println("HeroRigMotionTest PASS: blink, bounded hierarchical transforms, chip flight and return");
 }
}
