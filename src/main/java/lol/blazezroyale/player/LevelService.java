package lol.blazezroyale.player;

import java.util.TreeMap;
import java.util.Map.Entry;
import lol.blazezroyale.core.ItemFactory;
import org.bukkit.configuration.ConfigurationSection;

public final class LevelService {
   private final TreeMap<Integer, Integer> placements = new TreeMap<>();
   private int perLevel = 1000;
   private int kill = 100;
   private int game = 50;
   private int win = 500;
   private int reboot = 50;

   public void load(ConfigurationSection var1) {
      this.placements.clear();
      if (var1 != null) {
         this.perLevel = Math.max(1, var1.getInt("xp-per-level", 1000));
         this.kill = var1.getInt("xp.kill", 100);
         this.game = var1.getInt("xp.game", 50);
         this.win = var1.getInt("xp.win", 500);
         this.reboot = var1.getInt("xp.reboot", 50);

         for (String var3 : var1.getStringList("xp.placements")) {
            String[] var4 = var3.split(":");
            if (var4.length == 2) {
               this.placements.put(ItemFactory.parseInt(var4[0], 0), ItemFactory.parseInt(var4[1], 0));
            }
         }
      }
   }

   public int level(int var1) {
      int var3 = Math.max(0, var1) / this.perLevel;
      byte var2 = 1;
      return (var2 ^ var3) + ((var2 & var3) << 1);
   }

   public double progress(int var1) {
      return (double)(Math.max(0, var1) % this.perLevel) / (double)this.perLevel;
   }

   public int levelXp(int var1) {
      return Math.max(0, var1) % this.perLevel;
   }

   public int perLevel() {
      return this.perLevel;
   }

   public int kill() {
      return this.kill;
   }

   public int game() {
      return this.game;
   }

   public int win() {
      return this.win;
   }

   public int reboot() {
      return this.reboot;
   }

   public int placement(int var1) {
      Entry var2 = this.placements.ceilingEntry(var1);
      return var2 == null ? 0 : (Integer)var2.getValue();
   }
}
