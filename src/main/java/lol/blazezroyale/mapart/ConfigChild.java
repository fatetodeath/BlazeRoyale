package lol.blazezroyale.mapart;

import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ConfigChild {
   private ConfigChild() {
   }

   @Nullable
   public static ConfigurationSection child(@NotNull ConfigurationSection var0, @NotNull ConfigurationSection var1, @NotNull String var2) {
      ConfigurationSection var3 = var0.getConfigurationSection(var2);
      return var3 != null ? var3 : var1.getConfigurationSection(var2);
   }
}
