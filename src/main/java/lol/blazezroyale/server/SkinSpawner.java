package lol.blazezroyale.server;

import java.util.function.Consumer;
import java.util.regex.Pattern;
import lol.blazezroyale.animation.ProfileBuilder;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mannequin;
import org.jetbrains.annotations.NotNull;

public final class SkinSpawner {
   public static final Pattern UNIQUE_ID = Pattern.compile("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}");
   public static final Pattern PLAYER_NAME = Pattern.compile("[A-Za-z0-9_]{1,16}");

   private SkinSpawner() {
   }

   @NotNull
   public static LivingEntity spawn(@NotNull Location var0, @NotNull Consumer<LivingEntity> var1) {
      return (Mannequin)var0.getWorld().spawn(var0, Mannequin.class, var1x -> {
         var1x.setImmovable(true);
         var1x.setDescription(null);
         var1.accept(var1x);
      });
   }

   public static void applySkin(@NotNull LivingEntity var0, @NotNull String var1) {
      if (var0 instanceof Mannequin var2) {
         var2.setProfile(ProfileBuilder.constructProfile(var1.trim()));
      }
   }
}
