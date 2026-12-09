#!/usr/bin/env python3
"""Refine the exact approved raster atlas; never replace with new vector art.
Optical-flow interpolation is an in-between asset, not independent authored directions.
"""
from pathlib import Path
from PIL import Image
import cv2,numpy as np,hashlib,json
root=Path("app/src/main/assets/royal")
source=root/"frog_hop_frames.webp"
original=Image.open(source).convert("RGBA")
assert original.size==(1024,1024)
SIZE=192; ROWS=6; COLS=8
def clean(im):
    a=np.array(im).astype(np.float32)
    rgb=a[:,:,:3];alpha=a[:,:,3]
    distance=cv2.distanceTransform((alpha>5).astype(np.uint8),cv2.DIST_L2,3)
    # suppress white/gray matte on transparent boundary without changing opaque teeth or highlights
    fringe=(distance<5.2)&(rgb.min(2)>165)&((rgb.max(2)-rgb.min(2))<48)
    alpha[fringe]*=np.clip((distance[fringe]-1.0)/4.2,0,1)
    a[:,:,3]=alpha
    return np.asarray(Image.fromarray(a.astype(np.uint8),"RGBA").resize((SIZE,SIZE),Image.Resampling.LANCZOS))
frames=[clean(original.crop(((i%4)*256,(i//4)*256,(i%4+1)*256,(i//4+1)*256))) for i in range(16)]
gridx,gridy=np.meshgrid(np.arange(SIZE,dtype=np.float32),np.arange(SIZE,dtype=np.float32))
def premul(a):
    x=a.astype(np.float32)/255;x[:,:,:3]*=x[:,:,3:4];return x
def gray(a):
    p=premul(a);return cv2.cvtColor(((p[:,:,:3]+.28*(1-p[:,:,3:4]))*255).astype(np.uint8),cv2.COLOR_RGB2GRAY)
def flow(a,b):
    v=cv2.calcOpticalFlowFarneback(gray(a),gray(b),None,.5,4,21,4,7,1.5,0)
    return np.clip(v,-48,48)
def warp(a,v,t):
    return cv2.remap(premul(a),gridx-v[:,:,0]*t,gridy-v[:,:,1]*t,cv2.INTER_LINEAR,borderMode=cv2.BORDER_CONSTANT)
def mix(a,b,ab,ba,t):
    v=warp(a,ab,t)*(1-t)+warp(b,ba,1-t)*t
    v[:,:,:3]/=np.maximum(v[:,:,3:4],1e-5)
    return np.clip(v*255,0,255).astype(np.uint8)
out=[]
for i in range(15):
    a,b=frames[i:i+2];ab,ba=flow(a,b),flow(b,a)
    out.extend([a,mix(a,b,ab,ba,1/3),mix(a,b,ab,ba,2/3)])
out.extend([frames[-1]]*3)
assert len(out)==48
atlas=Image.new("RGBA",(SIZE*COLS,SIZE*ROWS))
for i,a in enumerate(out):
    assert np.count_nonzero(a[:,:,3]>30)>500
    atlas.paste(Image.fromarray(a,"RGBA"),((i%COLS)*SIZE,(i//COLS)*SIZE))
dest=root/"frog_hop_smooth.webp";atlas.save(dest,lossless=True,method=6)
manifest={"source_sha256":hashlib.sha256(source.read_bytes()).hexdigest(),"atlas_sha256":hashlib.sha256(dest.read_bytes()).hexdigest(),"source_poses":16,"inbetweens":30,"usable_frames":46,"storage_cells":48,"cell":SIZE,"columns":COLS,"rows":ROWS,"method":"original raster matte cleanup and bidirectional optical flow","independent_direction_art":False}
(root/"motion-manifest.json").write_text(json.dumps(manifest,indent=2))
print(json.dumps(manifest,indent=2))
