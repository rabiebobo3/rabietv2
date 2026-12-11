package com.rabie.tv2.castproxy;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Bounded MPEG-TS to HLS window. No codec conversion. Never retains the full stream. */
public final class TsWindow143 {
 public static final int PACKET=188, MAX_BYTES=12*1024*1024, MAX_SEGMENT=3*1024*1024;
 public static final class Segment {public final long id;public final byte[] data;public final double duration;public final boolean discontinuity;Segment(long id,byte[] data,double duration,boolean discontinuity){this.id=id;this.data=data;this.duration=duration;this.discontinuity=discontinuity;}}
 private final ArrayDeque<Segment> segments=new ArrayDeque<>();
 private ByteArrayOutputStream pending=new ByteArrayOutputStream(128*1024);
 private final byte[] packet=new byte[PACKET];private int filled,bytes,pmtPid=-1,videoPid=-1;private byte[] pat,pmt;
 private boolean discontinuity;private long removedDiscontinuities;
 private long seq,clock=-1,startClock=-1,startedMs;private boolean ended;private long totalPackets;
 public synchronized void feed(byte[] data,int offset,int length){
  for(int i=offset;i<offset+length;i++){
   if(filled==0&&(data[i]&255)!=0x47)continue;
   packet[filled++]=data[i];
   if(filled==PACKET){filled=0;accept(packet);}
  }
 }
 private void accept(byte[] p){
  if((p[1]&0x80)!=0)return;totalPackets++;
  int pid=((p[1]&31)<<8)|(p[2]&255),control=(p[3]>>4)&3;
  boolean adaptation=(control&2)!=0,random=false;
  int payload=4;
  if(adaptation){int n=p[4]&255;if(n>183)return;payload=5+n;if(n>0){int flags=p[5]&255;random=(flags&0x40)!=0;
   if((flags&0x10)!=0&&n>=7){clock=((long)(p[6]&255)<<25)|((long)(p[7]&255)<<17)|((long)(p[8]&255)<<9)|((long)(p[9]&255)<<1)|((p[10]&128)>>7);if(startClock<0)startClock=clock;}
  }}
  if(pid==0&&(control&1)!=0){pat=p.clone();int q=payload;if((p[1]&0x40)!=0&&q<188){q+=1+(p[q]&255);if(q+12<188&&p[q]==0){int section=((p[q+1]&15)<<8)|(p[q+2]&255);int end=Math.min(184,q+3+section-4);for(int j=q+8;j+3<end;j+=4){if(p[j]!=0||p[j+1]!=0){pmtPid=((p[j+2]&31)<<8)|(p[j+3]&255);break;}}}}}
  if(pid==pmtPid){pmt=p.clone();int q=payload;if((p[1]&0x40)!=0&&q<188){q+=1+(p[q]&255);if(q+12<188&&(p[q]&255)==2){int section=((p[q+1]&15)<<8)|(p[q+2]&255);int end=Math.min(188,q+3+section-4);int j=q+12+(((p[q+10]&15)<<8)|(p[q+11]&255));while(j+4<end){int type=p[j]&255;int elementary=((p[j+1]&31)<<8)|(p[j+2]&255);if(type==0x1b||type==0x24||type==0x02){videoPid=elementary;break;}int info=((p[j+3]&15)<<8)|(p[j+4]&255);j+=5+info;}}}}
  boolean videoAccess=random&&(pid==videoPid||(videoPid<0&&(p[1]&0x40)!=0&&payload+4<188&&p[payload]==0&&p[payload+1]==0&&p[payload+2]==1&&(p[payload+3]&255)>=0xe0&&(p[payload+3]&255)<=0xef));
  if(pending.size()==0){startedMs=System.currentTimeMillis();startClock=clock;}
  double elapsed=duration();
  // Prefer random-access boundaries, falling back conservatively at programme tables.
  if(pending.size()>64*1024&&((videoAccess&&elapsed>=2.5)||(pid==0&&elapsed>=6.0)||pending.size()+188>MAX_SEGMENT)){
   flush();startedMs=System.currentTimeMillis();startClock=clock;
   if(pat!=null)pending.write(pat,0,188);if(pmt!=null)pending.write(pmt,0,188);
  }
  pending.write(p,0,188);
 }
 private double duration(){if(clock>=0&&startClock>=0){long delta=(clock-startClock+(1L<<33))%(1L<<33);if(delta>0&&delta<90_000L*60)return delta/90000.0;}return Math.max(.25,(System.currentTimeMillis()-startedMs)/1000.0);}
 private void flush(){if(pending.size()==0)return;byte[] data=pending.toByteArray();Segment s=new Segment(seq++,data,Math.max(.25,duration()),discontinuity);segments.add(s);discontinuity=false;bytes+=data.length;pending=new ByteArrayOutputStream(128*1024);
  while(segments.size()>6||bytes>MAX_BYTES){Segment old=segments.removeFirst();bytes-=old.data.length;if(old.discontinuity)removedDiscontinuities++;}notifyAll();}
 public synchronized void finish(){flush();ended=true;notifyAll();}
 public synchronized void close(){ended=true;notifyAll();}
 public synchronized boolean await(long timeout)throws InterruptedException{return awaitSegments(1,timeout);}
 public synchronized boolean awaitSegments(int count,long timeout)throws InterruptedException{
  long end=System.currentTimeMillis()+timeout;
  while(segments.size()<count&&!ended){long left=end-System.currentTimeMillis();if(left<=0)break;wait(left);}
  return segments.size()>=count||(ended&&!segments.isEmpty());
 }
 /** Drop the incomplete tail and all parser state, but preserve completed media and sequence ids. */
 public synchronized void reconnect(){pending=new ByteArrayOutputStream(128*1024);filled=0;clock=-1;startClock=-1;pat=null;pmt=null;pmtPid=-1;videoPid=-1;discontinuity=true;ended=false;notifyAll();}
 public synchronized List<Segment> snapshot(){return new ArrayList<>(segments);}
 public synchronized byte[] segment(long id){for(Segment s:segments)if(s.id==id)return s.data;return null;}
 public synchronized int retainedBytes(){return bytes+pending.size();}
 public synchronized long packets(){return totalPackets;}
 public synchronized String playlist(){
  int target=1;for(Segment s:segments)target=Math.max(target,(int)Math.ceil(s.duration));
  StringBuilder out=new StringBuilder("#EXTM3U\n#EXT-X-VERSION:3\n#EXT-X-TARGETDURATION:").append(target).append("\n#EXT-X-MEDIA-SEQUENCE:").append(segments.isEmpty()?seq:segments.peekFirst().id).append("\n#EXT-X-DISCONTINUITY-SEQUENCE:").append(removedDiscontinuities).append('\n');
  for(Segment s:segments){if(s.discontinuity)out.append("#EXT-X-DISCONTINUITY\n");out.append(String.format(Locale.US,"#EXTINF:%.3f,\n",s.duration)).append("segment/").append(s.id).append(".ts\n");}
  if(ended)out.append("#EXT-X-ENDLIST\n");return out.toString();
 }
}
