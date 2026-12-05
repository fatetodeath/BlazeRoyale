package lol.blazezroyale.world;

import lol.blazezroyale.player.GameRuleLookup;
import org.bukkit.GameRule;
import org.bukkit.World;

public final class WorldRuleApply {
   private WorldRuleApply() {
   }

   public static void set(World var0, boolean var1, String... var2) {
      GameRule var3 = GameRuleLookup.find(var2);
      if (var3 != null && var3.getType() == Boolean.class) {
         try {
            var0.setGameRule(var3, var1);
         } catch (Throwable var5) {
         }
      }
   }
}
