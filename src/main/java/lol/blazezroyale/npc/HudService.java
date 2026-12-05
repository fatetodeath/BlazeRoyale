package lol.blazezroyale.npc;

import io.papermc.paper.scoreboard.numbers.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.command.Branding;
import lol.blazezroyale.mapart.BorderPhase;
import lol.blazezroyale.mapart.BorderShrink;
import lol.blazezroyale.match.Match;
import lol.blazezroyale.match.MatchManager;
import lol.blazezroyale.match.MatchPlayer;
import lol.blazezroyale.match.TextCodec;
import lol.blazezroyale.minigame.PixelMix;
import lol.blazezroyale.player.PlayerAccount;
import lol.blazezroyale.player.Team;
import lol.blazezroyale.server.TextFormat;
import lol.blazezroyale.world.PlaceholderApply;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.bossbar.BossBar.Color;
import net.kyori.adventure.bossbar.BossBar.Overlay;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Score;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team.Option;
import org.bukkit.scoreboard.Team.OptionStatus;

public final class HudService {
   private static final String[] TEAM_COLORS = new String[]{
      "#FF5555",
      "#55FF55",
      "#5555FF",
      "#FFFF55",
      "#FF55FF",
      "#55FFFF",
      "#FFAA00",
      "#AA55FF",
      "#FF8C42",
      "#7CFC00",
      "#00BFFF",
      "#FF69B4",
      "#40E0D0",
      "#FFD700",
      "#ADFF2F",
      "#FF4500"
   };
   private final RoyalePlugin plugin;
   private final Map<UUID, ScoreboardService> boards = new HashMap<>();
   private final Map<UUID, BossBar> bars = new HashMap<>();
   private final Map<UUID, String> listNames = new HashMap<>();
   private Map<String, TabEntry> tags = new LinkedHashMap<>();
   private int tagsTick = Integer.MIN_VALUE;
   private BukkitTask task;
   private static final int[][] PING_STOPS = new int[][]{{0, 3407769}, {100, 13434709}, {160, 16777045}, {220, 16755285}, {300, 16733525}};

   public HudService(RoyalePlugin var1) {
      this.plugin = var1;
   }

   public void start() {
      this.task = Bukkit.getScheduler().runTaskTimer(this.plugin, this::m248, 20L, 20L);
   }

   public void stop() {
      if (this.task != null) {
         this.task.cancel();
      }

      for (Player var2 : Bukkit.getOnlinePlayers()) {
         this.remove(var2);
         var2.playerListName(null);
      }
   }

   private void m248() {
      this.tagsTick = Integer.MIN_VALUE;

      for (Player var2 : Bukkit.getOnlinePlayers()) {
         this.refresh(var2);
      }
   }

   public void remove(Player var1) {
      ScoreboardService var2 = this.boards.remove(var1.getUniqueId());
      if (var2 != null && var1.getScoreboard() == var2.scoreboard) {
         var1.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
      }

      BossBar var3 = this.bars.remove(var1.getUniqueId());
      if (var3 != null) {
         var1.hideBossBar(var3);
      }

      this.listNames.remove(var1.getUniqueId());
      this.tagsTick = Integer.MIN_VALUE;
   }

   public void refresh(Player var1) {
      if (var1.isOnline()) {
         if (!this.plugin.game().involved(var1)) {
            if (this.boards.containsKey(var1.getUniqueId()) || this.bars.containsKey(var1.getUniqueId())) {
               this.remove(var1);
               var1.playerListName(null);
            }
         } else {
            Match var2;
            boolean var10000;
            label53: {
               var2 = this.plugin.game().match();
               if (var2 != null) {
                  if (var1.getWorld().equals(var2.world())) {
                     var10000 = true;
                     break label53;
                  }
               }

               var10000 = false;
            }

            boolean var3 = var10000;
            ScoreboardService var4 = this.m268(var1);
            boolean var5 = var2.cornerHud().replacesSidebar(var1) || this.scoreboardHidden(var1);
            var4.scoreboard.clearSlot(DisplaySlot.SIDEBAR);
            if (this.plugin.config().getBoolean("hud.scoreboard.enabled", true)) {
            }

            Map var6 = this.m165();
            this.m186(var4, var1, var2, var6);
            this.m234(var4, var1, var2, var3, var6);
            this.m253(var1, var2, var3);
            this.tab(var1, var2, var3);
         }
      }
   }

