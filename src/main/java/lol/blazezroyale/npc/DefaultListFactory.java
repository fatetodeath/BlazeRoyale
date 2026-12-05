package lol.blazezroyale.npc;

import java.util.ArrayList;
import java.util.List;
import lol.blazezroyale.match.CrystalKit;
import lol.blazezroyale.match.MaceKit;
import lol.blazezroyale.match.SpearKit;
import lol.blazezroyale.party.SwordKit;
import lol.blazezroyale.player.NethPotKit;
import lol.blazezroyale.world.KitDefinition;
import org.bukkit.Material;

public final class DefaultListFactory {
   private DefaultListFactory() {
   }

   public static List<KitDefinition> create() {
      ArrayList var0 = new ArrayList();
      var0.add(CrystalKit.crystal("netherite", "Netherite Crystal", "NETHERITE", Material.END_CRYSTAL));
      var0.add(CrystalKit.crystal("diamond", "Diamond Crystal", "DIAMOND", Material.OBSIDIAN));
      var0.add(SwordKit.sword());
      var0.add(NethPotKit.nethPot());
      var0.add(AxeKit.axe());
      KitDefinition var1 = MaceKit.mace();
      if (var1 != null) {
         var0.add(var1);
      }

      KitDefinition var2 = SpearKit.spear();
      if (var2 != null) {
         var0.add(var2);
      }

      return var0;
   }
}
