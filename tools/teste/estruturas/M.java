import net.minecraft.nbt.*; import net.minecraft.util.datafix.*; import java.io.*; import java.nio.file.*; import com.com.toin.tpirateswg.tpirateswg.FbTemplates;
public class M { public static void main(String[] a) throws Exception { net.minecraft.SharedConstants.tryDetectVersion(); var fx=DataFixers.getDataFixer(); byte[] b=Files.readAllBytes(Path.of(a[1])); long q=System.nanoTime(); CompoundTag c;
  if(a[0].equals("jogo")){ c=NbtIo.readCompressed(new ByteArrayInputStream(b),NbtAccounter.unlimitedHeap()); c=DataFixTypes.STRUCTURE.updateToCurrentVersion(fx,c,NbtUtils.getDataVersion(c,500)); }
  else { c=FbTemplates.read(new ByteArrayInputStream(b),NbtAccounter.unlimitedHeap()); int v=NbtUtils.getDataVersion(c,500); c=FbTemplates.convert(c,t->DataFixTypes.STRUCTURE.updateToCurrentVersion(fx,t,v)); }
  System.out.println(a[0]+" ok "+(System.nanoTime()-q)/1000000+" ms, vivo "+D.used()+" MB "+c.size()); } }
