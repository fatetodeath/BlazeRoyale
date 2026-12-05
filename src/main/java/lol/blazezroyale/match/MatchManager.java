package lol.blazezroyale.match;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.core.AttributeLookup;
import lol.blazezroyale.core.ItemFactory;
import lol.blazezroyale.game.GameMap;
import lol.blazezroyale.party.AnimationService;
import lol.blazezroyale.party.GameMode;
import lol.blazezroyale.party.ThemeColors;
import lol.blazezroyale.party.TitleTiming;
import lol.blazezroyale.player.Menu;
import lol.blazezroyale.player.PlayMenu;
import lol.blazezroyale.server.TeamPurger;
import lol.blazezroyale.server.TextFormat;
import lol.blazezroyale.world.EventDefinition;
import lol.blazezroyale.world.KitDefinition;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;

public final class MatchManager {
   public static final String TEAM_ITEM = "team";
   public static final String SHOP_ITEM = "shop";
   public static final String HOST_ITEM = "host";
   public static final String STATS_ITEM = "stats";
   public static final String JUMP_ITEM = "jump";
   public static final String VOTE_ITEM = "vote";
   public static final String LAUNCH_ITEM = "launch";
   public static final String ELYTRA_ITEM = "elytra";
   private final RoyalePlugin plugin;
   private final Set<UUID> optedOut = new HashSet<>();
   private final Set<UUID> roster = new LinkedHashSet<>();
   private final Set<UUID> spectatorsToSend = new LinkedHashSet<>();
   private final Set<UUID> guaranteed = new HashSet<>();
   private final Map<UUID, Integer> pity = new HashMap<>();
   private MatchPhase state = MatchPhase.IDLE;
   private GameMode mode;
   private EventDefinition event;
   private KitDefinition kit;
   private boolean emptyStart;
   private boolean eventVote;
   private boolean kitVote;
   private boolean modeVote;
   private final Map<UUID, String> modeVotes = new HashMap<>();
   private final Set<UUID> duelPlayers = new LinkedHashSet<>();
   private final Map<UUID, String> eventVotes = new HashMap<>();
   private final Map<UUID, String> kitVotes = new HashMap<>();
   private GameMap map;
   private int countdown;
   private int countdownTotal;
   private int teamSelect;
   private int teamSelectTotal;
   private int gameNumber;
   private boolean reminderSent;
   private CompletableFuture<World> worldFuture;
   private CompletableFuture<World> abandonedWorld;
   private Match match;
   private BukkitTask ticker;
   private BukkitTask sequence;

   public MatchManager(RoyalePlugin var1) {
      this.plugin = var1;
   }

   public void start() {
      this.ticker = Bukkit.getScheduler().runTaskTimer(this.plugin, this::m243, 20L, 20L);
   }

   public void shutdown() {
      if (this.ticker != null) {
         this.ticker.cancel();
      }

      this.m29();
      if (this.match != null) {
         this.match.abort();
      }

      World var1 = this.plugin.worlds().world();
      if (var1 != null) {
         for (Player var3 : (java.util.Collection<Player>) (new ArrayList(var1.getPlayers()))) {
            this.resetPlayer(var3);
            var3.teleport(this.lobby());
         }

         Bukkit.unloadWorld(var1, false);
      }

      if (this.match != null) {
         this.match.cleanup();
         this.match = null;
      }

      this.plugin.worlds().purgeLeftovers();
      this.state = MatchPhase.IDLE;
   }

   public MatchPhase state() {
      return this.state;
   }

   public GameMode mode() {
      return this.mode;
   }

   public GameMap map() {
      return this.map;
   }

   public EventDefinition event() {
      return this.event;
   }

   public KitDefinition kit() {
      return this.kit;
   }

   public boolean modeVoteOpen() {
      return this.state == MatchPhase.COUNTDOWN && this.modeVote;
   }

   public List<GameMode> voteModes() {
      ArrayList var1 = new ArrayList();
      List var2 = this.plugin.config().getStringList("voting.modes");

      for (GameMode var4 : this.plugin.modes().all()) {
         if (!var4.random() && (var2.isEmpty() || var2.contains(var4.id()))) {
            var1.add(var4);
         }
      }

      return var1;
   }

   public int modeVotes(@NotNull String var1) {
      int var2 = 0;

      for (String var4 : this.modeVotes.values()) {
         if (var4.equals(var1)) {
            var2++;
         }
      }

      return var2;
   }

   public String modeVoteOf(@NotNull Player var1) {
      return this.modeVotes.get(var1.getUniqueId());
   }

   public void voteMode(@NotNull Player var1, @NotNull String var2, @NotNull String var3) {
      if (!this.modeVoteOpen()) {
         this.plugin.messages().send(var1, "vote-closed");
      } else {
         this.modeVotes.put(var1.getUniqueId(), var2);
         this.plugin.messages().send(var1, "vote-cast", "{option}", var3);
         Effects.sound(var1, "minecraft:ui.button.click", 0.8F, 1.4F);
         Menu.refresh(PlayMenu.class);
      }
   }

   private int m168() {
      int var1 = Math.max(0, this.plugin.config().getInt("voting.mode-closes-at", 120));
      return Math.min(var1, Math.max(1, this.countdownTotal * 3 / 4));
   }

   private void m126() {
      if (this.modeVote) {
         ArrayList var1 = new ArrayList();

         for (GameMode var3 : this.voteModes()) {
            var1.add(var3.id());
         }

         String var6 = this.winner(this.modeVotes, var1);
         GameMode var7 = var6 == null ? null : this.plugin.modes().get(var6);
         if (var7 == null) {
            var7 = this.plugin.modes().get(this.plugin.config().getString("settings.default-mode", "duos"));
         }

         if (var7 == null) {
            var7 = this.plugin.modes().first();
         }

         this.modeVote = false;
         this.mode = var7;
         this.plugin.messages().broadcast("vote-mode-picked", "{mode}", var7.name(), "{votes}", String.valueOf(this.modeVotes(var7.id())));

         for (Player var5 : this.lobbyPlayers()) {
            Effects.sound(var5, "minecraft:entity.player.levelup", 0.6F, 1.4F);
         }

         Menu.refresh(PlayMenu.class);
         this.refreshAll();
      }
   }

   public boolean hostDuel(@NotNull Player var1, @NotNull Player var2, @NotNull GameMode var3) {
      if (this.state != MatchPhase.IDLE) {
         this.plugin.messages().send(var1, "duel-busy");
         return false;
      } else {
         EventDefinition var4 = this.plugin.events().get(this.plugin.config().getString("duel.event", "cpvp"));
         if (var4 == null) {
            var4 = this.plugin.events().first();
         }

         int var5 = Math.max(5, this.plugin.config().getInt("duel.countdown-seconds", 30));
         if (!this.host(var1, var4, var3, var5, null)) {
            return false;
         } else {
            this.duelPlayers.add(var1.getUniqueId());
            this.duelPlayers.add(var2.getUniqueId());
            return true;
         }
      }
   }

