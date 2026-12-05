package lol.blazezroyale.match;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.animation.NpcConfigCodec;
import lol.blazezroyale.animation.YamlLoader;
import lol.blazezroyale.core.StatValue;
import lol.blazezroyale.cosmetic.ChunkLoadedCheck;
import lol.blazezroyale.cosmetic.CosmeticCategory;
import lol.blazezroyale.cosmetic.CosmeticItem;
import lol.blazezroyale.cosmetic.Hologram;
import lol.blazezroyale.game.LobbyDragon;
import lol.blazezroyale.menu.MenuTab;
import lol.blazezroyale.server.SkinSpawner;
import lol.blazezroyale.server.TextFormat;
import lol.blazezroyale.van.VanKind;
import lol.blazezroyale.world.NpcDefinition;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.Display.Billboard;
import org.bukkit.entity.TextDisplay.TextAlignment;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class NpcService {
   private final RoyalePlugin royalePlugin;
   private final boolean mannequins;
   private final Map<String, NpcDefinition> npcs = new LinkedHashMap<>();
   private final Map<String, Hologram> holograms = new LinkedHashMap<>();
   private final Map<UUID, NpcDefinition> npcsByEntity = new HashMap<>();
   private YamlConfiguration lobbyConfiguration;
   private LobbyDragon lobbyDragon;
   private double lookRange;
   private float nameplateScale;
   private int ticks;

   public NpcService(@NotNull RoyalePlugin var1) {
      this.royalePlugin = var1;
      this.mannequins = ClassCheck.classExists("org.bukkit.entity.Mannequin");
   }

   public void load() {
      this.lobbyConfiguration = YamlLoader.load(this.royalePlugin, "lobby.yml", Set.of("npcs", "holograms"));
      this.lookRange = Math.max(1.0, this.lobbyConfiguration.getDouble("look-range", 8.0));
      this.nameplateScale = (float)Math.max(0.25, Math.min(4.0, this.lobbyConfiguration.getDouble("nameplate-scale", 1.0)));
      this.npcs.clear();
      this.holograms.clear();
      ConfigurationSection var1 = this.lobbyConfiguration.getConfigurationSection("npcs");
      if (var1 != null) {
         for (String var3 : var1.getKeys(false)) {
            ConfigurationSection var4 = var1.getConfigurationSection(var3);
            NpcDefinition var5 = var4 == null ? null : NpcConfigCodec.constructNpc(var3, var4);
            if (var5 == null) {
               this.royalePlugin.getLogger().warning("Skipped the lobby NPC " + var3 + ": unknown type or its world is not loaded.");
            } else {
               this.npcs.put(var3, var5);
            }
         }
      }

      ConfigurationSection var7 = this.lobbyConfiguration.getConfigurationSection("holograms");
      if (var7 != null) {
         for (String var9 : var7.getKeys(false)) {
            ConfigurationSection var10 = var7.getConfigurationSection(var9);
            Hologram var6 = var10 == null ? null : NpcConfigCodec.constructHologram(var9, var10);
            if (var6 == null) {
               this.royalePlugin.getLogger().warning("Skipped the lobby hologram " + var9 + ": unknown type or its world is not loaded.");
            } else {
               this.holograms.put(var9, var6);
            }
         }
      }
   }

   public void reload() {
      this.despawnAll();
      this.load();
      this.spawnAll();
   }

   public void spawnAll() {
      this.m247();
      if (!this.mannequins && !this.npcs.isEmpty()) {
         this.royalePlugin.getLogger().warning("Lobby NPCs need Paper 1.21.9 or newer. The holograms still work.");
      }

      for (NpcDefinition var2 : this.npcs.values()) {
         this.m55(var2);
      }

      for (Hologram var4 : this.holograms.values()) {
         this.m45(var4);
      }

      this.lobbyDragon = this.m251();
   }

   public void despawnAll() {
      if (this.lobbyDragon != null) {
         this.lobbyDragon.remove();
         this.lobbyDragon = null;
      }

      for (NpcDefinition var2 : this.npcs.values()) {
         this.m24(var2);
      }

      for (Hologram var4 : this.holograms.values()) {
         this.m20(var4);
      }

      this.npcsByEntity.clear();
   }

   public void tick() {
      int var5 = this.ticks;
      this.ticks = (var5 ^ 1) + ((var5 & 1) << 1);
      if (this.lobbyDragon != null) {
         this.lobbyDragon.tick();
      }

      if (this.ticks % 2 == 0) {
         this.m217();
      }

      for (Hologram var2 : this.holograms.values()) {
         if (var2.getHologramType() == VanKind.TOP && var2.getStats().size() >= 2) {
            var5 = var2.getPageTicks();
            var2.setPageTicks((var5 | 1) + (var5 & 1));
            if (var2.getPageTicks() >= var2.getCycleSeconds() * 20) {
               var2.setPageTicks(0);
               var5 = var2.getPage();
               var2.setPage(((var5 | 1) + (var5 & 1)) % var2.getStats().size());
               this.m52(var2);
            }
         }
      }

      if (this.ticks % 20 == 0) {
         String var6 = this.statusLine();

         for (NpcDefinition var3 : (java.util.Collection<NpcDefinition>) (this.mannequins ? this.npcs.values() : List.of())) {
            LivingEntity var4 = var3.getMannequin();
            if (var4 != null) {
               if (!var4.isDead()) {
                  if (var3.getNameplate() != null) {
                     if (!var3.getNameplate().isDead()) {
                        this.m136(var3);
                        this.m87(var3, var6);
                        continue;
                     }
                  }
               }
            }

            if (ChunkLoadedCheck.isChunkLoaded(var3.getLocation())) {
               this.m24(var3);
               this.m55(var3);
            }
         }

         for (Hologram var9 : this.holograms.values()) {
            TextDisplay var10 = var9.getTextDisplay();
            if (var10 != null && !var10.isDead()) {
               this.m52(var9);
            } else if (ChunkLoadedCheck.isChunkLoaded(var9.getLocation())) {
               this.m20(var9);
               this.m45(var9);
            }
         }
      }
   }

   @Nullable
   public NpcDefinition getNpc(@NotNull String var1) {
      for (NpcDefinition var3 : this.npcs.values()) {
         if (var3.getId().equalsIgnoreCase(var1)) {
            return var3;
         }
      }

      return null;
   }

   @Nullable
   public NpcDefinition getNpc(@NotNull Entity var1) {
      return this.npcsByEntity.get(var1.getUniqueId());
   }

   @NotNull
   public Collection<NpcDefinition> getNpcs() {
      return Collections.unmodifiableCollection(this.npcs.values());
   }

   @Nullable
   public Hologram getHologram(@NotNull String var1) {
      for (Hologram var3 : this.holograms.values()) {
         if (var3.getId().equalsIgnoreCase(var1)) {
            return var3;
         }
      }

      return null;
   }

   @NotNull
   public Collection<Hologram> getHolograms() {
      return Collections.unmodifiableCollection(this.holograms.values());
   }

   public boolean isSupported() {
      return this.mannequins;
   }

   public boolean isLobbyEntity(@NotNull Entity var1) {
      String var2 = (String)var1.getPersistentDataContainer().get(this.royalePlugin.keys().entity(), PersistentDataType.STRING);
      return var2 != null && (var2.startsWith("npc:") || var2.startsWith("lobby-hologram:") || var2.equals("lobby-dragon"));
   }

   public void putNpc(@NotNull NpcDefinition var1) {
      NpcDefinition var2 = this.npcs.put(var1.getId(), var1);
      if (var2 != null) {
         this.m24(var2);
      }

      NpcConfigCodec.parseNpc(var1, this.lobbyConfiguration.createSection("npcs." + var1.getId()));
      this.save();
      this.m55(var1);
   }

   public void removeNpc(@NotNull NpcDefinition var1) {
      this.m24(var1);
      this.npcs.remove(var1.getId());
      this.lobbyConfiguration.set("npcs." + var1.getId(), null);
      this.save();
   }

   public void putHologram(@NotNull Hologram var1) {
      Hologram var2 = this.holograms.put(var1.getId(), var1);
      if (var2 != null) {
         this.m20(var2);
      }

      NpcConfigCodec.parseHologram(var1, this.lobbyConfiguration.createSection("holograms." + var1.getId()));
      this.save();
      this.m45(var1);
   }

   public void removeHologram(@NotNull Hologram var1) {
      this.m20(var1);
      this.holograms.remove(var1.getId());
      this.lobbyConfiguration.set("holograms." + var1.getId(), null);
      this.save();
   }

   @NotNull
   public String statusLine() {
      MatchManager var1 = this.royalePlugin.game();
      MatchPhase var2 = var1.state();
      Match var3 = var1.match();
      String var4 = var2.name().toLowerCase(Locale.ROOT).replace('_', '-');
      int var5 = var2 == MatchPhase.TEAM_SELECT ? var1.teamSelectLeft() : var1.countdown();
      return TextFormat.replace(
         this.royalePlugin.titles().getString("lobby.status." + var4, ""),
         "{event}",
         var2 == MatchPhase.IDLE ? "" : var1.eventName(),
         "{mode}",
         var1.mode() == null ? "" : var1.mode().name(),
         "{map}",
         var2 == MatchPhase.IDLE ? "" : var1.mapName(),
         "{time}",
         TextFormat.time(var5),
         "{alive}",
         var3 == null ? "0" : String.valueOf(var3.aliveCount()),
         "{online}",
         String.valueOf(Bukkit.getOnlinePlayers().size())
      );
   }

   private void m55(@NotNull NpcDefinition var1) {
      Location var2 = var1.getLocation();
      World var3 = var2.getWorld();
      if (this.mannequins && var3 != null) {
         var3.getChunkAt(var2).addPluginChunkTicket(this.royalePlugin);
         String var4 = "npc:" + var1.getId();
         LivingEntity var5 = SkinSpawner.spawn(var2, var4x -> {
            var4x.setPersistent(false);
            var4x.setGravity(false);
            var4x.setSilent(true);
            var4x.setCollidable(false);
            var4x.setRemoveWhenFarAway(false);
            var4x.setRotation(var2.getYaw(), 0.0F);
            var4x.getPersistentDataContainer().set(this.royalePlugin.keys().entity(), PersistentDataType.STRING, var4);
            this.m175(var4x, var1.getScale());
            this.m282(var4x, var1);
         });
         var1.setMannequin(var5);
         var1.setAppliedProfile(null);
         var1.setLooking(false);
         this.npcsByEntity.put(var5.getUniqueId(), var1);
         this.m136(var1);
         Location var6 = var2.clone().add(0.0, 2.05 * var1.getScale(), 0.0);
         TextDisplay var7 = (TextDisplay)var3.spawn(
            var6,
            TextDisplay.class,
            var2x -> {
               var2x.setPersistent(false);
               var2x.setBillboard(Billboard.CENTER);
               var2x.setBackgroundColor(Color.fromARGB(0, 0, 0, 0));
               var2x.setShadowed(true);
               var2x.setAlignment(TextAlignment.CENTER);
               var2x.setLineWidth(240);
               var2x.setTransformation(
                  new Transformation(
                     new Vector3f(), new Quaternionf(), new Vector3f(this.nameplateScale, this.nameplateScale, this.nameplateScale), new Quaternionf()
                  )
               );
               var2x.getPersistentDataContainer().set(this.royalePlugin.keys().entity(), PersistentDataType.STRING, var4);
            }
         );
         var1.setNameplate(var7);
         var1.setRenderedText(null);
         this.m87(var1, this.statusLine());
      }
   }

   private void m24(@NotNull NpcDefinition var1) {
      LivingEntity var2 = var1.getMannequin();
      if (var2 != null) {
         this.npcsByEntity.remove(var2.getUniqueId());
         var2.remove();
      }

      TextDisplay var3 = var1.getNameplate();
      if (var3 != null) {
         var3.remove();
      }

      var1.setMannequin(null);
      var1.setNameplate(null);
      var1.setRenderedText(null);
      var1.setAppliedProfile(null);
      var1.setLooking(false);
   }

   private void m45(@NotNull Hologram var1) {
      Location var2 = var1.getLocation();
      World var3 = var2.getWorld();
      if (var3 != null) {
         var3.getChunkAt(var2).addPluginChunkTicket(this.royalePlugin);
         float var4 = var1.getScale();
         TextDisplay var5 = (TextDisplay)var3.spawn(var2, TextDisplay.class, var4x -> {
            var4x.setPersistent(false);
            var4x.setBillboard(var1.getBillboard());
            var4x.setBackgroundColor(var1.getBackground());
            var4x.setShadowed(true);
            var4x.setAlignment(TextAlignment.CENTER);
            var4x.setLineWidth(400);
            var4x.setRotation(var2.getYaw(), 0.0F);
            var4x.setViewRange(Math.max(1.0F, var4));
            var4x.setTransformation(new Transformation(new Vector3f(), new Quaternionf(), new Vector3f(var4, var4, var4), new Quaternionf()));
            var4x.getPersistentDataContainer().set(this.royalePlugin.keys().entity(), PersistentDataType.STRING, "lobby-hologram:" + var1.getId());
         });
         var1.setTextDisplay(var5);
         var1.setRenderedText(null);
         this.m52(var1);
      }
   }

   private void m20(@NotNull Hologram var1) {
      TextDisplay var2 = var1.getTextDisplay();
      if (var2 != null) {
         var2.remove();
      }

      var1.setTextDisplay(null);
      var1.setRenderedText(null);
   }

   private void m87(@NotNull NpcDefinition var1, @NotNull String var2) {
      TextDisplay var3 = var1.getNameplate();
      if (var3 != null && !var3.isDead()) {
         List var4 = var1.getLines();
         String[] var5 = new String[]{
            "{status}",
            var2,
            "{online}",
            String.valueOf(Bukkit.getOnlinePlayers().size()),
            "{discord}",
            this.royalePlugin.config().getString("branding.discord", "")
         };
         if (var1.getNpcType() == MenuTab.TOP) {
            StatValue var6 = this.royalePlugin.leaderboards().entry(var1.getStat(), var1.getPosition());
            if (var4.isEmpty()) {
               var4 = this.royalePlugin.titles().getStringList(var6 == null ? "lobby.npcs.top-empty" : "lobby.npcs.top");
            }

            var5 = new String[]{
               "{position}",
               String.valueOf(var1.getPosition()),
               "{name}",
               var6 != null && var6.name() != null ? var6.name() : "",
               "{value}",
               var6 == null ? "0" : TextFormat.number((long)var6.value()),
               "{stat}",
               this.m118(var1.getStat())
            };
         } else if (var4.isEmpty()) {
            var4 = this.royalePlugin.titles().getStringList("lobby.npcs." + var1.getNpcType().getName());
         }

         String var7 = TextFormat.replace(String.join("\n", var4), var5);
         if (!var7.equals(var1.getRenderedText())) {
            var1.setRenderedText(var7);
            var3.text(TextFormat.mini(var7));
         }
      }
   }

   private void m52(@NotNull Hologram var1) {
      TextDisplay var2 = var1.getTextDisplay();
      if (var2 != null && !var2.isDead()) {
         String var3;
         if (var1.getHologramType() == VanKind.TOP) {
            var3 = this.m170(var1);
         } else {
            var3 = TextFormat.replace(
               String.join("\n", var1.getLines()),
               "{status}",
               this.statusLine(),
               "{online}",
               String.valueOf(Bukkit.getOnlinePlayers().size()),
               "{discord}",
               this.royalePlugin.config().getString("branding.discord", "")
            );
         }

         if (!var3.equals(var1.getRenderedText())) {
            var1.setRenderedText(var3);
            var2.text(TextFormat.mini(var3));
         }
      }
   }

   @NotNull
   private String m170(@NotNull Hologram var1) {
      List var2 = var1.getStats().isEmpty() ? List.of("wins") : var1.getStats();
      int var3 = var1.getPage() % var2.size();
      String var4 = (String)var2.get(var3);
      YamlConfiguration var5 = this.royalePlugin.titles();
      ArrayList var6 = new ArrayList();
      var6.add(TextFormat.replace(var5.getString("lobby.holograms.top.title", "{stat}"), "{stat}", this.m118(var4)));

      for (int var7 = 1; var7 <= var1.getSize(); var7++) {
         StatValue var8 = this.royalePlugin.leaderboards().entry(var4, var7);
         if (var8 == null) {
            var6.add(TextFormat.replace(var5.getString("lobby.holograms.top.empty", ""), "{position}", String.valueOf(var7)));
         } else {
            var6.add(
               TextFormat.replace(
                  var5.getString("lobby.holograms.top.row", ""),
                  "{position}",
                  String.valueOf(var7),
                  "{name}",
                  var8.name() == null ? "?" : var8.name(),
                  "{value}",
                  TextFormat.number((long)var8.value())
               )
            );
         }
      }

      if (var2.size() > 1) {
         StringBuilder var9 = new StringBuilder();

         for (int var10 = 0; var10 < var2.size(); var10++) {
            if (var10 > 0) {
               var9.append(' ');
            }

            var9.append(var5.getString("lobby.holograms.top.page", ""));
         }

         var6.add("");
         var6.add(var9.toString());
      }

      var6.addAll(var5.getStringList("lobby.holograms.top.footer"));
      return String.join("\n", var6);
   }

   @NotNull
   private String m118(@NotNull String var1) {
      return this.royalePlugin.titles().getString("lobby.stats." + var1, var1.toUpperCase(Locale.ROOT));
   }

   private void m136(@NotNull NpcDefinition var1) {
      LivingEntity var2 = var1.getMannequin();
      if (var2 != null) {
         String var3 = var1.getSkin();
         if (var1.getNpcType() == MenuTab.TOP) {
            StatValue var4 = this.royalePlugin.leaderboards().entry(var1.getStat(), var1.getPosition());
            if (var4 != null) {
               var3 = !Bukkit.getOnlineMode() && var4.name() != null ? var4.name() : var4.uuid().toString();
            }
         }

         if (!var3.equals(var1.getAppliedProfile())) {
            var1.setAppliedProfile(var3);

            try {
               SkinSpawner.applySkin(var2, var3);
            } catch (IllegalArgumentException var5) {
               this.royalePlugin.getLogger().warning("The lobby NPC " + var1.getId() + " has an invalid skin '" + var3 + "': " + var5.getMessage());
               SkinSpawner.applySkin(var2, "");
            }
         }
      }
   }

   private void m282(@NotNull LivingEntity var1, @NotNull NpcDefinition var2) {
      EntityEquipment var3 = var1.getEquipment();
      if (var3 != null) {
         for (Entry var5 : var2.getEquipment().entrySet()) {
            ItemStack var6 = this.m291((String)var5.getValue());
            if (var6 == null) {
               this.royalePlugin.getLogger().warning("The lobby NPC " + var2.getId() + " has an unknown item '" + (String)var5.getValue() + "'.");
            } else {
               var3.setItem((EquipmentSlot)var5.getKey(), var6);
            }
         }
      }
   }

   @Nullable
   private ItemStack m291(@NotNull String var1) {
      String var2 = var1.trim();
      if (var2.toLowerCase(Locale.ROOT).startsWith("hat:")) {
         CosmeticItem var10 = this.royalePlugin.cosmetics().get(CosmeticCategory.HATS, var2.substring(4).trim());
         return var10 == null ? null : var10.stack();
      } else {
         String[] var3 = var2.split("#", 2);
         Material var4 = Material.matchMaterial(var3[0].trim());
         if (var4 != null && var4.isItem()) {
            ItemStack var5 = new ItemStack(var4);
            if (var3.length < 2) {
               return var5;
            } else if (var5.getItemMeta() instanceof LeatherArmorMeta var7) {
               try {
                  var7.setColor(Color.fromRGB(Integer.parseInt(var3[1].trim(), 16)));
                  var5.setItemMeta(var7);
               } catch (IllegalArgumentException var9) {
                  this.royalePlugin.getLogger().warning("Unknown leather color '" + var3[1] + "' in lobby.yml.");
               }

               return var5;
            } else {
               return var5;
            }
         } else {
            return null;
         }
      }
   }

   private void m175(@NotNull LivingEntity var1, double var2) {
      if (var2 != 1.0) {
         Attribute var4 = (Attribute)Registry.ATTRIBUTE.get(NamespacedKey.minecraft("scale"));
         AttributeInstance var5 = var4 == null ? null : var1.getAttribute(var4);
         if (var5 != null) {
            var5.setBaseValue(var2);
         }
      }
   }

   private void m217() {
      for (NpcDefinition var2 : this.npcs.values()) {
         LivingEntity var3 = var2.getMannequin();
         if (var2.isLookAtPlayers() && var3 != null && !var3.isDead()) {
            Location var4 = var3.getEyeLocation();
            Player var5 = null;
            double var6 = this.lookRange * this.lookRange;

            for (Player var9 : var3.getWorld().getPlayers()) {
               if (var9.getGameMode() != GameMode.SPECTATOR) {
                  double var10 = var9.getLocation().distanceSquared(var4);
                  if (var10 < var6) {
                     var6 = var10;
                     var5 = var9;
                  }
               }
            }

            if (var5 == null) {
               if (var2.isLooking()) {
                  var3.setRotation(var2.getLocation().getYaw(), 0.0F);
                  var2.setLooking(false);
               }
            } else {
               Vector var12 = var5.getEyeLocation().toVector().subtract(var4.toVector());
               float var13 = (float)Math.toDegrees(Math.atan2(-var12.getX(), var12.getZ()));
               float var14 = (float)Math.toDegrees(-Math.atan2(var12.getY(), Math.hypot(var12.getX(), var12.getZ())));
               var3.setRotation(var13, var14);
               var2.setLooking(true);
            }
         }
      }
   }

   @Nullable
   private LobbyDragon m251() {
      ConfigurationSection var1 = this.lobbyConfiguration.getConfigurationSection("dragon");
      Location var2 = this.royalePlugin.lobby();
      return var1 != null && var2 != null && var2.getWorld() != null && var1.getBoolean("enabled", true)
         ? new LobbyDragon(
            this.royalePlugin.keys().entity(), var2, var1.getDouble("radius", 58.0), var1.getDouble("height", 31.0), var1.getDouble("lap-seconds", 45.0)
         )
         : null;
   }

   private void m247() {
      for (World var2 : Bukkit.getWorlds()) {
         for (Entity var4 : var2.getEntitiesByClasses(new Class[]{LivingEntity.class, TextDisplay.class})) {
            if (!(var4 instanceof Player) && this.isLobbyEntity(var4)) {
               var4.remove();
            }
         }
      }
   }

   private void save() {
      try {
         this.lobbyConfiguration.save(new File(this.royalePlugin.getDataFolder(), "lobby.yml"));
      } catch (IOException var2) {
         this.royalePlugin.getLogger().severe("Failed to save lobby.yml: " + var2.getMessage());
      }
   }
}
