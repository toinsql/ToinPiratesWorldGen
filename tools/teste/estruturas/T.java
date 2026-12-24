import net.minecraft.nbt.*; import net.minecraft.util.datafix.*; import java.io.*; import java.nio.file.*; import java.util.*; import java.util.zip.*; import com.com.toin.tpirateswg.tpirateswg.FbTemplates;
public class T {
 static long tv,tm; static int ok,bad,err; static com.mojang.datafixers.DataFixer fx;
 static void one(String n,byte[] b){ CompoundTag a=null,c=null; String ea=null,ec=null; long q=System.nanoTime();
  try{ a=NbtIo.readCompressed(new ByteArrayInputStream(b),NbtAccounter.unlimitedHeap()); a=DataFixTypes.STRUCTURE.updateToCurrentVersion(fx,a,NbtUtils.getDataVersion(a,500)); }catch(Throwable e){ ea=e.getClass().getSimpleName(); }
  long w=System.nanoTime(); try{ c=FbTemplates.read(new ByteArrayInputStream(b),NbtAccounter.unlimitedHeap()); int v=NbtUtils.getDataVersion(c,500); c=FbTemplates.convert(c,t->DataFixTypes.STRUCTURE.updateToCurrentVersion(fx,t,v)); }catch(Throwable e){ ec=e.getClass().getSimpleName(); }
  long z=System.nanoTime(); tv+=w-q; tm+=z-w;
  if(ea!=null||ec!=null){ err++; if(!Objects.equals(ea,ec)){ bad++; System.out.println("ERRO DIFERENTE "+n+" "+ea+" "+ec);} return; }
  boolean same=a.getAllKeys().equals(c.getAllKeys()); for(String k:a.getAllKeys()) if(same) same=c.get(k).equals(a.get(k)); 
  if(same){ var l=a.getList("blocks",10); var m=c.getList("blocks",10); same=l.size()==m.size(); for(int i=0;same&&i<l.size();i++) same=l.getCompound(i).equals(m.getCompound(i)); }
  if(same) ok++; else { bad++; System.out.println("DIFERENTE "+n); } }
 static void scan(InputStream s,String name) throws Exception { var z=new ZipInputStream(s); for(ZipEntry e;(e=z.getNextEntry())!=null;){ if(e.getName().endsWith(".nbt")&&e.getName().contains("/structure")) one(name+"|"+e.getName(),z.readAllBytes()); else if(e.getName().endsWith(".jar")) scan(new ByteArrayInputStream(z.readAllBytes()),name); } }
 public static void main(String[] a) throws Exception { net.minecraft.SharedConstants.tryDetectVersion(); fx=DataFixers.getDataFixer(); try(var s=Files.list(Path.of(a[0]))){ for(var p:(Iterable<Path>)s.sorted()::iterator) if(p.toString().endsWith(".jar")) scan(new BufferedInputStream(Files.newInputStream(p)),p.getFileName().toString()); }
  System.out.println("iguais "+ok+", diferentes "+bad+", ilegiveis nos dois "+err+"; jogo "+tv/1000000+" ms, compacto "+tm/1000000+" ms"); } }
