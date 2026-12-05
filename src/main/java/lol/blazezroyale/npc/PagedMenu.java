package lol.blazezroyale.npc;

import java.util.List;
import java.util.Locale;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.core.ItemFactory;
import lol.blazezroyale.party.MapDefinition;
import lol.blazezroyale.party.MapSource;
import lol.blazezroyale.player.Menu;
import lol.blazezroyale.server.TextFormat;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class PagedMenu extends Menu {
   private static final int[] SIZES = new int[]{250, 500, 750, 1000};
   private static final String[] SIZE_KEYS = new String[]{"small", "medium", "large", "huge"};
   private final List<MapDefinition> sources;
   private MenuStep step = MenuStep.PICK;
   private int page;
   private int radius;
   private MapDefinition selected;
   private String name = "";

   public PagedMenu(@NotNull RoyalePlugin var1, @NotNull List<MapDefinition> var2) {
      super(var1);
      this.sources = var2;
   }

   public static void openFor(@NotNull RoyalePlugin var0, @NotNull Player var1) {
      Bukkit.getScheduler().runTaskAsynchronously(var0, () -> {
         List var2 = var0.mapImporter().sources();
         Bukkit.getScheduler().runTask(var0, () -> new PagedMenu(var0, var2).open(var1));
      });
   }

   @NotNull
   public static String sanitize(@NotNull String var0) {
      String var1 = var0.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_-]+", "-").replaceAll("^-+|-+$", "");
      return var1.length() > 24 ? var1.substring(0, 24) : var1;
   }

   @Override
   public String title(Player var1) {
      return this.plugin.menus().getString("map-import.title-" + this.step.name().toLowerCase(Locale.ROOT), "&8☀ Royale ┇ Import Map");
   }

   @Override
   public void build(Player var1) {
      switch (this.step) {
         case PICK:
            this.m161();
            break;
         case SIZE:
            this.size();
            break;
         case CONFIRM:
            this.m310();
      }
   }

   private void m161() {
      int var10001 = this.sources.size();
      int var7 = CONTENT.length;
      int var6 = var10001;
      var6 = (var6 | var7) + (var6 & var7);
      int var1 = Math.max(1, ((var6 & -2) - (~var6 & 1)) / CONTENT.length);
      this.page = Math.min(this.page, var1 + -2 + 1);
      if (this.sources.isEmpty()) {
         this.set(22, this.icon("map-import.empty", Material.BARRIER, new String[0]), null);
      }

      for (int var2 = 0; var2 < CONTENT.length; var2++) {
         var6 = this.page * CONTENT.length;
         int var3 = (var6 | var2) + (var6 & var2);
         if (var3 >= this.sources.size()) {
            break;
         }

         MapDefinition var4 = this.sources.get(var3);
         boolean var5 = var4.kind() == MapSource.SCHEMATIC;
         this.set(
            CONTENT[var2],
            this.icon("map-import.source-schematic", Material.PAPER, new String[]{"{name}", var4.name(), "{size}", this.m222(var4)}),
            (var2x, var3x) -> {
               this.selected = var4;
               this.radius = var4.detectedRadius();
               this.name = this.m201(sanitize(var4.name()));
               this.step = MenuStep.SIZE;
               this.open(var2x);
            }
         );
      }

      this.set(28, this.icon("map-import.refresh", Material.CLOCK, new String[0]), (var1x, var2x) -> openFor(this.plugin, var1x));
      this.set(34, this.icon("map-import.info", Material.BOOK, new String[0]), null);
      if (this.page > 0) {
         this.set(30, this.icon("previous-page", Material.RED_STAINED_GLASS_PANE, new String[0]), (var1x, var2x) -> {
            int var3x = this.page;
            this.page = (var3x & -2) - (~var3x & 1);
            this.render(var1x);
         });
      }

      this.returnButton(31, null);
      if (this.page < (var1 & -2) - (~var1 & 1)) {
         this.set(32, this.icon("next-page", Material.LIME_STAINED_GLASS_PANE, new String[0]), (var1x, var2x) -> {
            int var3x = this.page;
            this.page = (var3x ^ 1) + ((var3x & 1) << 1);
            this.render(var1x);
         });
      }
   }

   private void size() {
      this.set(
         CONTENT[0],
         this.icon(
            "map-import.size-detected",
            Material.COMPASS,
            new String[]{"{radius}", TextFormat.number((long)this.selected.detectedRadius()), "{blocks}", this.m47(this.selected.detectedRadius())}
         ),
         (var1x, var2x) -> this.m101(var1x, this.selected.detectedRadius())
      );

      for (int var1 = 0; var1 < SIZES.length; var1++) {
         int var2 = SIZES[var1];
         this.set(
            CONTENT[(var1 | 1) + (var1 & 1)],
            this.icon(
               "map-import.size-" + SIZE_KEYS[var1], Material.LIME_DYE, new String[]{"{radius}", TextFormat.number((long)var2), "{blocks}", this.m47(var2)}
            ),
            (var2x, var3) -> this.m101(var2x, var2)
         );
      }

      this.set(CONTENT[5], this.icon("map-import.size-custom", Material.NAME_TAG, new String[0]), (var1x, var2x) -> {
         var1x.closeInventory();
         this.plugin.prompts().ask(var1x, "map-import-ask-radius", var2xx -> {
            int var3 = var2xx == null ? 0 : ItemFactory.parseInt(var2xx, 0);
            if (var3 >= 16) {
               this.radius = var3;
               this.step = MenuStep.CONFIRM;
            }

            this.open(var1x);
         });
      });
      this.set(31, this.icon("return", Material.GLOBE_BANNER_PATTERN, new String[0]), (var1x, var2x) -> {
         this.step = MenuStep.PICK;
         this.open(var1x);
      });
   }

   private void m310() {
      this.set(11, this.icon("map-import.name", Material.NAME_TAG, new String[]{"{map}", this.name}), (var1, var2) -> {
         var1.closeInventory();
         this.plugin.prompts().ask(var1, "map-import-ask-name", var2x -> {
            String var3 = var2x == null ? "" : sanitize(var2x);
            if (!var3.isEmpty()) {
               this.name = var3;
            }

            this.open(var1);
         });
      });
      this.set(
         13,
         this.icon(
            "map-import.summary",
            Material.FILLED_MAP,
            new String[]{
               "{source}", this.selected.name(), "{map}", this.name, "{radius}", TextFormat.number((long)this.radius), "{blocks}", this.m47(this.radius)
            }
         ),
         null
      );
      this.set(31, this.icon("return", Material.GLOBE_BANNER_PATTERN, new String[0]), (var1, var2) -> {
         this.step = MenuStep.SIZE;
         this.open(var1);
      });
      this.set(15, this.icon("map-import.start", Material.LIME_STAINED_GLASS_PANE, new String[]{"{map}", this.name}), (var1, var2) -> {
         var1.closeInventory();
         this.plugin.mapImporter().importMap(this.selected, this.name, this.radius, var1);
      });
   }

   private void m101(@NotNull Player var1, int var2) {
      this.radius = var2;
      this.step = MenuStep.CONFIRM;
      this.open(var1);
   }

   @NotNull
   private String m222(@NotNull MapDefinition var1) {
      if (var1.kind() == MapSource.SCHEMATIC) {
         return var1.width() > 0
            ? var1.width() + " x " + var1.length() + " x " + var1.height()
            : this.plugin.menus().getString("map-import.unknown-size", "Unknown size");
      } else {
         return var1.width() > 0 ? var1.width() + " x " + var1.length() + " blocks" : this.plugin.menus().getString("map-import.unknown-size", "Unknown size");
      }
   }

   @NotNull
   private String m47(int var1) {
      return TextFormat.number((long)var1 * 2L) + " x " + TextFormat.number((long)var1 * 2L);
   }

   @NotNull
   private String m201(@NotNull String var1) {
      String var2 = var1.isEmpty() ? "map" : var1;
      String var3 = var2;
      int var4 = 2;

      while (this.plugin.maps().get(var3) != null) {
         var3 = var2 + "-" + var4++;
      }

      return var3;
   }
}
