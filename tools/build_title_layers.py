#!/usr/bin/env python3
"""Cut the approved 864x945 title into actual RGBA layers. No full-poster warping.
Visible pixels are owned by precisely one topmost part at rest. Lower layers have
hidden bleed reconstructed from their own nearest visible pixels; hidden scenery is
inpainted. These are raster cutouts, not independently hand-painted original PSD layers.
"""
from pathlib import Path
from PIL import Image, ImageDraw
import cv2, numpy as np, json, hashlib

ROOT=Path("app/src/main/assets/royal")
SRC=ROOT/"title_scene.webp"
OUT=ROOT/"title_layers"
OUT.mkdir(parents=True,exist_ok=True)
im=Image.open(SRC).convert("RGB")
W,H=im.size
assert (W,H)==(864,945), (W,H)
rgb=np.asarray(im).copy()

# Back to front, manually traced in the verified source coordinate system.
# Deliberately keep the coins covering the legs and cape in a fixed top layer.
parts=[
 ("cape",[(122,662),(155,628),(191,606),(247,583),(303,589),(349,609),(404,635),(451,635),(521,599),(562,561),(597,552),(632,584),(655,619),(674,681),(687,725),(711,780),(750,828),(809,879),(779,892),(721,894),(661,867),(620,844),(573,812),(529,799),(459,815),(412,797),(339,809),(287,794),(239,776),(191,771),(143,749),(119,720)]),
 ("torso",[(237,608),(291,599),(341,609),(374,594),(409,577),(447,567),(493,568),(534,578),(573,602),(606,631),(622,666),(601,714),(555,749),(513,782),(445,816),(386,827),(335,802),(293,783),(263,751),(246,710),(228,664)]),
 ("far_leg",[(475,697),(519,667),(554,658),(586,664),(618,691),(633,713),(629,750),(621,784),(624,827),(641,863),(666,879),(702,884),(731,897),(735,911),(724,921),(706,922),(688,914),(681,927),(667,935),(649,929),(641,920),(618,913),(599,918),(580,907),(571,881),(566,853),(548,824),(535,801),(528,771),(513,753)]),
 ("near_leg",[(365,789),(374,743),(400,706),(443,674),(488,651),(528,647),(563,652),(589,666),(618,686),(642,698),(676,716),(708,723),(735,721),(746,717),(758,722),(762,737),(752,749),(724,751),(703,748),(719,760),(743,762),(761,757),(773,761),(779,776),(769,794),(748,798),(733,790),(715,781),(721,800),(716,818),(704,826),(692,821),(686,806),(672,791),(651,772),(629,749),(604,724),(574,710),(551,716),(530,750),(507,787),(479,815),(447,825),(397,821)]),
 ("right_sleeve",[(544,584),(566,565),(591,555),(610,560),(636,584),(651,608),(658,636),(651,664),(628,665),(611,645),(588,620),(565,610)]),
 ("head",[(238,515),(255,480),(282,454),(310,446),(343,449),(373,464),(401,473),(425,450),(443,435),(464,432),(481,443),(492,466),(498,486),(518,492),(531,508),(540,529),(538,551),(528,573),(509,591),(483,605),(451,612),(415,614),(379,619),(344,616),(308,608),(279,588),(250,565),(235,541)]),
 ("hat",[(201,418),(208,398),(229,375),(259,355),(296,340),(333,330),(366,331),(389,339),(402,352),(404,371),(399,399),(402,418),(423,410),(447,403),(469,403),(487,413),(501,432),(504,451),(496,468),(483,449),(470,436),(452,435),(433,449),(414,470),(389,477),(359,472),(332,459),(307,456),(288,466),(268,489),(248,525),(234,551),(222,568),(207,571),(194,560),(182,542),(179,520),(185,495),(200,478),(221,463),(226,459),(211,444)]),
 ("mouth",[(303,525),(328,528),(355,529),(384,524),(413,514),(440,506),(471,502),(494,501),(515,505),(509,519),(494,531),(472,542),(440,551),(405,558),(371,557),(340,550),(316,541)]),
 ("left_arm",[(213,565),(230,554),(252,552),(270,558),(282,569),(290,583),(285,600),(276,608),(264,601),(256,589),(249,603),(245,619),(255,630),(270,639),(280,655),(280,670),(271,683),(246,691),(220,691),(193,686),(177,679),(167,664),(170,646),(181,623),(195,596)]),
 ("chain",[(344,636),(359,647),(372,659),(390,666),(412,665),(435,655),(449,640),(462,631),(477,633),(467,649),(452,663),(432,675),(411,681),(390,681),(371,675),(355,664),(343,652)]),
 ("bow",[(393,589),(406,579),(425,579),(448,589),(460,583),(475,576),(490,571),(508,580),(520,597),(515,610),(528,617),(540,628),(536,640),(522,650),(499,647),(480,640),(467,625),(449,621),(432,628),(418,626),(401,615),(394,604)]),
 ("chip",[(578,441),(586,422),(602,407),(623,400),(645,401),(662,411),(674,428),(677,448),(670,468),(656,480),(637,488),(614,487),(595,479),(582,466)]),
 ("hand",[(588,565),(594,549),(598,536),(585,531),(581,520),(587,511),(600,508),(606,497),(604,484),(608,473),(619,467),(631,474),(638,488),(648,499),(654,509),(652,523),(642,538),(631,550),(628,565),(632,580),(639,593),(630,602),(615,591),(602,578)]),
 ("finger",[(603,498),(602,487),(606,476),(615,469),(624,471),(632,479),(637,491),(644,500),(639,509),(631,506),(623,494),(616,488),(611,498)]),
 ("front_coins",[(0,776),(20,765),(25,747),(26,726),(37,705),(71,694),(99,691),(118,692),(130,711),(142,707),(155,701),(184,705),(203,722),(206,742),(206,759),(223,751),(253,752),(269,758),(285,767),(300,775),(316,774),(330,782),(338,797),(347,797),(366,792),(395,791),(425,794),(446,801),(454,815),(454,829),(474,831),(492,821),(514,820),(539,828),(553,844),(556,865),(567,878),(577,895),(594,901),(614,901),(633,914),(652,934),(678,936),(692,929),(703,922),(718,921),(739,929),(764,931),(784,922),(803,906),(822,904),(842,914),(864,913),(864,945),(0,945)])
]
def polygon(points):
    a=Image.new("L",(W,H),0)
    ImageDraw.Draw(a).polygon(points,fill=255)
    return np.asarray(a)>0
