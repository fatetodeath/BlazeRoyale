package lol.blazezroyale.mapart;

import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

public final class ToolCheck {
   private ToolCheck() {
   }

   public static boolean tool(@NotNull Material var0) {
      String var1 = var0.name();
      return var1.endsWith("_PICKAXE") || var1.endsWith("_AXE") || var1.endsWith("_SHOVEL") || var1.endsWith("_HOE");
   }
}
