import iped.utils.ExternalImageConverter;
import java.io.ByteArrayInputStream;
public class ImageNegative {
 public static void main(String[] args)throws Exception{
  System.setProperty(ExternalImageConverter.enabledProp,"true");
  System.setProperty(ExternalImageConverter.minTimeoutProp,"2");
  try(var c=new ExternalImageConverter()){
   for(byte[] data:new byte[][]{new byte[0],"synthetic invalid image".getBytes()}){
    if(c.getDimension(new ByteArrayInputStream(data))!=null)throw new AssertionError("unexpected dimension");
    if(c.getImage(new ByteArrayInputStream(data),80,false,(long)data.length)!=null)throw new AssertionError("unexpected image");
   }
   System.out.println("INVALID_AND_EMPTY_PASS");
  }
 }
}
