package lol.blazezroyale.world;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.command.MapArtSprite;
import lol.blazezroyale.mapart.CardUuid;
import lol.blazezroyale.match.Match;
import lol.blazezroyale.match.MatchPlayer;
import lol.blazezroyale.van.GlowTeams;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class TabTicker {
   private static final int[] TEAM_COLORS = new int[]{49663, 5635925, 16733525, 16755200, 16733695};
   private final RoyalePlugin royalePlugin;
   private final Match match;
   private final Map<UUID, Map<UUID, MapArtSprite>> shown = new HashMap<>();
   private final boolean enabled;

   public TabTicker(@NotNull RoyalePlugin var1, @NotNull Match var2) {
      this.royalePlugin = var1;
      this.match = var2;
      this.enabled = var1.config().getBoolean("hud.locator-bar", true) && GlowTeams.isSupported(var1.getLogger());
   }

   public void tick(int var1) {
      if (this.enabled && var1 % 10 == 0) {
         HashSet var2 = new HashSet();

         for (Player var4 : this.match.world().getPlayers()) {
            var2.add(var4.getUniqueId());
            this.m288(var4, this.m166(var4));
         }

         Iterator var8 = this.shown.entrySet().iterator();

         while (var8.hasNext()) {
            Entry var9 = (Entry)var8.next();
            if (!var2.contains(var9.getKey())) {
               Player var5 = Bukkit.getPlayer((UUID)var9.getKey());
               if (var5 != null) {
                  for (UUID var7 : (java.util.Collection<UUID>) (((Map)var9.getValue()).keySet())) {
                     GlowTeams.untrack(var5, var7);
                  }
               }

               var8.remove();
            }
         }
      }
   }

   public void clear() {
      for (Entry var2 : this.shown.entrySet()) {
         Player var3 = Bukkit.getPlayer((UUID)var2.getKey());
         if (var3 != null) {
            for (UUID var5 : (java.util.Collection<UUID>) (((Map)var2.getValue()).keySet())) {
               GlowTeams.untrack(var3, var5);
            }
         }
      }

      this.shown.clear();
   }

   @NotNull
   private Map<UUID, MapArtSprite> m166(@NotNull Player var1) {
      HashMap var2 = new HashMap();
      MatchPlayer var3 = this.match.player(var1.getUniqueId());
      if (var3 != null && var3.team() != null) {
         int var4 = 0;

         for (MatchPlayer var6 : var3.team().members()) {
            if (var6 != var3) {
               int var7 = TEAM_COLORS[var4++ % TEAM_COLORS.length];
               if (var6.alive()) {
                  Player var8 = Bukkit.getPlayer(var6.uuid());
                  if (var8 != null && var8.getWorld().equals(this.match.world())) {
                     var2.put(var6.uuid(), MapArtSprite.at(var8.getLocation(), var7, false));
                  }
               } else {
                  Location var9 = this.match.reboots().droppedAt(var6.uuid());
                  if (var9 != null) {
                     var2.put(CardUuid.cardId(var6.uuid()), MapArtSprite.at(var9, var7, true));
                  }
               }
            }
         }

         return var2;
      } else {
         return var2;
      }
   }

   private void m288(@NotNull Player var1, @NotNull Map<UUID, MapArtSprite> var2) {
      Map var3 = this.shown.computeIfAbsent(var1.getUniqueId(), var0 -> new HashMap<>());

      for (Entry var5 : var2.entrySet()) {
         MapArtSprite var6 = (MapArtSprite)var3.get(var5.getKey());
         MapArtSprite var7 = (MapArtSprite)var5.getValue();
         if (!var7.equals(var6)) {
            GlowTeams.track(var1, (UUID)var5.getKey(), var7.color(), var7.bowtie(), var7.x(), var7.y(), var7.z(), var6 == null);
            var3.put((UUID)var5.getKey(), var7);
         }
      }

      Iterator var8 = var3.keySet().iterator();

      while (var8.hasNext()) {
         UUID var9 = (UUID)var8.next();
         if (!var2.containsKey(var9)) {
            GlowTeams.untrack(var1, var9);
            var8.remove();
         }
      }
   }
}
