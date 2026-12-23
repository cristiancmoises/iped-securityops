import java.util.Arrays;
import java.nio.charset.StandardCharsets;
import net.jpountz.lz4.LZ4Factory;
import net.jpountz.xxhash.XXHashFactory;
import net.jpountz.util.Native;
public final class NativeLz4Smoke {
 public static void main(String[] args) throws Exception {
   byte[] base="IPED synthetic evidence marker 2026\n".getBytes(StandardCharsets.UTF_8);
   byte[] bytes=new byte[65536];
   for(int n=0;n<bytes.length;n++) bytes[n]=base[n%base.length];
   byte[] before=bytes.clone();
   LZ4Factory nativeFactory=LZ4Factory.nativeInstance();
   LZ4Factory safe=LZ4Factory.safeInstance();
   byte[] a=nativeFactory.fastCompressor().compress(bytes);
   byte[] b=safe.fastCompressor().compress(bytes);
   if(!Arrays.equals(bytes,safe.safeDecompressor().decompress(a,bytes.length))) throw new AssertionError("native to safe");
   if(!Arrays.equals(bytes,nativeFactory.safeDecompressor().decompress(b,bytes.length))) throw new AssertionError("safe to native");
   if(!Arrays.equals(bytes,nativeFactory.safeDecompressor().decompress(nativeFactory.highCompressor().compress(bytes),bytes.length))) throw new AssertionError("native HC");
   XXHashFactory nx=XXHashFactory.nativeInstance(), sx=XXHashFactory.safeInstance();
   if(nx.hash32().hash(bytes,0,bytes.length,42)!=sx.hash32().hash(bytes,0,bytes.length,42)) throw new AssertionError("XXH32");
   if(nx.hash64().hash(bytes,0,bytes.length,42)!=sx.hash64().hash(bytes,0,bytes.length,42)) throw new AssertionError("XXH64");
   if(!Native.isLoaded() || !Arrays.equals(bytes,before)) throw new AssertionError("native or integrity");
   System.out.println("LZ4_NATIVE_SAFE_HC_XXH32_XXH64_PASS");
 }
}
