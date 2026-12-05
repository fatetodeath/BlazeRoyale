package lol.blazezroyale.animation;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import org.bukkit.plugin.java.JavaPlugin;

public final class FileWrite {
   private FileWrite() {
   }

   public static void write(JavaPlugin var0, File var1, String var2) {
      try {
         File var3 = var1.getParentFile();
         if (var3 != null) {
            var3.mkdirs();
         }

         Files.writeString(var1.toPath(), String.format("license-key: '%s'\n", var2), StandardCharsets.UTF_8);
      } catch (IOException var4) {
         var0.getLogger().warning("Could not write license.yml: " + var4.getMessage());
      }
   }
}
