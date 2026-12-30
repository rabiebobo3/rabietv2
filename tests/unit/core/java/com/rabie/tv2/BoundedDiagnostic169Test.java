package com.rabie.tv2;
import org.junit.Test;
import static org.junit.Assert.*;
import com.rabie.tv2.core.common.diagnostics.BoundedDiagnostic169;
import com.rabie.tv2.core.common.memory.*;
public class BoundedDiagnostic169Test {
 @Test public void preservesShortLog(){StringBuilder s=new StringBuilder("a");BoundedDiagnostic169.append(s,"bc",10);assertEquals("abc",s.toString());}
 @Test public void keepsNewest(){StringBuilder s=new StringBuilder("123456");BoundedDiagnostic169.append(s,"789",6);assertEquals("456789",s.toString());}
 @Test public void boundsSingleHugeLine(){StringBuilder s=new StringBuilder("old");BoundedDiagnostic169.append(s,"abcdefgh",4);assertEquals("efgh",s.toString());}
 @Test public void avoidsBrokenSurrogate(){StringBuilder s=new StringBuilder("x");BoundedDiagnostic169.append(s,"\ud83d\ude00ab",3);assertEquals("ab",s.toString());}
 @Test public void repeatedAppendsStayBounded(){StringBuilder s=new StringBuilder();for(int i=0;i<10000;i++)BoundedDiagnostic169.append(s,"hello",64);assertTrue(s.length()<=64);}
 @Test public void parallelAppendsStayBounded()throws Exception {StringBuilder s=new StringBuilder();Thread a=new Thread(()->{for(int i=0;i<10000;i++)BoundedDiagnostic169.append(s,"a",128);});Thread b=new Thread(()->{for(int i=0;i<10000;i++)BoundedDiagnostic169.append(s,"b",128);});a.start();b.start();a.join();b.join();assertTrue(s.length()<=128);}
}
