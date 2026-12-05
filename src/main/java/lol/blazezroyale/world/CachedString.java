package lol.blazezroyale.world;

import java.io.File;
import lol.blazezroyale.animation.FileWrite;
import lol.blazezroyale.minigame.TextTrim;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public final class CachedString {
   private static volatile String cached;

   private CachedString() {
   }

   public static String read(JavaPlugin var0) {
      String var1 = TextTrim.trim(var0.getConfig().getString("license-key"));
      File var2 = new File(var0.getDataFolder(), "license.yml");
      if (!var2.exists()) {
         FileWrite.write(var0, var2, var1);
         if (!var1.isEmpty()) {
            var0.getLogger().info("Moved your license key into license.yml. You can clear license-key from config.yml when convenient.");
         }

         cached = var1;
         return var1;
      } else {
         String var3 = TextTrim.trim(YamlConfiguration.loadConfiguration(var2).getString("license-key"));
         if (var3.isEmpty() && !var1.isEmpty()) {
            FileWrite.write(var0, var2, var1);
            cached = var1;
            return var1;
         } else {
            cached = var3;
            return var3;
         }
      }
   }

   public static String get() {
      String var0 = cached;
      return var0 == null ? "" : var0;
   }
}
