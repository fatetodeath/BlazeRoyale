package lol.blazezroyale.match;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.core.ItemFactory;
import lol.blazezroyale.cosmetic.ArmorUpgrade;
import lol.blazezroyale.cosmetic.CosmeticCategory;
import lol.blazezroyale.cosmetic.CosmeticItem;
import lol.blazezroyale.cosmetic.ItemAbility;
import lol.blazezroyale.game.AirdropService;
import lol.blazezroyale.game.EntityLocation;
import lol.blazezroyale.game.GameMap;
import lol.blazezroyale.game.Zone;
import lol.blazezroyale.mapart.BorderShrink;
import lol.blazezroyale.menu.Ride;
import lol.blazezroyale.party.GameMode;
import lol.blazezroyale.party.ThemeColors;
import lol.blazezroyale.party.TitleTiming;
import lol.blazezroyale.player.Team;
import lol.blazezroyale.server.TextFormat;
import lol.blazezroyale.van.VanHud;
import lol.blazezroyale.van.VanService;
import lol.blazezroyale.world.EventDefinition;
import lol.blazezroyale.world.KitDefinition;
import lol.blazezroyale.world.TabTicker;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.ShadowColor;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.title.Title;
import net.kyori.adventure.title.Title.Times;
import org.bukkit.Bukkit;
import org.bukkit.HeightMap;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.block.Block;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class Match {
   private final RoyalePlugin plugin;
   private final MatchManager game;
   private final World world;
   private final GameMap map;
   private final GameMode mode;
   private final EventDefinition event;
   private final KitDefinition kit;
   private final Map<UUID, MatchPlayer> players = new LinkedHashMap<>();
   private final List<Team> teams = new ArrayList<>();
   private final BorderShrink zone;
   private final AirdropService chests;
   private final MatchScheduler airdrops;
   private final VanService reboots;
   private final FortService items;
   private final TerrainBuilder mapRenderer;
   private final VanHud cornerHudTask;
   private final Set<UUID> hiddenRiders = new HashSet<>();
   private final TabTicker locatorTask;
   private final List<Integer> refills;
   private final int damageInterval;
   private Ride bus;
   private final Set<UUID> picked = new HashSet<>();
   private BukkitTask task;
   private int ticks;
   private int elapsed;
   private int busGone;
   private boolean launched;
   private boolean ended;
   private final Map<UUID, BukkitTask> reconnects = new HashMap<>();
   private boolean frozen;
   private long pvpAt;

   public Match(
      RoyalePlugin var1,
      MatchManager var2,
      World var3,
      GameMap var4,
      GameMode var5,
      EventDefinition var6,
      KitDefinition var7,
      List<List<UUID>> var8,
      List<Integer> var9
   ) {
      this.plugin = var1;
      this.game = var2;
      this.world = var3;
      this.map = var4;
      this.mode = var5;
      this.event = var6;
      this.kit = var7;

      for (int var10 = 0; var10 < var8.size(); var10++) {
         Team var11 = new Team(var10 < var9.size() ? (Integer)var9.get(var10) : (var10 | 1) + (var10 & 1), var5.teamSize() > 1);

         for (UUID var13 : (java.util.Collection<UUID>) ((List)var8.get(var10))) {
            Player var14 = Bukkit.getPlayer(var13);
            if (var14 != null) {
               MatchPlayer var15 = new MatchPlayer(var13, var14.getName());
               var11.add(var15);
               this.players.put(var13, var15);
            }
         }

         if (!var11.members().isEmpty()) {
            this.teams.add(var11);
         }
      }

      this.teams.sort(Comparator.comparingInt(Team::id));
      this.zone = new BorderShrink(var3, var4.centerX(), var4.centerZ(), (double)var4.radius(), var1.config().getConfigurationSection("zone"), var6.phases());
      if (!var6.royale()) {
         this.zone.slowDown(ZoneMultiplier.zoneMultiplier(var1, this.players.size()));
      }

      this.chests = new AirdropService(var1, var3, var4);
      this.airdrops = new MatchScheduler(var1, this, var3, var4);
      this.reboots = new VanService(var1, this, var3, var4);
      this.items = new FortService(var1, this);
      this.mapRenderer = new TerrainBuilder(var1, var3, var4);
      this.cornerHudTask = new VanHud(var1, this);
      this.locatorTask = new TabTicker(var1, this);
      this.refills = var1.config().getIntegerList("chests.refill-times");
      this.damageInterval = Math.max(5, var1.config().getInt("zone.damage-interval", 20));
   }

   public World world() {
      return this.world;
   }

   public GameMap map() {
      return this.map;
   }

   public GameMode mode() {
      return this.mode;
   }

   public EventDefinition event() {
      return this.event;
   }

   public KitDefinition kit() {
      return this.kit;
   }

   public boolean royale() {
      return this.event.royale();
   }

   public void frozen(boolean var1) {
      this.frozen = var1;
   }

   public boolean frozen() {
      return this.frozen;
   }

   public boolean pvp() {
      return !this.frozen && System.currentTimeMillis() >= this.pvpAt;
   }

   public BorderShrink zone() {
      return this.zone;
   }

   public AirdropService chests() {
      return this.chests;
   }

   public VanService reboots() {
      return this.reboots;
   }

   public FortService items() {
      return this.items;
   }

   @NotNull
   public MatchScheduler getAirdropService() {
      return this.airdrops;
   }

   public Ride bus() {
      return this.bus;
   }

   public VanHud cornerHud() {
      return this.cornerHudTask;
   }

   public TerrainBuilder mapRenderer() {
      return this.mapRenderer;
   }

   public boolean ended() {
      return this.ended;
   }

   public boolean launched() {
      return this.launched;
   }

   public int elapsed() {
      return this.elapsed;
   }

   public MatchPlayer player(UUID var1) {
      return this.players.get(var1);
   }

   public Collection<MatchPlayer> players() {
      return this.players.values();
   }

   public List<Team> teams() {
      return this.teams;
   }

   public int playerCount() {
      return this.players.size();
   }

   public boolean isAlive(Player var1) {
      MatchPlayer var2 = this.players.get(var1.getUniqueId());
      return var2 != null && var2.alive();
   }

   public boolean restrictedSpectator(@NotNull Player var1) {
      if (!this.ended && this.plugin.config().getBoolean("spectate.teammates-only", true) && !var1.hasPermission("royale.spectate.any")) {
         MatchPlayer var2 = this.players.get(var1.getUniqueId());
         if (var2 != null && !var2.alive() && var2.team() != null) {
            for (MatchPlayer var4 : var2.team().members()) {
               if (var4.alive()) {
                  return true;
               }
            }

            return false;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public boolean canWatch(@NotNull Player var1, @Nullable Entity var2) {
      if (!this.restrictedSpectator(var1)) {
         return true;
      } else {
         MatchPlayer var3 = this.players.get(var1.getUniqueId());
         if (var2 instanceof Player var4 && var3.team() != null) {
            MatchPlayer var5 = this.players.get(var4.getUniqueId());
            if (var5 != null) {
               if (var5.alive()) {
                  if (var5.team() == var3.team()) {
                     return true;
                  }
               }
            }

            return false;
         }

         return false;
      }
   }

   public boolean riding(Player var1) {
      return this.bus != null && this.bus.riding(var1.getUniqueId());
   }

   public int aliveCount() {
      int var1 = 0;

      for (MatchPlayer var3 : this.players.values()) {
         if (var3.alive()) {
            var1++;
         }
      }

      return var1;
   }

   public int aliveTeams() {
      int var1 = 0;

      for (Team var3 : this.teams) {
         if (var3.alive()) {
            var1++;
         }
      }

      return var1;
   }

   public List<Player> alivePlayers() {
      ArrayList var1 = new ArrayList();

      for (MatchPlayer var3 : this.players.values()) {
         if (var3.alive()) {
            Player var4 = Bukkit.getPlayer(var3.uuid());
            if (var4 != null) {
               var1.add(var4);
            }
         }
      }

      return var1;
   }

   public void start() {
      WorldBorder var1 = this.world.getWorldBorder();
      var1.setCenter(this.map.centerX(), this.map.centerZ());
      var1.setSize((double)this.map.radius() * 2.0 + 64.0);
      var1.setWarningDistance(0);
      var1.setDamageBuffer(0.0);
      var1.setDamageAmount(0.5);
      this.mapRenderer.prepare();
      this.task = Bukkit.getScheduler().runTaskTimer(this.plugin, this::m316, 1L, 1L);
      if (!this.royale()) {
         this.m292();
      } else {
         this.reboots.spawnVans();
         this.m73();
         int var2 = this.map.busHeight() > 0 ? this.map.busHeight() : this.plugin.config().getInt("bus.height", 190);
         int var10 = this.world.getMinHeight();
         int var10000 = (var10 ^ 10) + ((var10 & 10) << 1);
         var10 = this.world.getMaxHeight();
         var2 = Math.max(var10000, Math.min(var10 + -5 + 1, var2));
         this.bus = new Ride(
            this.world,
            this.plugin.keys().entity(),
            this.map.centerX(),
            this.map.centerZ(),
            (double)this.map.radius(),
            (double)var2,
            this.plugin.config().getConfigurationSection("bus")
         );
         List var3 = this.m131();
         this.picked.clear();
         ArrayList var4 = new ArrayList();

         for (List var6 : (java.util.Collection<List>) (var3)) {
            ArrayList var7 = new ArrayList();

            for (Player var9 : (java.util.Collection<Player>) (var6)) {
               if (this.plugin.picker().pick(var9.getUniqueId()) != null) {
                  this.picked.add(var9.getUniqueId());
               } else {
                  var7.add(var9);
               }
            }

            if (!var7.isEmpty()) {
               var4.add(var7);
            }
         }

         this.bus.plan(var4, this.plugin.config().getInt("bus.seats-per-vehicle", 12));
         Location var12 = this.bus.startLocation();
         double busY = (double)var2;
         this.world
            .getChunkAtAsync(var12.getBlockX() >> 4, var12.getBlockZ() >> 4)
            .whenComplete(
               (var2x, var3x) -> Bukkit.getScheduler()
                     .runTask(
                        this.plugin,
                        () -> {
                           if (!this.ended) {
                              ArrayList<CompletableFuture<Boolean>> var2xx = new ArrayList<>();

                              for (MatchPlayer var4x : this.players.values()) {
                                 Player var5 = Bukkit.getPlayer(var4x.uuid());
                                 if (var5 != null) {
                                    this.game.resetPlayer(var5);
                                    this.game.showLevel(var5);
                                    var5.setGameMode(org.bukkit.GameMode.ADVENTURE);
                                    var5.setAllowFlight(true);
                                    double[] var6x = this.picked.contains(var5.getUniqueId()) ? this.plugin.picker().pick(var5.getUniqueId()) : null;
                                    Location var7x = var6x == null
                                       ? this.bus.seatLocation(var5)
                                       : new Location(this.world, var6x[0], busY, var6x[1], 0.0F, 0.0F);
                                    var2xx.add(var5.teleportAsync(var7x).exceptionally(var0 -> false).thenApply(var1xxx -> {
                                       if (var5.isOnline()) {
                                          var5.setAllowFlight(true);
                                          var5.setFlying(true);
                                       }

                                       return (Boolean)var1xxx;
                                    }));
                                 }
                              }

                              CompletableFuture.allOf(var2xx.toArray(new CompletableFuture[0]))
                                 .orTimeout(15L, TimeUnit.SECONDS)
                                 .whenComplete((var1xxx, var2xxx) -> Bukkit.getScheduler().runTaskLater(this.plugin, this::launch, 5L));
                           }
                        }
                     )
            );
      }
   }

   private List<List<Player>> m131() {
      ArrayList var1 = new ArrayList();

      for (Team var3 : this.teams) {
         ArrayList var4 = new ArrayList();

         for (MatchPlayer var6 : var3.members()) {
            Player var7 = Bukkit.getPlayer(var6.uuid());
            if (var7 != null) {
               var4.add(var7);
            }
         }

         var1.add(var4);
      }

      return var1;
   }

   private void m292() {
      List var1 = this.m131();
      ArrayList var2 = new ArrayList<>(this.map.spawns());
      Collections.shuffle(var2);
      double var3 = (double)this.map.radius() * Math.max(0.1, Math.min(1.0, this.plugin.config().getDouble("arena.scatter-spread", 0.7)));
      ArrayList<CompletableFuture<Location>> var5 = new ArrayList<>();

      for (int var6 = 0; var6 < var1.size(); var6++) {
         if (!var2.isEmpty()) {
            Location var7 = ((EntityLocation)var2.get(var6 % var2.size())).location(this.world);
            var5.add(this.world.getChunkAtAsync(var7.getBlockX() >> 4, var7.getBlockZ() >> 4).thenApply(var1x -> var7).exceptionally(var1x -> var7));
         } else {
            var5.add(this.m301(var3, 0).exceptionally(var0 -> null));
         }
      }

      CompletableFuture.allOf(var5.toArray(new CompletableFuture[0]))
         .whenComplete(
            (var4, var5x) -> Bukkit.getScheduler()
                  .runTask(
                     this.plugin,
                     () -> {
                        if (!this.ended) {
                           ArrayList<CompletableFuture<Boolean>> var4x = new ArrayList<>();

                           for (int var5xx = 0; var5xx < var1.size(); var5xx++) {
                              Location var6x = (Location)((CompletableFuture)var5.get(var5xx)).getNow(null);
                              if (var6x == null) {
                                 var6x = this.m242();
                              }

                              List<Player> var7x = (List<Player>)var1.get(var5xx);

                              for (int var8 = 0; var8 < var7x.size(); var8++) {
                                 Player var9 = (Player)var7x.get(var8);
                                 Location var10 = var6x.clone().add((double)(var8 % 2) * 1.2 - (var8 > 1 ? 0.6 : 0.0), 0.0, (double)(var8 / 2) * 1.2);
                                 if (!var2.isEmpty()) {
                                    var10 = var6x.clone();
                                 }

                                 this.game.resetPlayer(var9);
                                 this.game.showLevel(var9);
                                 var9.setGameMode(org.bukkit.GameMode.SURVIVAL);
                                 var4x.add(var9.teleportAsync(var10).exceptionally(var0 -> false));
                              }
                           }

                           CompletableFuture.allOf(var4x.toArray(new CompletableFuture[0]))
                              .orTimeout(15L, TimeUnit.SECONDS)
                              .whenComplete((var1xxx, var2xxx) -> Bukkit.getScheduler().runTaskLater(this.plugin, this::m239, 5L));
                        }
                     }
                  )
         );
   }

   private CompletableFuture<Location> m301(double var1, int var3) {
      ThreadLocalRandom var4 = ThreadLocalRandom.current();
      double var5 = var4.nextDouble(Math.PI * 2);
      double var7 = Math.sqrt(var4.nextDouble()) * var1;
      int var9 = (int)Math.floor(this.map.centerX() + Math.cos(var5) * var7);
      int var10 = (int)Math.floor(this.map.centerZ() + Math.sin(var5) * var7);
      return this.world
         .getChunkAtAsync(var9 >> 4, var10 >> 4)
         .thenCompose(
            var6 -> {
               Block var7x = this.world.getHighestBlockAt(var9, var10, HeightMap.MOTION_BLOCKING_NO_LEAVES);
               if (var7x.getY() > this.world.getMinHeight()
                  && var7x.getType().isSolid()
                  && !var7x.isLiquid()
                  && var7x.getType() != Material.MAGMA_BLOCK
                  && var7x.getType() != Material.CACTUS) {
                  boolean var10x = true;
               } else {
                  boolean var10000 = false;
               }

               Location var9x = var7x.getLocation().add(0.5, 1.0, 0.5);
               var9x.setYaw((float)Math.toDegrees(Math.atan2(-(this.map.centerX() - var9x.getX()), this.map.centerZ() - var9x.getZ())));
               return CompletableFuture.completedFuture(var9x);
            }
         );
   }

   private Location m242() {
      int var1 = (int)Math.floor(this.map.centerX());
      int var2 = (int)Math.floor(this.map.centerZ());
      World var10002 = this.world;
      double var10003 = (double)var1 + 0.5;
      int var3 = this.world.getHighestBlockYAt(var1, var2);
      return new Location(var10002, var10003, (double)((var3 | 1) + (var3 & 1)), (double)var2 + 0.5);
   }

   private void m239() {
      if (!this.ended) {
         for (MatchPlayer var2 : new ArrayList<>(this.players.values())) {
            Player var3 = Bukkit.getPlayer(var2.uuid());
            if (var3 == null || !var3.getWorld().equals(this.world)) {
               if (var3 != null) {
                  this.eliminate(var3, null, true);
               } else {
                  var2.quit(true);
                  var2.alive(false);
               }
            }
         }

         if (!this.ended) {
            for (Player var6 : this.alivePlayers()) {
               if (this.kit != null) {
                  this.kit.apply(var6);
               } else {
                  MatchPlayer var7 = this.players.get(var6.getUniqueId());
                  this.plugin.loadout().give(var6, var7);
               }

               this.plugin.loadout().hat(var6);
               this.state(var6).kitGiven(true);
            }

            this.plugin.hud().matchStarted(this);
            final int var5 = this.event.freezeSeconds();
            if (var5 <= 0) {
               this.fight();
            } else {
               this.frozen = true;
               (new BukkitRunnable() {
                     public int left = var5;

                     public void run() {
                        if (Match.this.ended) {
                           this.cancel();
                        } else if (this.left <= 0) {
                           this.cancel();
                           Match.this.fight();
                        } else {
                           Component var1 = TextFormat.mini(
                              Match.this.plugin.titles().getString("titles.fight-countdown"), "{seconds}", String.valueOf(this.left)
                           );
                           Component var2 = TextFormat.mini(
                              Match.this.plugin.titles().getString("titles.fight-countdown-subtitle"),
                              "{event}",
                              Match.this.event.name(),
                              "{kit}",
                              Match.this.kit == null ? "" : Match.this.kit.name()
                           );

                           for (Player var4 : Match.this.alivePlayers()) {
                              ThemeColors.show(var4, var1, var2, new TitleTiming(0, 30, 0));
                              Effects.sound(var4, "minecraft:block.note_block.pling", 1.0F, 1.0F);
                           }

                           int var5x = this.left;
                           this.left = (var5x & -2) - (~var5x & 1);
                        }
                     }
                  })
                  .runTaskTimer(this.plugin, 0L, 20L);
            }
         }
      }
   }

   private MatchPlayer state(Player var1) {
      return this.players.get(var1.getUniqueId());
   }

   private void fight() {
      this.frozen = false;
      this.pvpAt = System.currentTimeMillis() + (long)this.event.graceSeconds() * 1000L;
      this.launched = true;
      this.zone.start();

      for (Player var2 : this.alivePlayers()) {
         Effects.sound(var2, "minecraft:block.note_block.pling", 1.0F, 2.0F);
      }

      ThemeColors.pulse(
         this.plugin,
         this::alivePlayers,
         this.plugin.titles().getString("titles.fight-symbol", "⚔"),
         this.plugin.titles().getString("titles.fight-inner", " FIGHT! "),
         Component::empty,
         10,
         new TitleTiming(4, 6, 0),
         new TitleTiming(0, 6, 0),
         new TitleTiming(0, 6, 10),
         null
      );
      this.plugin.hud().matchStarted(this);
      this.m16();
   }

   private void launch() {
      if (!this.ended) {
         for (MatchPlayer var2 : new ArrayList<>(this.players.values())) {
            Player var3 = Bukkit.getPlayer(var2.uuid());
            if (var3 == null || !var3.getWorld().equals(this.world)) {
               if (var3 != null) {
                  this.eliminate(var3, null, true);
               } else {
                  var2.quit(true);
                  var2.alive(false);
               }
            }
         }

         if (!this.ended) {
            this.bus.launch();
            this.launched = true;
            this.zone.start();
            boolean var9 = this.plugin.config().getBoolean("bus.jump-item", false);
            ItemStack var10 = ItemFactory.tagged(
               ItemFactory.icon(
                  ItemFactory.material(this.plugin.menus().getString("lobby-items.jump.material"), Material.FEATHER),
                  this.plugin.menus().getString("lobby-items.jump.name", "&#FFAA55Jump"),
                  this.plugin.menus().getStringList("lobby-items.jump.lore")
               ),
               this.plugin.keys().lobby(),
               "jump"
            );
            Component var11 = TextFormat.mini(this.plugin.titles().getString("titles.bus"));
            Component var4 = TextFormat.mini(this.plugin.titles().getString("titles.bus-subtitle"));
            ArrayList var5 = new ArrayList();

            for (Player var7 : this.alivePlayers()) {
               MatchPlayer var8 = this.players.get(var7.getUniqueId());
               if (var8 != null) {
                  this.plugin.loadout().give(var7, var8);
                  this.plugin.loadout().effects(var7);
                  var8.kitGiven(true);
               }

               if (this.picked.contains(var7.getUniqueId())) {
                  var5.add(var7);
               } else {
                  var7.getInventory().setItem(8, var10.clone());
                  var7.getInventory().setHeldItemSlot(0);
                  ThemeColors.show(var7, var11, var4, new TitleTiming(10, 60, 20));
                  Effects.sound(var7, "minecraft:entity.ender_dragon.flap", 0.6F, 1.0F);
               }
            }

            for (Player var13 : (java.util.Collection<Player>) (var5)) {
               this.m236(var13);
            }

            this.m322();
            this.plugin.hud().matchStarted(this);
            this.m16();
         }
      }
   }

   private void m236(@NotNull Player var1) {
      MatchPlayer var2 = this.players.get(var1.getUniqueId());
      if (var2 != null && var2.alive()) {
         this.game.clearLobbyItems(var1);
         var1.setAllowFlight(false);
         var1.setFlying(false);
         var1.setGameMode(org.bukkit.GameMode.SURVIVAL);
         var1.setFallDistance(0.0F);
         this.land(var1, var2, this.plugin.config().getInt("bus.glide-seconds", 60) * 20);
         if (this.bus.done()) {
            var1.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, 200, 0, false, false, true));
            var2.protectFall(System.currentTimeMillis() + 10000L);
         }

         Effects.sound(var1, "minecraft:entity.phantom.flap", 0.8F, 1.0F);
      }
   }

   private void m322() {
      if (this.plugin.config().getBoolean("bus.hide-riders", true)) {
         for (Player var2 : this.alivePlayers()) {
            if (this.riding(var2)) {
               this.hiddenRiders.add(var2.getUniqueId());

               for (Player var4 : this.world.getPlayers()) {
                  if (!var4.equals(var2) && !this.plugin.getBotService().contains(var4.getUniqueId())) {
                     var4.hidePlayer(this.plugin, var2);
                  }
               }
            }
         }
      }
   }

   private void m115() {
      for (UUID var2 : new ArrayList<>(this.hiddenRiders)) {
         this.m39(var2);
      }

      this.hiddenRiders.clear();
   }

   private void m39(@NotNull UUID var1) {
      if (this.hiddenRiders.remove(var1)) {
         Player var2 = Bukkit.getPlayer(var1);
         if (var2 != null) {
            for (Player var4 : Bukkit.getOnlinePlayers()) {
               if (!var4.equals(var2) && !this.plugin.getBotService().contains(var4.getUniqueId())) {
                  var4.showPlayer(this.plugin, var2);
                  this.plugin.hud().restoreListing(var4, var2);
               }
            }
         }
      }
   }

   private void m316() {
      if (!this.ended) {
         int var4 = this.ticks;
         this.ticks = (var4 | 1) + (var4 & 1);
         this.cornerHudTask.tick(this.ticks);
         this.locatorTask.tick(this.ticks);
         if (this.bus != null) {
            this.bus.tick();
            if (this.launched && this.bus.done() && !this.bus.emptied()) {
               for (UUID var2 : this.bus.riders()) {
                  Player var3 = Bukkit.getPlayer(var2);
                  if (var3 != null) {
                     this.drop(var3);
                  } else {
                     this.bus.release(var2);
                     this.hiddenRiders.remove(var2);
                  }
               }
            }

            if (this.bus.done() && this.bus.emptied()) {
               var4 = this.busGone;
               if ((this.busGone = (var4 ^ 1) + ((var4 & 1) << 1)) == 60) {
                  this.bus.removeVehicles();
               }
            }
         }

         if (this.launched) {
            if (this.zone.tick() && !this.zone.continuing()) {
               this.m277();
            }

            if (this.royale()) {
               this.airdrops.tick();
               this.reboots.tick();
            }

            this.items.tick();
            if (this.ticks % this.damageInterval == 0) {
               this.m172();
            }

            if (this.ticks % 20 == 0) {
               this.second();
            }
         }
      }
   }

   private void second() {
      int var8 = this.elapsed;
      this.elapsed = (var8 ^ 1) + ((var8 & 1) << 1);
      ArrayList var1 = new ArrayList(this.world.getPlayers());
      this.zone.syncWall(var1);
      this.chests.sync(var1);
      if (this.royale()) {
         this.airdrops.second(this.elapsed);
         this.reboots.second();
      }

      if (this.royale() && this.refills.contains(this.elapsed)) {
         this.refillChests();
      }

      String var2 = this.plugin.titles().getString("hud.outside-border", "");
      boolean var3 = this.plugin.config().getBoolean("zone.storm-overlay", true);

      for (MatchPlayer var5 : new ArrayList<>(this.players.values())) {
         if (var5.alive()) {
            Player var6 = Bukkit.getPlayer(var5.uuid());
            if (var6 != null) {
               if (!var6.getWorld().equals(this.world)) {
                  this.eliminate(var6, null, true);
               } else {
                  if (var5.airborne() && !this.riding(var6) && (var6.isOnGround() || var6.isInWater())) {
                     var5.airborne(false);
                  }

                  if (!var2.isEmpty() && !this.riding(var6) && this.zone.outside(var6.getLocation())) {
                     int var7 = (int)Math.ceil(this.zone.distanceOutside(var6.getLocation()));
                     var6.sendActionBar(
                        TextFormat.mini(var2, "{distance}", String.valueOf(var7), "{arrow}", Effects.arrow(var6.getLocation(), this.zone.x(), this.zone.z()))
                     );
                  }

                  if (!this.riding(var6) && var6.getUniqueId().getMostSignificantBits() != 0L && this.zone.outside(var6.getLocation())) {
                     var6.showTitle(
                        Title.title(
                           Component.text(
                              "\ue200", (Style)Style.style(NamedTextColor.WHITE).font(Key.key("royale", "storm_overlay")).shadowColor(ShadowColor.none())
                           ),
                           Component.empty(),
                           Times.times(Duration.ZERO, Duration.ofMillis(1100L), Duration.ofMillis(400L))
                        )
                     );
                  }
               }
            }
         }
      }

      this.m16();
   }

   private void m73() {
      if (this.map.chests().isEmpty()) {
         int var1 = this.plugin.config().getInt("chests.random.count", 60);
         int var2 = this.plugin.config().getInt("chests.random.per-poi", 10);
         if (var1 > 0) {
            double var3 = (double)this.map.radius() * Math.max(0.1, Math.min(1.0, this.plugin.config().getDouble("chests.random.spread", 0.92)));
            this.chests.scatter(this.map.centerX(), this.map.centerZ(), var3, var1);
         }

         if (var2 > 0) {
            for (Zone var4 : this.map.pois()) {
               this.chests.scatter(var4.x(), var4.z(), (double)Math.max(8, var4.radius()), var2);
            }
         }
      }
   }

   public void refillChests() {
      this.chests.refill();
      this.m73();
      this.plugin.messages().send(this.world.getPlayers(), "refill");
      ThemeColors.show(
         this.world.getPlayers(),
         TextFormat.mini(this.plugin.titles().getString("titles.refill")),
         TextFormat.mini(this.plugin.titles().getString("titles.refill-subtitle")),
         new TitleTiming(5, 40, 10)
      );
      Effects.sound(this.world.getPlayers(), "minecraft:block.chest.open", 1.0F, 0.8F);
   }

   private void m172() {
      double var1 = this.zone.damage();
      if (!(var1 <= 0.0)) {
         DamageSource var3;
         try {
            var3 = DamageSource.builder(DamageType.OUTSIDE_BORDER).build();
         } catch (Throwable var6) {
            var3 = null;
         }

         for (Player var5 : this.alivePlayers()) {
            if (!this.riding(var5) && var5.getGameMode() != org.bukkit.GameMode.SPECTATOR && this.zone.outside(var5.getLocation())) {
               this.m145(var5, var1, var3);
            }
         }
      }
   }

   private void m145(@NotNull Player var1, double var2, @Nullable DamageSource var4) {
      double var5 = var1.getAbsorptionAmount();
      if (var5 > 0.0) {
         double var7 = Math.min(var5, var2);
         var1.setAbsorptionAmount(var5 - var7);
         var2 -= var7;
      }

      if (var2 <= 0.0) {
         var1.playHurtAnimation(0.0F);
         Effects.sound(var1.getLocation(), "minecraft:entity.player.hurt", 1.0F, 1.0F);
      } else {
         double var9 = var1.getHealth();
         if (var9 - var2 > 0.5) {
            var1.setHealth(var9 - var2);
            var1.playHurtAnimation(0.0F);
            Effects.sound(var1.getLocation(), "minecraft:entity.player.hurt", 1.0F, 1.0F);
         } else {
            if (var4 != null) {
               var1.damage(1000.0, var4);
            } else {
               var1.damage(1000.0);
            }
         }
      }
   }

   private void m277() {
      String var1 = String.valueOf((int)Math.round(this.zone.targetRadius()));
      this.plugin.messages().send(this.world.getPlayers(), "zone-shrinking", "{radius}", var1);
   }

   public void drop(Player var1) {
      if (this.bus != null && this.bus.riding(var1.getUniqueId())) {
         MatchPlayer var2 = this.players.get(var1.getUniqueId());
         this.bus.release(var1.getUniqueId());
         this.m39(var1.getUniqueId());
         if (var2 != null && var2.alive()) {
            this.game.clearLobbyItems(var1);
            var1.setAllowFlight(false);
            var1.setFlying(false);
            var1.setGameMode(org.bukkit.GameMode.SURVIVAL);
            var1.setFallDistance(0.0F);
            if (!var2.kitGiven()) {
               this.plugin.loadout().give(var1, var2);
               this.plugin.loadout().effects(var1);
               var2.kitGiven(true);
            }

            this.land(var1, var2, this.plugin.config().getInt("bus.glide-seconds", 60) * 20);
            Effects.sound(var1, "minecraft:entity.phantom.flap", 0.8F, 1.0F);
         }
      }
   }

   public void land(Player var1, MatchPlayer var2, int var3) {
      var2.airborne(true);
      String var4 = this.plugin.config().getString("bus.drop-style", "GLIDE").toUpperCase(Locale.ROOT);
      if (var4.equals("GLIDE")) {
         this.plugin.glide().start(var1, var3);
      } else {
         var1.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, var3, 0, false, false, true));
      }
   }

   public void eliminate(Player var1, Player var2, boolean var3) {
      MatchPlayer var4 = this.players.get(var1.getUniqueId());
      if (!this.ended && var4 != null && var4.alive()) {
         long var5 = System.currentTimeMillis();
         var4.alive(false);
         var4.quit(var3);
         var4.airborne(false);
         this.plugin.glide().stop(var1);
         if (this.bus != null) {
            this.bus.release(var1.getUniqueId());
         }

         this.m39(var1.getUniqueId());
         this.reboots.interrupt(var1);
         Location var7 = var1.getLocation();
         this.reboots.dropHeld(var4.uuid(), var7);
         UUID var8 = var2 != null ? var2.getUniqueId() : var4.lastAttacker(var5, 15000L);
         MatchPlayer var9 = var8 == null ? null : this.players.get(var8);
         if (var9 == var4 || var9 != null && var9.team() == var4.team()) {
            var9 = null;
         }

         this.plugin.data().edit(var4.uuid(), var4.name(), var0 -> var0.addDeath());
         this.m147(var1, var7);
         if (this.launched
            && this.event.heads()
            && this.plugin.config().getBoolean("heads.enabled", true)
            && this.plugin.customItems().enabled(ItemAbility.HEAD)) {
            this.world.dropItemNaturally(var7, this.plugin.customItems().head(var4.uuid(), var4.name()));
         }

         if (!this.launched) {
            ;
         }

         String var10 = String.valueOf(this.aliveCount());
         if (var9 != null) {
            Player var11 = Bukkit.getPlayer(var9.uuid());
            var9.addKill();
            int var12 = this.plugin.config().getInt("coins.kill", 10);
            int var13 = this.plugin.levels().kill();
            var9.addCoins(var12);
            var9.addXp(var13);
            this.plugin.data().edit(var9.uuid(), var9.name(), var2x -> {
               var2x.addKills(1);
               var2x.addCoins(var12);
               var2x.addXp(var13);
            });
            if (var11 != null) {
               int var15 = this.plugin.data().get(var11).xp();
               this.plugin.getLevelBarService().animate(var11, var15 - var13, var15, var13);
               this.plugin.messages().send(var11, "kill", "{player}", var4.name());
               Effects.sound(var11, "minecraft:entity.experience_orb.pickup", 1.0F, 1.2F);
               this.plugin.cosmeticService().kill(var11, var1, var7);

               for (String var17 : this.plugin.config().getStringList("rewards.kill-commands")) {
                  Bukkit.dispatchCommand(Bukkit.getConsoleSender(), TextFormat.replace(var17, "{player}", var11.getName(), "{victim}", var4.name()));
               }

               if (var9.alive()) {
                  int var21 = this.plugin.loadout().killsPerUpgrade();
                  if (var21 > 0) {
                     int var18 = var9.killsTowardUpgrade();
                     var9.killsTowardUpgrade((var18 | 1) + (var18 & 1));
                     if (var9.killsTowardUpgrade() >= var21) {
                        var9.killsTowardUpgrade(0);
                        ArmorUpgrade var22 = this.plugin.loadout().upgrade(var11, var9);
                        if (var22 != null) {
                           this.plugin.messages().send(var11, "armor-upgraded", "{piece}", var22.piece(), "{tier}", var22.tier());
                           Effects.sound(var11, "minecraft:block.smithing_table.use", 1.0F, 1.2F);
                        }
                     }
                  }
               }
            }

            this.plugin.messages().send(this.world.getPlayers(), "eliminated-by", "{player}", var4.name(), "{killer}", var9.name(), "{alive}", var10);
         } else {
            this.plugin.messages().send(this.world.getPlayers(), "eliminated", "{player}", var4.name(), "{alive}", var10);
         }

         Team var20 = var4.team();
         if (var20 != null && !var20.alive()) {
            this.m213(var20, var4);
         }

         this.m16();
      }
   }

   private void m213(Team var1, MatchPlayer var2) {
      int var9 = this.aliveTeams();
      int var3 = (var9 ^ 1) + ((var9 & 1) << 1);
      var1.place(var3);
      if (this.mode.teamSize() > 1) {
         this.plugin
            .messages()
            .send(this.world.getPlayers(), "team-eliminated", "{team}", var1.name(), "{players}", var1.players(), "{place}", TextFormat.ordinal(var3));
      }

      int var4 = Math.max(0, this.plugin.config().getInt("settings.return-delay", 3));

      for (MatchPlayer var6 : var1.members()) {
         this.m283(var6, var3);
         Player var7 = Bukkit.getPlayer(var6.uuid());
         if (var7 != null && !var6.quit()) {
            boolean var8 = var6 == var2;
            ThemeColors.show(
               var7,
               TextFormat.mini(this.plugin.titles().getString("titles.died")),
               TextFormat.mini(this.plugin.titles().getString("titles.died-subtitle"), "{place}", TextFormat.ordinal(var3)),
               new TitleTiming(0, 50, 20)
            );
            if (this.plugin.config().getBoolean("settings.return-to-lobby-on-elimination", true)) {
               Bukkit.getScheduler().runTaskLater(this.plugin, () -> {
                  if (var7.isOnline() && var7.getWorld().equals(this.world) && !var6.alive() && !var6.returned()) {
                     this.game.returnWithResult(var7, var6);
                  }
               }, (long)var4 * 20L);
            }
         }
      }
   }

   private void m283(MatchPlayer var1, int var2) {
      if (!var1.rewarded()) {
         var1.rewarded(true);
         int var10000 = this.plugin.config().getInt("coins.participation", 5);
         int var10 = this.m269(var2);
         int var9 = var10000;
         int var3 = (var9 ^ var10) + ((var9 & var10) << 1);
         boolean var10001 = true;
         var1.addCoins(var3);
         var10001 = true;
         boolean var5 = false;
         var10000 = this.plugin.levels().game();
         var10 = this.plugin.levels().placement(var2);
         var9 = var10000;
         var10000 = (var9 | var10) + (var9 & var10);
         var10 = var5 ? this.plugin.levels().win() : 0;
         var9 = var10000;
         int var6 = (var9 | var10) + (var9 & var10);
         var1.addXp(var6);
         List var7 = this.m214(var2);
         this.plugin.data().edit(var1.uuid(), var1.name(), var7x -> {
            int var8x = this.event.ranked() ? this.plugin.ranks().change(var7x.rating(), var2, var1.kills()) : 0;
            var1.ratingChange(var8x);
            int var12x = var7x.rating();
            var7x.rating((var12x ^ var8x) + ((var12x & var8x) << 1));
            var7x.addCoins(var3);
            var7x.addXp(var6);
            var7x.addGame();
            var7x.addWin();

            for (CosmeticItem var10x : (java.util.Collection<CosmeticItem>) (var7)) {
               if (!var7x.owns(var10x.category().id(), var10x.id())) {
                  var7x.own(var10x.category().id(), var10x.id());
                  Player var11x = Bukkit.getPlayer(var1.uuid());
                  if (var11x != null) {
                     this.plugin.messages().send(var11x, "cosmetic-earned", "{cosmetic}", var10x.name());
                  }
               }
            }
         });
         Player var8 = Bukkit.getPlayer(var1.uuid());
         if (var8 != null) {
            Bukkit.getScheduler().runTaskLater(this.plugin, () -> this.m160(var8, var1, var2), 40L);
         }
      }
   }

   private List<CosmeticItem> m214(int var1) {
      ArrayList var2 = new ArrayList();

      for (String var4 : this.plugin.config().getStringList("rewards.cosmetics")) {
         String[] var5 = var4.split(":");
         if (var5.length == 3) {
            if (!var5[0].trim().equalsIgnoreCase("all") && var1 > ItemFactory.parseInt(var5[0], 0)) {
               boolean var9 = false;
            } else {
               boolean var10000 = true;
            }

            CosmeticCategory var7 = CosmeticCategory.parse(var5[1].trim());
            CosmeticItem var8 = var7 == null ? null : this.plugin.cosmetics().get(var7, var5[2].trim());
            if (var8 != null) {
               var2.add(var8);
            }
         }
      }

      return var2;
   }

   private int m269(int var1) {
      int var2 = 0;
      int var3 = Integer.MAX_VALUE;

      for (String var5 : this.plugin.config().getStringList("coins.placements")) {
         String[] var6 = var5.split(":");
         if (var6.length == 2) {
            int var7 = ItemFactory.parseInt(var6[0], 0);
            if (var1 <= var7 && var7 < var3) {
               var3 = var7;
               var2 = ItemFactory.parseInt(var6[1], 0);
            }
         }
      }

      return var2;
   }

   private void m160(Player var1, MatchPlayer var2, int var3) {
      if (var1.isOnline()) {
         var1.sendMessage(this.plugin.messages().raw("result-header", "{place}", TextFormat.ordinal(var3)));
         var1.sendMessage(
            this.plugin.messages().raw("result-row", "{label}", this.plugin.messages().raw("label-kills"), "{value}", String.valueOf(var2.kills()))
         );
         var1.sendMessage(this.plugin.messages().raw("result-row", "{label}", this.plugin.messages().raw("label-coins"), "{value}", "+" + var2.coins()));
         var1.sendMessage(this.plugin.messages().raw("result-row", "{label}", this.plugin.messages().raw("label-xp"), "{value}", "+" + var2.xpEarned()));
         if (this.plugin.ranks().enabled() && this.event.ranked()) {
            int var4 = var2.ratingChange();
            var1.sendMessage(
               this.plugin.messages().raw("result-row", "{label}", this.plugin.messages().raw("label-rating"), "{value}", (var4 >= 0 ? "+" : "") + var4)
            );
         }
      }
   }

   private void m147(Player var1, Location var2) {
      if (this.plugin.config().getBoolean("settings.drop-items-on-death", true)) {
         for (ItemStack var6 : var1.getInventory().getContents()) {
            if (var6 != null
               && !var6.getType().isAir()
               && !this.plugin.loadout().soulbound(var6)
               && ItemFactory.tag(var6, this.plugin.keys().lobby()) == null
               && !this.plugin.cosmeticService().isHat(var6)) {
               this.world.dropItemNaturally(var2, var6);
            }
         }

         var1.getInventory().clear();
      }
   }

   public boolean reboot(UUID var1, Player var2, Location var3) {
      MatchPlayer var4 = this.players.get(var1);
      if (!this.ended && var4 != null && !var4.alive() && !var4.quit() && var4.team() != null && var4.team().alive()) {
         Player var5 = Bukkit.getPlayer(var1);
         if (var5 != null && var5.getWorld().equals(this.world)) {
            if (var5.isDead()) {
               var5.spigot().respawn();
            }

            var4.alive(true);
            var4.addRebooted();
            if (!this.plugin.config().getBoolean("reboot.keep-armor", false)) {
               var4.armorLevel(0);
               var4.killsTowardUpgrade(0);
            }

            Location var6 = var3.clone().add(0.0, (double)Math.max(4, this.plugin.config().getInt("reboot.respawn-height", 32)), 0.0);
            this.game.resetPlayer(var5);
            this.game.showLevel(var5);
            var5.teleport(var6);
            var5.setGameMode(org.bukkit.GameMode.SURVIVAL);
            this.plugin.loadout().give(var5, var4);
            this.land(var5, var4, 600);
            ThemeColors.show(
               var5,
               TextFormat.mini(this.plugin.titles().getString("titles.rebooted")),
               TextFormat.mini(this.plugin.titles().getString("titles.rebooted-subtitle")),
               new TitleTiming(5, 40, 10)
            );
            Effects.sound(var5, "minecraft:block.beacon.power_select", 1.0F, 1.4F);
            this.plugin.messages().send(this.world.getPlayers(), "rebooted", "{player}", var4.name(), "{rebooter}", var2.getName());
            MatchPlayer var7 = this.players.get(var2.getUniqueId());
            int var8 = this.plugin.config().getInt("coins.reboot", 15);
            if (var7 != null) {
               var7.addCoins(var8);
            }

            int var9 = this.plugin.levels().reboot();
            if (var7 != null) {
               var7.addXp(var9);
            }

            this.plugin.data().edit(var2.getUniqueId(), var2.getName(), var2x -> {
               var2x.addCoins(var8);
               var2x.addXp(var9);
               var2x.addReboot();
            });
            int var10 = this.plugin.data().get(var2).xp();
            this.plugin.getLevelBarService().animate(var2, var10 + ~var9 + 1, var10, var9);
            this.plugin.hud().refresh(var5);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public void spectate(Player var1) {
      MatchPlayer var2 = this.players.get(var1.getUniqueId());
      if (var2 == null || !var2.alive()) {
         this.game.clearLobbyItems(var1);
         if (!var1.getWorld().equals(this.world)) {
            this.game.resetPlayer(var1);
            World var10002 = this.world;
            int var4 = this.world.getHighestBlockYAt((int)this.zone.x(), (int)this.zone.z());
            Location var3 = new Location(var10002, this.zone.x(), (double)((var4 ^ 25) + ((var4 & 25) << 1)), this.zone.z());
            var1.teleport(var3);
         }

         var1.setGameMode(org.bukkit.GameMode.SPECTATOR);
         this.plugin.hud().refresh(var1);
      }
   }

   public void spectateTeammate(Player var1) {
      MatchPlayer var2 = this.players.get(var1.getUniqueId());
      if (var2 != null && var2.team() != null) {
         for (MatchPlayer var4 : var2.team().members()) {
            if (var4.alive()) {
               Player var5 = Bukkit.getPlayer(var4.uuid());
               if (var5 != null && var5.getWorld().equals(this.world)) {
                  var1.setSpectatorTarget(var5);
                  return;
               }
            }
         }
      }
   }

   public boolean reconnect(@NotNull Player var1) {
      MatchPlayer var2 = this.players.get(var1.getUniqueId());
      if (!this.ended && var2 != null && var2.alive() && var2.disconnected()) {
         var2.disconnected(false);
         BukkitTask var3 = this.reconnects.remove(var1.getUniqueId());
         if (var3 != null) {
            var3.cancel();
         }

         Location var4 = var2.lastLocation();
         if (var4 == null || var4.getWorld() == null || !var4.getWorld().equals(this.world) || var4.getY() < (double)this.world.getMinHeight()) {
            World var10002 = this.world;
            int var8 = this.world.getHighestBlockYAt((int)this.zone.x(), (int)this.zone.z());
            var4 = new Location(var10002, this.zone.x(), (double)((var8 ^ 2) + ((var8 & 2) << 1)), this.zone.z());
         }

         this.game.clearLobbyItems(var1);
         var1.teleport(var4);
         var1.setGameMode(org.bukkit.GameMode.SURVIVAL);
         var2.protectFall(System.currentTimeMillis() + 8000L);
         if (var2.airborne() && !var4.getBlock().getRelative(0, -1, 0).getType().isSolid()) {
            this.land(var1, var2, this.plugin.config().getInt("bus.glide-seconds", 60) * 20);
         }

         this.plugin.hud().refresh(var1);
         this.plugin.messages().send(var1, "reconnect-back");
         if (var2.team() != null) {
            for (MatchPlayer var6 : var2.team().members()) {
               Player var7 = var6 == var2 ? null : Bukkit.getPlayer(var6.uuid());
               if (var7 != null) {
                  this.plugin.messages().send(var7, "reconnect-teammate-back", "{player}", var1.getName());
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private void m289(@NotNull Player var1, @NotNull MatchPlayer var2) {
      this.reconnects.remove(var2.uuid());
      if (!this.ended && var2.alive() && var2.disconnected() && Bukkit.getPlayer(var2.uuid()) == null) {
         var2.disconnected(false);
         this.plugin.messages().send(this.world.getPlayers(), "reconnect-timeout", "{player}", var2.name());

         try {
            this.eliminate(var1, null, true);
         } catch (RuntimeException var4) {
            var2.alive(false);
            var2.quit(true);
            this.m16();
         }
      }
   }

   public void handleQuit(Player var1) {
      MatchPlayer var2 = this.players.get(var1.getUniqueId());
      if (var2 != null) {
         int var3 = this.plugin.config().getInt("reconnect.seconds", 120);
         if (var2.alive() && var3 > 0 && this.launched && !this.ended && !this.riding(var1) && var1.getWorld().equals(this.world)) {
            this.plugin.glide().stop(var1);
            var2.lastLocation(var1.getLocation().clone());
            var2.disconnected(true);
            this.reconnects.put(var1.getUniqueId(), Bukkit.getScheduler().runTaskLater(this.plugin, () -> this.m289(var1, var2), (long)var3 * 20L));
            if (var2.team() != null) {
               for (MatchPlayer var5 : var2.team().members()) {
                  Player var6 = var5 == var2 ? null : Bukkit.getPlayer(var5.uuid());
                  if (var6 != null) {
                     this.plugin.messages().send(var6, "reconnect-teammate-left", "{player}", var1.getName(), "{seconds}", String.valueOf(var3));
                  }
               }
            }
         } else {
            if (var2.alive()) {
               this.eliminate(var1, null, true);
            } else {
               var2.quit(true);
            }
         }
      }
   }

   private void m16() {
      if (!this.ended && this.launched) {
         if (this.aliveTeams() <= 1) {
            Team var1 = null;

            for (Team var3 : this.teams) {
               if (var3.alive()) {
                  var1 = var3;
               }
            }

            this.end(var1, false);
         }
      }
   }

   public void end(Team var1, boolean var2) {
      if (!this.ended) {
         this.ended = true;
         this.m115();
         this.game.ending();
         if (this.bus != null) {
            this.bus.remove();
         }

         this.plugin.glide().clear();
         byte var3 = 3;
         Bukkit.getScheduler().runTaskLater(this.plugin, this.game::finish, (long)var3 * 20L);
      }
   }

   public void abort() {
      this.ended = true;
      this.m115();
      if (this.task != null) {
         this.task.cancel();
      }

      if (this.bus != null) {
         this.bus.remove();
      }
   }

   public void cleanup() {
      this.abort();
      this.cornerHudTask.clear();
      this.locatorTask.clear();
      this.zone.remove();
      this.chests.cleanup();
      this.airdrops.cleanup();
      this.reboots.cleanup();
      this.items.cleanup();
      this.plugin.hud().matchEnded();
   }

   public void attacked(Player var1, Player var2) {
      MatchPlayer var3 = this.players.get(var1.getUniqueId());
      if (var3 != null && var2 != null && !var2.equals(var1)) {
         var3.attackedBy(var2.getUniqueId(), System.currentTimeMillis());
      }
   }

   public void thank(Player var1) {
      MatchPlayer var2 = this.players.get(var1.getUniqueId());
      if (var2 != null) {
         if (!var2.thanked()) {
            if (this.riding(var1)) {
               var2.thanked(true);
               Component var3 = TextFormat.mini(this.plugin.titles().getString("hud.thanked-dragon"), "{player}", var1.getName());

               for (Player var5 : this.world.getPlayers()) {
                  var5.sendActionBar(var3);
               }

               Effects.sound(var1, "minecraft:entity.ender_dragon.ambient", 0.4F, 1.4F);
               return;
            }
         }
      }
   }

   public int totalSecondsLeft() {
      return this.zone.totalSecondsLeft();
   }

   public boolean teammates(Player var1, Player var2) {
      MatchPlayer var3 = this.players.get(var1.getUniqueId());
      MatchPlayer var4 = this.players.get(var2.getUniqueId());
      return var3 != null && var4 != null && var3.team() != null && var3.team() == var4.team();
   }
}
