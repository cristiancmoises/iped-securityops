public class LangSemantics {
 static void eq(Object a,Object b){ if(!java.util.Objects.deepEquals(a,b))throw new AssertionError(a+" != "+b); }
 public static void main(String[] argv) {
  byte[] b={1,0,4,0,7};
  for(int start=-1;start<=7;start++)for(int end=-1;end<=7;end++)
   eq(org.apache.commons.lang.ArrayUtils.subarray(b,start,end),org.apache.commons.lang3.ArrayUtils.subarray(b,start,end));
  for(int start=-1;start<=7;start++)eq(org.apache.commons.lang.ArrayUtils.indexOf(b,(byte)0,start),org.apache.commons.lang3.ArrayUtils.indexOf(b,(byte)0,start));
  eq(org.apache.commons.lang.ArrayUtils.toPrimitive(new Float[]{1f,-2f,0f}),org.apache.commons.lang3.ArrayUtils.toPrimitive(new Float[]{1f,-2f,0f}));
  eq(org.apache.commons.lang.ArrayUtils.toObject(new int[]{-1,0,2}),org.apache.commons.lang3.ArrayUtils.toObject(new int[]{-1,0,2}));
  eq(org.apache.commons.lang.ArrayUtils.toPrimitive(new Integer[]{-1,0,2}),org.apache.commons.lang3.ArrayUtils.toPrimitive(new Integer[]{-1,0,2}));
  for(String s:new String[]{null,""," ","x","\t\r\n","Olá","/path/file.txt","no_slash","/"}){
   eq(org.apache.commons.lang.StringUtils.isNotBlank(s),org.apache.commons.lang3.StringUtils.isNotBlank(s));
   eq(org.apache.commons.lang.StringUtils.substringAfterLast(s,"/"),org.apache.commons.lang3.StringUtils.substringAfterLast(s,"/"));
  }
  for(String s:new String[]{null,"","normal","O'Brien","a\\b","</script>","a\n\r\t","\u2028\u2029","Olá","\uD83D\uDE00","\u007f"})
   eq(org.apache.commons.lang.StringEscapeUtils.escapeJavaScript(s),org.apache.commons.text.StringEscapeUtils.escapeEcmaScript(s));
  eq(org.apache.commons.lang.SystemUtils.IS_OS_WINDOWS,org.apache.commons.lang3.SystemUtils.IS_OS_WINDOWS);
  System.out.println("LANG_SEMANTICS_PASS");
 }
}
