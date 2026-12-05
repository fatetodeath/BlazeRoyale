package lol.blazezroyale.player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.core.ItemFactory;
import lol.blazezroyale.match.TextCodec;
import lol.blazezroyale.server.TextFormat;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

public abstract class Menu implements InventoryHolder {
   public static final int[] CONTENT = new int[]{10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25};
   private static final Map<UUID, Menu> OPEN = new HashMap<>();
   public final RoyalePlugin plugin;
   private final Map<Integer, BiConsumer<Player, ClickType>> actions = new HashMap<>();
   private Inventory inventory;
   private String shownTitle;

   public Menu(RoyalePlugin var1) {
      this.plugin = var1;
   }

   public abstract String title(Player var1);

   public int rows() {
      return 4;
   }

   public abstract void build(Player var1);

   public void open(Player var1) {
      this.shownTitle = this.title(var1);
      this.inventory = Bukkit.createInventory(this, this.rows() * 9, TextCodec.component(this.shownTitle));
      this.render(var1);
      var1.openInventory(this.inventory);
      OPEN.put(var1.getUniqueId(), this);
   }

   public static void closed(Player var0, Menu var1) {
      OPEN.remove(var0.getUniqueId(), var1);
   }

   public static Menu openFor(Player var0) {
      return OPEN.get(var0.getUniqueId());
   }

   public static void refresh(Class<? extends Menu> var0) {
      for (Entry var2 : new HashMap<>(OPEN).entrySet()) {
         Player var3 = Bukkit.getPlayer((UUID)var2.getKey());
         if (var3 == null) {
            OPEN.remove(var2.getKey());
         } else if (var0.isInstance(var2.getValue())) {
            ((Menu)var2.getValue()).reopen(var3);
         }
      }
   }

   public void reopen(Player var1) {
      if (!this.title(var1).equals(this.shownTitle)) {
         this.open(var1);
      } else {
         this.render(var1);
      }
   }

   public static void closeAll(Class<? extends Menu> var0) {
      for (Entry var2 : new HashMap<>(OPEN).entrySet()) {
         Player var3 = Bukkit.getPlayer((UUID)var2.getKey());
         if (var3 != null && var0.isInstance(var2.getValue())) {
            var3.closeInventory();
         }
      }
   }

   public void render(Player var1) {
      this.actions.clear();
      Material var2 = ItemFactory.material(this.plugin.menus().getString("filler.material"), Material.LIGHT_GRAY_STAINED_GLASS_PANE);
      ItemStack var3 = ItemFactory.icon(var2, " ", List.of());

      for (int var4 = 0; var4 < this.inventory.getSize(); var4++) {
         this.inventory.setItem(var4, var3);
      }

      this.build(var1);
   }

   public void set(int var1, ItemStack var2, BiConsumer<Player, ClickType> var3) {
      this.inventory.setItem(var1, var2);
      if (var3 != null) {
         this.actions.put(var1, var3);
      }
   }

   public void click(Player var1, int var2, ClickType var3) {
      BiConsumer var4 = this.actions.get(var2);
      if (var4 != null) {
         var4.accept(var1, var3);
      }
   }

   public Inventory getInventory() {
      return this.inventory;
   }

   public ItemStack icon(String var1, Material var2, String... var3) {
      ConfigurationSection var4 = this.plugin.menus().getConfigurationSection(var1);
      String[] var5 = withUpper(var3);
      if (var4 == null) {
         return ItemFactory.icon(var2, var1, List.of());
      } else {
         Material var6 = ItemFactory.material(var4.getString("material"), var2);
         String var7 = TextFormat.replace(var4.getString("name", var1), var5);
         ArrayList var8 = new ArrayList();

         for (String var10 : var4.getStringList("lore")) {
            var8.add(TextFormat.replace(var10, var5));
         }

         return ItemFactory.icon(var6, var7, var8);
      }
   }

   public ItemStack icon(String var1, Material var2, boolean var3, String... var4) {
      ItemStack var5 = this.icon(var1, var2, var4);
      if (var5.getType() != var2) {
         var5.setType(var2);
      }

      return var5;
   }

   public void returnButton(int var1, Runnable var2) {
      this.set(var1, this.icon(var2 == null ? "close" : "return", Material.GLOBE_BANNER_PATTERN), (var1x, var2x) -> {
         if (var2 == null) {
            var1x.closeInventory();
         } else {
            var2.run();
         }
      });
   }

   public static String[] withUpper(String... var0) {
      ArrayList var1 = new ArrayList();

      for (byte var2 = 0; (var2 | 1) + (var2 & 1) < var0.length; var2 += 2) {
         var1.add(var0[var2]);
         var1.add(var0[(var2 | 1) + (var2 & 1)]);
         String var3 = var0[var2];
         if (var3.startsWith("{") && var3.endsWith("}") && var3.length() > 2) {
            String var4 = var3.toUpperCase(Locale.ROOT);
            if (!var4.equals(var3)) {
               var1.add(var4);
               var1.add(var0[(var2 | 1) + (var2 & 1)] == null ? "" : var0[(var2 ^ 1) + ((var2 & 1) << 1)].toUpperCase(Locale.ROOT));
            }
         }
      }

      return (java.lang.String[]) (var1.toArray(new String[0]));
   }
}
