package com.rabie.tv2;

import com.rabie.tv2.features.dlna.media.DlnaMediaHttp191;
import org.junit.Test;
import java.net.*;
import java.util.*;
import static org.junit.Assert.*;
import com.rabie.tv2.features.login.*;

public class DlnaMediaHttp191Test {
    static final class Connection extends HttpURLConnection {
        final int status;
        final String location;
        final Map<String,String> headers = new HashMap<>();
        boolean disconnected;
        Connection(String url, int status, String location) throws Exception { super(new URL(url)); this.status = status; this.location = location; }
        public void connect() {}
        public boolean usingProxy() { return false; }
        public void disconnect() { disconnected = true; }
        public int getResponseCode() { return status; }
        public String getHeaderField(String name) { return "Location".equals(name) ? location : null; }
        public void setRequestProperty(String key, String value) { headers.put(key, value); }
    }
    @Test public void sameOriginKeepsCredentialsAndReturnsLiveConnection() throws Exception {
        Connection c = new Connection("http://media/a", 200, null);
        DlnaMediaHttp191 http = new DlnaMediaHttp191(url -> c);
        assertSame(c, http.open("http://media/a", "http://media/a", Collections.singletonMap("Authorization", "Bearer secret")));
        assertEquals("Bearer secret", c.headers.get("Authorization")); assertFalse(c.disconnected);
        assertFalse(c.getInstanceFollowRedirects()); assertEquals(8000, c.getConnectTimeout()); assertEquals(12000, c.getReadTimeout());
    }
    @Test public void redirectUsesOriginalOriginNotPreviousHop() throws Exception {
        Connection a = new Connection("http://media/a", 302, "http://cdn/a");
        Connection b = new Connection("http://cdn/a", 307, "http://media/b");
        Connection c = new Connection("http://media/b", 200, null);
        Deque<Connection> queue = new ArrayDeque<>(Arrays.asList(a,b,c));
        List<String> urls = new ArrayList<>();
        DlnaMediaHttp191 http = new DlnaMediaHttp191(url -> { urls.add(url); return queue.remove(); });
        assertSame(c, http.open("http://media/a", "http://media/a", Collections.singletonMap("Cookie", "session=secret")));
        assertTrue(a.disconnected && b.disconnected); assertFalse(c.disconnected);
        assertEquals("session=secret", a.headers.get("Cookie")); assertFalse(b.headers.containsKey("Cookie")); assertEquals("session=secret", c.headers.get("Cookie"));
        assertEquals(Arrays.asList("http://media/a", "http://cdn/a", "http://media/b"), urls);
    }
    @Test public void relativeRedirectIsResolvedAgainstCurrentUrl() throws Exception {
        Connection a = new Connection("http://media/path/a", 301, "../b");
        Connection b = new Connection("http://media/b", 200, null);
        List<String> urls = new ArrayList<>();
        DlnaMediaHttp191 http = new DlnaMediaHttp191(url -> { urls.add(url); return urls.size() == 1 ? a : b; });
        http.open("http://media/path/a", "http://media/path/a", Collections.emptyMap());
        assertEquals("http://media/b", urls.get(1)); assertTrue(a.disconnected);
    }
    @Test public void missingRedirectLocationFailsAndDisconnects() throws Exception {
        Connection c = new Connection("http://media/a", 302, null);
        try { new DlnaMediaHttp191(url -> c).open("http://media/a", "http://media/a", Collections.emptyMap()); fail("Expected missing redirect"); }
        catch (IllegalStateException expected) { assertTrue(c.disconnected); }
    }
    @Test public void rejectedStatusFailsAndDisconnects() throws Exception {
        Connection c = new Connection("http://media/a", 403, null);
        try { new DlnaMediaHttp191(url -> c).open("http://media/a", "http://media/a", Collections.emptyMap()); fail("Expected rejected status"); }
        catch (IllegalArgumentException expected) { assertTrue(c.disconnected); }
    }
    @Test public void redirectLoopIsBoundedToNineConnections() throws Exception {
        List<Connection> opened = new ArrayList<>();
        DlnaMediaHttp191 http = new DlnaMediaHttp191(url -> {
            try { Connection c = new Connection(url, 302, "/again"); opened.add(c); return c; }
            catch (Exception error) { throw new RuntimeException(error); }
        });
        try { http.open("http://media/a", "http://media/a", Collections.emptyMap()); fail("Expected redirect limit"); }
        catch (IllegalArgumentException expected) { assertEquals(9, opened.size()); for (Connection c : opened) assertTrue(c.disconnected); }
    }
    @Test public void httpsRedirectCannotDowngradeToHttp() throws Exception {
        Connection c = new Connection("https://media/a", 302, "http://cdn/a");
        try {
            new DlnaMediaHttp191(url -> c).open("https://media/a", "https://media/a", Collections.singletonMap("Authorization", "Bearer secret"));
            fail("Expected TLS downgrade rejection");
        } catch (IllegalArgumentException expected) {
            assertTrue(c.disconnected);
        }
    }

}