   public boolean scoreboardHidden(Player var1) {
      return this.plugin.config().getBoolean("hud.scoreboard.player-toggle", true) && "off".equals(this.plugin.data().get(var1).selected("scoreboard"));
   }

   public boolean toggleScoreboard(Player var1) {
      boolean var2 = !this.scoreboardHidden(var1);
      this.plugin.data().get(var1).select("scoreboard", var2 ? "off" : null);
      this.refresh(var1);
      return false;
   }

   private ScoreboardService m268(Player var1) {
      ScoreboardService var2 = this.boards.get(var1.getUniqueId());
      if (var2 == null) {
         Scoreboard var3 = Bukkit.getScoreboardManager().getNewScoreboard();
         Objective var4 = var3.registerNewObjective("royale", Criteria.DUMMY, Component.empty());
         var4.setDisplaySlot(DisplaySlot.SIDEBAR);
         Objective var5 = var3.registerNewObjective("royale_list", Criteria.DUMMY, Component.empty());
         var5.setDisplaySlot(DisplaySlot.PLAYER_LIST);

         try {
            var4.numberFormat(NumberFormat.blank());
            var5.numberFormat(NumberFormat.blank());
         } catch (Throwable var7) {
         }

         var2 = new ScoreboardService(var3, var4, var5);
         this.boards.put(var1.getUniqueId(), var2);
      }

      if (var1.getScoreboard() != var2.scoreboard) {
         var1.setScoreboard(var2.scoreboard);
      }

      return var2;
   }

   private String text(String var1, String var2) {
      String var3 = this.plugin.titles().getString(var1);
      return var3 == null ? var2 : var3;
   }

   private List<String> m75(String var1) {
      return this.plugin.titles().getStringList(var1);
   }

   public static int totems(Player var0) {
      int var1 = 0;

      for (ItemStack var5 : var0.getInventory().getContents()) {
         if (var5 != null && var5.getType() == Material.TOTEM_OF_UNDYING) {
            int var7 = var5.getAmount();
            var1 = (var1 ^ var7) + ((var1 & var7) << 1);
         }
      }

      return var1;
   }

   private String rating(int var1) {
      String var2 = var1 > 0
         ? this.text("hud.rating-positive", "<green>+{rating}")
         : (var1 < 0 ? this.text("hud.rating-negative", "<red>{rating}") : this.text("hud.rating-zero", "<gray>{rating}"));
      return TextFormat.replace(var2, "{rating}", String.valueOf(var1));
   }

   public String zoneText(BorderShrink var1) {
      return switch (var1.stage()) {
         case WAIT -> TextFormat.replace(this.plugin.config().getString("hud.zone-wait", "Closes {time}"), "{time}", TextFormat.time(var1.secondsLeft()));
         case SHRINK -> TextFormat.replace(this.plugin.config().getString("hud.zone-shrink", "Closing {time}"), "{time}", TextFormat.time(var1.secondsLeft()));
         case FINAL -> this.plugin.config().getString("hud.zone-final", "Final");
      };
   }

   public boolean ranked(Player var1) {
      for (String var3 : this.plugin.config().getStringList("badges.ranks")) {
         int var4 = var3.lastIndexOf(58);
         if (var4 > 0) {
            if (var1.hasPermission(var3.substring(0, var4).trim())) {
               return true;
            }
         }
      }

      return false;
   }