   public boolean duel() {
      return !this.duelPlayers.isEmpty();
   }

   public boolean eventVoteOpen() {
      if (this.state == MatchPhase.COUNTDOWN) {
         if (this.eventVote && this.event == null) {
            return true;
         }
      }

      return false;
   }

   public boolean kitVoteOpen() {
      if (this.state == MatchPhase.COUNTDOWN && this.kitVote) {
         if (this.kit == null) {
            if (this.event != null) {
               return true;
            }
         }
      }

      return false;
   }

   public List<EventDefinition> voteEvents() {
      ArrayList var1 = new ArrayList();

      for (EventDefinition var3 : this.plugin.events().all()) {
         if ((var3.royale() || !this.plugin.kits().forEvent(var3.id()).isEmpty())
            && (this.map != null ? this.map.supports(var3.id()) : !this.plugin.maps().supporting(var3.id()).isEmpty())) {
            var1.add(var3);
         }
      }

      return var1;
   }

   public List<KitDefinition> voteKits() {
      return this.event == null ? List.of() : this.plugin.kits().forEvent(this.event.id());
   }

   public int votes(boolean var1, String var2) {
      int var3 = 0;

      for (String var5 : this.kitVotes.values()) {
         if (var5.equals(var2)) {
            var3++;
         }
      }

      return var3;
   }

   public String voteOf(Player var1, boolean var2) {
      return this.kitVotes.get(var1.getUniqueId());
   }

   public void vote(Player var1, boolean var2, String var3, String var4) {
      if (!this.kitVoteOpen()) {
         this.plugin.messages().send(var1, "vote-closed");
      } else {
         this.kitVotes.put(var1.getUniqueId(), var3);
         this.plugin.messages().send(var1, "vote-cast", "{option}", var4);
         Effects.sound(var1, "minecraft:ui.button.click", 0.8F, 1.4F);
         Menu.refresh(PlayMenu.class);
      }
   }

   public String eventName() {
      return this.event != null ? this.event.name() : this.plugin.config().getString("voting.name", "Player Vote");
   }

   public String mapName() {
      return this.map != null ? TextFormat.capitalize(this.map.id()) : this.plugin.config().getString("voting.map-name", "a random map");
   }

   public Match match() {
      return this.match;
   }

   public int countdown() {
      return this.countdown;
   }

   public int teamSelectLeft() {
      int var1 = this.teamSelectTotal;
      return Math.min(this.teamSelect, (var1 & -4) - (~var1 & 3));
   }

   public int gameNumber() {
      return this.gameNumber;
   }

   public boolean hosted() {
      return this.state != MatchPhase.IDLE;
   }

   public boolean guaranteed(UUID var1) {
      return this.guaranteed.contains(var1);
   }

   public boolean optedOut(UUID var1) {
      return this.optedOut.contains(var1);
   }

   public boolean toggleOptOut(UUID var1) {
      if (!this.optedOut.remove(var1)) {
         this.optedOut.add(var1);
         this.plugin.parties().quit(var1);
         return true;
      } else {
         return false;
      }
   }

   public boolean emptyStart() {
      return this.state != MatchPhase.IDLE && this.emptyStart && (this.event == null || this.event.royale());
   }

   public boolean defaultEmptyStart() {
      return "empty".equalsIgnoreCase(this.plugin.config().getString("loadout.start", "kit"));
   }

   public boolean host(CommandSender var1, EventDefinition var2, GameMode var3, int var4, GameMap var5) {
      return this.host(var1, var2, var3, var4, var5, this.defaultEmptyStart());
   }

   public boolean host(CommandSender var1, EventDefinition var2, GameMode var3, int var4, GameMap var5, boolean var6) {
      if (this.state == MatchPhase.IDLE && !this.plugin.worlds().destroying() && (this.abandonedWorld == null || this.abandonedWorld.isDone())) {
         if (this.plugin.lobby() == null) {
            this.plugin.messages().send(var1, "no-lobby");
            return false;
         } else if (this.plugin.maps().all().isEmpty()) {
            this.plugin.messages().send(var1, "no-maps");
            return false;
         } else {
            if (var2 != null) {
               if (!var2.royale()) {
                  if (this.plugin.kits().forEvent(var2.id()).isEmpty()) {
                     this.plugin.messages().send(var1, "no-kits-event", "{event}", var2.name());
                     return false;
                  }
               }
            }

            if (var2 != null && var5 != null && !var5.supports(var2.id())) {
               this.plugin.messages().send(var1, "map-unsupported", "{map}", TextFormat.capitalize(var5.id()), "{event}", var2.name());
               return false;
            } else {
               if (var2 != null && var5 == null) {
                  List var7 = this.plugin.maps().supporting(var2.id());
                  if (var7.isEmpty()) {
                     this.plugin.messages().send(var1, "no-maps-event", "{event}", var2.name());
                     return false;
                  }

                  var5 = (GameMap)var7.get(ThreadLocalRandom.current().nextInt(var7.size()));
               }

               this.mode = var3;
               this.map = var5;
               this.event = var2;
               this.emptyStart = var6;
               this.kit = null;
               this.eventVote = var2 == null;
               this.kitVote = false;
               this.modeVote = var3.id().equals("vote");
               this.modeVotes.clear();
               this.duelPlayers.clear();
               this.eventVotes.clear();
               this.kitVotes.clear();
               this.countdown = Math.max(5, var4);
               this.countdownTotal = this.countdown;
               this.reminderSent = false;
               this.roster.clear();
               this.spectatorsToSend.clear();
               this.guaranteed.clear();
               this.gameNumber = this.m187();
               this.plugin.parties().clear();
               this.state = MatchPhase.COUNTDOWN;
               if (var2 != null) {
                  this.m128();
                  this.m85();
               }

               this.plugin
                  .messages()
                  .broadcast(
                     var2 == null ? "hosted-vote" : "hosted",
                     "{mode}",
                     var3.name(),
                     "{event}",
                     this.eventName(),
                     "{map}",
                     this.mapName(),
                     "{time}",
                     TextFormat.time(this.countdown)
                  );
               this.plugin.getMinigameService().announce(this.eventName(), var3.name());
               this.plugin
                  .discord()
                  .send(
                     "hosted",
                     "{mode}",
                     var3.name(),
                     "{event}",
                     this.eventName(),
                     "{map}",
                     this.mapName(),
                     "{time}",
                     this.plugin.discord().duration(this.countdown),
                     "{minutes}",
                     String.valueOf(Math.max(1, Math.round((float)this.countdown / 60.0F))),
                     "{seconds}",
                     String.valueOf(this.countdown)
                  );
               this.refreshAll();
               return true;
            }
         }
      } else {
         this.plugin.messages().send(var1, "already-running");
         return false;
      }
   }

   private void m128() {
      String var1 = this.map.id();
      this.worldFuture = this.plugin.worlds().create(this.map.world());
      this.worldFuture.whenComplete((var2, var3) -> {
         if (var3 != null) {
            this.plugin.getLogger().warning("Could not prepare the map " + var1 + ": " + var3.getMessage());
         }
      });
   }

