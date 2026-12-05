package lol.blazezroyale.command;

import java.util.ArrayList;
import java.util.List;
import lol.blazezroyale.menu.MenuTab;
import org.jetbrains.annotations.NotNull;

public final class NpcTypeNames {
   private NpcTypeNames() {
   }

   @NotNull
   public static List<String> npcTypeNames() {
      ArrayList var0 = new ArrayList();

      for (MenuTab var4 : MenuTab.values()) {
         var0.add(var4.getName());
      }

      return var0;
   }
}
