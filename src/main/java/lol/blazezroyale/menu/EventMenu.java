package lol.blazezroyale.menu;

import java.util.ArrayList;
import java.util.List;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.core.ItemFactory;
import lol.blazezroyale.game.GameMap;
import lol.blazezroyale.match.MatchManager;
import lol.blazezroyale.party.GameMode;
import lol.blazezroyale.player.Menu;
import lol.blazezroyale.server.TextFormat;
import lol.blazezroyale.world.EventDefinition;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public final class EventMenu extends Menu {
   private static final int[] EVENT_SLOTS = new int[]{10, 11, 12, 13, 14, 15, 16, 28, 29, 30, 32, 33, 34};
   private static final int[] MODE_SLOTS = new int[]{19, 20, 21, 22, 23};
   private int eventIndex;
   private int modeIndex;
   private int mapIndex;
   private int countdownIndex;
   private boolean emptyStart;

   public EventMenu(RoyalePlugin var1) {
      super(var1);
      this.emptyStart = var1.game().defaultEmptyStart();
      List var2 = var1.modes().all();
      String var3 = var1.config().getString("settings.default-mode", "duos");

      for (int var4 = 0; var4 < var2.size(); var4++) {
         if (((GameMode)var2.get(var4)).id().equalsIgnoreCase(var3)) {
            this.modeIndex = var4;
         }
      }

      List var7 = var1.menus().getIntegerList("host.countdown-options");
      int var5 = var1.config().getInt("settings.default-countdown", 15);

      for (int var6 = 0; var6 < var7.size(); var6++) {
         if ((Integer)var7.get(var6) == var5) {
            this.countdownIndex = var6;
         }
      }
   }

   @Override
   public int rows() {
      return 5;
   }

   @Override
   public String title(Player var1) {
      return this.plugin.menus().getString("host.title", "&8☀ Royale ┇ Host");
   }

   private EventDefinition m48() {
      List var1 = this.plugin.events().all();
      return this.eventIndex >= 0 && this.eventIndex < var1.size() ? (EventDefinition)var1.get(this.eventIndex) : null;
   }

   private List<GameMap> maps() {
      EventDefinition var1 = this.m48();
      return var1 == null ? this.plugin.maps().all() : this.plugin.maps().supporting(var1.id());
   }

   @Override
   public void build(Player var1) {
      List var2 = this.plugin.events().all();

      for (int var3 = 0; var3 < var2.size() && var3 < EVENT_SLOTS.length; var3++) {
         int slot = var3;
         EventDefinition var4 = (EventDefinition)var2.get(var3);
         this.set(
            EVENT_SLOTS[var3],
            this.icon(
               var3 == this.eventIndex ? "host.event-selected" : "host.event",
               var4.icon(),
               true,
               new String[]{"{name}", var4.name(), "{accent}", var4.accent()}
            ),
            (var2x, var3x) -> {
               this.eventIndex = slot;
               this.mapIndex = 0;
               this.render(var2x);
            }
         );
      }

      this.set(31, this.icon(this.eventIndex < 0 ? "host.vote-selected" : "host.vote", Material.PAPER, new String[0]), (var1x, var2x) -> {
         this.eventIndex = -1;
         this.mapIndex = 0;
         this.render(var1x);
      });
      List var11 = this.plugin.modes().all();
      List var12 = this.plugin.menus().getStringList("host.mode-icons");

      for (int var5 = 0; var5 < var11.size() && var5 < MODE_SLOTS.length; var5++) {
         GameMode var6 = (GameMode)var11.get(var5);
         Material var7 = var5 < var12.size() ? ItemFactory.material((String)var12.get(var5), Material.PLAYER_HEAD) : Material.PLAYER_HEAD;
         int var8 = var5;
         this.set(
            MODE_SLOTS[var5],
            this.icon(
               var5 == this.modeIndex ? "host.mode-selected" : "host.mode",
               var7,
               true,
               new String[]{
                  "{name}",
                  var6.name(),
                  "{size}",
                  var6.random() ? this.plugin.menus().getString("host.random-size", "a random size") : String.valueOf(var6.teamSize())
               }
            ),
            (var2x, var3x) -> {
               this.modeIndex = var8;
               this.render(var2x);
            }
         );
      }

      ArrayList var13 = new ArrayList<>(this.maps());
      String var10000;
      if (this.mapIndex != 0 && !var13.isEmpty()) {
         int var10 = this.mapIndex;
         int var10001 = (var10 & -2) - (~var10 & 1);
         var10 = var13.size();
         var10000 = TextFormat.capitalize(((GameMap)var13.get(Math.min(var10001, (var10 & -2) - (~var10 & 1)))).id());
      } else {
         var10000 = this.plugin.menus().getString("host.random-map", "Random");
      }

      String var14 = var10000;
      this.set(24, this.icon("host.map", Material.FILLED_MAP, new String[]{"{map}", var14}), (var2x, var3x) -> {
         int var10001x;
         if (var13.isEmpty()) {
            var10001x = 0;
         } else {
            int var4x = this.mapIndex;
            var10001x = (var4x | 1) + (var4x & 1);
            var4x = var13.size();
            var10001x %= (var4x | 1) + (var4x & 1);
         }

         this.mapIndex = var10001x;
         this.render(var2x);
      });
      List var15 = this.plugin.menus().getIntegerList("host.countdown-options");
      int var19;
      if (var15.isEmpty()) {
         var19 = 15;
      } else {
         int var20 = this.countdownIndex;
         int var18 = var15.size();
         var19 = (Integer)var15.get(Math.min(var20, (var18 & -2) - (~var18 & 1)));
      }

      int var16 = var19;
      this.set(25, this.icon("host.countdown", Material.CLOCK, new String[]{"{minutes}", String.valueOf(var16)}), (var2x, var3x) -> {
         if (!var15.isEmpty()) {
            int var4x = this.countdownIndex;
            this.countdownIndex = ((var4x ^ 1) + ((var4x & 1) << 1)) % var15.size();
            this.render(var2x);
         }
      });
      EventDefinition var9 = this.m48();
      if (var9 == null || var9.royale()) {
         this.set(
            39,
            this.icon(
               this.emptyStart ? "host.start-items-empty" : "host.start-items-kit",
               this.emptyStart ? Material.BARRIER : Material.NETHERITE_SWORD,
               new String[0]
            ),
            (var1x, var2x) -> {
               this.emptyStart = !this.emptyStart;
               this.render(var1x);
            }
         );
      }

      this.returnButton(40, null);
      this.set(41, this.icon("host.start", Material.LIME_STAINED_GLASS_PANE, new String[0]), (var4x, var5x) -> {
         var4x.closeInventory();
         if (!var11.isEmpty()) {
            GameMap var10000x;
            if (this.mapIndex != 0 && !var13.isEmpty()) {
               int var7x = this.mapIndex;
               int var10001x = var7x + -2 + 1;
               var7x = var13.size();
               var10000x = (GameMap)var13.get(Math.min(var10001x, var7x + -2 + 1));
            } else {
               var10000x = null;
            }

            GameMap var6x = var10000x;
            MatchManager var10x = this.plugin.game();
            EventDefinition var10002 = this.m48();
            int var10004 = this.modeIndex;
            int var9x = var11.size();
            var10x.host(var4x, var10002, (GameMode)var11.get(Math.min(var10004, (var9x & -2) - (~var9x & 1))), var16 * 60, var6x, this.emptyStart);
         }
      });
   }
}