   private void m85() {
      if (!this.event.royale()) {
         List var1 = this.plugin.kits().forEvent(this.event.id());
         if (var1.size() == 1) {
            this.kit = (KitDefinition)var1.get(0);
         } else if (var1.size() > 1) {
            this.kitVote = true;
         }
      }
   }

   private int m192() {
      int var1 = Math.max(0, this.plugin.config().getInt("voting.event-closes-at", 60));
      return Math.min(var1, Math.max(1, this.countdownTotal * 2 / 3));
   }

   private int m263() {
      int var1 = Math.max(0, this.plugin.config().getInt("voting.kit-closes-at", 15));
      return Math.min(var1, Math.max(1, this.countdownTotal / 3));
   }

   private String winner(Map<UUID, String> var1, List<String> var2) {
      Map<String, Integer> var3 = new HashMap<>();

      for (String var5 : var1.values()) {
         if (var2.contains(var5)) {
            var3.merge(var5, 1, Integer::sum);
         }
      }

      int var9 = -1;
      ArrayList<String> var10 = new ArrayList<>();

      for (String var7 : var2) {
         int var8 = (Integer) (var3.getOrDefault(var7, 0));
         if (var8 > var9) {
            var9 = var8;
            var10.clear();
         }
      }

      return var10.isEmpty() ? null : (String)var10.get(ThreadLocalRandom.current().nextInt(var10.size()));
   }

   private boolean m108() {
      if (this.event != null) {
         return true;
      } else {
         ArrayList var1 = new ArrayList();

         for (EventDefinition var3 : this.voteEvents()) {
            var1.add(var3.id());
         }

         String var5 = this.winner(this.eventVotes, var1);
         if (var5 == null) {
            this.cancel("no-maps");
            return false;
         } else {
            this.event = this.plugin.events().get(var5);
            if (this.map == null) {
               List var6 = this.plugin.maps().supporting(this.event.id());
               this.map = (GameMap)var6.get(ThreadLocalRandom.current().nextInt(var6.size()));
            }

            this.m128();
            this.m85();
            this.plugin
               .messages()
               .broadcast(
                  "vote-event-picked",
                  "{event}",
                  this.event.name(),
                  "{map}",
                  TextFormat.capitalize(this.map.id()),
                  "{votes}",
                  String.valueOf(this.votes(false, this.event.id()))
               );

            for (Player var4 : this.lobbyPlayers()) {
               Effects.sound(var4, "minecraft:entity.player.levelup", 0.6F, 1.4F);
            }

            if (this.kitVote) {
               this.plugin.messages().broadcast("vote-kit-open", "{event}", this.event.name());
            }

            Menu.refresh(PlayMenu.class);
            this.refreshAll();
            return true;
         }
      }
   }

   private void m93() {
      if (this.kit == null && this.event != null && !this.event.royale()) {
         ArrayList var1 = new ArrayList();

         for (KitDefinition var3 : this.plugin.kits().forEvent(this.event.id())) {
            var1.add(var3.id());
         }

         String var4 = this.winner(this.kitVotes, var1);
         if (var4 != null) {
            this.kit = this.plugin.kits().get(var4);
            this.plugin.messages().broadcast("vote-kit-picked", "{kit}", this.kit.name(), "{votes}", String.valueOf(this.votes(true, this.kit.id())));
            Menu.closeAll(PlayMenu.class);
            this.refreshAll();
         }
      }
   }

   private int m187() {
      String var1 = LocalDate.now().toString();
      int var10000;
      if (var1.equals(this.plugin.storage().getString("games.date"))) {
         int var3 = this.plugin.storage().getInt("games.count", 0);
         var10000 = (var3 ^ 1) + ((var3 & 1) << 1);
      } else {
         var10000 = 1;
      }

      int var2 = var10000;
      this.plugin.storage().set("games.date", var1);
      this.plugin.storage().set("games.count", var2);
      this.plugin.saveData();
      return var2;
   }

   public void skip(CommandSender var1) {
      if (this.state == MatchPhase.COUNTDOWN) {
         this.countdown = Math.min(this.countdown, Math.max(1, this.plugin.config().getInt("countdown.skip-to", 10)));
         this.plugin.messages().send(var1, "countdown-skipped");
      } else if (this.state == MatchPhase.TEAM_SELECT) {
         this.teamSelect = Math.min(this.teamSelect, 3);
         this.plugin.messages().send(var1, "countdown-skipped");
      } else {
         this.plugin.messages().send(var1, "not-running");
      }
   }

   public void stop(CommandSender var1) {
      if (this.state == MatchPhase.IDLE) {
         this.plugin.messages().send(var1, "not-running");
      } else if (this.match != null && this.state == MatchPhase.ENDING) {
         this.finish();
      } else {
         if (this.match != null) {
            if (this.state == MatchPhase.RUNNING) {
               this.plugin.messages().broadcast("stopped");
               this.match.end(null, true);
               return;
            }
         }

         this.cancel("stopped");
      }
   }

   private void m29() {
      if (this.sequence != null) {
         this.sequence.cancel();
         this.sequence = null;
      }
   }

   private void cancel(String var1) {
      this.m29();
      if (this.state == MatchPhase.COUNTDOWN && this.mode != null) {
         this.plugin.discord().send("cancelled", "{mode}", this.mode.name(), "{event}", this.eventName(), "{map}", this.mapName());
      }

      this.plugin.messages().broadcast(var1);
      this.plugin.getMinigameService().releaseAll((long)Math.max(1, this.plugin.config().getInt("minigame.return-delay-seconds", 8)) * 20L / 2L);
      this.state = MatchPhase.IDLE;
      this.event = null;
      this.kit = null;
      this.eventVote = false;
      this.kitVote = false;
      this.modeVote = false;
      this.modeVotes.clear();
      this.duelPlayers.clear();
      this.eventVotes.clear();
      this.kitVotes.clear();
      Menu.closeAll(PlayMenu.class);
      this.roster.clear();
      this.spectatorsToSend.clear();
      this.guaranteed.clear();
      this.plugin.parties().clear();
      CompletableFuture<World> var2 = this.worldFuture;
      this.worldFuture = null;
      this.abandonedWorld = var2;
      this.mode = null;
      this.map = null;
      this.plugin.picker().reset();
      if (var2 != null) {
         var2.whenComplete((var1x, var2x) -> Bukkit.getScheduler().runTask(this.plugin, () -> {
               if (this.state == MatchPhase.IDLE) {
                  this.plugin.worlds().destroy(this::lobby);
               }
            }));
      }

      for (Player var4 : Bukkit.getOnlinePlayers()) {
         var4.resetTitle();
      }

      this.refreshAll();
   }

   private void m243() {
      switch (this.state) {
         case COUNTDOWN:
            this.m245();
            break;
         case TEAM_SELECT:
            this.m92();
      }

      this.m204();
   }

