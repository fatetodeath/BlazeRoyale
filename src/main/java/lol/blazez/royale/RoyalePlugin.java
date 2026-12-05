package lol.blazez.royale;

import java.io.File;
import java.io.IOException;
import java.util.Set;
import lol.blazez.royale.libs.command.bukkit.command.BukkitFrame;
import lol.blazez.royale.libs.command.minecraft.command.message.MessageType;
import lol.blazezroyale.animation.DriftScan;
import lol.blazezroyale.animation.ItemAbilityListener;
import lol.blazezroyale.animation.MetricsReporter;
import lol.blazezroyale.animation.ProbeCheck;
import lol.blazezroyale.animation.YamlLoader;
import lol.blazezroyale.command.DisguiseCommand;
import lol.blazezroyale.command.RoyalePlaceholders;
import lol.blazezroyale.command.ShopCommand;
import lol.blazezroyale.command.ShopRotation;
import lol.blazezroyale.core.Database;
import lol.blazezroyale.core.HatEffects;
import lol.blazezroyale.core.KitRegistry;
import lol.blazezroyale.cosmetic.CosmeticRegistry;
import lol.blazezroyale.cosmetic.DisguiseService;
import lol.blazezroyale.cosmetic.EnchantTiers;
import lol.blazezroyale.cosmetic.EventClock;
import lol.blazezroyale.cosmetic.Fingerprint;
import lol.blazezroyale.cosmetic.ItemConfig;
import lol.blazezroyale.cosmetic.TeamCommand;
import lol.blazezroyale.game.LicenseGate;
import lol.blazezroyale.game.LootTables;
import lol.blazezroyale.game.MapGenerator;
import lol.blazezroyale.game.SessionRegistry;
import lol.blazezroyale.game.SpawnCommand;
import lol.blazezroyale.match.CommunityCommand;
import lol.blazezroyale.match.MapPicker;
import lol.blazezroyale.match.MatchManager;
import lol.blazezroyale.match.MatchPhase;
import lol.blazezroyale.match.MatchTicker;
import lol.blazezroyale.match.NpcService;
import lol.blazezroyale.match.PingCommand;
import lol.blazezroyale.match.SpinGate;
import lol.blazezroyale.match.WebhookClient;
import lol.blazezroyale.menu.ChatFilter;
import lol.blazezroyale.minigame.BotService;
import lol.blazezroyale.minigame.EntityAnimation;
import lol.blazezroyale.minigame.EntityCombatListener;
import lol.blazezroyale.minigame.ParkourCourse;
import lol.blazezroyale.minigame.SessionTicker;
import lol.blazezroyale.minigame.SpectatorListener;
import lol.blazezroyale.npc.HudService;
import lol.blazezroyale.npc.NpcBrain;
import lol.blazezroyale.npc.PromptService;
import lol.blazezroyale.npc.RankService;
import lol.blazezroyale.npc.WorldListener;
import lol.blazezroyale.party.AnimationService;
import lol.blazezroyale.party.ChatListener;
import lol.blazezroyale.party.DuelCommand;
import lol.blazezroyale.party.MatchHistory;
import lol.blazezroyale.party.ModeRegistry;
import lol.blazezroyale.party.PartyManager;
import lol.blazezroyale.party.ResourcePackHost;
import lol.blazezroyale.party.ShopItem;
import lol.blazezroyale.player.CombatListener;
import lol.blazezroyale.player.GlideService;
import lol.blazezroyale.player.LevelService;
import lol.blazezroyale.player.ModeAliases;
import lol.blazezroyale.player.PermissionGroup;
import lol.blazezroyale.player.WatchdogGate;
import lol.blazezroyale.server.InteractGuard;
import lol.blazezroyale.server.MapImporter;
import lol.blazezroyale.server.MapRegistry;
import lol.blazezroyale.server.ReachCheck;
import lol.blazezroyale.server.ServerPingListener;
import lol.blazezroyale.server.TabListService;
import lol.blazezroyale.van.LicenseVerifier;
import lol.blazezroyale.van.VanChatListener;
import lol.blazezroyale.world.ClickGuard;
import lol.blazezroyale.world.EventRegistry;
import lol.blazezroyale.world.LobbyListener;
import lol.blazezroyale.world.NpcRegistry;
import lol.blazezroyale.world.QuitListener;
import lol.blazezroyale.world.StatsCommand;
import lol.blazezroyale.world.WorldManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;

