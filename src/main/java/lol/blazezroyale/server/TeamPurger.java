package lol.blazezroyale.server;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import lol.blazezroyale.match.WeightPicker;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public final class TeamPurger {
   private TeamPurger() {
   }

   public static Set<UUID> purge(List<Player> var0, List<Set<UUID>> var1, int var2, List<String> var3, int var4, String var5, Map<UUID, Integer> var6) {
      HashMap var7 = new HashMap();

      for (Player var9 : var0) {
         var7.put(var9.getUniqueId(), var9);
      }

      ArrayList var22 = new ArrayList();
      LinkedHashSet var23 = new LinkedHashSet();

      for (Set var11 : var1) {
         ArrayList var12 = new ArrayList();

         for (UUID var14 : (java.util.Collection<UUID>) (var11)) {
            if (var7.containsKey(var14) && var23.add(var14)) {
               var12.add(var14);
            }
         }

         if (!var12.isEmpty()) {
            var22.add(var12);
         }
      }

      for (Player var26 : var0) {
         if (!var23.contains(var26.getUniqueId())) {
            var22.add(List.of(var26.getUniqueId()));
         }
      }

      ArrayList var25 = new ArrayList();
      ArrayList var27 = new ArrayList();
      ThreadLocalRandom var28 = ThreadLocalRandom.current();

      for (List var31 : (java.util.Collection<List>) (var22)) {
         int var16 = 0;

         for (UUID var18 : (java.util.Collection<UUID>) (var31)) {
            Player var19 = (Player)var7.get(var18);
            if (var19 != null && var19.hasPermission(var5)) {
            }

            int var10001 = WeightPicker.weight(var19, var3, var4);
            int var21 = var6.getOrDefault(var18, 0);
            int var20 = var10001;
            var16 = Math.max(var16, (var20 | var21) + (var20 & var21));
         }

         var25.add(var31);
      }

      var27.sort(Comparator.comparingDouble(MapUnit::key).reversed());
      LinkedHashSet var30 = new LinkedHashSet();

      for (List var15 : (java.util.Collection<List>) (var25)) {
         int var10000 = var30.size();
         int var37 = var15.size();
         int var35 = var10000;
         if ((var35 ^ var37) + ((var35 & var37) << 1) <= var2 || var30.isEmpty()) {
            var30.addAll(var15);
         }
      }

      for (MapUnit var34 : (java.util.Collection<MapUnit>) (var27)) {
         if (var30.size() < var2) {
            int var39 = var30.size();
            int var38 = var34.unit().size();
            int var36 = var39;
            if ((var36 | var38) + (var36 & var38) <= var2) {
               var30.addAll(var34.unit());
            }
            continue;
         }
         break;
      }

      return var30;
   }

   public static List<List<UUID>> teams(List<UUID> var0, List<Set<UUID>> var1, int var2, boolean var3) {
      Set<UUID> var4 = new LinkedHashSet<>(var0);
      List<List<UUID>> var5 = new ArrayList<>();

      for (Set<UUID> var7 : var1) {
         ArrayList<UUID> var8 = new ArrayList<>();

         for (UUID var10 : var7) {
            if (var4.remove(var10)) {
               var8.add(var10);
            }

            if (var8.size() >= var2) {
               break;
            }
         }

         if (!var8.isEmpty()) {
            var5.add(var8);
         }
      }

      ArrayList<UUID> var15 = new ArrayList<>(var4);
      Collections.shuffle(var15);
      if (var2 > 1) {
         var5.sort((var0x, var1x) -> Integer.compare(var0x.size(), var1x.size()));
         ArrayList<List<UUID>> var17 = new ArrayList<>();

         for (List var22 : var5) {
            List<UUID> var24 = null;

            for (List var12 : var17) {
               int var10000 = var12.size();
               int var14 = var22.size();
               int var13 = var10000;
               if ((var13 | var14) + (var13 & var14) <= var2 && var12.size() < var2) {
                  var24 = var12;
                  break;
               }
            }

            if (var24 != null && var22.size() < var2) {
               var24.addAll(var22);
            } else {
               var17.add(new ArrayList(var22));
            }
         }

         var17.sort((var0x, var1x) -> Integer.compare(var1x.size(), var0x.size()));

         for (List var23 : var17) {
            while (var23.size() < var2 && !var15.isEmpty()) {
               int var25 = var15.size();
               var23.add((UUID)var15.remove((var25 & -2) - (~var25 & 1)));
            }
         }

         while (!var15.isEmpty()) {
            ArrayList var21 = new ArrayList();

            while (true) {
               if (var21.size() >= var2) {
                  break;
               }

               if (var15.isEmpty()) {
                  break;
               }

               int var26 = var15.size();
               var21.add((UUID)var15.remove((var26 & -2) - (~var26 & 1)));
            }

            var17.add(var21);
         }

         var17.removeIf(List::isEmpty);
         return var17;
      } else {
         for (UUID var18 : var15) {
            var5.add(new ArrayList<>(List.of(var18)));
         }

         return var5;
      }
   }

   public static List<Player> online(List<UUID> var0) {
      ArrayList var1 = new ArrayList();

      for (UUID var3 : var0) {
         Player var4 = Bukkit.getPlayer(var3);
         if (var4 != null) {
            var1.add(var4);
         }
      }

      return var1;
   }
}
