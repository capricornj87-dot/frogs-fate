package com.ryu.frogsfate;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;
/** Illustrated production assets extracted from approved reference artwork. */
public final class RoyalArt {
 private final Context context;private final Map<String,Bitmap> cache=new HashMap<>();
 private static final String[] TILE={"tile_crown","tile_clover","tile_dice","tile_star","tile_question"};
 private static final String[] STACK={"stack_red","stack_blue","stack_gold","stack_green"};
 // Decorative pattern only. Every real outcome remains coordinate-based.
 private static final String[] PATTERN={"01232142310","34222110324","21304233120","12331024321","43024213021","20132434132","03410324134","32143130421","43201030420","14232104321","03143023104"};
 public RoyalArt(Context c){context=c.getApplicationContext();}
 Bitmap bitmap(String name){Bitmap b=cache.get(name);if(b!=null)return b;try(InputStream in=context.getAssets().open("royal/"+name+(name.startsWith("title_layers/")?".png":".webp"))){BitmapFactory.Options o=new BitmapFactory.Options();o.inScaled=false;b=BitmapFactory.decodeStream(in,null,o);if(b==null)throw new IOException("decode");cache.put(name,b);return b;}catch(IOException e){throw new IllegalStateException("Missing approved artwork: "+name,e);}}
 ImageView image(Context c,String name){ImageView v=new ImageView(c);v.setImageBitmap(bitmap(name));v.setScaleType(ImageView.ScaleType.FIT_XY);return v;}
 void draw(Canvas c,Paint p,String name,RectF rect,float opacity){Bitmap b=bitmap(name);p.setShader(null);p.setColor(Color.WHITE);p.setStyle(Paint.Style.FILL);p.setAlpha((int)(255*Math.max(0,Math.min(1,opacity))));p.setFilterBitmap(true);c.drawBitmap(b,null,rect,p);p.setAlpha(255);}
 void tile(Canvas c,Paint p,float x,float y,float u,int col,int row,boolean single){String name;if(single)name=TILE[(col==5&&row==5)?0:PATTERN[row].charAt(col)-'0'];else name=(col==5&&row==5||((col==0||col==10)&&(row==0||row==10)))?"tile_corner":((row+col)%2==0?"tile_green":"tile_light");float r=u*.485f;draw(c,p,name,new RectF(x-r,y-r,x+r,y+r),1);}
 void coord(Canvas c,Paint p,String label,float x,float y,float u,boolean horizontal){float w=u*(horizontal?.47f:.29f),h=u*(horizontal?.29f:.47f);RoyalSkin.plate(c,p,new RectF(x-w,y-h,x+w,y+h),0xff174737,u*.06f,u*.042f);RoyalSkin.coord(c,p,label,x,y,u);}
 private Bitmap smoothAtlas;private boolean smoothChecked;
 Bitmap motionAtlas(){if(!smoothChecked){smoothChecked=true;try{smoothAtlas=bitmap("frog_hop_smooth");if(smoothAtlas.getWidth()!=1536||smoothAtlas.getHeight()!=1152)smoothAtlas=null;}catch(RuntimeException ignored){}}return smoothAtlas!=null?smoothAtlas:bitmap("frog_hop_frames");}
 void sprite(Canvas c,Paint p,Bitmap b,float x,float y,float r,float facing,float frame,float opacity,boolean grounded){boolean enhanced=b.getWidth()==1536;int cell=enhanced?192:256,cols=enhanced?8:4;int f=enhanced?Math.max(0,Math.min(45,Math.round(frame*3))):Math.max(0,Math.min(15,Math.round(frame)));Rect src=new Rect((f%cols)*cell,(f/cols)*cell,(f%cols+1)*cell,(f/cols+1)*cell);p.setShader(null);p.setColor(Color.WHITE);p.setStyle(Paint.Style.FILL);p.setAlpha((int)(255*Math.max(0,Math.min(1,opacity))));p.setFilterBitmap(true);c.save();c.translate(x,y);c.scale(facing,1);float offset=grounded?-.38f*r:0;c.drawBitmap(b,src,new RectF(-r,-r*1.14f+offset,r,r*.86f+offset),p);c.restore();p.setAlpha(255);}
 void frog(Canvas c,Paint p,float x,float y,float r,float facing,int frame,float opacity){sprite(c,p,motionAtlas(),x,y,r,facing,frame,opacity,false);}
 void frog(Canvas c,Paint p,float x,float y,float r,float facing,float frame,float opacity){sprite(c,p,motionAtlas(),x,y,r,facing,frame,opacity,true);}
 // Selective palette mask on the original raster: keep gold trim, eyes, suit and alpha.
 Bitmap playerAtlas(int player){Bitmap b=motionAtlas();if(player==3)return b;String key="player_atlas_"+player;Bitmap out=cache.get(key);if(out!=null)return out;int w=b.getWidth(),h=b.getHeight();int[] pixels=new int[w*h];b.getPixels(pixels,0,w,0,0,w,h);float[] hsv=new float[3];float hue=new float[]{352,211,45,112}[Math.floorMod(player,4)];for(int i=0;i<pixels.length;i++){int v=pixels[i];if(Color.alpha(v)==0)continue;Color.colorToHSV(v,hsv);if(hsv[0]>=48&&hsv[0]<=170&&hsv[1]>.28f&&Color.green(v)>Color.red(v)*1.04f){float weight=Math.min(1,(hsv[1]-.19f)/.27f);hsv[0]=(hue+(hsv[0]-105)*.16f+360)%360;hsv[1]*=.72f+.28f*weight;pixels[i]=Color.HSVToColor(Color.alpha(v),hsv);}}out=Bitmap.createBitmap(pixels,w,h,Bitmap.Config.ARGB_8888);cache.put(key,out);return out;}
 void playerFrog(Canvas c,Paint p,float x,float y,float r,float facing,int frame,int player){sprite(c,p,playerAtlas(player),x,y,r,facing,frame,1,false);}
 void playerFrog(Canvas c,Paint p,float x,float y,float r,float facing,float frame,int player){sprite(c,p,playerAtlas(player),x,y,r,facing,frame,1,true);}
 void coin(Canvas c,Paint p,float x,float y,float r,float alpha){p.setStyle(Paint.Style.FILL);p.setColor(0xff805317);p.setAlpha((int)(alpha*255));c.drawOval(x-r,y-r*.73f+r*.19f,x+r,y+r*.73f+r*.19f,p);p.setShader(new LinearGradient(x-r,y-r,x+r,y+r,new int[]{0xffffe8a1,0xffd5a044,0xffffdf8a,0xff946124},null,Shader.TileMode.CLAMP));c.drawOval(x-r,y-r*.73f,x+r,y+r*.73f,p);p.setShader(null);p.setColor(0xff8c5d27);p.setAlpha((int)(alpha*255));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(r*.12f);c.drawOval(x-r*.77f,y-r*.54f,x+r*.77f,y+r*.54f,p);p.setStyle(Paint.Style.FILL);p.setColor(0xffffedb1);p.setAlpha((int)(alpha*255));p.setTextSize(r*.9f);p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextAlign(Paint.Align.CENTER);c.drawText("C",x,y+r*.28f,p);p.setAlpha(255);}
 void shadow(Canvas c,Paint p,float x,float y,float u,float lift,int color){float r=u*(.33f-.13f*lift);p.setColor((color&0xffffff)|0x80000000);c.drawOval(x-r,y+u*.14f-r*.28f,x+r,y+u*.14f+r*.28f,p);p.setColor(0x66000000);c.drawOval(x-r*.65f,y+u*.14f-r*.19f,x+r*.65f,y+u*.14f+r*.19f,p);}
 void spark(Canvas c,Paint p,float x,float y,float u,float f,int color){f=HopMotion.clamp(f);p.setColor(color);p.setAlpha((int)(210*(1-f)));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(u*.035f);c.drawOval(x-u*(.18f+.44f*f),y-u*.14f,x+u*(.18f+.44f*f),y+u*.14f,p);p.setStyle(Paint.Style.FILL);for(int i=0;i<8;i++){double a=i*Math.PI/4;float r=u*(.2f+.63f*f);c.drawCircle(x+(float)Math.cos(a)*r,y+(float)Math.sin(a)*r,u*.055f*(1-f*.5f),p);}p.setAlpha(255);}
 void drawChip(Canvas c,Paint p,float x,float y,float r,long value,boolean selected){int idx=value==1?0:value==5?1:value==10?2:value==50?3:value==100?4:value==500?5:value==250?4:value==1000?2:3;
  if(selected){RoyalSkin.fill(p,0xffffcb48);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(r*.10f);c.drawCircle(x,y,r*1.04f,p);p.setStyle(Paint.Style.FILL);}
  draw(c,p,"chip_"+idx,new RectF(x-r,y-r,x+r,y+r),1);
  if(value!=new long[]{1,5,10,50,100,500}[idx]){RoyalSkin.fill(p,0xff15372b);c.drawCircle(x,y,r*.56f,p);RoyalSkin.fill(p,0xffffe5a3);p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextAlign(Paint.Align.CENTER);String text=value>=1000?(value/1000)+"k":Long.toString(value);p.setTextSize(r*.66f);c.drawText(text+"C",x,y+r*.20f,p);}
 }
 void drawStack(Canvas c,Paint p,float x,float y,float r,int player,int count,float alpha){int n=Math.min(5,Math.max(1,count));Bitmap b=bitmap(STACK[Math.floorMod(player,4)]);p.setFilterBitmap(true);
  // Use one actual textured chip face for every physical layer, not a flat circle. 
  int h=Math.max(1,(int)(b.getHeight()*.46f));Rect src=new Rect(0,0,b.getWidth(),h);for(int i=0;i<n;i++){float yy=y-i*r*.20f;p.setShader(null);p.setColor(Color.WHITE);p.setAlpha((int)(255*alpha));c.drawBitmap(b,src,new RectF(x-r,yy-r*.46f,x+r,yy+r*.46f),p);}p.setAlpha(255);
 }
 public static final class Header extends FrameLayout {
 final ImageView image;final View back,settings;final Bitmap bmp;final String name;
 Header(Context c,RoyalArt art,String n,Runnable b,Runnable s){super(c);name=n;bmp=art.bitmap(n);image=art.image(c,n);addView(image,new FrameLayout.LayoutParams(-1,-1));back=hit(c,"뒤로",b);settings=s==null?null:hit(c,"모드 환경설정",s);}
 View hit(Context c,String desc,Runnable r){View v=new View(c);v.setContentDescription(desc);v.setOnClickListener(w->r.run());v.setFocusable(true);addView(v);return v;}
 @Override protected void onMeasure(int w,int h){int width=MeasureSpec.getSize(w),height=Math.max(1,Math.round(width*bmp.getHeight()/(float)bmp.getWidth()));setMeasuredDimension(width,height);image.measure(MeasureSpec.makeMeasureSpec(width,MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(height,MeasureSpec.EXACTLY));int bw=Math.round(width*.14f),bh=Math.round(height*(name.equals("settings_header")?.31f:.62f));back.measure(MeasureSpec.makeMeasureSpec(bw,MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(bh,MeasureSpec.EXACTLY));if(settings!=null)settings.measure(MeasureSpec.makeMeasureSpec(bw,MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(bh,MeasureSpec.EXACTLY));}
 @Override protected void onLayout(boolean c,int l,int t,int r,int b){int w=r-l,h=b-t;image.layout(0,0,w,h);int y=Math.round(h*(name.equals("multi_header")?.36f:name.equals("settings_header")?0f:.08f));int bw=back.getMeasuredWidth(),bh=back.getMeasuredHeight();back.layout(0,y,bw,Math.min(h,y+bh));if(settings!=null)settings.layout(w-bw,y,w,Math.min(h,y+bh));}
 }
 public static final class Parchment extends Drawable {
 final Paint p=new Paint(3);
 @Override public void draw(Canvas c){RectF r=new RectF(getBounds());float d=Math.max(2,r.width()*.008f);RoyalSkin.plate(c,p,r,0xffb38b44,d*3,d);r.inset(d*2,d*2);RoyalSkin.gradient(p,r,0xfffff4d8,0xfff1e2bd,0xffd2ba83);c.drawRoundRect(r,d*2,d*2,p);RoyalSkin.fill(p,0x669c7741);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(d*.35f);c.drawRoundRect(r,d*2,d*2,p);p.setStyle(Paint.Style.FILL);}
 @Override public void setAlpha(int a){}@Override public void setColorFilter(ColorFilter f){}@Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
 }
}