   private void m204() {
      if (this.state == MatchPhase.IDLE || this.state == MatchPhase.COUNTDOWN) {
         String var1 = this.plugin.titles().getString("hud.lobby-actionbar", "");
         if (var1 != null && !var1.isEmpty()) {
            Component var2 = TextFormat.mini(var1, this.branding());

            for (Player var4 : this.lobbyPlayers()) {
               var4.sendActionBar(var2);
            }
         }
      }
   }

   public String[] branding() {
      return new String[]{
         "{logo}",
         this.plugin.config().getString("branding.logo", "CRYSTAL ROYALE"),
         "{discord}",
         this.plugin.config().getString("branding.discord", "DISCORD.GG/BLAZESTUDIO"),
         "{website}",
         this.plugin.config().getString("branding.website", "blazez.lol"),
         "{series}",
         this.plugin.config().getString("branding.series", "Royale")
      };
   }

   private String[] m112(String[] var1, String... var2) {
      int var10000 = var1.length;
      int var5 = var2.length;
      int var4 = var10000;
      String[] var3 = new String[(var4 | var5) + (var4 & var5)];
      System.arraycopy(var1, 0, var3, 0, var1.length);
      System.arraycopy(var2, 0, var3, var1.length, var2.length);
      return var3;
   }

   private void m245() {
      if (this.modeVote && this.countdown <= this.m168()) {
         this.m126();
      }

      if (!this.eventVote || this.event != null || this.countdown > this.m192() || this.m108()) {
         if (this.kitVote && this.kit == null && this.event != null && this.countdown <= this.m263()) {
            this.m93();
         }

         if (this.countdown <= 0) {
            this.m158();
         } else {
            List var1 = this.lobbyPlayers();
            String var2 = this.plugin.config().getString("countdown.display", "TITLE");
            if (var2.equalsIgnoreCase("TITLE") && this.m141(this.countdown)) {
               String[] var3 = this.m112(
                  this.branding(),
                  "{game}",
                  String.valueOf(this.gameNumber),
                  "{seconds}",
                  String.valueOf(this.countdown),
                  "{time}",
                  TextFormat.time(this.countdown),
                  "{mode}",
                  this.mode.name(),
                  "{event}",
                  this.eventName(),
                  "{map}",
                  this.mapName()
               );
               Component var4 = TextFormat.mini(this.plugin.titles().getString("titles.countdown"), var3);
               Component var5 = TextFormat.mini(this.plugin.titles().getString("titles.countdown-subtitle"), var3);
               ThemeColors.show(var1, var4, var5, new TitleTiming(0, 30, 0));
            }

            if (this.countdown <= 5) {
               Effects.sound(var1, "minecraft:block.note_block.pling", 1.0F, 1.0F);
            }

            if (this.plugin.config().getIntegerList("countdown.announce").contains(this.countdown)) {
               this.plugin.messages().broadcast("countdown", "{time}", TextFormat.time(this.countdown), "{event}", this.eventName());
            }

            int var7 = this.plugin.config().getInt("discord.reminder.at", 300);
            if (!this.reminderSent && this.countdown <= var7 && this.countdownTotal > var7) {
               this.reminderSent = true;
               this.plugin
                  .discord()
                  .send(
                     "reminder",
                     "{mode}",
                     this.mode.name(),
                     "{event}",
                     this.eventName(),
                     "{map}",
                     this.mapName(),
                     "{time}",
                     this.plugin.discord().duration(this.countdown),
                     "{minutes}",
                     String.valueOf(Math.max(1, Math.round((float)this.countdown / 60.0F))),
                     "{seconds}",
                     String.valueOf(this.countdown)
                  );
            }

            int var6 = this.countdown;
            this.countdown = var6 + -2 + 1;
         }
      }
   }

   private void m148() {
      if (this.map != null && this.map.picker() != null && (this.event == null || this.event.royale())) {
         this.plugin.picker().show(this.map);
         if (this.plugin.picker().shown()) {
            for (Player var2 : TeamPurger.online(new ArrayList<>(this.roster))) {
               this.plugin.messages().send(var2, "picker-hint");
            }
         }
      }
   }

   public boolean pickingOpen(@NotNull Player var1) {
      return this.state == MatchPhase.TEAM_SELECT && this.roster.contains(var1.getUniqueId());
   }

   private boolean m141(int var1) {
      List var2 = this.plugin.config().getIntegerList("countdown.title-at");
      return var2.isEmpty() || var2.contains(var1);
   }

   private boolean m218(@NotNull UUID var1) {
      if (this.duelPlayers.contains(var1)) {
         return true;
      } else {
         for (UUID var3 : this.plugin.parties().members(var1)) {
            if (this.duelPlayers.contains(var3)) {
               return true;
            }
         }

         return false;
      }
   }

   private void m158() {
      this.m126();
      if (this.m108()) {
         this.m93();
         this.mode = this.plugin.modes().resolve(this.mode);
         Menu.closeAll(PlayMenu.class);
         ArrayList var1 = new ArrayList();

         for (Player var3 : Bukkit.getOnlinePlayers()) {
            if (!this.optedOut.contains(var3.getUniqueId())
               && (!this.plugin.getMinigameService().enabled() || this.plugin.getMinigameService().participant(var3.getUniqueId()))
               && (this.duelPlayers.isEmpty() || this.m218(var3.getUniqueId()))) {
               var1.add(var3);
            }
         }

         int var9 = Math.max(1, this.plugin.config().getInt("settings.min-players", 2));
         if (var1.size() < var9) {
            this.cancel("not-enough-players");
         } else {
            int var10 = Math.max(1, this.plugin.config().getInt("settings.max-players", 100));
            this.guaranteed.clear();

            for (Player var5 : (java.util.Collection<Player>) (var1)) {
               if (var5.hasPermission("royale.purge.bypass")) {
                  this.guaranteed.add(var5.getUniqueId());
               }
            }

            ArrayList<Player> var12 = new ArrayList<>();
            Set<UUID> var11;
            if (var1.size() > var10 && this.plugin.config().getBoolean("purge.enabled", true)) {
               var11 = TeamPurger.purge(
                  var1,
                  this.plugin.parties().groups(),
                  var10,
                  this.plugin.config().getStringList("purge.weights"),
                  this.plugin.config().getInt("purge.default-weight", 1),
                  "royale.purge.bypass",
                  this.pity
               );

               for (Player var15 : (java.util.Collection<Player>) (var1)) {
                  if (!var11.contains(var15.getUniqueId())) {
                     var12.add(var15);
                  }
               }
            } else {
               var11 = new LinkedHashSet();

               for (Player var7 : (java.util.Collection<Player>) (var1)) {
                  var11.add(var7.getUniqueId());
               }
            }

            int var14 = Math.max(0, this.plugin.config().getInt("purge.pity-bonus", 2));

            for (UUID var8 : (java.util.Collection<UUID>) (var11)) {
               this.pity.remove(var8);
            }

            for (Player var18 : (java.util.Collection<Player>) (var12)) {
               this.pity.merge(var18.getUniqueId(), var14, Integer::sum);
            }

            this.roster.clear();
            this.roster.addAll((Collection<? extends UUID>)var11);
            this.plugin.parties().retain(this.roster);
            this.plugin.parties().trim(this.mode.teamSize());
            this.state = MatchPhase.PURGING;
            this.refreshAll();
            if (var12.isEmpty()) {
               this.m65();
            } else {
               Collections.shuffle(var12);
               this.m299(var12);
            }
         }
      }
   }