   public String badge(Player var1) {
      for (String var3 : this.plugin.config().getStringList("badges.ranks")) {
         int var4 = var3.lastIndexOf(58);
         if (var4 > 0 && var1.hasPermission(var3.substring(0, var4).trim())) {
            return var3.substring((var4 ^ 1) + ((var4 & 1) << 1)).trim();
         }
      }

      return !var1.hasPermission("royale.purge.bypass") && !this.plugin.game().guaranteed(var1.getUniqueId())
         ? this.plugin.config().getString("badges.default", "green")
         : this.plugin.config().getString("badges.verified", "blue");
   }

   private int m167(Player var1, String var2) {
      List var3 = this.plugin.config().getStringList("badges.ranks");

      for (int var4 = 0; var4 < var3.size(); var4++) {
         String var5 = (String)var3.get(var4);
         if (var5.endsWith(":" + var2) && var1.hasPermission(var5.substring(0, var5.lastIndexOf(58)).trim())) {
            return var4;
         }
      }

      return var2.equals(this.plugin.config().getString("badges.verified", "blue")) ? 50 : 60;
   }

   public void restoreListing(Player var1, Player var2) {
      ScoreboardService var3 = this.boards.get(var1.getUniqueId());
      if (var3 != null) {
         if (var3.hidden.contains(var2.getUniqueId())) {
            if (var1.canSee(var2)) {
               var1.unlistPlayer(var2);
            }
         }
      }
   }

   private Map<String, TabEntry> m165() {
      int var1 = Bukkit.getCurrentTick();
      if (this.tagsTick != Integer.MIN_VALUE) {
         int var24 = this.tagsTick;
         if (var1 - var24 < 10) {
            return this.tags;
         }
      }

      this.tagsTick = var1;
      Match var2 = this.plugin.game().match();
      LinkedHashMap var3 = new LinkedHashMap();
      String var4 = this.text("hud.nametag.prefix", "<badge:{badge}> ");
      String var5 = this.text("hud.nametag.suffix-lobby", " <tier:{tier}>");
      String var6 = this.text("hud.nametag.suffix-match", " <tier:{tier}>");
      String var7 = this.text("hud.tab.entry", "<badge:{badge}> <white>{name}");

      for (Player var9 : Bukkit.getOnlinePlayers()) {
         if (this.plugin.game().involved(var9)) {
            PlayerAccount var10 = this.plugin.data().get(var9);
            String var11 = this.badge(var9);
            Rank var12 = this.plugin.ranks().rank(var10.rating());
            MatchPlayer var13 = var2 != null && var9.getWorld().equals(var2.world()) ? var2.player(var9.getUniqueId()) : null;
            Team var14 = var13 == null ? null : var13.team();
            int var15 = var14 == null ? 0 : var14.id();
            String var16 = TEAM_COLORS[Math.floorMod(var15 + -2 + 1, TEAM_COLORS.length)];
            String[] var17 = new String[]{
               "{tier}",
               var12.tier(),
               "{badge}",
               var11,
               "{name}",
               var9.getName(),
               "{team}",
               String.valueOf(var15),
               "{team_color}",
               var16,
               "{rating}",
               this.rating(var10.rating()),
               "{level}",
               String.valueOf(this.plugin.levels().level(var10.xp()))
            };
            boolean var18 = Branding.badgeExists(var11);
            String var19 = TextFormat.replace(var4, var17);
            String var20 = TextFormat.replace(var14 == null ? var5 : var6, var17);
            String var21 = TextFormat.replace(var7, var17);
            String var22 = String.format(Locale.ROOT, "r%02d%s", this.m167(var9, var11), var9.getName().toLowerCase(Locale.ROOT));
            var3.put(
               var9.getName(),
               new TabEntry(
                  var9.getUniqueId(),
                  var9.getName(),
                  var22,
                  TextFormat.mini(var19),
                  TextFormat.mini(var20),
                  TextFormat.mini(var21),
                  var22 + "|" + var19 + "|" + var20,
                  var15
               )
            );
         }
      }

      this.tags = var3;

      for (TabEntry var26 : (java.util.Collection<TabEntry>) (var3.values())) {
         Player var27 = Bukkit.getPlayer(var26.uuid());
         String var28 = TextCodec.legacy(var26.listName());
         if (var27 != null && !var28.equals(this.listNames.get(var26.uuid()))) {
            this.listNames.put(var26.uuid(), var28);
            var27.playerListName(var26.listName());
         }
      }

      return var3;
   }