public final class RoyalePlugin extends JavaPlugin {
   private final ModeRegistry modes = new ModeRegistry();
   private final EventRegistry events = new EventRegistry();
   private final RankService ranks = new RankService();
   private final LevelService levels = new LevelService();
   private final CosmeticRegistry cosmetics = new CosmeticRegistry();
   private final LootTables loot = new LootTables();
   private final LicenseVerifier license = new LicenseVerifier();
   private ShopItem keys;
   private YamlConfiguration config;
   private YamlConfiguration titles;
   private YamlConfiguration menus;
   private YamlConfiguration data;
   private PermissionGroup messages;
   private ItemConfig customItems;
   private MapRegistry maps;
   private Database dataStore;
   private TabListService leaderboards;
   private HatEffects cosmeticService;
   private ShopRotation hatShop;
   private EnchantTiers loadout;
   private MapImporter mapImporter;
   private PromptService promptService;
   private MapPicker picker;
   private KitRegistry kits;
   private GlideService glide;
   private PartyManager parties;
   private WorldManager worlds;
   private MatchManager game;
   private HudService hud;
   private DisguiseService disguiseService;
   private BotService botService;
   private NpcService lobbyService;
   private AnimationService levelBarService;
   private SessionRegistry staffService;
   private ModeAliases duelService;
   private MatchHistory historyService;
   private MetricsReporter panelService;
   private ParkourCourse minigameService;
   private WebhookClient discord;
   private EventClock autoHost;
   private ChatFilter chatService;
   private ResourcePackHost pack;
   private MapGenerator mapArt;
   private BukkitTask glideTask;
   private BukkitTask botTask;
   private BukkitTask lobbyTask;
   private BukkitTask announcementTask;

   public void onLoad() {
      Fingerprint.touch(this);
   }

