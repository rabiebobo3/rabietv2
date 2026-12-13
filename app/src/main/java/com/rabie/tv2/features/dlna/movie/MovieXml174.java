package com.rabie.tv2.features.dlna.movie;
import java.io.StringWriter;
import java.util.Map;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.*;
import com.rabie.tv2.core.storage.*;
public final class MovieXml174 {
 private static String xml(Document d)throws Exception {Transformer t=TransformerFactory.newInstance().newTransformer();t.setOutputProperty(OutputKeys.ENCODING,"UTF-8");t.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION,"yes");StringWriter w=new StringWriter();t.transform(new DOMSource(d),new StreamResult(w));return w.toString();}
 private static Element child(Document d,Element p,String ns,String name,String text){Element e=d.createElementNS(ns,name);if(text!=null)e.setTextContent(text);p.appendChild(e);return e;}
 public static String soap(String service,String action,Map<String,String> args)throws Exception {
  String ns="http://schemas.xmlsoap.org/soap/envelope/";Document d=DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();Element root=d.createElementNS(ns,"s:Envelope");root.setAttributeNS(ns,"s:encodingStyle","http://schemas.xmlsoap.org/soap/encoding/");d.appendChild(root);Element b=child(d,root,ns,"s:Body",null);Element a=child(d,b,service,"u:"+action,null);for(Map.Entry<String,String>x:args.entrySet())child(d,a,null,x.getKey(),x.getValue());return xml(d);
 }
 public static String metadata(String title,String url,String mime,long size,boolean range)throws Exception {
  String ns="urn:schemas-upnp-org:metadata-1-0/DIDL-Lite/";Document d=DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();Element root=d.createElementNS(ns,"DIDL-Lite");d.appendChild(root);Element item=child(d,root,ns,"item",null);item.setAttribute("id","0");item.setAttribute("parentID","0");item.setAttribute("restricted","1");child(d,item,"http://purl.org/dc/elements/1.1/","dc:title",title);child(d,item,"urn:schemas-upnp-org:metadata-1-0/upnp/","upnp:class","object.item.videoItem");Element res=child(d,item,ns,"res",url);res.setAttribute("protocolInfo","http-get:*:"+mime+":"+MovieRelay174.features(range));if(size>=0)res.setAttribute("size",Long.toString(size));return xml(d);
 }
}
