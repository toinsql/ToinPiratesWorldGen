import java.util.zip.ZipFile;
import java.util.zip.ZipEntry;
import java.io.InputStream;
import java.util.Enumeration;
import java.util.Scanner;

public class Scratch {
    public static void main(String[] args) throws Exception {
        try (ZipFile zip = new ZipFile("run/mods/create-aeronautics-bundled-1.21.1-1.3.0.jar")) {
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                if (entry.getName().contains("worldgen") && entry.getName().contains("cloud")) {
                    System.out.println(entry.getName());
                }
            }
        }
    }
}