   private void m299(final List<Player> var1) {
      this.m29();
      final List var2 = this.plugin.titles().getStringList("titles.purge-intro");
      final int var3 = Math.max(10, this.plugin.config().getInt("purge.intro-seconds", 3) * 20);
      int var4 = Math.max(20, this.plugin.config().getInt("purge.max-seconds", 45) * 20);
      final int var5 = Math.max(1, Math.min(this.plugin.config().getInt("purge.reveal-interval-ticks", 5), var4 / Math.max(1, var1.size())));
      final int var6 = Math.max(10, this.plugin.config().getInt("purge.outro-seconds", 3) * 20);
      final String var7 = this.plugin.config().getString("purge.action", "SPECTATE").toUpperCase(Locale.ROOT);
      this.plugin.messages().broadcast("purge-started", "{count}", String.valueOf(var1.size()));
      this.sequence = (new BukkitRunnable() {
            public int step = 0;
            public int wait = 0;
            public int revealed = 0;
            public boolean outro;

            public void run() {
               if (MatchManager.this.state != MatchPhase.PURGING) {
                  this.cancel();
               } else if (this.wait > 0) {
                  int var14 = this.wait;
                  this.wait = var14 + -2 + 1;
               } else if (this.step < var2.size()) {
                  Component var6x = TextFormat.mini((String)var2.get(this.step), MatchManager.this.branding());
                  List var15 = MatchManager.this.lobbyPlayers();
                  TextComponent var19 = Component.empty();
                  int var11 = var3;
                  ThemeColors.show(var15, var6x, var19, new TitleTiming(5, var11 + -6 + 1, 5));
                  Effects.sound(MatchManager.this.lobbyPlayers(), "minecraft:block.note_block.bass", 1.0F, 0.6F);
                  var11 = this.step;
                  this.step = (var11 | 1) + (var11 & 1);
                  var11 = var3;
                  this.wait = var11 + -2 + 1;
               } else if (this.revealed < var1.size()) {
                  List var10000 = var1;
                  int var8;
                  int var16 = var8 = this.revealed;
                  this.revealed = (var8 | 1) + (var8 & 1);
                  Player var5x = (Player)var10000.get(var16);
                  String var2x = var5x.getName();
                  List var3x = MatchManager.this.lobbyPlayers();
                  Component var17 = TextFormat.mini(MatchManager.this.plugin.titles().getString("titles.purge-reveal"), "{player}", var2x);
                  Component var18 = TextFormat.mini(MatchManager.this.plugin.titles().getString("titles.purge-reveal-subtitle"), "{player}", var2x);
                  var8 = var5;
                  ThemeColors.show(var3x, var17, var18, new TitleTiming(0, (var8 ^ 10) + ((var8 & 10) << 1), 5));
                  Effects.sound(var3x, "minecraft:entity.wither.hurt", 0.4F, 0.6F);
                  if (var5x.isOnline()) {
                     MatchManager.this.m290(var5x, var7);
                  }

                  var8 = var5;
                  this.wait = var8 + -2 + 1;
               } else if (!this.outro) {
                  this.outro = true;
                  MatchManager.this.refreshAll();
                  List var1x = TeamPurger.online(new ArrayList<>(MatchManager.this.roster));
                  Component var10001 = TextFormat.mini(MatchManager.this.plugin.titles().getString("titles.purge-outro"), MatchManager.this.branding());
                  Component var10002 = TextFormat.mini(MatchManager.this.plugin.titles().getString("titles.purge-outro-subtitle"), MatchManager.this.branding());
                  int var4 = var6;
                  ThemeColors.show(var1x, var10001, var10002, new TitleTiming(5, var4 - 10, 5));
                  Effects.sound(var1x, "minecraft:entity.player.levelup", 1.0F, 1.0F);
                  MatchManager.this.plugin
                     .messages()
                     .broadcast("purge-done", "{kept}", String.valueOf(MatchManager.this.roster.size()), "{removed}", String.valueOf(var1.size()));
                  var4 = var6;
                  this.wait = var4 + -2 + 1;
               } else {
                  this.cancel();
                  MatchManager.this.sequence = null;
                  MatchManager.this.m65();
               }
            }
         })
         .runTaskTimer(this.plugin, 1L, 1L);
   }

   private void m290(Player var1, String var2) {
      this.plugin.parties().quit(var1.getUniqueId());
      this.plugin.messages().send(var1, "purged");
      switch (var2) {
         case "KICK":
            var1.kickPlayer(this.plugin.messages().raw("purged"));
            break;
         case "HUB":
            this.sendToHub(var1);
            break;
         case "SPECTATE":
            this.spectatorsToSend.add(var1.getUniqueId());
      }
   }

