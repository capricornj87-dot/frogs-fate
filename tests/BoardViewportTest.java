package com.ryu.frogsfate;
public final class BoardViewportTest {
 static void close(float a,float b){if(Math.abs(a-b)>.001f)throw new AssertionError(a+" != "+b);}
 public static void main(String[] args){BoardViewport v=new BoardViewport();v.size(400,400);v.transform(2,100,150,100,150);close(v.scale,2);close(v.worldX(100),100);close(v.worldY(150),150);v.pan(-1000,-1000);close(v.x,-400);close(v.y,-400);v.pan(1000,1000);close(v.x,0);close(v.y,0);v.transform(100,200,200,200,200);close(v.scale,3);v.transform(.001f,200,200,200,200);close(v.scale,1);close(v.x,0);close(v.y,0);v.transform(2,200,200,200,200);v.size(500,500);close(v.scale,1);v.transform(2,200,200,210,220);close(v.worldX(210),200);close(v.worldY(220),200);System.out.println("BoardViewportTest PASS");}
}
