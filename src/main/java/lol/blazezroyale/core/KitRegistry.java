package lol.blazezroyale.core;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import lol.blazezroyale.npc.DefaultListFactory;
import lol.blazezroyale.world.KitDefinition;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public final class KitRegistry {
   private final JavaPlugin plugin;
   private final Map<String, KitDefinition> kits = new LinkedHashMap<>();
   private File file;

   public KitRegistry(JavaPlugin var1) {
      this.plugin = var1;
   }

   public void load() {
      this.kits.clear();
      this.file = new File(this.plugin.getDataFolder(), "kits.yml");
      if (!this.file.exists()) {
         for (KitDefinition var12 : DefaultListFactory.create()) {
            this.kits.put(var12.id(), var12);
         }

         this.save();
      } else {
         YamlConfiguration var1 = YamlConfiguration.loadConfiguration(this.file);
         ConfigurationSection var2 = var1.getConfigurationSection("kits");
         if (var2 != null) {
            for (String var4 : var2.getKeys(false)) {
               ConfigurationSection var5 = var2.getConfigurationSection(var4);
               if (var5 != null) {
                  ItemStack[] var6 = new ItemStack[41];
                  ConfigurationSection var7 = var5.getConfigurationSection("items");
                  if (var7 != null) {
                     for (String var9 : var7.getKeys(false)) {
                        int var10 = ItemFactory.parseInt(var9, -1);
                        if (var10 >= 0 && var10 < 41) {
                           var6[var10] = var7.getItemStack(var9);
                        }
                     }
                  }

                  ArrayList var15 = new ArrayList();

                  for (String var18 : var5.getStringList("events")) {
                     var15.add(var18.toLowerCase(Locale.ROOT));
                  }

                  String var17 = var4.toLowerCase(Locale.ROOT);
                  this.kits
                     .put(
                        var17,
                        new KitDefinition(var17, var5.getString("name", var4), ItemFactory.material(var5.getString("icon"), Material.CHEST), var15, var6)
                     );
               }
            }

            for (KitDefinition var14 : DefaultListFactory.create()) {
               if (!this.kits.containsKey(var14.id()) && !var14.events().stream().anyMatch(var1x -> !this.forEvent(var1x).isEmpty())) {
                  this.kits.put(var14.id(), var14);
               }
            }

            this.save();
         }
      }
   }

   public void save() {
      YamlConfiguration var1 = new YamlConfiguration();

      for (KitDefinition var3 : this.kits.values()) {
         String var4 = "kits." + var3.id();
         var1.set(var4 + ".name", var3.name());
         var1.set(var4 + ".icon", var3.icon().name());
         var1.set(var4 + ".events", var3.events());

         for (int var5 = 0; var5 < var3.contents().length; var5++) {
            ItemStack var6 = var3.contents()[var5];
            if (var6 != null && !var6.getType().isAir()) {
               var1.set(var4 + ".items." + var5, var6);
            }
         }
      }

      try {
         var1.save(this.file);
      } catch (IOException var7) {
         this.plugin.getLogger().warning("Could not save kits.yml: " + var7.getMessage());
      }
   }

   public KitDefinition get(String var1) {
      return var1 == null ? null : this.kits.get(var1.toLowerCase(Locale.ROOT));
   }

   public Collection<KitDefinition> all() {
      return this.kits.values();
   }

   public List<KitDefinition> forEvent(String var1) {
      ArrayList var2 = new ArrayList();

      for (KitDefinition var4 : this.kits.values()) {
         if (var4.supports(var1)) {
            var2.add(var4);
         }
      }

      return var2;
   }

   public void put(KitDefinition var1) {
      this.kits.put(var1.id(), var1);
      this.save();
   }

   public boolean remove(String var1) {
      boolean var2 = this.kits.remove(var1.toLowerCase(Locale.ROOT)) != null;
      this.save();
      return var2;
   }

   public List<String> ids() {
      return new ArrayList<>(this.kits.keySet());
   }
}