masks=[polygon(p) for _,p in parts]
owner=np.zeros((H,W),np.int16)
for i,mask in enumerate(masks,1): owner[mask]=i
union=(owner>0)&(owner<len(parts))
# Background is actually restored below cutouts; foreground stays in original base.
# Large occluded areas are approximate and only a few edge pixels should be revealed.
base=cv2.inpaint(rgb,union.astype(np.uint8)*255,5,cv2.INPAINT_TELEA)
records={}
recomposed=Image.fromarray(base,"RGB").convert("RGBA")
def write(name,arr):
    rgba=Image.fromarray(arr,"RGBA")
    box=rgba.getbbox()
    assert box and box[2]>box[0] and box[3]>box[1],name
    dest=OUT/(name+".png")
    rgba.crop(box).save(dest,optimize=True)
    records[name]={"x":box[0],"y":box[1],"w":box[2]-box[0],"h":box[3]-box[1],"sha256":hashlib.sha256(dest.read_bytes()).hexdigest()}
    return rgba
write("background",np.dstack([base,np.full((H,W),255,np.uint8)]))
for i,(name,_) in enumerate(parts,1):
    visible=owner==i
    assert visible.sum()>100,name
    # Disjoint ownership at rest. Extend lower parts under higher parts only.
    # No visible bleed over static background, no duplicate printed hero.
    if name=="front_coins":
        alpha=visible
        pix=rgb
    else:
        dist,labels=cv2.distanceTransformWithLabels((~visible).astype(np.uint8),cv2.DIST_L2,5,labelType=cv2.DIST_LABEL_PIXEL)
        alpha=visible|((dist<=13)&(owner>i))
        yy,xx=np.where(visible)
        lut=np.zeros((int(labels.max())+1,3),np.uint8)
        lut[labels[yy,xx]]=rgb[yy,xx]
        pix=lut[labels]
        pix[visible]=rgb[visible]
    layer=write(name,np.dstack([pix,alpha.astype(np.uint8)*255]))
    recomposed.alpha_composite(layer)