   public void onEnable() {
      if (!this.license.onEnable(this)) {
         this.getLogger().severe("BlazeRoyale license could not be verified. Disabling.");
         this.getServer().getPluginManager().disablePlugin(this);
      } else {
         DriftScan.scan(this);
         if (!SpinGate.gate(this)) {
            this.getServer().getPluginManager().disablePlugin(this);
         } else if (!LicenseGate.gate(this)) {
            this.getServer().getPluginManager().disablePlugin(this);
         } else {
            ProbeCheck.probe(this);
            if (!WatchdogGate.gate(this)) {
               this.getServer().getPluginManager().disablePlugin(this);
            } else {
               WatchdogGate.watch(this);
               this.keys = new ShopItem(this);
               this.customItems = new ItemConfig(this);
               this.maps = new MapRegistry(this);
               this.mapImporter = new MapImporter(this);
               this.promptService = new PromptService(this);
               this.mapImporter.importFolder();
               this.loadout = new EnchantTiers(this);
               this.kits = new KitRegistry(this);
               this.pack = new ResourcePackHost(this);
               this.mapArt = new MapGenerator(this);
               this.m71();
               this.dataStore = new Database(this);
               this.dataStore.start();
               this.leaderboards = new TabListService(this);
               this.cosmeticService = new HatEffects(this);
               this.hatShop = new ShopRotation(this);
               this.glide = new GlideService(this);
               this.parties = new PartyManager(this);
               this.discord = new WebhookClient(this);
               this.hud = new HudService(this);
               this.disguiseService = new DisguiseService(this);
               this.botService = new BotService(this);
               this.lobbyService = new NpcService(this);
               this.picker = new MapPicker(this);
               this.levelBarService = new AnimationService(this);
               this.staffService = new SessionRegistry(this);
               this.duelService = new ModeAliases(this);
               this.minigameService = new ParkourCourse(this);
               this.historyService = new MatchHistory(this);
               this.historyService.load();
               this.worlds = new WorldManager(this, this.config.getString("settings.match-world-name", "royale_match"));
               this.worlds.purgeLeftovers();
               this.game = new MatchManager(this);
               this.game.start();
               this.hud.start();
               this.leaderboards.start();
               this.autoHost = new EventClock(this);
               this.chatService = new ChatFilter(this);
               this.autoHost.start();
               this.glideTask = Bukkit.getScheduler().runTaskTimer(this, this.glide::tick, 1L, 1L);
               this.botTask = Bukkit.getScheduler().runTaskTimer(this, new NpcBrain(this), 1L, 1L);
               this.lobbyService.load();
               Bukkit.getScheduler().runTask(this, this.lobbyService::spawnAll);
               this.lobbyTask = Bukkit.getScheduler().runTaskTimer(this, new SessionTicker(this), 2L, 1L);
               this.m130();
               this.panelService = new MetricsReporter(this);
               this.panelService.start();
               this.getServer().getMessenger().registerOutgoingPluginChannel(this, "BungeeCord");
               Bukkit.getPluginManager().registerEvents(new ClickGuard(), this);
               Bukkit.getPluginManager().registerEvents(new LobbyListener(this), this);
               Bukkit.getPluginManager().registerEvents(new InteractGuard(this), this);
               Bukkit.getPluginManager().registerEvents(new CombatListener(this), this);
               Bukkit.getPluginManager().registerEvents(new ItemAbilityListener(this), this);
               Bukkit.getPluginManager().registerEvents(new QuitListener(this), this);
               Bukkit.getPluginManager().registerEvents(new lol.blazezroyale.match.QuitListener(this), this);
               Bukkit.getPluginManager().registerEvents(new EntityCombatListener(this), this);
               Bukkit.getPluginManager().registerEvents(new WorldListener(this), this);
               Bukkit.getPluginManager().registerEvents(new VanChatListener(this), this);
               Bukkit.getPluginManager().registerEvents(new ChatListener(this), this);
               Bukkit.getPluginManager().registerEvents(new SpectatorListener(this), this);
               Bukkit.getPluginManager().registerEvents(new ReachCheck(this), this);
               Bukkit.getPluginManager().registerEvents(new ServerPingListener(this), this);
               Bukkit.getPluginManager().registerEvents(this.pack, this);
               BukkitFrame var1 = new BukkitFrame(this);
               var1.registerCommands(
                  new NpcRegistry(this),
                  new TeamCommand(this),
                  new DuelCommand(this),
                  new StatsCommand(this),
                  new PingCommand(this),
                  new ShopCommand(this),
                  new DisguiseCommand(this),
                  new SpawnCommand(this),
                  new CommunityCommand(this)
               );
               var1.getMessageHolder().setMessage(MessageType.NO_PERMISSION, this.messages.prefix() + this.messages.raw("no-permission"));
               var1.getMessageHolder().setMessage(MessageType.INCORRECT_TARGET, this.messages.prefix() + this.messages.raw("players-only"));
               if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
                  new RoyalePlaceholders(this).register();
               }

               Bukkit.getScheduler().runTaskLater(this, () -> this.mapArt.buildMissing(), 100L);

               for (Player var3 : Bukkit.getOnlinePlayers()) {
                  this.dataStore.load(var3);
                  this.pack.send(var3);
                  if (this.lobby() != null) {
                     this.game.sendToLobby(var3);
                  }
               }
            }
         }
      }
   }

   public void onDisable() {
      if (this.panelService != null) {
         this.panelService.stop();
      }

      if (this.botTask != null) {
         this.botTask.cancel();
      }

      if (this.lobbyTask != null) {
         this.lobbyTask.cancel();
      }

      if (this.announcementTask != null) {
         this.announcementTask.cancel();
      }

      if (this.lobbyService != null) {
         this.lobbyService.despawnAll();
      }

      if (this.picker != null) {
         this.picker.reset();
      }

      if (this.levelBarService != null) {
         this.levelBarService.cancelAll();
      }

      EntityAnimation.removeAll();
      if (this.botService != null) {
         this.botService.removeAll();
      }

      if (this.autoHost != null) {
         this.autoHost.stop();
      }

      if (this.glideTask != null) {
         this.glideTask.cancel();
      }

      if (this.game != null) {
         this.game.shutdown();
      }

      if (this.glide != null) {
         this.glide.clear();
      }

      if (this.hud != null) {
         this.hud.stop();
      }

      if (this.leaderboards != null) {
         this.leaderboards.stop();
      }

      if (this.dataStore != null) {
         this.dataStore.shutdown();
      }

      if (this.pack != null) {
         this.pack.stop();
      }
   }

   private void m71() {
      this.getDataFolder().mkdirs();
      this.config = YamlLoader.load(this, "config.yml", Set.of("modes", "zone.phases", "ranking.ranks", "events"), Set.of("events"));
      this.titles = YamlLoader.load(this, "messages.yml", Set.of());
      this.menus = YamlLoader.load(this, "menus.yml", Set.of());
      YamlConfiguration var1 = YamlLoader.load(this, "items.yml", Set.of());
      YamlConfiguration var2 = YamlLoader.load(this, "loot.yml", Set.of("tier-1", "tier-2", "tier-3", "airdrop", "gear-1", "gear-2", "gear-3", "gear-airdrop"));
      YamlConfiguration var3 = YamlLoader.load(this, "cosmetics.yml", Set.of("hats", "kill-effects", "victory-effects"));
      this.messages = new PermissionGroup(this.config.getConfigurationSection("messages"));
      this.messages.audience(var1x -> this.game == null || this.game.involved(var1x));
      this.modes.load(this.config.getConfigurationSection("modes"));
      this.events.load(this.config.getConfigurationSection("events"));
      this.kits.load();
      this.ranks.load(this.config.getConfigurationSection("ranking"));
      this.levels.load(this.config.getConfigurationSection("levels"));
      this.customItems.load(var1);
      this.loot.load(var2, this.getLogger());
      this.cosmetics.load(var3);
      this.loadout.load(this.config.getConfigurationSection("loadout"));
      this.maps.load();
      this.maps.adopt(YamlLoader.takeAdded("events"), this.events);
      this.data = YamlConfiguration.loadConfiguration(new File(this.getDataFolder(), "data.yml"));
      this.pack.load();
   }

   public void reload() {
      this.m71();
      if (this.game.state() == MatchPhase.IDLE) {
         this.worlds.name(this.config.getString("settings.match-world-name", "royale_match"));
      }

      this.game.refreshAll();
      this.chatService.reload();
      this.lobbyService.reload();
      this.m130();
   }

   private void m130() {
      if (this.announcementTask != null) {
         this.announcementTask.cancel();
         this.announcementTask = null;
      }

      long var1 = this.config.getLong("chat.announcements.interval-seconds", 300L) * 20L;
      if (this.config.getBoolean("chat.announcements.enabled", true) && var1 > 0L) {
         this.announcementTask = Bukkit.getScheduler().runTaskTimer(this, new MatchTicker(this), var1, var1);
      }
   }

   public YamlConfiguration config() {
      return this.config;
   }

   public YamlConfiguration titles() {
      return this.titles;
   }

   public YamlConfiguration menus() {
      return this.menus;
   }

   public Location lobby() {
      return this.data == null ? null : this.data.getLocation("lobby");
   }

   public void lobby(Location var1) {
      this.data.set("lobby", var1);

      try {
         this.data.save(new File(this.getDataFolder(), "data.yml"));
      } catch (IOException var3) {
         this.getLogger().warning("Could not save data.yml: " + var3.getMessage());
      }
   }

   public Location teamLobby() {
      return this.data == null ? null : this.data.getLocation("team-lobby");
   }

   public void teamLobby(Location var1) {
      this.data.set("team-lobby", var1);
      this.saveData();
   }

   public ShopItem keys() {
      return this.keys;
   }

   public PermissionGroup messages() {
      return this.messages;
   }

   public ModeRegistry modes() {
      return this.modes;
   }

   public EventRegistry events() {
      return this.events;
   }

   public KitRegistry kits() {
      return this.kits;
   }

   public RankService ranks() {
      return this.ranks;
   }

   public LevelService levels() {
      return this.levels;
   }

   public CosmeticRegistry cosmetics() {
      return this.cosmetics;
   }

   public ShopRotation hatShop() {
      return this.hatShop;
   }

   public HatEffects cosmeticService() {
      return this.cosmeticService;
   }

   public LootTables loot() {
      return this.loot;
   }

   public ItemConfig customItems() {
      return this.customItems;
   }

   public MapImporter mapImporter() {
      return this.mapImporter;
   }

   public PromptService prompts() {
      return this.promptService;
   }

   public void saveConfigFile() {
      try {
         this.config.save(new File(this.getDataFolder(), "config.yml"));
      } catch (IOException var2) {
         this.getLogger().warning("Could not save config.yml: " + var2.getMessage());
      }
   }

   public MapRegistry maps() {
      return this.maps;
   }

   public Database data() {
      return this.dataStore;
   }

   public TabListService leaderboards() {
      return this.leaderboards;
   }

   public EnchantTiers loadout() {
      return this.loadout;
   }

   public MapPicker picker() {
      return this.picker;
   }

   public GlideService glide() {
      return this.glide;
   }

   public PartyManager parties() {
      return this.parties;
   }

   public WorldManager worlds() {
      return this.worlds;
   }

   @NotNull
   public DisguiseService getDisguiseService() {
      return this.disguiseService;
   }

   public BotService getBotService() {
      return this.botService;
   }

   @NotNull
   public NpcService getLobbyService() {
      return this.lobbyService;
   }

   @NotNull
   public ChatFilter getChatService() {
      return this.chatService;
   }

   public EventClock autoHost() {
      return this.autoHost;
   }

   public ParkourCourse getMinigameService() {
      return this.minigameService;
   }

   public MetricsReporter getPanelService() {
      return this.panelService;
   }

   public MatchHistory getHistoryService() {
      return this.historyService;
   }

   public ModeAliases getDuelService() {
      return this.duelService;
   }

   public SessionRegistry getStaffService() {
      return this.staffService;
   }

   public AnimationService getLevelBarService() {
      return this.levelBarService;
   }

   public MatchManager game() {
      return this.game;
   }

   public HudService hud() {
      return this.hud;
   }

   public WebhookClient discord() {
      return this.discord;
   }

   public MapGenerator mapArt() {
      return this.mapArt;
   }

   public ResourcePackHost pack() {
      return this.pack;
   }

   public YamlConfiguration storage() {
      return this.data;
   }

   public void saveData() {
      try {
         this.data.save(new File(this.getDataFolder(), "data.yml"));
      } catch (IOException var2) {
         this.getLogger().warning("Could not save data.yml: " + var2.getMessage());
      }
   }
}
