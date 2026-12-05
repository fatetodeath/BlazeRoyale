package lol.blazezroyale.party;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;
import org.jetbrains.annotations.NotNull;

public final class PatchApplier {
   private PatchApplier() {
   }

   @NotNull
   public static byte[] apply(@NotNull byte[] var0, @NotNull File var1) {
      if (!var1.isDirectory()) {
         return var0;
      } else {
         Path var2 = var1.toPath();

         List var3;
         try (Stream var4 = Files.walk(var2)) {
            var3 = var4.filter(var0x -> Files.isRegularFile((java.nio.file.Path) (var0x))).sorted().toList();
         } catch (IOException var16) {
            return var0;
         }

         if (var3.isEmpty()) {
            return var0;
         } else {
            LinkedHashMap var21 = new LinkedHashMap();

            try {
               ZipInputStream var5 = new ZipInputStream(new ByteArrayInputStream(var0));

               while (true) {
                  try {
                     ZipEntry var6;
                     if ((var6 = var5.getNextEntry()) == null) {
                        break;
                     }

                     if (!var6.isDirectory()) {
                        var21.put(var6.getName(), var5.readAllBytes());
                     }
                  } catch (Throwable var19) {
                     try {
                        var5.close();
                     } catch (Throwable var12) {
                        var19.addSuppressed(var12);
                     }

                     throw var19;
                  }
               }

               var5.close();
            } catch (IOException var20) {
               return var0;
            }

            for (Path var7 : (java.util.Collection<Path>) (var3)) {
               String var8 = var2.relativize(var7).toString().replace(File.separatorChar, '/');
               if (!var8.startsWith("/") && !var8.contains("../") && !var8.startsWith(".")) {
                  try {
                     var21.put(var8, Files.readAllBytes(var7));
                  } catch (IOException var14) {
                  }
               }
            }

            ByteArrayOutputStream var23 = new ByteArrayOutputStream();

            try (ZipOutputStream var24 = new ZipOutputStream(var23)) {
               for (Entry var9 : (java.util.Collection<Entry>) (var21.entrySet())) {
                  ZipEntry var10 = new ZipEntry((String)var9.getKey());
                  var10.setTime(0L);
                  var24.putNextEntry(var10);
                  var24.write((byte[])var9.getValue());
                  var24.closeEntry();
               }
            } catch (IOException var18) {
               return var0;
            }

            return var23.toByteArray();
         }
      }
   }
}
