package lol.blazezroyale.match;

import java.util.Locale;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.Particle.DustOptions;
import org.bukkit.entity.Player;

public final class Effects {
   private static final String[] ARROWS = new String[]{"⬆", "⬈", "➡", "⬊", "⬇", "⬋", "⬅", "⬉"};

   private Effects() {
   }

   public static void sound(Player var0, String var1, float var2, float var3) {
      if (var0 != null && var1 != null && !var1.isBlank()) {
         var0.playSound(var0.getLocation(), var1, var2, var3);
      }
   }

   public static void sound(Iterable<? extends Player> var0, String var1, float var2, float var3) {
      for (Player var5 : var0) {
         sound(var5, var1, var2, var3);
      }
   }

   public static void sound(Location var0, String var1, float var2, float var3) {
      if (var0 != null && var0.getWorld() != null && var1 != null && !var1.isBlank()) {
         var0.getWorld().playSound(var0, var1, var2, var3);
      }
   }

   public static Particle particle(String var0) {
      if (var0 != null && !var0.isBlank()) {
         try {
            return Particle.valueOf(var0.trim().toUpperCase(Locale.ROOT));
         } catch (IllegalArgumentException var2) {
            return null;
         }
      } else {
         return null;
      }
   }

   public static void particle(World var0, String var1, Location var2, int var3, double var4, double var6) {
      Particle var8 = particle(var1);
      if (var8 != null && var0 != null) {
         try {
            if (var8.getDataType() == Void.class) {
               var0.spawnParticle(var8, var2, var3, var4, var4, var4, var6);
            } else if (var8.getDataType() == DustOptions.class) {
               var0.spawnParticle(var8, var2, var3, var4, var4, var4, var6, new DustOptions(Color.WHITE, 1.2F));
            }
         } catch (Throwable var10) {
         }
      }
   }

   public static void dust(World var0, Location var1, Color var2, float var3, int var4, double var5) {
      try {
         var0.spawnParticle(Particle.DUST, var1, var4, var5, var5, var5, 0.0, new DustOptions(var2, var3));
      } catch (Throwable var8) {
      }
   }

   public static Color color(String var0, Color var1) {
      if (var0 == null) {
         return var1;
      } else {
         String var2 = var0.trim().replace("#", "").replace("&", "");
         if (var2.length() != 6) {
            return var1;
         } else {
            try {
               return Color.fromRGB(Integer.parseInt(var2, 16));
            } catch (NumberFormatException var4) {
               return var1;
            }
         }
      }
   }

   public static String arrow(Location var0, double var1, double var3) {
      double var5 = var1 - var0.getX();
      double var7 = var3 - var0.getZ();
      double var9 = Math.toDegrees(Math.atan2(-var5, var7));
      double var11 = var9 - (double)var0.getYaw();
      var11 = (var11 % 360.0 + 360.0) % 360.0;
      int var13 = (int)Math.round(var11 / 45.0) % 8;
      return ARROWS[var13];
   }
}
