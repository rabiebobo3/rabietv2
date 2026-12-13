package com.rabie.tv2;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import com.rabie.tv2.features.catalogue.store.CatalogueStore145;
import com.rabie.tv2.features.login.*;
import com.rabie.tv2.core.storage.*;

public class CatalogueStore145Test {
    private CatalogueStore145 store() throws Exception { return new CatalogueStore145(Files.createTempDirectory("catalog145").toFile()); }
    private File put(CatalogueStore145 s, String key, String body) throws Exception {
        byte[] b=body.getBytes(StandardCharsets.UTF_8);
        return s.receive(key,new ByteArrayInputStream(b),b.length,()->false);
    }
    @Test public void savesPrivateHashedSnapshot() throws Exception {
        File f=put(store(),"https://provider/?password=secret","[{\"name\":\"قناة\"}]");
        assertFalse(f.getName().contains("secret")); assertEquals(69,f.getName().length());
        assertTrue(new String(Files.readAllBytes(f.toPath()),StandardCharsets.UTF_8).contains("قناة"));
    }
    @Test public void replacesOnlyValidSnapshot() throws Exception {
        CatalogueStore145 s=store(); File f=put(s,"same","[{\"id\":1}]");
        try { put(s,"same","[{\"id\":"); fail(); } catch(IOException expected) { }
        assertEquals("[{\"id\":1}]",new String(Files.readAllBytes(f.toPath()),StandardCharsets.UTF_8));
        assertEquals(f,put(s,"same","[{\"id\":2}]"));
    }
    @Test public void rejectsTruncatedTransport() throws Exception {
        CatalogueStore145 s=store();
        try { s.receive("x",new ByteArrayInputStream("[]".getBytes(StandardCharsets.UTF_8)),20,()->false); fail(); }
        catch(EOFException expected) { }
    }
    @Test public void cancellationKeepsOld() throws Exception {
        CatalogueStore145 s=store();File f=put(s,"x","[]");
        try { s.receive("x",new ByteArrayInputStream("[]".getBytes(StandardCharsets.UTF_8)),2,()->true); fail(); }
        catch(InterruptedIOException expected) { }
        assertTrue(f.exists());
    }
    @Test public void handlesMagEnvelopeAndEmptyCatalogue() throws Exception {
        CatalogueStore145 s=store();put(s,"a","{\"js\":{\"total_items\":1,\"data\":[{\"id\":1}]}}");put(s,"b","[]");
    }
    @Test public void rejectsHtmlAccountErrorAndPrimitiveRows() throws Exception {
        for(String bad:new String[]{"<html>error</html>","{\"user_info\":{\"auth\":0}}","[1]","[] []","{\"js\":null}"}) {
            try { put(store(),"x",bad);fail(bad); } catch(IOException expected) { }
        }
    }
    @Test public void separatesAccountsAndHeaders() throws Exception {
        assertNotEquals(CatalogueStore145.key("url\nmac=a"),CatalogueStore145.key("url\nmac=b"));
    }
    @Test public void recoveryRestoresBackupBeforeFailedDownload() throws Exception {
        CatalogueStore145 s=store();File f=put(s,"x","[]");
        File bak=new File(f.getParentFile(),f.getName().replace(".json",".bak")); assertTrue(f.renameTo(bak));
        try { put(s,"x","broken");fail(); } catch(IOException expected) { }
        assertTrue(f.exists());assertFalse(bak.exists());
    }
    @Test public void interruptedInputKeepsOldAndRemovesPartial() throws Exception {
        CatalogueStore145 s=store();File f=put(s,"x","[]");
        try { s.receive("x",new InputStream(){public int read() throws IOException {throw new IOException("disconnect");}},-1,()->false);fail(); }
        catch(IOException expected) { }
        assertTrue(f.exists());for(File item:f.getParentFile().listFiles()) assertFalse(item.getName().endsWith(".part"));
    }
    @Test public void largeCatalogueValidationUnder96MiB() throws Exception {
        File source=File.createTempFile("fixture145",".json"); int count=180000;
        String text=new String(new char[600]).replace('\0','x');
        try(Writer w=new BufferedWriter(new OutputStreamWriter(new FileOutputStream(source),StandardCharsets.UTF_8))) {
            w.write("[");for(int i=0;i<count;i++){if(i>0)w.write(",");w.write("{\"stream_id\":"+i+",\"description\":\""+text+"\"}");}w.write("]");
        }
        assertTrue(source.length()>100L*1024*1024);
        File result=store().receive("stress",new FileInputStream(source),source.length(),()->false);
        assertEquals(source.length(),result.length());
        System.out.println("STORE145_STRESS_PASS bytes="+result.length()+" heap="+Runtime.getRuntime().maxMemory());
        source.delete();result.delete();
    }
}
