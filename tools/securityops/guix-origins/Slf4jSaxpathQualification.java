package com.werken.saxpath;
import org.slf4j.LoggerFactory;
import org.slf4j.MarkerFactory;
import org.slf4j.helpers.MessageFormatter;
import org.saxpath.XPathReader;
import org.saxpath.helpers.XPathReaderFactory;
import org.saxpath.SAXPathException;
public class Slf4jSaxpathQualification {
 static void require(boolean v){if(!v)throw new AssertionError();}
 public static void main(String[] args)throws Exception {
  require("value=7".equals(MessageFormatter.format("value={}",7).getMessage()));
  require("marker".equals(MarkerFactory.getMarker("marker").getName()));
  require(LoggerFactory.getLogger("synthetic")!=null);
  final int[] count={0};
  XPathReader r=XPathReaderFactory.createReader();
  r.setXPathHandler(new DefaultXPathHandler(){public void startNameStep(int axis,String prefix,String name){count[0]++;}});
  r.parse("/root/item[@id='1']");require(count[0]==3);
  try{r.parse("/root[");throw new AssertionError();}catch(SAXPathException expected){}
  System.out.println("SLF4J_SAXPATH_SYNTHETIC_PASS");
 }
}
