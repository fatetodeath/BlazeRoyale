package lol.blazezroyale.player;

import java.util.ArrayList;
import java.util.Locale;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.core.ItemFactory;
import lol.blazezroyale.npc.Rank;
import lol.blazezroyale.server.TextFormat;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class SlotMenu extends Menu {
   private static final int[] SLOTS = new int[]{10, 11, 12, 13, 14, 15, 16, 22};
   private final PlayerAccount data;

   public SlotMenu(RoyalePlugin var1, PlayerAccount var2) {
      super(var1);
      this.data = var2;
   }

   public static void openFor(@NotNull RoyalePlugin var0, @NotNull Player var1, @Nullable String var2) {
      if (var2 != null && !var2.equalsIgnoreCase(var1.getName())) {
         Player var3 = Bukkit.getPlayerExact(var2);
         if (var3 != null) {
            new SlotMenu(var0, var0.data().get(var3)).open(var1);
         } else {
            var0.data().findByName(var2).thenAccept(var3x -> {
               if (var3x == null) {
                  var0.messages().send(var1, "unknown-player");
               } else {
                  var0.data().lookup(var3x, var2).thenAccept(var2xx -> {
                     if (var1.isOnline()) {
                        new SlotMenu(var0, var2xx).open(var1);
                     }
                  });
               }
            });
         }
      } else {
         new SlotMenu(var0, var0.data().get(var1)).open(var1);
      }
   }

   @Override
   public String title(Player var1) {
      return this.plugin
         .menus()
         .getString("stats.title", "&8☀ Royale ┇ Stats [{player}]")
         .replace("{player}", this.data.name() == null ? "?" : this.data.name());
   }

   @Override
   public void build(Player var1) {
      ConfigurationSection var2 = this.plugin.menus().getConfigurationSection("stats.entries");
      if (var2 == null) {
         this.returnButton(27, null);
      } else {
         Rank var3 = this.plugin.ranks().rank(this.data.rating());
         int var4 = 0;

         for (String var6 : var2.getKeys(false)) {
            if (var4 >= SLOTS.length) {
               break;
            }

            ConfigurationSection var7 = var2.getConfigurationSection(var6);
            if (var7 != null) {
               String var9 = var6.toLowerCase(Locale.ROOT);

               String var8 = switch (var9) {
                  case "wins" -> TextFormat.number((long)this.data.wins());
                  case "kills" -> TextFormat.number((long)this.data.kills());
                  case "deaths" -> TextFormat.number((long)this.data.deaths());
                  case "games" -> TextFormat.number((long)this.data.games());
                  case "kdr" -> String.format(Locale.ROOT, "%.2f", this.data.kdr());
                  case "rating" -> TextFormat.number((long)this.data.rating()) + " (" + var3.name() + ")";
                  case "coins" -> TextFormat.number((long)this.data.coins());
                  case "reboots" -> TextFormat.number((long)this.data.reboots());
                  default -> "0";
               };
               var9 = var7.getString("accent", "00C1FF");
               Material var15 = ItemFactory.material(var7.getString("material"), Material.PAPER);
               ArrayList var11 = new ArrayList();

               for (String var13 : this.plugin.menus().getStringList("stats.lore")) {
                  var11.add(TextFormat.replace(var13, "{accent}", var9, "{text}", var7.getString("text", var6), "{value}", var8));
               }

               String var16 = TextFormat.replace(
                  this.plugin.menus().getString("stats.name", "&#{accent}{name}"),
                  "{accent}",
                  var9,
                  "{name}",
                  var7.getString("name", TextFormat.capitalize(var6))
               );
               this.set(SLOTS[var4++], ItemFactory.icon(var15, var16, var11), null);
            }
         }

         this.returnButton(27, null);
      }
   }
}
