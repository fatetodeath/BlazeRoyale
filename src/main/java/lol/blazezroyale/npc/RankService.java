package lol.blazezroyale.npc;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.Map.Entry;
import lol.blazezroyale.core.ItemFactory;
import org.bukkit.configuration.ConfigurationSection;

public final class RankService {
   private final List<Rank> ranks = new ArrayList<>();
   private final TreeMap<Integer, Integer> placementPoints = new TreeMap<>();
   private boolean enabled;
   private int killPoints;

   public void load(ConfigurationSection var1) {
      this.ranks.clear();
      this.placementPoints.clear();
      if (var1 == null) {
         this.ranks.add(new Rank("Unranked", "#AAAAAA", 0, 0, "e"));
      } else {
         this.enabled = var1.getBoolean("enabled", true);
         this.killPoints = var1.getInt("kill-points", 5);

         for (String var3 : var1.getStringList("placements")) {
            String[] var4 = var3.split(":");
            if (var4.length == 2) {
               this.placementPoints.put(ItemFactory.parseInt(var4[0], 0), ItemFactory.parseInt(var4[1], 0));
            }
         }

         for (Map var11 : var1.getMapList("ranks")) {
            Object var12 = var11.get("name");
            if (var12 != null) {
               String var5 = String.valueOf(var11.get("color") == null ? "#AAAAAA" : var11.get("color"));
               if (!var5.startsWith("#")) {
                  var5 = "#" + var5;
               }

               int var6 = var11.get("rating") instanceof Number var7 ? var7.intValue() : 0;
               int var13 = var11.get("entry-cost") instanceof Number var14 ? var14.intValue() : 0;
               String var15 = var11.get("tier") == null ? "e" : String.valueOf(var11.get("tier")).toLowerCase(Locale.ROOT);
               this.ranks.add(new Rank(String.valueOf(var12), var5, var6, var13, var15));
            }
         }

         this.ranks.sort(Comparator.comparingInt(Rank::rating));
         if (this.ranks.isEmpty()) {
            this.ranks.add(new Rank("Unranked", "#AAAAAA", 0, 0, "e"));
         }
      }
   }

   public boolean enabled() {
      return this.enabled;
   }

   public Rank rank(int var1) {
      Rank var2 = this.ranks.get(0);

      for (Rank var4 : this.ranks) {
         if (var1 >= var4.rating()) {
            var2 = var4;
         }
      }

      return var2;
   }

   public Rank next(int var1) {
      for (Rank var3 : this.ranks) {
         if (var3.rating() > var1) {
            return var3;
         }
      }

      return null;
   }

   public int placementPoints(int var1) {
      Entry var2 = this.placementPoints.ceilingEntry(var1);
      return var2 == null ? 0 : (Integer)var2.getValue();
   }

   public int change(int var1, int var2, int var3) {
      if (!this.enabled) {
         return 0;
      } else {
         int var10000 = this.placementPoints(var2);
         int var6 = var3 * this.killPoints;
         int var5 = var10000;
         int var4 = (var5 | var6) + (var5 & var6);
         var6 = this.rank(var1).entryCost();
         return var4 + ~var6 + 1;
      }
   }
}
