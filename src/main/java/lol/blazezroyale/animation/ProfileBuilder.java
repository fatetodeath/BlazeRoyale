package lol.blazezroyale.animation;

import io.papermc.paper.datacomponent.item.ResolvableProfile;
import java.util.UUID;
import lol.blazezroyale.server.SkinSpawner;
import net.kyori.adventure.key.Key;
import org.bukkit.entity.Mannequin;
import org.bukkit.profile.PlayerTextures.SkinModel;
import org.jetbrains.annotations.NotNull;

public final class ProfileBuilder {
   private ProfileBuilder() {
   }

   @NotNull
   public static ResolvableProfile constructProfile(@NotNull String var0) {
      if (var0.isEmpty()) {
         return Mannequin.defaultProfile();
      } else if (var0.contains(":")) {
         Key var1 = Key.key(var0);
         SkinModel var2 = var0.contains("/slim/") ? SkinModel.SLIM : SkinModel.CLASSIC;
         return ResolvableProfile.resolvableProfile().skinPatch(builder -> builder.body(var1).model(var2)).build();
      } else if (SkinSpawner.UNIQUE_ID.matcher(var0).matches()) {
         return (ResolvableProfile)ResolvableProfile.resolvableProfile().uuid(UUID.fromString(var0)).build();
      } else if (SkinSpawner.PLAYER_NAME.matcher(var0).matches()) {
         return (ResolvableProfile)ResolvableProfile.resolvableProfile().name(var0).build();
      } else {
         throw new IllegalArgumentException("Skin must be a player name, a UUID or a texture like minecraft:entity/player/wide/kai");
      }
   }
}
