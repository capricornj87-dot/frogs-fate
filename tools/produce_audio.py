#!/usr/bin/env python3
"""Build-time only original MIDI arrangements and licensed field recording.
Outputs are bundled; game needs no internet. Failures are explicit in manifest.
"""
from pathlib import Path
import subprocess, struct, math, wave, array, hashlib, json, random, shutil, tempfile
OUT=Path("app/src/main/assets/audio")
OUT.mkdir(parents=True,exist_ok=True)
BPM=[104,116,122,88,76,92,124,96,132,108,100]
ROOTS=[[60,57,62,55],[60,65,62,55],[62,59,64,57],[57,53,62,52],[60,55,57,53],[65,62,67,60],[67,64,69,62],[57,62,55,60],[62,65,57,60],[60,64,57,55],[65,60,62,67]]
SOURCE="https://upload.wikimedia.org/wikipedia/commons/5/58/Pig_Frogs_10_seconds_-_220608_2764.wav"
def run(*args): subprocess.run(args,check=True)
def vlq(n):
    result=[n&127]
    while n>>7:
        n>>=7; result.append((n&127)|128)
    return bytes(reversed(result))
def midi(scene,path):
    rng=random.Random(400+scene); ev=[]; ppq=480
    def emit(t,kind,*data): ev.append((int(t),kind,bytes(data)))
    def note(ch,pitch,t,dur,vel):
        emit(t,1,0x90|ch,pitch,vel);emit(t+dur,0,0x80|ch,pitch,0)
    tempo=round(60_000_000/BPM[scene])
    emit(0,-2,0xff,0x51,3,*tempo.to_bytes(3,"big"))
    # piano, upright bass, brush kit, and alternating vibraphone / clarinet / muted trumpet.
    lead=[11,56,11,71,11,24,11,71,59,11,24][scene]
    for ch,pg,pan,vol in [(0,0,43,83),(1,32,64,90),(2,lead,84,74),(9,0,65,64)]:
        emit(0,-1,0xc0|ch,pg);emit(0,-1,0xb0|ch,10,pan);emit(0,-1,0xb0|ch,7,vol)
    for bar in range(16):
        root=ROOTS[scene][bar%4]; minor=(scene in (3,7) and bar%4!=1) or (bar%4==1 and scene%2==0)
        chord=[root,root+(3 if minor else 4),root+7,root+(10 if bar%4==3 else 11)]
        base=bar*4*ppq
        for off,dur,vel in [(0,360,65),(int(ppq*1.67),190,52),(int(ppq*2.67),160,58)]:
            for j,n in enumerate(chord):
                note(0,n,base+off+j*7,dur,vel+rng.randrange(-4,5))
        bass=[root-12,root-12+(3 if minor else 4),root-5,ROOTS[scene][(bar+1)%4]-13]
        for beat,n in enumerate(bass):
            note(1,n,base+beat*ppq,round(ppq*.78),69+rng.randrange(-5,6))
            note(9,42,base+beat*ppq,60,42+8*(beat%2))
            if beat%2==1: note(9,38,base+beat*ppq,75,37)
            if beat in (0,2): note(9,36,base+beat*ppq,75,41)
        phrase=[(0,1),(1.67,2),(2.0,3),(3.67,1)] if bar%2==0 else [(0,2),(1,1),(2.67,0)]
        if scene in (4,5): phrase=phrase[::2]
        for beat,degree in phrase:
            pitch=chord[(degree+scene+bar//4)%4]+12
            note(2,pitch,base+round(beat*ppq),min(210,round((4-beat)*ppq)-15),64+rng.randrange(-5,6))
    emit(16*4*ppq,3,0xff,0x2f,0)
    ev.sort(key=lambda x:(x[0],x[1]));last=0;data=bytearray()
    for t,_,v in ev: data.extend(vlq(t-last));data.extend(v);last=t
    path.write_bytes(b"MThd"+struct.pack(">IHHH",6,0,1,ppq)+b"MTrk"+struct.pack(">I",len(data))+data)
def hashfile(p): return hashlib.sha256(p.read_bytes()).hexdigest()
def main():
    status={"source":"build-generated audio","scores":{},"croak":None}
    with tempfile.TemporaryDirectory() as temp:
        tmp=Path(temp)
        soundfont=next(iter(Path("/usr/share/sounds").rglob("FluidR3_GM.sf2")),Path("/usr/share/sounds/sf2/FluidR3_GM.sf2"))
        if soundfont.exists() and shutil.which("fluidsynth") and shutil.which("ffmpeg"):
            copyright=Path("/usr/share/doc/fluid-soundfont-gm/copyright")
            if copyright.exists(): shutil.copyfile(copyright,OUT/"soundfont-license.txt")
            for i,bpm in enumerate(BPM):
                try:
                    mid=tmp/"score.mid";wav=tmp/"score.wav";out=OUT/f"score_{i}.ogg"
                    midi(i,mid)
                    run("fluidsynth","-ni","-g","0.65","-F",str(wav),"-r","44100",str(soundfont),str(mid))
                    duration=64*60/bpm
                    run("ffmpeg","-v","error","-y","-i",str(wav),"-t",str(duration),"-af",f"highpass=f=38,acompressor=threshold=-18dB:ratio=2:attack=15:release=120,alimiter=limit=0.85,afade=t=in:d=0.035,afade=t=out:st={duration-.07}:d=0.07","-c:a","libvorbis","-q:a","5",str(out))
                    status["scores"][str(i)]={"sha256":hashfile(out),"seconds":duration,"kind":"original MIDI rendered with FluidR3 GM samples"}
                except Exception as e:
                    out.unlink(missing_ok=True);print(f"score {i} fallback: {e}")
        else: print("sample rendering unavailable; app uses original synth fallback")
        try:
            source=tmp/"frog.wav";mono=tmp/"mono.wav";out=OUT/"croak.ogg"
            run("curl","--fail","--location","--retry","2","--max-time","40","-A","FrogsFateAssetBuild/1.0 (public game asset attribution)","-o",str(source),SOURCE)
            if hashfile(source)!="e0e5ed9c835dbe4b812f8b1e20ba4cbdc5ade90362003d2dd7be63f0e2f2887b": raise ValueError("recording checksum changed")
            run("ffmpeg","-v","error","-y","-i",str(source),"-ac","1","-ar","44100","-c:a","pcm_s16le",str(mono))
            with wave.open(str(mono),"rb") as wf:
                samples=array.array("h",wf.readframes(wf.getnframes()));rate=wf.getframerate()
            window=int(.58*rate);stride=int(.05*rate)
            if len(samples)<window: raise ValueError("recording too short")
            start=max(range(0,len(samples)-window+1,stride),key=lambda p:sum(int(x)*int(x) for x in samples[p:p+window:8]))
            run("ffmpeg","-v","error","-y","-ss",str(start/rate),"-i",str(mono),"-t","0.58","-af","highpass=f=70,lowpass=f=4200,dynaudnorm=f=100:g=5,afade=t=in:d=0.025,afade=t=out:st=0.49:d=0.09","-c:a","libvorbis","-q:a","5",str(out))
            status["croak"]={"sha256":hashfile(out),"source_sha256":hashfile(source),"start":start/rate,"source":SOURCE,"license":"CC0 1.0","author":"Navydad3","kind":"edited field recording"}
        except Exception as e:
            (OUT/"croak.ogg").unlink(missing_ok=True);print(f"recording fallback: {e}")
    (OUT/"manifest.json").write_text(json.dumps(status,indent=2),encoding="utf-8")
    (OUT/"credits.txt").write_text("Frog field recording: Navydad3, Pig Frogs 10 seconds - 220608 2764.wav, CC0 1.0. Extracted, filtered and faded.\n"+SOURCE+"\nhttps://creativecommons.org/publicdomain/zero/1.0/\nMusic: original arrangements, rendered with FluidR3 GM if available. See soundfont-license.txt.\n",encoding="utf-8")
    print(json.dumps(status,indent=2))
if __name__=="__main__":main()
