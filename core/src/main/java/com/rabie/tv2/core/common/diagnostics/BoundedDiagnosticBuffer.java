package com.rabie.tv2.core.common.diagnostics;
import com.rabie.tv2.core.storage.*;
/** Bounds only the in-memory diagnostic text; does not evict catalogue or playback state. */
public final class BoundedDiagnosticBuffer {
 private BoundedDiagnosticBuffer(){}
 public static void append(StringBuilder target,String line,int maxChars){
  if(maxChars<2)throw new IllegalArgumentException("Invalid log limit");
  synchronized(target){
   if(line.length()>maxChars){int from=line.length()-maxChars;if(Character.isLowSurrogate(line.charAt(from)))from++;line=line.substring(from);target.setLength(0);}
   target.append(line);
   int remove=target.length()-maxChars;
   if(remove>0){if(remove<target.length()&&Character.isLowSurrogate(target.charAt(remove)))remove++;target.delete(0,remove);}
  }
 }
}
