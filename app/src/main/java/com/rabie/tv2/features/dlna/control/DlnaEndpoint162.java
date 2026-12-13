package com.rabie.tv2.features.dlna.control;

import java.io.StringReader;
import java.net.URI;
import java.util.Locale;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.*;
import org.xml.sax.InputSource;
import com.rabie.tv2.core.diagnostics.Diag;
import com.rabie.tv2.domain.sources.*;
import com.rabie.tv2.features.sources.m3u.*;
import com.rabie.tv2.presentation.adapters.*;

/** Resolve AVTransport control URL from its own service, never another UPnP service. */
public final class DlnaEndpoint162 {
 private DlnaEndpoint162() {}
 public static final class Endpoint {
  public final String control,service,name;
  Endpoint(String control,String service,String name){this.control=control;this.service=service;this.name=name;}
 }
 private static String local(Node n){String s=n.getLocalName();if(s==null){s=n.getNodeName();int i=s.indexOf(':');if(i>=0)s=s.substring(i+1);}return s;}
 private static String child(Element e,String name){for(Node n=e.getFirstChild();n!=null;n=n.getNextSibling())if(n instanceof Element&&name.equals(local(n)))return n.getTextContent().trim();return "";}
 public static String resolve(String description,String urlBase,String control){
  try{
   URI desc=new URI(description.trim());if(!http(desc))return "";
   URI base=urlBase==null||urlBase.trim().isEmpty()?desc:desc.resolve(new URI(urlBase.trim()));
   URI result=base.resolve(new URI(control.trim()));
   if(control.trim().isEmpty()||!http(result)||result.getUserInfo()!=null||result.getFragment()!=null)return "";
   return result.toString();
  }catch(Exception e){return "";}
 }
 private static boolean http(URI u){return u.getHost()!=null&&!u.getHost().isEmpty()&&("http".equalsIgnoreCase(u.getScheme())||"https".equalsIgnoreCase(u.getScheme()));}
 public static Endpoint parse(String xml,String description){
  if(xml==null||xml.length()>262144)return null;
  String upper=xml.toUpperCase(Locale.ROOT);
  // Description documents do not need DTDs/entities. Never fetch external resources.
  if(upper.contains("<!DOCTYPE")||upper.contains("<!ENTITY"))return null;
  try{
   DocumentBuilderFactory f=DocumentBuilderFactory.newInstance();f.setNamespaceAware(true);f.setExpandEntityReferences(false);
   javax.xml.parsers.DocumentBuilder builder=f.newDocumentBuilder();
   builder.setEntityResolver((publicId,systemId)->new InputSource(new StringReader("")));
   Document doc=builder.parse(new InputSource(new StringReader(xml)));
   Element root=doc.getDocumentElement();String base=child(root,"URLBase");
   NodeList nodes=doc.getElementsByTagNameNS("*","service");
   for(int i=0;i<nodes.getLength();i++){
    Element e=(Element)nodes.item(i);String service=child(e,"serviceType");
    if(!service.matches("urn:schemas-upnp-org:service:AVTransport:[0-9]+"))continue;
    String control=resolve(description,base,child(e,"controlURL"));if(control.isEmpty())continue;
    String name="";Node parent=e.getParentNode();while(parent!=null){if(parent instanceof Element&&"device".equals(local(parent))){name=child((Element)parent,"friendlyName");break;}parent=parent.getParentNode();}
    return new Endpoint(control,service,name);
   }
  }catch (Exception e) { com.rabie.tv2.core.diagnostics.Diag.swallowed(e); }
  return null;
 }
}
