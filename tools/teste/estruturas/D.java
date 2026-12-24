import net.minecraft.nbt.*; import net.minecraft.util.datafix.*; import java.nio.file.*; import java.util.*;
public class D { static long used(){ for(int i=0;i<3;i++)System.gc(); var r=Runtime.getRuntime(); return (r.totalMemory()-r.freeMemory())>>20; }
 public static void main(String[] a) throws Exception { net.minecraft.SharedConstants.tryDetectVersion(); var fx=DataFixers.getDataFixer(); System.out.println("inicio "+used());
  var L=new ArrayList<Path>(); try(var s=Files.list(Path.of(a[0]))){s.sorted().forEach(L::add);} 
  for(var p:L){ CompoundTag t; try{ t=NbtIo.readCompressed(p,NbtAccounter.unlimitedHeap()); }catch(Exception e){ t=NbtIo.read(p); } int v=t.getInt("DataVersion"); long q=System.nanoTime(); DataFixTypes.STRUCTURE.updateToCurrentVersion(fx,t,v); long w=System.nanoTime(); System.out.println(p.getFileName()+" "+(w-q)/1000000+" ms, vivo "+used()); } } }