# At neutral frame, original source pixels must reconstruct exactly, not merely look similar.
assert np.array_equal(np.asarray(recomposed)[:,:,:3],rgb),"rest composition differs from source"
# Eyelids are new shaded overlays derived from source green skin palette. They are
# separate from the head; no claim of a source-authored closed-eye sprite.
def eyelid(name,pts,top,bottom):
    mask=polygon(pts)
    ys,xs=np.where(mask)
    frac=np.clip((np.arange(H)[:,None]-ys.min())/max(1,ys.max()-ys.min()),0,1)
    shade=(np.array(top)[None,None,:]*(1-frac[:,:,None])+np.array(bottom)[None,None,:]*frac[:,:,None])
    shade=np.repeat(shade,W,axis=1)
    # Slight source texture and a dark lower crease, clipped to the lid.
    texture=(rgb.astype(float).mean(2)-cv2.GaussianBlur(rgb.astype(float).mean(2),(9,9),0))*.13
    shade=np.clip(shade+texture[:,:,None],0,255)
    dist=cv2.distanceTransform(mask.astype(np.uint8),cv2.DIST_L2,3)
    crease=mask&(dist<2.8)&(np.arange(H)[:,None]>ys.min()+.56*(ys.max()-ys.min()))
    shade[crease]=[64,85,18]
    write(name,np.dstack([shade.astype(np.uint8),mask.astype(np.uint8)*255]))
eyelid("eye_left",[(285,496),(292,480),(306,469),(326,466),(346,470),(365,482),(374,496),(365,510),(345,520),(322,526),(302,520),(289,511)],(107,153,27),(166,194,46))
eyelid("eye_right",[(430,467),(440,448),(452,440),(465,441),(478,451),(486,466),(486,478),(474,486),(458,488),(442,482)],(94,142,23),(158,185,46))
manifest={"source_sha256":hashlib.sha256(SRC.read_bytes()).hexdigest(),"size":[W,H],"order":[n for n,_ in parts],"layers":records,"neutral_exact":True,"method":"manual raster polygon cutouts; hidden bleed and inpainted scenery; synthetic eyelid overlays"}
(OUT/"manifest.json").write_text(json.dumps(manifest,indent=2),encoding="utf-8")
# Contact sheet for visual inspection: actual cropped layers on a contrasting background.
thumb=Image.new("RGB",(900,((len(records)+3)//4)*180),(19,44,39));d=ImageDraw.Draw(thumb)
for i,name in enumerate(records):
    pic=Image.open(OUT/(name+".png")).convert("RGBA");pic.thumbnail((212,145))
    x=(i%4)*225;y=(i//4)*180
    thumb.paste(pic,(x+(225-pic.width)//2,y+5),pic);d.text((x+8,y+154),name,fill=(247,220,150))
qa=Path("build/title-rig-qa");qa.mkdir(parents=True,exist_ok=True);thumb.save(qa/"layers-preview.png")
recomposed.convert("RGB").save(qa/"neutral-reconstruction.png")
print("Title rig: %d independent PNGs; neutral reconstruction EXACT; %d source pixels"%(len(records),W*H))