   private void m65() {
      this.roster.removeIf(var0 -> Bukkit.getPlayer(var0) == null);
      List var1 = TeamPurger.online(new ArrayList<>(this.roster));
      int var2 = Math.max(10, this.plugin.config().getInt("teams.loading-seconds", 2) * 20);
      ThemeColors.show(
         var1,
         TextFormat.mini(this.plugin.titles().getString("titles.loading"), this.branding()),
         TextFormat.mini(this.plugin.titles().getString("titles.loading-subtitle"), this.branding()),
         new TitleTiming(0, (var2 | 10) + (var2 & 10), 10)
      );
      Location var3 = this.plugin.teamLobby();
      Location var4 = this.map != null && this.map.prelobby() != null ? this.map.prelobby().location() : null;
      if (var4 != null) {
         var3 = var4;
      }

      for (Player var6 : (java.util.Collection<Player>) (var1)) {
         var6.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, (var2 ^ 10) + ((var2 & 10) << 1), 0, false, false, false));
         if (var3 != null && var3.getWorld() != null) {
            var6.teleportAsync(var3);
         }
      }

      this.m29();
      this.sequence = Bukkit.getScheduler().runTaskLater(this.plugin, () -> {
         this.sequence = null;
         if (this.state == MatchPhase.PURGING) {
            for (Player var2x : TeamPurger.online(new ArrayList<>(this.roster))) {
               var2x.removePotionEffect(PotionEffectType.BLINDNESS);
            }

            boolean var7 = this.mode.teamSize() > 1;
            int var8 = this.plugin.config().getInt("teams.select-seconds", 300);
            this.m276();
            if (var8 <= 0) {
               this.m98();
            } else {
               this.state = MatchPhase.TEAM_SELECT;
               this.teamSelect = (var8 ^ 3) + ((var8 & 3) << 1);
               this.teamSelectTotal = this.teamSelect;
               this.m148();

               for (Player var4x : TeamPurger.online(new ArrayList<>(this.roster))) {
                  String var5 = "team-select";
                  this.plugin.messages().send(var4x, var5, "{time}", TextFormat.time(var8), "{mode}", this.mode.name());
                  Effects.sound(var4x, "minecraft:item.goat_horn.sound.1", 0.6F, 1.0F);
               }

               this.refreshAll();
               this.m92();
            }
         }
      }, (long)var2);
   }

   private void m276() {
      String var1 = this.plugin.titles().getString(this.mode.teamSize() > 1 ? "titles.mode-reveal-team" : "titles.mode-reveal-solo", "");
      ThemeColors.shine(
         this.plugin,
         () -> TeamPurger.online(new ArrayList<>(this.roster)),
         this.mode.name(),
         () -> TextFormat.mini(var1, "{mode}", this.mode.name()),
         new TitleTiming(0, 10, 20),
         null
      );
      this.plugin.messages().broadcast("mode-revealed", "{mode}", this.mode.name());
   }

   private void m92() {
      this.roster.removeIf(var0 -> Bukkit.getPlayer(var0) == null);
      if (this.teamSelect <= 0) {
         this.m98();
      } else {
         int var7 = this.teamSelect;
         int var6 = this.teamSelectTotal;
         if (var6 - var7 >= 3 && this.m141(this.teamSelect)) {
            List var1 = TeamPurger.online(new ArrayList<>(this.roster));
            String[] var2 = new String[]{"{seconds}", String.valueOf(this.teamSelect), "{time}", TextFormat.time(this.teamSelect)};
            String var3 = this.mode.teamSize() > 1 ? "titles.team-select" : "titles.solo-select";
            Component var4 = TextFormat.mini(this.plugin.titles().getString(var3), var2);
            Component var5 = TextFormat.mini(this.plugin.titles().getString(var3 + "-subtitle"), var2);
            ThemeColors.show(var1, var4, var5, new TitleTiming(0, 30, 0));
         }

         var6 = this.teamSelect;
         this.teamSelect = (var6 & -2) - (~var6 & 1);
      }
   }

   private void m98() {
      this.roster.removeIf(var0 -> Bukkit.getPlayer(var0) == null);
      int var1 = Math.max(1, this.plugin.config().getInt("settings.min-players", 2));
      if (this.roster.size() < var1) {
         this.cancel("not-enough-players");
      } else {
         this.state = MatchPhase.PREPARING;
         this.plugin.picker().hide();
         List<List<UUID>> var2 = TeamPurger.teams(
            new ArrayList<>(this.roster),
            this.plugin.parties().groups(),
            this.mode.teamSize(),
            this.plugin.config().getBoolean("teams.auto-fill", true) && this.duelPlayers.isEmpty()
         );
         Set<UUID> var3 = new HashSet<>();

         for (List<UUID> var5 : var2) {
            var3.addAll(var5);
         }

         for (UUID var18 : this.roster) {
            if (!var3.contains(var18)) {
               List<UUID> var6 = null;

               for (List<UUID> var8 : var2) {
                  if (var8.size() < this.mode.teamSize()) {
                     var6 = var8;
                     break;
                  }
               }

               if (var6 == null) {
                  var6 = new ArrayList();
                  var2.add(var6);
               }

               var6.add(var18);
            }
         }

         List var17 = this.m211(var2);
         HashMap var19 = new HashMap();

         for (UUID var23 : this.roster) {
            var19.put(var23, this.plugin.parties().members(var23));
         }

         for (List<UUID> var24 : var2) {
            if (var24.size() > 1) {
               for (UUID var9 : var24) {
                  Player var10 = Bukkit.getPlayer(var9);
                  List var11 = (java.util.List) (var19.getOrDefault(var9, List.of(var9)));
                  if (var10 != null && !var11.containsAll(var24)) {
                     ArrayList var12 = new ArrayList();

                     for (UUID var14 : (java.util.Collection<UUID>) (var24)) {
                        if (!var14.equals(var9)) {
                           Player var15 = Bukkit.getPlayer(var14);
                           var12.add(var15 == null ? "?" : var15.getName());
                        }
                     }

                     this.plugin.messages().send(var10, "team-filled", "{players}", String.join(", ", var12));
                  }
               }
            }
         }

         this.plugin.parties().clear();
         List var22 = TeamPurger.online(new ArrayList<>(this.roster));
         String var25 = this.event.royale() ? "titles.preparing" : "titles.preparing-arena";
         String[] var27 = this.m112(this.branding(), "{event}", this.event.name(), "{kit}", this.kit == null ? "" : this.kit.name());
         ThemeColors.show(
            var22,
            TextFormat.mini(this.plugin.titles().getString(var25), var27),
            TextFormat.mini(this.plugin.titles().getString(var25 + "-subtitle"), var27),
            new TitleTiming(10, 70, 20)
         );
         Effects.sound(var22, "minecraft:entity.ender_dragon.growl", 0.5F, 1.2F);
         this.plugin.messages().send(var22, "preparing", "{event}", this.event.name());
         this.refreshAll();
         CompletableFuture<World> var28 = this.worldFuture;
         if (var28 == null) {
            var28 = this.plugin.worlds().create(this.map.world());
            this.worldFuture = var28;
         }

         GameMap var29 = this.map;
         GameMode var30 = this.mode;
         EventDefinition var31 = this.event;
         KitDefinition var32 = this.kit;
         long var33 = System.currentTimeMillis() + (long)Math.max(0, this.plugin.config().getInt("bus.logo-seconds", 3)) * 1000L;
         var28.whenComplete((var9x, var10x) -> Bukkit.getScheduler().runTask(this.plugin, () -> {
               if (this.state == MatchPhase.PREPARING && this.map == var29) {
                  if (var10x == null && var9x != null) {
                     long var14x = Math.max(0L, (var33 - System.currentTimeMillis()) / 50L);
                     Bukkit.getScheduler().runTaskLater(this.plugin, () -> this.m205((org.bukkit.World) (var9x), var29, var30, var31, var32, var2, var17), var14x);
                  } else {
                     String var11x = var10x == null ? "unknown" : (var10x.getCause() != null ? var10x.getCause().getMessage() : var10x.getMessage());

                     for (Player var13 : Bukkit.getOnlinePlayers()) {
                        if (var13.hasPermission("royale.host")) {
                           this.plugin.messages().send(var13, "world-failed", "{error}", String.valueOf(var11x));
                        }
                     }

                     this.cancel("stopped");
                  }
               }
            }));
      }
   }

   private List<Integer> m211(List<List<UUID>> var1) {
      ArrayList var2 = new ArrayList();
      HashSet var3 = new HashSet();
      int var11 = this.plugin.parties().highestNumber();
      int var4 = (var11 ^ 1) + ((var11 & 1) << 1);

      for (List var6 : var1) {
         int var7 = 0;

         for (UUID var9 : (java.util.Collection<UUID>) (var6)) {
            int var10 = this.plugin.parties().number(var9);
            if (var10 > 0) {
               if (!var3.contains(var10)) {
                  var7 = var10;
                  break;
               }
            }
         }

         var3.add(var7);
         var2.add(var7);
      }

      return var2;
   }

   private void m205(World var1, GameMap var2, GameMode var3, EventDefinition var4, KitDefinition var5, List<List<UUID>> var6, List<Integer> var7) {
      if (this.state == MatchPhase.PREPARING && this.map == var2) {
         this.match = new Match(this.plugin, this, var1, var2, var3, var4, var5, var6, var7);
         this.state = MatchPhase.RUNNING;
         this.match.start();

         for (UUID var9 : this.spectatorsToSend) {
            Player var10 = Bukkit.getPlayer(var9);
            if (var10 != null && !this.roster.contains(var9)) {
               this.match.spectate(var10);
            }
         }

         this.spectatorsToSend.clear();
         this.plugin
            .discord()
            .send(
               "started",
               "{players}",
               String.valueOf(this.match.playerCount()),
               "{teams}",
               String.valueOf(var6.size()),
               "{map}",
               TextFormat.capitalize(var2.id()),
               "{mode}",
               var3.name(),
               "{event}",
               var4.name()
            );
         this.refreshAll();
      }
   }

   public void ending() {
      this.state = MatchPhase.ENDING;
   }

   public void finish() {
      Match var1 = this.match;
      if (var1 != null) {
         World var2 = var1.world();

         for (Player var4 : (java.util.Collection<Player>) (new ArrayList(var2.getPlayers()))) {
            MatchPlayer var5 = var1.player(var4.getUniqueId());
            if (var5 != null && var5.rewarded() && !var5.returned()) {
               this.returnWithResult(var4, var5);
            } else {
               this.sendToLobby(var4);
            }
         }

         var1.cleanup();
         this.plugin.getMinigameService().releaseAll((long)Math.max(1, this.plugin.config().getInt("minigame.return-delay-seconds", 8)) * 20L);
         this.match = null;
         this.state = MatchPhase.IDLE;
         this.mode = null;
         this.map = null;
         this.plugin.picker().reset();
         this.event = null;
         this.kit = null;
         this.eventVote = false;
         this.kitVote = false;
         this.modeVote = false;
         this.modeVotes.clear();
         this.duelPlayers.clear();
         this.eventVotes.clear();
         this.kitVotes.clear();
         this.worldFuture = null;
         this.roster.clear();
         this.spectatorsToSend.clear();
         this.guaranteed.clear();
         this.plugin.parties().clear();
         this.plugin.worlds().destroy(this::lobby);
         if (this.plugin.config().getBoolean("settings.send-to-hub-after-game", false)) {
            Bukkit.getScheduler().runTaskLater(this.plugin, () -> {
               for (Player var2x : Bukkit.getOnlinePlayers()) {
                  this.sendToHub(var2x);
               }
            }, 40L);
         }

         this.plugin.leaderboards().refresh();
         this.refreshAll();
      }
   }

   public void returnWithResult(Player var1, MatchPlayer var2) {
      var2.returned(true);
      this.sendToLobby(var1);
      int var3 = this.plugin.data().get(var1).xp();
      AnimationService var10000 = this.plugin.getLevelBarService();
      int var7 = var2.xpEarned();
      var10000.animate(var1, var3 - var7, var3, var2.xpEarned());
      if (this.plugin.ranks().enabled() && this.match != null && this.match.event().ranked()) {
         int var4 = var2.ratingChange();
         String var5 = (var4 > 0 ? "+" : "") + var4;
         Bukkit.getScheduler()
            .runTaskLater(
               this.plugin,
               () -> {
                  if (var1.isOnline()) {
                     ThemeColors.show(
                        var1,
                        TextFormat.mini(this.plugin.titles().getString("titles.elo"), "{change}", var5),
                        TextFormat.mini(this.plugin.titles().getString("titles.elo-subtitle"), "{change}", var5),
                        new TitleTiming(5, 60, 20)
                     );
                     Effects.sound(var1, var4 >= 0 ? "minecraft:entity.player.levelup" : "minecraft:block.note_block.bass", 1.0F, 1.0F);
                  }
               },
               20L
            );
      }
   }

   public void quit(Player var1) {
      if (this.match != null) {
         this.match.handleQuit(var1);
      }

      if (this.state == MatchPhase.TEAM_SELECT || this.state == MatchPhase.COUNTDOWN || this.state == MatchPhase.PURGING) {
         this.roster.remove(var1.getUniqueId());
      }
   }

   public boolean involved(@NotNull Player var1) {
      return !this.plugin.getMinigameService().enabled()
         ? true
         : this.plugin.getMinigameService().participant(var1.getUniqueId())
            || this.isMatchWorld(var1.getWorld())
            || this.plugin.getStaffService().active(var1.getUniqueId());
   }

   public List<Player> lobbyPlayers() {
      ArrayList var1 = new ArrayList();

      for (Player var3 : Bukkit.getOnlinePlayers()) {
         if (this.involved(var3) && (this.match == null || !var3.getWorld().equals(this.match.world()))) {
            var1.add(var3);
         }
      }

      return var1;
   }

   public boolean inRoster(UUID var1) {
      return this.roster.contains(var1);
   }

   public Location lobby() {
      Location var1 = this.plugin.lobby();
      return var1 != null && var1.getWorld() != null ? var1 : ((World)Bukkit.getWorlds().get(0)).getSpawnLocation();
   }

   public boolean isMatchWorld(World var1) {
      if (this.match != null) {
         if (var1.equals(this.match.world())) {
            return true;
         }
      }

      return false;
   }

   public void sendToLobby(Player var1) {
      this.resetPlayer(var1);
      var1.teleport(this.lobby());
      this.applyLobby(var1);
   }

   public void applyLobby(Player var1) {
      org.bukkit.GameMode var2;
      try {
         var2 = org.bukkit.GameMode.valueOf(this.plugin.config().getString("settings.lobby.gamemode", "ADVENTURE").toUpperCase(Locale.ROOT));
      } catch (IllegalArgumentException var4) {
         var2 = org.bukkit.GameMode.ADVENTURE;
      }

      if (!var1.hasPermission("royale.bypass") || var1.getGameMode() == org.bukkit.GameMode.SPECTATOR) {
         var1.setGameMode(var2);
      }

      this.giveLobbyItems(var1);
      this.showLevel(var1);
      this.plugin.hud().refresh(var1);
      if (var1.getGameMode() == org.bukkit.GameMode.ADVENTURE || var1.getGameMode() == org.bukkit.GameMode.SURVIVAL) {
         var1.setFlying(false);
         var1.setAllowFlight(false);
      }
   }

   public void showLevel(Player var1) {
      this.plugin.getLevelBarService().show(var1, this.plugin.data().get(var1).xp());
   }

   public void giveLobbyItems(Player var1) {
      if (this.involved(var1)) {
         if (this.plugin.config().getBoolean("settings.lobby.items.enabled", true) && !this.isMatchWorld(var1.getWorld())) {
            ConfigurationSection var2 = this.plugin.menus().getConfigurationSection("lobby-items");
            if (var2 != null) {
               label123: {
                  label122: {
                     this.clearLobbyItems(var1);
                     if (this.mode != null && this.mode.teamSize() > 1) {
                        if (this.state == MatchPhase.COUNTDOWN) {
                           break label122;
                        }

                        if (this.state == MatchPhase.TEAM_SELECT) {
                           break label122;
                        }

                        if (this.state == MatchPhase.PURGING) {
                           break label122;
                        }
                     }

                     boolean var10000 = false;
                     break label123;
                  }

                  boolean var19 = true;
               }

               int var4 = this.plugin.config().getInt("settings.lobby.items.team-slot", 0);
               ItemStack var5 = this.m9(var2, "team");
               if (var5.getType() == Material.PLAYER_HEAD) {
                  var5 = ItemFactory.head(var1, var2.getString("team.name", "TEAM"), var2.getStringList("team.lore"));
                  ItemFactory.tagged(var5, this.plugin.keys().lobby(), "team");
               }

               var1.getInventory().setItem(var4, var5);
               int var6 = (var4 ^ 1) + ((var4 & 1) << 1);

               for (UUID var8 : this.plugin.parties().members(var1.getUniqueId())) {
                  if (!var8.equals(var1.getUniqueId())) {
                     int var15 = this.mode.teamSize();
                     if (var6 < (var4 | var15) + (var4 & var15)) {
                        OfflinePlayer var9 = Bukkit.getOfflinePlayer(var8);
                        String var10 = var9.getName() == null ? "?" : var9.getName();
                        ArrayList var11 = new ArrayList();

                        for (String var13 : var2.getStringList("teammate.lore")) {
                           var11.add(var13.replace("{player}", var10));
                        }

                        ItemStack var18 = ItemFactory.head(var9, var2.getString("teammate.name", "&f{player} &7Teammate").replace("{player}", var10), var11);
                        var1.getInventory().setItem(var6++, ItemFactory.tagged(var18, this.plugin.keys().lobby(), "team"));
                     }
                  }
               }

               if (var2.isConfigurationSection("elytra") && (var1.hasPermission("royale.lobby.elytra") || this.plugin.hud().ranked(var1))) {
                  var5 = this.m9(var2, "elytra");
                  ItemMeta var17 = var5.getItemMeta();
                  if (var17 != null) {
                     var17.setUnbreakable(true);
                     var5.setItemMeta(var17);
                  }

                  var1.getInventory().setChestplate(var5);
               }

               if (this.modeVoteOpen() || this.eventVoteOpen() || this.kitVoteOpen()) {
                  var1.getInventory().setItem(this.plugin.config().getInt("settings.lobby.items.vote-slot", 2), this.m9(var2, "vote"));
               }

               var1.getInventory().setItem(this.plugin.config().getInt("settings.lobby.items.shop-slot", 4), this.m9(var2, "shop"));
               if (var1.hasPermission("royale.host") && this.state == MatchPhase.IDLE) {
                  var1.getInventory().setItem(this.plugin.config().getInt("settings.lobby.items.host-slot", 6), this.m9(var2, "host"));
               }

               var1.getInventory().setItem(this.plugin.config().getInt("settings.lobby.items.stats-slot", 8), this.m9(var2, "stats"));
            }
         }
      }
   }

   private ItemStack m9(ConfigurationSection var1, String var2) {
      Material var3 = ItemFactory.material(var1.getString(var2 + ".material"), Material.PAPER);
      ItemStack var4 = ItemFactory.icon(var3, var1.getString(var2 + ".name", var2), var1.getStringList(var2 + ".lore"));
      return ItemFactory.tagged(var4, this.plugin.keys().lobby(), var2);
   }

   public void clearLobbyItems(Player var1) {
      ItemStack[] var2 = var1.getInventory().getContents();

      for (int var3 = 0; var3 < var2.length; var3++) {
         if (ItemFactory.tag(var2[var3], this.plugin.keys().lobby()) != null) {
            var1.getInventory().setItem(var3, null);
         }
      }
   }

   public void refreshAll() {
      for (Player var2 : Bukkit.getOnlinePlayers()) {
         if (this.involved(var2)) {
            if (!this.isMatchWorld(var2.getWorld())) {
               this.giveLobbyItems(var2);
            }

            this.plugin.hud().refresh(var2);
         }
      }
   }

   public void resetPlayer(Player var1) {
      var1.getInventory().clear();
      var1.getInventory().setArmorContents(new ItemStack[4]);
      var1.getInventory().setItemInOffHand(null);
      var1.setItemOnCursor(null);

      for (PotionEffect var3 : (java.util.Collection<PotionEffect>) (new ArrayList(var1.getActivePotionEffects()))) {
         var1.removePotionEffect(var3.getType());
      }

      if (!var1.isDead()) {
         AttributeInstance var4 = var1.getAttribute(AttributeLookup.maxHealthAttribute());
         var1.setHealth(var4 == null ? 20.0 : var4.getValue());
      }

      var1.setFoodLevel(20);
      var1.setSaturation(20.0F);
      var1.setFireTicks(0);
      var1.setFallDistance(0.0F);
      var1.setExp(0.0F);
      var1.setLevel(0);
      var1.setGliding(false);
      var1.setFlying(false);
      var1.setAllowFlight(false);
      var1.setFlySpeed(0.1F);
      var1.setWalkSpeed(0.2F);
      var1.setArrowsInBody(0);
      this.plugin.glide().stop(var1);
      if (var1.isInsideVehicle()) {
         var1.leaveVehicle();
      }

      var1.setGameMode(org.bukkit.GameMode.SURVIVAL);
   }

   public void sendToHub(Player var1) {
      String var2 = this.plugin.config().getString("settings.hub-server", "");
      if (var2 != null && !var2.isBlank()) {
         try (
            ByteArrayOutputStream var3 = new ByteArrayOutputStream();
            DataOutputStream var4 = new DataOutputStream(var3);
         ) {
            var4.writeUTF("Connect");
            var4.writeUTF(var2);
            var1.sendPluginMessage(this.plugin, "BungeeCord", var3.toByteArray());
         } catch (IOException var11) {
            this.plugin.getLogger().warning("Could not send " + var1.getName() + " to " + var2 + ": " + var11.getMessage());
         }
      }
   }

   public String statusText() {
      String var1 = this.state.name().toLowerCase(Locale.ROOT).replace('_', '-');
      return TextFormat.replace(
         this.plugin.config().getString("hud.status." + var1, this.state.name()),
         "{time}",
         TextFormat.time(this.state == MatchPhase.TEAM_SELECT ? this.teamSelectLeft() : this.countdown)
      );
   }
}