   public static String withoutBadge(String var0) {
      return var0.replace("<badge:{badge}> ", "").replace("<badge:{badge}>", "");
   }

   private void m186(ScoreboardService var1, Player var2, Match var3, Map<String, TabEntry> var4) {
      MatchPlayer var5 = var3 == null ? null : var3.player(var2.getUniqueId());
      int var6 = var5 != null && var5.team() != null ? var5.team().id() : 0;
      boolean var7 = !this.plugin.config().getBoolean("teams.show-enemy-nametags", true);

      for (TabEntry var9 : var4.values()) {
         org.bukkit.scoreboard.Team var10 = var1.teams.get(var9.name());
         if (var10 == null || !var10.getName().equals(var9.teamName())) {
            if (var10 != null) {
               var10.unregister();
            }

            var10 = var1.scoreboard.getTeam(var9.teamName());
            if (var10 == null) {
               var10 = var1.scoreboard.registerNewTeam(var9.teamName());
            }

            var10.color(NamedTextColor.WHITE);
            var10.addEntry(var9.name());
            var1.teams.put(var9.name(), var10);
            var1.applied.remove(var9.name());
         }

         if (var9.matchTeam() != 0 && var9.matchTeam() != var6) {
            boolean var17 = true;
         } else {
            boolean var10000 = false;
         }

         String var12 = var9.signature() + "|" + true;
         if (!var12.equals(var1.applied.get(var9.name()))) {
            var10.prefix(Branding.forViewer(var2, var9.prefix()));
            var10.suffix(Branding.forViewer(var2, var9.suffix()));
            var10.setOption(Option.NAME_TAG_VISIBILITY, OptionStatus.NEVER);
            var1.applied.put(var9.name(), var12);
         }
      }

      for (String var15 : new ArrayList<>(var1.teams.keySet())) {
         if (!var4.containsKey(var15)) {
            org.bukkit.scoreboard.Team var16 = var1.teams.remove(var15);
            var1.applied.remove(var15);
            if (var16 != null) {
               try {
                  var16.unregister();
               } catch (IllegalStateException var13) {
               }
            }
         }
      }
   }

   private void m234(ScoreboardService var1, Player var2, Match var3, boolean var4, Map<String, TabEntry> var5) {
      boolean var6 = var3.cornerHud().ownsTab(var2);
      MatchPlayer var7 = var3.player(var2.getUniqueId());
      if (var7 != null && var7.team() != null) {
         var7.team().id();
      } else {
         boolean var10000 = false;
      }

      boolean var9 = this.plugin.config().getBoolean("hud.tab.team-only-in-match", true);
      boolean var10 = this.plugin.config().getBoolean("hud.tab.show-landed", true);
      String var11 = this.text("hud.tab.score-lobby", "{ping}");
      String var12 = this.text("hud.tab.score-match", "<white>{totems}  {ping}");
      HashSet var13 = new HashSet();

      for (TabEntry var15 : var5.values()) {
         Player var16 = Bukkit.getPlayer(var15.uuid());
         if (var16 != null) {
            if (var3.launched() && var3.isAlive(var16) && !var3.riding(var16)) {
               boolean var27 = true;
            } else {
               boolean var26 = false;
            }

            boolean var18 = false;
            if (var1.hidden.remove(var15.uuid())) {
               if (var2.canSee(var16)) {
                  var2.listPlayer(var16);
               }
            }

            var13.add(var15.name());
            String var19 = var15.matchTeam() != 0 ? var12 : var11;
            String var20 = TextFormat.replace(var19, "{ping}", this.ping(var16.getPing()), "{totems}", String.valueOf(totems(var16)));
            if (!var20.equals(var1.scores.get(var15.name()))) {
               var1.scores.put(var15.name(), var20);
               Score var21 = var1.list.getScore(var15.name());
               var21.setScore(0);

               try {
                  var21.numberFormat(NumberFormat.fixed(TextFormat.mini(var20)));
               } catch (Throwable var23) {
               }
            }
         }
      }

      for (String var25 : new ArrayList<>(var1.scores.keySet())) {
         if (!var13.contains(var25)) {
            var1.scores.remove(var25);
            var1.scoreboard.resetScores(var25);
         }
      }

      var1.hidden.removeIf(var0 -> Bukkit.getPlayer(var0) == null);
   }

