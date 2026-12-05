package lol.blazezroyale.animation;

import java.util.Map;
import java.util.Map.Entry;
import lol.blazezroyale.command.ColorHex;
import lol.blazezroyale.cosmetic.Hologram;
import lol.blazezroyale.menu.MenuTab;
import lol.blazezroyale.player.BillboardParser;
import lol.blazezroyale.van.VanKind;
import lol.blazezroyale.world.ColorParse;
import lol.blazezroyale.world.NpcDefinition;
import lol.blazezroyale.world.RoundDouble;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.EquipmentSlot;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class NpcConfigCodec {
   private static final Map<String, EquipmentSlot> SLOTS = Map.of(
      "head",
      EquipmentSlot.HEAD,
      "chest",
      EquipmentSlot.CHEST,
      "legs",
      EquipmentSlot.LEGS,
      "feet",
      EquipmentSlot.FEET,
      "hand",
      EquipmentSlot.HAND,
      "off-hand",
      EquipmentSlot.OFF_HAND
   );

   private NpcConfigCodec() {
   }

   @Nullable
   public static NpcDefinition constructNpc(@NotNull String var0, @NotNull ConfigurationSection var1) {
      MenuTab var2 = MenuTab.getByName(var1.getString("type"));
      Location var3 = constructLocation(var1);
      if (var2 != null && var3 != null) {
         NpcDefinition var4 = new NpcDefinition(var0, var2, var3);
         var4.setSkin(var1.getString("skin", ""));
         var4.setScale(var1.getDouble("scale", 1.0));
         var4.setLookAtPlayers(var1.getBoolean("look-at-players", var2 != MenuTab.TOP));
         var4.setLines(var1.getStringList("lines"));
         var4.setCommand(var1.getString("command", ""));
         var4.setStat(var1.getString("stat", "wins"));
         var4.setPosition(var1.getInt("position", 1));
         ConfigurationSection var5 = var1.getConfigurationSection("equipment");
         if (var5 == null) {
            return var4;
         } else {
            for (Entry var7 : SLOTS.entrySet()) {
               var4.setEquipment((EquipmentSlot)var7.getValue(), var5.getString((String)var7.getKey(), ""));
            }

            return var4;
         }
      } else {
         return null;
      }
   }

   public static void parseNpc(@NotNull NpcDefinition var0, @NotNull ConfigurationSection var1) {
      var1.set("type", var0.getNpcType().getName());
      parseLocation(var0.getLocation(), var1);
      var1.set("skin", var0.getSkin());
      var1.set("scale", var0.getScale());
      var1.set("look-at-players", var0.isLookAtPlayers());
      var1.set("lines", var0.getLines());
      if (var0.getNpcType() == MenuTab.COMMAND) {
         var1.set("command", var0.getCommand());
      }

      if (var0.getNpcType() == MenuTab.TOP) {
         var1.set("stat", var0.getStat());
         var1.set("position", var0.getPosition());
      }

      var1.set("equipment", null);

      for (Entry var3 : SLOTS.entrySet()) {
         String var4 = var0.getEquipment().get(var3.getValue());
         if (var4 != null) {
            var1.set("equipment." + (String)var3.getKey(), var4);
         }
      }
   }

   @Nullable
   public static Hologram constructHologram(@NotNull String var0, @NotNull ConfigurationSection var1) {
      VanKind var2 = VanKind.getByName(var1.getString("type"));
      Location var3 = constructLocation(var1);
      if (var2 != null && var3 != null) {
         Hologram var4 = new Hologram(var0, var2, var3);
         var4.setBillboard(BillboardParser.constructBillboard(var1.getString("billboard", "CENTER")));
         var4.setBackground(ColorParse.constructColor(var1.getString("background", "")));
         var4.setScale((float)var1.getDouble("scale", 1.0));
         var4.setLines(var1.getStringList("lines"));
         var4.setStats(var1.getStringList("stats"));
         var4.setSize(var1.getInt("size", 10));
         var4.setCycleSeconds(var1.getInt("cycle-seconds", 8));
         return var4;
      } else {
         return null;
      }
   }

   public static void parseHologram(@NotNull Hologram var0, @NotNull ConfigurationSection var1) {
      var1.set("type", var0.getHologramType().getName());
      parseLocation(var0.getLocation(), var1);
      var1.set("billboard", var0.getBillboard().name());
      var1.set("background", ColorHex.parseColor(var0.getBackground()));
      var1.set("scale", (double)var0.getScale());
      if (var0.getHologramType() == VanKind.TEXT) {
         var1.set("lines", var0.getLines());
      } else {
         var1.set("stats", var0.getStats());
         var1.set("size", var0.getSize());
         var1.set("cycle-seconds", var0.getCycleSeconds());
      }
   }

   @Nullable
   public static Location constructLocation(@NotNull ConfigurationSection var0) {
      World var1 = Bukkit.getWorld(var0.getString("world", ""));
      return var1 == null ? null : new Location(var1, var0.getDouble("x"), var0.getDouble("y"), var0.getDouble("z"), (float)var0.getDouble("yaw"), 0.0F);
   }

   public static void parseLocation(@NotNull Location var0, @NotNull ConfigurationSection var1) {
      var1.set("world", var0.getWorld() == null ? "" : var0.getWorld().getName());
      var1.set("x", RoundDouble.round(var0.getX()));
      var1.set("y", RoundDouble.round(var0.getY()));
      var1.set("z", RoundDouble.round(var0.getZ()));
      var1.set("yaw", RoundDouble.round((double)var0.getYaw()));
   }
}
