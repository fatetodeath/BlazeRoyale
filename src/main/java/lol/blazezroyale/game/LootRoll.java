package lol.blazezroyale.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import lol.blazezroyale.cosmetic.ItemConfig;
import lol.blazezroyale.cosmetic.LootKind;
import lol.blazezroyale.match.LootItemFactory;
import lol.blazezroyale.server.TextFormat;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public final class LootRoll {
   private final int[] rolls;
   private final List<LootEntry> entries;

   public LootRoll(int[] var1, List<LootEntry> var2) {
      this.rolls = var1;
      this.entries = var2;
   }

   public List<ItemStack> roll(ItemConfig var1) {
      ArrayList var2 = new ArrayList();
      HashSet var3 = new HashSet();
      int var4 = TextFormat.roll(this.rolls);
      ThreadLocalRandom var5 = ThreadLocalRandom.current();

      for (int var6 = 0; var6 < var4; var6++) {
         int var7 = 0;

         for (LootEntry var9 : this.entries) {
            if (!var3.contains(LootKind.kind(var9))) {
               int var13 = var9.weight();
               var7 = (var7 | var13) + (var7 & var13);
            }
         }

         if (var7 <= 0) {
            break;
         }

         int var14 = var5.nextInt(var7);
         LootEntry var15 = null;

         for (LootEntry var11 : this.entries) {
            if (!var3.contains(LootKind.kind(var11))) {
               int var18 = var11.weight();
               var14 = var14 + ~var18 + 1;
               if (var14 < 0) {
                  var15 = var11;
                  break;
               }
            }
         }

         if (var15 == null) {
            break;
         }

         var3.add(LootKind.kind(var15));
         int var16 = TextFormat.roll(var15.amount());
         if (var15.max() > 0) {
            var16 = Math.min(var16, var15.max());
         }

         ItemStack var17 = LootItemFactory.create(var15, var16, var1);
         if (var17 != null) {
            var2.add(var17);
         }
      }

      return var2;
   }

   public void fill(Inventory var1, ItemConfig var2) {
      var1.clear();
      ArrayList var3 = new ArrayList();

      for (int var4 = 0; var4 < var1.getSize(); var4++) {
         var3.add(var4);
      }

      Collections.shuffle(var3);
      int var7 = 0;

      for (ItemStack var6 : this.roll(var2)) {
         if (var7 >= var3.size()) {
            break;
         }

         var1.setItem((Integer)var3.get(var7++), var6);
      }
   }

   public void add(Inventory var1, ItemConfig var2) {
      ArrayList var3 = new ArrayList();

      for (int var4 = 0; var4 < var1.getSize(); var4++) {
         if (var1.getItem(var4) == null) {
            var3.add(var4);
         }
      }

      Collections.shuffle(var3);
      int var7 = 0;

      for (ItemStack var6 : this.roll(var2)) {
         if (var7 >= var3.size()) {
            break;
         }

         var1.setItem((Integer)var3.get(var7++), var6);
      }
   }
}