   private String ping(int var1) {
      int var8 = PING_STOPS.length;
      int var2 = PING_STOPS[var8 + -2 + 1][1];

      for (int var3 = 1; var3 < PING_STOPS.length; var3++) {
         if (var1 <= PING_STOPS[var3][0]) {
            int[] var4 = PING_STOPS[(var3 & -2) - (~var3 & 1)];
            int[] var5 = PING_STOPS[var3];
            int var9 = var4[0];
            double var10002 = (double)(var1 - var9);
            int var10003 = var5[0];
            var9 = var4[0];
            var8 = var10003;
            double var6 = Math.max(0.0, Math.min(1.0, var10002 / (double)(var8 + ~var9 + 1)));
            var2 = PixelMix.mix(var4[1], var5[1], var6);
            break;
         }
      }

      return String.format(Locale.ROOT, "<#%06X>%dms", var2, var1);
   }

   private void m253(Player var1, Match var2, boolean var3) {
      if (!this.plugin.config().getBoolean("hud.bossbar.enabled", false)) {
         BossBar var11 = this.bars.remove(var1.getUniqueId());
         if (var11 != null) {
            var1.hideBossBar(var11);
         }
      } else {
         MatchManager var4 = this.plugin.game();
         float var6 = 1.0F;
         String var5;
         if (!var2.launched()) {
            var5 = this.plugin.config().getString("hud.bossbar.preparing", "");
         } else {
            label73: {
               if (var2.riding(var1)) {
                  if (var2.bus() != null) {
                     var5 = this.plugin.config().getString("hud.bossbar.bus", "");
                     var6 = var2.bus().progress();
                     break label73;
                  }
               }

               BorderShrink var7 = var2.zone();

               String var8 = switch (var7.stage()) {
                  case WAIT -> "hud.bossbar.zone-wait";
                  case SHRINK -> "hud.bossbar.zone-shrink";
                  case FINAL -> "hud.bossbar.zone-final";
               };
               var5 = TextFormat.replace(
                  this.plugin.config().getString(var8, ""),
                  "{time}",
                  TextFormat.time(var7.secondsLeft()),
                  "{alive}",
                  String.valueOf(var2.aliveCount()),
                  "{teams}",
                  String.valueOf(var2.aliveTeams())
               );
               var6 = var7.stage() == BorderPhase.FINAL ? 1.0F : var7.progress();
            }
         }

         BossBar var12 = this.bars.get(var1.getUniqueId());
         if (var5 != null && !var5.isEmpty()) {
            if (var12 == null) {
               Color var13;
               try {
                  var13 = Color.valueOf(this.plugin.config().getString("hud.bossbar.color", "PURPLE").toUpperCase(Locale.ROOT));
               } catch (IllegalArgumentException var10) {
                  var13 = Color.PURPLE;
               }

               var12 = BossBar.bossBar(Component.empty(), 1.0F, var13, Overlay.PROGRESS);
               this.bars.put(var1.getUniqueId(), var12);
               var1.showBossBar(var12);
            }

            var12.name(TextCodec.component(PlaceholderApply.apply(var1, var5)));
            var12.progress(Math.max(0.0F, Math.min(1.0F, var6)));
         } else {
            if (var12 != null) {
               var1.hideBossBar(var12);
               this.bars.remove(var1.getUniqueId());
            }
         }
      }
   }

