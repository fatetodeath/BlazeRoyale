package lol.blazezroyale.van;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.cosmetic.MinimapRenderer;
import lol.blazezroyale.game.GameMap;
import lol.blazezroyale.game.Zone;
import lol.blazezroyale.mapart.BorderPhase;
import lol.blazezroyale.mapart.BorderShrink;
import lol.blazezroyale.mapart.FontLayout;
import lol.blazezroyale.match.MapTile;
import lol.blazezroyale.match.Match;
import lol.blazezroyale.match.MatchPlayer;
import lol.blazezroyale.menu.ColorBlend;
import lol.blazezroyale.menu.Ride;
import lol.blazezroyale.server.TextFormat;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.bossbar.BossBar.Color;
import net.kyori.adventure.bossbar.BossBar.Overlay;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent.Builder;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.HeightMap;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.util.BlockVector;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VanHud {
   private static final int[] TEAM_PALETTE = new int[]{247, 245, 243, 244, 246};
   private final RoyalePlugin royalePlugin;
   private final Match match;
   private final Map<UUID, BossBar> bossBars = new HashMap<>();
   private final Map<Long, Integer> terrain = new HashMap<>();
   private final Map<UUID, Component> tabMaps = new HashMap<>();
   private final boolean enabled;
   private final boolean minimapEnabled;
   private final boolean teamListEnabled;
   private final boolean statsEnabled;
   private final boolean tabMapEnabled;
   private final double blocksPerCell;
   private final int updateTicks;
   private final int smoothTicks;
   private final int tabTicks;

   public VanHud(@NotNull RoyalePlugin var1, @NotNull Match var2) {
      this.royalePlugin = var1;
      this.match = var2;
      ConfigurationSection var3 = var1.config().getConfigurationSection("hud.corner");
      this.enabled = var3 == null || var3.getBoolean("enabled", true);
      this.minimapEnabled = var3 == null || var3.getBoolean("minimap", true);
      this.teamListEnabled = var3 == null || var3.getBoolean("team-list", true);
      this.statsEnabled = var3 == null || var3.getBoolean("stats", true);
      this.blocksPerCell = var3 == null ? 4.0 : Math.max(1.0, var3.getDouble("blocks-per-cell", 4.0));
      this.updateTicks = var3 == null ? 10 : Math.max(2, var3.getInt("update-ticks", 10));
      this.smoothTicks = var3 == null ? 2 : Math.max(1, var3.getInt("smooth-ticks", 2));
      ConfigurationSection var4 = var1.config().getConfigurationSection("hud.tab-map");
      this.tabMapEnabled = var4 == null || var4.getBoolean("enabled", true);
      this.tabTicks = var4 == null ? 4 : Math.max(1, var4.getInt("update-ticks", 4));
   }

   public void tick(int var1) {
      if (this.enabled) {
         MapTile var2;
         label96: {
            var2 = this.royalePlugin.pack().mapArt(this.match.map().id());
            int var3 = this.match.world().getPlayers().size();
            int var14 = var3 > 60 ? 2 : (var3 > 25 ? 1 : 0);
            int var13 = this.smoothTicks;
            int var4 = (var13 ^ var14) + ((var13 & var14) << 1);
            boolean var5 = var1 % (var2 == null ? this.updateTicks : var4) == 0;
            if (var2 != null) {
               if (this.tabMapEnabled) {
                  var14 = var3 > 60 ? 4 : (var3 > 25 ? 2 : 0);
                  var13 = this.tabTicks;
                  if (var1 % ((var13 ^ var14) + ((var13 & var14) << 1)) == 0) {
                     boolean var10000 = true;
                     break label96;
                  }
               }
            }

            boolean var20 = false;
         }

         List var7 = var2 == null ? List.of() : this.match.chests().airdrops();
         HashSet var8 = new HashSet();

         for (Player var10 : this.match.world().getPlayers()) {
            if (CornerHudApi.supportsCornerHud(var10)) {
               UUID var11 = var10.getUniqueId();
               var8.add(var11);
               this.m232(var10, this.m307(var10, var2, var7));
               Component var12 = this.m255(var10, var2, var7);
               if (!var12.equals(this.tabMaps.put(var11, var12))) {
                  var10.sendPlayerListHeaderAndFooter(Component.empty(), var12);
               }
            }
         }

         this.tabMaps.keySet().retainAll(var8);
         Iterator var15 = this.bossBars.entrySet().iterator();

         while (var15.hasNext()) {
            Entry var16 = (Entry)var15.next();
            if (!var8.contains(var16.getKey())) {
               Player var17 = Bukkit.getPlayer((UUID)var16.getKey());
               if (var17 != null) {
                  var17.hideBossBar((BossBar)var16.getValue());
               }

               var15.remove();
            }
         }
      }
   }

   public boolean replacesSidebar(@NotNull Player var1) {
      if (this.enabled) {
         if (this.minimapEnabled && this.statsEnabled && this.royalePlugin.pack().mapArt(this.match.map().id()) != null && CornerHudApi.supportsCornerHud(var1)
            )
          {
            return true;
         }
      }

      return false;
   }

   public boolean ownsTab(@NotNull Player var1) {
      return this.tabMaps.containsKey(var1.getUniqueId());
   }

   public void clear() {
      this.tabMaps.clear();

      for (Entry var2 : this.bossBars.entrySet()) {
         Player var3 = Bukkit.getPlayer((UUID)var2.getKey());
         if (var3 != null) {
            var3.hideBossBar((BossBar)var2.getValue());
         }
      }

      this.bossBars.clear();
      this.terrain.clear();
   }

   private void m232(@NotNull Player var1, @NotNull Component var2) {
      UUID var3 = var1.getUniqueId();
      BossBar var4 = this.bossBars.get(var3);
      if (var4 == null) {
         var4 = BossBar.bossBar(var2, 0.0F, Color.WHITE, Overlay.PROGRESS);
         this.bossBars.put(var3, var4);
         var1.showBossBar(var4);
      } else {
         var4.name(var2);
      }
   }

   @NotNull
   private Component m307(@NotNull Player var1, @Nullable MapTile var2, @NotNull List<int[]> var3) {
      Builder var4 = Component.text();
      if (this.teamListEnabled) {
         this.m325(var4, var1);
      }

      if (this.minimapEnabled) {
         if (var2 == null) {
            this.m284(var4, var1);
         } else {
            this.m302(var4, var1, var2, var3);
         }
      }

      return var4.build();
   }

   private void m302(@NotNull Builder var1, @NotNull Player var2, @NotNull MapTile var3, @NotNull List<int[]> var4) {
      Location var5 = var2.getLocation();
      double var6 = var5.getX();
      double var8 = var5.getZ();
      BorderShrink var10 = this.match.zone();
      boolean var11 = var10.stage() == BorderPhase.FINAL;
      MinimapRenderer var12 = new MinimapRenderer(var3)
         .miniTiles(var6, var8)
         .miniZone(false, var10.x(), var10.z(), var10.radius(), var10.stage() == BorderPhase.SHRINK, var6, var8)
         .miniZone(true, var11 ? var10.x() : var10.targetX(), var10.z(), var10.radius(), false, var6, var8)
         .miniFrame();

      for (int[] var14 : var4) {
         var12.miniDrop((double)var14[0] + 0.5, (double)var14[1] + 0.5, var6, var8);
      }

      List var18 = this.m58(var2);

      for (int var19 = 0; var19 < var18.size(); var19++) {
         Player var15 = Bukkit.getPlayer(((MatchPlayer)var18.get(var19)).uuid());
         if (var15 != null && ((MatchPlayer)var18.get(var19)).alive() && var15.getWorld().equals(this.match.world())) {
            Location var16 = var15.getLocation();
            var12.miniMate(var16.getX(), var16.getZ(), var16.getYaw(), (var19 ^ 1) + ((var19 & 1) << 1), var6, var8);
         }
      }

      if (this.m86(var2)) {
         var12.miniSelf(var5.getYaw());
      }

      var1.append(var12.build());
      if (this.statsEnabled) {
         this.m254(var1, var2);
      }

      this.m173(var1, var6, var8);
   }

   private void m254(@NotNull Builder var1, @NotNull Player var2) {
      BorderShrink var3 = this.match.zone();
      MatchPlayer var4 = this.match.player(var2.getUniqueId());
      String var5 = var3.stage() == BorderPhase.FINAL ? "Final" : TextFormat.time(var3.secondsLeft());
      String var6 = String.valueOf(this.match.aliveCount());
      String var7 = String.valueOf(var4 == null ? 0 : var4.kills());
      int var8 = var3.stage() == BorderPhase.WAIT ? 240 : 246;
      int var11 = this.m46('\ue004', var5);
      int var10000 = (var11 | 9) + (var11 & 9);
      int var12 = this.m46('\ue005', var6);
      var11 = var10000;
      var11 = (var11 | var12) + (var11 & var12);
      var10000 = (var11 ^ 9) + ((var11 & 9) << 1);
      var12 = this.m46('\ue002', var7);
      var11 = var10000;
      int var9 = (var11 ^ var12) + ((var11 & var12) << 1);
      var12 = var9 / 2;
      byte var19 = 58;
      int var10 = this.m7(var1, 0, var19 + ~var12 + 1);
      var10 = this.m38(var1, var10, '\ue004', var5, var8);
      var10 = this.m38(var1, this.m7(var1, var10, (var10 ^ 9) + ((var10 & 9) << 1)), '\ue005', var6, 240);
      var10 = this.m38(var1, this.m7(var1, var10, (var10 | 9) + (var10 & 9)), '\ue002', var7, 240);
      var1.append(FontLayout.space(-var10));
   }

   private int m38(@NotNull Builder var1, int var2, char var3, @NotNull String var4, int var5) {
      var1.append(FontLayout.label(0, String.valueOf(var3), 240));
      int var9 = FontLayout.labelIconWidth(var3);
      int var6 = (var2 | var9) + (var2 & var9);
      int var7 = this.m7(var1, var6, (var6 ^ 2) + ((var6 & 2) << 1));
      var1.append(FontLayout.label(0, var4, var5));
      var9 = FontLayout.width(var4);
      return (var7 ^ var9) + ((var7 & var9) << 1);
   }

   private int m46(char var1, @NotNull String var2) {
      int var3 = FontLayout.labelIconWidth(var1);
      int var10000 = (var3 | 2) + (var3 & 2);
      int var4 = FontLayout.width(var2);
      var3 = var10000;
      return (var3 ^ var4) + ((var3 & var4) << 1);
   }

   private void m173(@NotNull Builder var1, double var2, double var4) {
      Zone var6 = null;

      for (Zone var8 : this.match.map().pois()) {
         if (!(Math.hypot(var2 - var8.x(), var4 - var8.z()) > (double)var8.radius()) && (var6 == null || var8.radius() < var6.radius())) {
            var6 = var8;
         }
      }

      if (var6 != null) {
         String var12 = FontLayout.fit(var6.name(), 112);
         int var13 = FontLayout.width(var12);
         int var11 = var13 / 2;
         byte var10 = 58;
         int var9 = var10 + ~var11 + 1;
         var1.append(FontLayout.space(var9));
         var1.append(FontLayout.label(this.statsEnabled ? 1 : 0, var12, 240));
         var1.append(FontLayout.space(-((var9 ^ var13) + ((var9 & var13) << 1))));
      }
   }

   @NotNull
   private Component m255(@NotNull Player var1, @NotNull MapTile var2, @NotNull List<int[]> var3) {
      BorderShrink var4 = this.match.zone();
      MinimapRenderer var5 = new MinimapRenderer(var2).tabTiles().tabZone(false, var4.x(), var4.z(), var4.radius(), var4.stage() == BorderPhase.SHRINK);
      if (var4.stage() != BorderPhase.FINAL) {
         var5.tabZone(true, var4.targetX(), var4.targetZ(), var4.targetRadius(), false);
      }

      Ride var6 = this.match.bus();
      boolean var7 = var6 != null && !var6.done();
      Location var8 = var6.startLocation();
      Vector var9 = var8.getDirection();
      var5.tabRoute(var8.getX(), var8.getZ(), var9.getX(), var9.getZ());
      var5.tabFrame();

      for (int[] var16 : var3) {
         var5.tabDrop((double)var16[0] + 0.5, (double)var16[1] + 0.5);
      }

      var8 = var6.position();
      var5.tabDragon(var8.getX(), var8.getZ(), var8.getYaw());
      List var15 = this.m58(var1);

      for (int var17 = 0; var17 < var15.size(); var17++) {
         Player var10 = Bukkit.getPlayer(((MatchPlayer)var15.get(var17)).uuid());
         if (var10 != null && ((MatchPlayer)var15.get(var17)).alive() && var10.getWorld().equals(this.match.world())) {
            Location var11 = var10.getLocation();
            var5.tabMate(var11.getX(), var11.getZ(), var11.getYaw(), (var17 | 1) + (var17 & 1));
         }
      }

      if (this.m86(var1)) {
         Location var18 = var1.getLocation();
         var5.tabSelf(var18.getX(), var18.getZ(), var18.getYaw());
      }

      return var5.build();
   }

   @NotNull
   private List<MatchPlayer> m58(@NotNull Player var1) {
      ArrayList var2 = new ArrayList();
      MatchPlayer var3 = this.match.player(var1.getUniqueId());
      if (var3 != null && var3.team() != null) {
         for (MatchPlayer var5 : var3.team().members()) {
            if (var5 != var3) {
               if (var2.size() < 4) {
                  var2.add(var5);
               }
            }
         }

         return var2;
      } else {
         return var2;
      }
   }

   private boolean m86(@NotNull Player var1) {
      MatchPlayer var2 = this.match.player(var1.getUniqueId());
      return var1.getGameMode() != GameMode.SPECTATOR || var2 != null && var2.alive();
   }

   private void m325(@NotNull Builder var1, @NotNull Player var2) {
      List var3 = this.m58(var2);
      if (!var3.isEmpty()) {
         var1.append(FontLayout.panel(var3.size()));
         var1.append(FontLayout.space(-119));

         for (int var4 = 0; var4 < var3.size(); var4++) {
            this.m293(var1, var2, var4, (MatchPlayer)var3.get(var4));
         }
      }
   }

   private void m293(@NotNull Builder var1, @NotNull Player var2, int var3, @NotNull MatchPlayer var4) {
      Player var5 = Bukkit.getPlayer(var4.uuid());
      boolean var6 = var4.alive() && var5 != null;
      int var7 = 0;
      var7 = this.m7(var1, var7, 5);
      String var8 = FontLayout.fit(var4.name(), 62);
      var1.append(FontLayout.text(var3, var8, TEAM_PALETTE[var3 % TEAM_PALETTE.length]));
      int var13 = FontLayout.width(var8);
      var7 = (var7 | var13) + (var7 & var13);
      int var9 = (int)Math.ceil((var5.getHealth() + var5.getAbsorptionAmount()) / 2.0);
      var7 = this.m7(var1, var7, 70);
      var1.append(FontLayout.teamIcon(var3, var9 <= 3 ? 1 : 0));
      var7 += 9;
      var7 = this.m7(var1, var7, 80);
      String var10 = String.valueOf(var9);
      var1.append(FontLayout.text(var3, var10, var9 <= 3 ? 243 : 240));
      var13 = FontLayout.width(var10);
      var7 = (var7 | var13) + (var7 & var13);
      var7 = this.m7(var1, var7, 96);
      var1.append(FontLayout.teamIcon(var3, 3));
      var7 += 9;
      var7 = this.m7(var1, var7, 106);
      String var11 = String.valueOf(this.m320(var5));
      var1.append(FontLayout.text(var3, var11, 244));
      var13 = FontLayout.width(var11);
      var7 = (var7 | var13) + (var7 & var13);
      var1.append(FontLayout.space(-var7));
   }

   private int m7(@NotNull Builder var1, int var2, int var3) {
      var1.append(FontLayout.space(var3 + ~var2 + 1));
      return var3;
   }

   private int m320(@NotNull Player var1) {
      PlayerInventory var2 = var1.getInventory();
      int var3 = 0;

      for (ItemStack var7 : var2.getContents()) {
         if (var7 != null && var7.getType() == Material.TOTEM_OF_UNDYING) {
            int var9 = var7.getAmount();
            var3 = (var3 ^ var9) + ((var3 & var9) << 1);
         }
      }

      return var3;
   }

   private void m284(@NotNull Builder var1, @NotNull Player var2) {
      var1.append(FontLayout.frame());
      var1.append(FontLayout.space(-113));
      Location var3 = var2.getLocation();
      double var4 = 20.0 * this.blocksPerCell;
      double var6 = var3.getX() - var4 / 2.0;
      double var8 = var3.getZ() - var4 / 2.0;

      for (int var10 = 0; var10 < 20; var10++) {
         int[] var11 = new int[20];

         for (int var12 = 0; var12 < 20; var12++) {
            var11[var12] = this.m225(var6 + ((double)var12 + 0.5) * this.blocksPerCell, var8 + ((double)var10 + 0.5) * this.blocksPerCell);
         }

         this.m154(var1, var10, var11);
      }

      this.m296(var1, var2, var6, var8);
   }

   private void m154(@NotNull Builder var1, int var2, @NotNull int[] var3) {
      var1.append(FontLayout.space(6));
      int var4 = 0;

      while (var4 < var3.length) {
         int var5;
         for (var5 = var4; (var5 ^ 1) + ((var5 & 1) << 1) < var3.length; var5++) {
            if (var3[(var5 ^ 1) + ((var5 & 1) << 1)] != var3[var4]) {
               break;
            }
         }

         int var6 = var5 - var4;
         var1.append(FontLayout.run(var2, (var6 ^ 1) + ((var6 & 1) << 1), var3[var4]));
         var1.append(FontLayout.space(-1));
         var4 = (var5 | 1) + (var5 & 1);
      }

      var1.append(FontLayout.space(-106));
   }

   private int m225(double var1, double var3) {
      GameMap var5 = this.match.map();
      BorderShrink var6 = this.match.zone();
      if (Math.hypot(var1 - var5.centerX(), var3 - var5.centerZ()) > (double)var5.radius()) {
         return FontLayout.palette(1052696);
      } else {
         double var7 = Math.hypot(var1 - var6.x(), var3 - var6.z());
         if (Math.abs(var7 - var6.radius()) <= this.blocksPerCell * 0.6) {
            return FontLayout.palette(var6.stage() == BorderPhase.SHRINK ? 16733695 : 16777215);
         } else if (var6.stage() == BorderPhase.WAIT
            && Math.abs(Math.hypot(var1 - var6.targetX(), var3 - var6.targetZ()) - var6.targetRadius()) <= this.blocksPerCell * 0.5) {
            return FontLayout.palette(14737632);
         } else {
            int var9 = this.m215(var1, var3);
            if (var7 > var6.radius()) {
               var9 = ColorBlend.blend(var9, 6953882, 0.55);
            }

            return FontLayout.palette(var9);
         }
      }
   }

   private int m215(double var1, double var3) {
      int var5 = (int)Math.floor(var1 / this.blocksPerCell);
      int var6 = (int)Math.floor(var3 / this.blocksPerCell);
      long var7 = (long)var5 << 32 ^ (long)var6 & 4294967295L;
      Integer var9 = this.terrain.get(var7);
      if (var9 != null) {
         return var9;
      } else {
         World var10 = this.match.world();
         int var11 = (int)Math.floor(var1);
         int var12 = (int)Math.floor(var3);
         if (!var10.isChunkLoaded(var11 >> 4, var12 >> 4)) {
            return this.match.mapRenderer().coarseTerrain(var1, var3);
         } else {
            int var13;
            try {
               Block var14 = var10.getHighestBlockAt(var11, var12, HeightMap.WORLD_SURFACE);
               var13 = var14.getY() <= var10.getMinHeight() ? 1052696 : var14.getBlockData().getMapColor().asRGB();
               int var10001 = 1052696;
               if (var14.getType() != Material.WATER) {
                  int var15 = Math.max(2, (int)Math.round(this.blocksPerCell));
                  int var16 = var14.getY();
                  int var10000 = this.m25(var10, (var11 ^ var15) + ((var11 & var15) << 1), var12, var16);
                  int var24 = this.m25(var10, var11 - var15, var12, var16);
                  int var23 = var10000;
                  double var17 = (double)(var23 + ~var24 + 1) / (2.0 * (double)var15);
                  var10000 = this.m25(var10, var11, (var12 | var15) + (var12 & var15), var16);
                  var24 = this.m25(var10, var11, var12 - var15, var16);
                  var23 = var10000;
                  double var19 = (double)(var23 + ~var24 + 1) / (2.0 * (double)var15);
                  double var21 = Math.max(0.72, Math.min(1.25, 1.0 + 1.4 * (var17 + var19) * 0.7071));
                  var23 = var13 >> 16;
                  var10000 = Math.min(255, (int)((double)(var23 & 0xFF) * var21)) << 16;
                  var23 = var13 >> 8;
                  var24 = Math.min(255, (int)((double)(var23 + 255 - (var23 | 0xFF)) * var21)) << 8;
                  var23 = var10000;
                  var10000 = var23 | var24;
                  var24 = Math.min(255, (int)((double)(var13 & 0xFF) * var21));
                  var23 = var10000;
                  var13 = (var23 & var24) + (var23 ^ var24);
               }
            } catch (Throwable var25) {
               var13 = 1052696;
            }

            this.terrain.put(var7, var13);
            return var13;
         }
      }
   }

   private int m25(@NotNull World var1, int var2, int var3, int var4) {
      if (!var1.isChunkLoaded(var2 >> 4, var3 >> 4)) {
         return var4;
      } else {
         int var5 = var1.getHighestBlockYAt(var2, var3, HeightMap.WORLD_SURFACE);
         return var5 <= var1.getMinHeight() ? var4 : var5;
      }
   }

   private void m296(@NotNull Builder var1, @NotNull Player var2, double var3, double var5) {
      for (Zone var8 : this.match.map().pois()) {
         this.m34(var1, var8.x(), var8.z(), var3, var5, 11);
      }

      if (this.match.reboots().active()) {
         for (BlockVector var16 : this.match.map().vans()) {
            this.m34(var1, var16.getX() + 0.5, var16.getZ() + 0.5, var3, var5, 10);
         }
      }

      for (int[] var17 : this.match.chests().airdrops()) {
         this.m34(var1, (double)var17[0] + 0.5, (double)var17[1] + 0.5, var3, var5, 9);
      }

      MatchPlayer var15 = this.match.player(var2.getUniqueId());
      if (var15 != null && var15.team() != null) {
         for (MatchPlayer var9 : var15.team().members()) {
            if (var9 != var15 && var9.alive()) {
               Player var10 = Bukkit.getPlayer(var9.uuid());
               if (var10 != null && var10.getWorld().equals(this.match.world())) {
                  Location var11 = var10.getLocation();
                  this.m34(var1, var11.getX(), var11.getZ(), var3, var5, 8);
               }
            }
         }
      }

      if (var2.getGameMode() == GameMode.SPECTATOR) {
         if (var15 == null || !var15.alive()) {
            return;
         }
      }

      float var19 = var2.getLocation().getYaw();
      int var20 = Math.floorMod(Math.round((var19 - 180.0F) / 45.0F), 8);
      var1.append(FontLayout.space(52));
      var1.append(FontLayout.icon(10, var20));
      int var12 = 52;
      var12 = (var12 ^ 8) + ((var12 & 8) << 1);
      var1.append(FontLayout.space(-((var12 ^ 1) + ((var12 & 1) << 1))));
   }

   private void m34(@NotNull Builder var1, double var2, double var4, double var6, double var8, int var10) {
      double var11 = (var2 - var6) / this.blocksPerCell * 5.0;
      double var13 = (var4 - var8) / this.blocksPerCell * 5.0;
      if (!(var11 < 3.0)) {
         int var18 = 100;
         if (!(var11 > (double)(var18 + -4 + 1)) && !(var13 < 3.0)) {
            var18 = (byte)100;
            if (!(var13 > (double)((var18 & -4) - (~var18 & 3)))) {
               int var16 = (int)Math.round(var13 / 5.0);
               int var19 = (int)Math.round(var11);
               var18 = (byte)6;
               var18 = (var18 ^ var19) + ((var18 & var19) << 1);
               int var17 = var18 + -5 + 1;
               var1.append(FontLayout.space(var17));
               var1.append(FontLayout.icon(var16, var10));
               var18 = (var17 ^ 8) + ((var17 & 8) << 1);
               var1.append(FontLayout.space(-((var18 | 1) + (var18 & 1))));
               return;
            }
         }
      }
   }
}