   private String m273(Player var1, Match var2, boolean var3) {
      ArrayList var4 = new ArrayList();
      MatchPlayer var5 = var2.player(var1.getUniqueId());
      if (var5 != null && var5.team() != null) {
         for (MatchPlayer var7 : var5.team().members()) {
            if (!var7.uuid().equals(var1.getUniqueId())) {
               var4.add(var7.name());
            }
         }
      }

      return var4.isEmpty() ? this.text("hud.tab.no-teammate", "None") : String.join(", ", var4);
   }

   private void tab(Player var1, Match var2, boolean var3) {
      if (this.plugin.config().getBoolean("hud.tab.enabled", true) && !var2.cornerHud().ownsTab(var1)) {
         ArrayList var4 = new ArrayList<>(List.of(this.plugin.game().branding()));
         var4.addAll(
            List.of(
               "{teammate}",
               this.m273(var1, var2, var3),
               "{online}",
               String.valueOf(Bukkit.getOnlinePlayers().size()),
               "{max}",
               String.valueOf(this.plugin.config().getInt("settings.max-players", 100)),
               "{alive}",
               var3 ? String.valueOf(var2.aliveCount()) : String.valueOf(Bukkit.getOnlinePlayers().size()),
               "{total}",
               var3 ? String.valueOf(var2.playerCount()) : String.valueOf(this.plugin.config().getInt("settings.max-players", 100)),
               "{mode}",
               var3 ? var2.mode().name() : (this.plugin.game().mode() == null ? "-" : this.plugin.game().mode().name()),
               "{zone}",
               var3 ? this.zoneText(var2.zone()) : this.plugin.game().statusText()
            )
         );
         String[] var5 = (java.lang.String[]) (var4.toArray(new String[0]));
         Component var6 = this.lines(var1, this.m75("hud.tab.header"), var5, var2, var3);
         Component var7 = this.lines(var1, this.m75("hud.tab.footer-match"), var5, var2, var3);
         var1.sendPlayerListHeaderAndFooter(var6, var7);
      }
   }

   private Component lines(Player var1, List<String> var2, String[] var3, Match var4, boolean var5) {
      Component var6 = Component.empty();

      for (String var9 : var2) {
         ArrayList<Component> var10 = new ArrayList<>();
         if (var9.trim().equals("{wordmark}")) {
            var10.add(Branding.wordmark(false));
            int var13 = Branding.wordmarkHeight(false);
            int var11 = (int)Math.ceil((double)(var13 + -10 + 1) / 9.0);

            for (int var12 = 0; var12 < var11; var12++) {
               var10.add(Component.empty());
            }
         } else if (var9.contains("{map}")) {
            if (this.plugin.config().getBoolean("hud.tab-map.enabled", false) && var4.mapRenderer().ready()) {
               var10.addAll(var4.mapRenderer().tab(var1, var4, Math.max(5, Math.min(40, this.plugin.config().getInt("hud.tab-map.size", 15)))));
            }
         } else {
            var10.add(TextFormat.mini(PlaceholderApply.apply(var1, TextFormat.replace(var9, var3))));
         }

         for (Component var15 : var10) {
            var6 = var6.append(var15);
         }
      }

      return var6;
   }

   public void matchStarted(Match var1) {
      this.tagsTick = Integer.MIN_VALUE;

      for (Player var3 : Bukkit.getOnlinePlayers()) {
         this.refresh(var3);
      }
   }

   public void matchEnded() {
      this.tagsTick = Integer.MIN_VALUE;
   }

   public void invalidateTags() {
      this.tagsTick = Integer.MIN_VALUE;
   }
}
