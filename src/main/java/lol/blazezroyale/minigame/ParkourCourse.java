package lol.blazezroyale.minigame;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.cosmetic.ItemGrid;
import lol.blazezroyale.match.Match;
import lol.blazezroyale.match.MatchPlayer;
import lol.blazezroyale.match.TextCodec;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionEffect;
import org.jetbrains.annotations.NotNull;

public final class ParkourCourse {
   private final RoyalePlugin royalePlugin;
   private final Set<UUID> participants = ConcurrentHashMap.newKeySet();

   public ParkourCourse(@NotNull RoyalePlugin var1) {
      this.royalePlugin = var1;
   }

   public boolean enabled() {
      return this.royalePlugin.config().getBoolean("minigame.enabled", false);
   }

   public boolean participant(@NotNull UUID var1) {
      return this.participants.contains(var1);
   }

   @NotNull
   private File file(@NotNull UUID var1) {
      File var2 = new File(this.royalePlugin.getDataFolder(), "snapshots");
      var2.mkdirs();
      return new File(var2, var1 + ".yml");
   }

   public boolean enter(@NotNull Player var1) {
      if (!this.enabled()) {
         return false;
      } else if (this.participants.contains(var1.getUniqueId())) {
         this.royalePlugin.messages().send(var1, "minigame-already");
         return false;
      } else if (this.royalePlugin.lobby() == null) {
         this.royalePlugin.messages().send(var1, "no-lobby");
         return false;
      } else {
         Match var2 = this.royalePlugin.game().match();
         if (var2 != null && var1.getWorld().equals(var2.world())) {
            return false;
         } else {
            YamlConfiguration var3 = new YamlConfiguration();
            PlayerInventory var4 = var1.getInventory();
            var3.set("location", var1.getLocation());
            var3.set("gamemode", var1.getGameMode().name());
            var3.set("contents", Arrays.asList(var4.getStorageContents()));
            var3.set("armor", Arrays.asList(var4.getArmorContents()));
            var3.set("offhand", var4.getItemInOffHand());
            var3.set("health", var1.getHealth());
            var3.set("food", var1.getFoodLevel());
            var3.set("saturation", (double)var1.getSaturation());
            var3.set("exp", (double)var1.getExp());
            var3.set("level", var1.getLevel());
            var3.set("allow-flight", var1.getAllowFlight());
            var3.set("effects", new ArrayList(var1.getActivePotionEffects()));

            try {
               var3.save(this.file(var1.getUniqueId()));
            } catch (IOException var6) {
               this.royalePlugin.getLogger().warning("Could not save the snapshot of " + var1.getName() + ": " + var6.getMessage());
               this.royalePlugin.messages().send(var1, "minigame-failed");
               return false;
            }

            this.participants.add(var1.getUniqueId());
            this.royalePlugin.game().sendToLobby(var1);
            this.royalePlugin.messages().send(var1, "minigame-joined");
            this.royalePlugin.pack().send(var1);
            return true;
         }
      }
   }

   public boolean exit(@NotNull Player var1) {
      boolean var2 = this.participants.remove(var1.getUniqueId());
      boolean var3 = this.m50(var1);
      this.royalePlugin.pack().remove(var1);
      this.royalePlugin.hud().remove(var1);
      this.royalePlugin.hud().refresh(var1);
      this.royalePlugin.messages().send(var1, "minigame-left");
      return true;
   }

   public boolean recover(@NotNull Player var1) {
      return !this.participants.contains(var1.getUniqueId()) && this.file(var1.getUniqueId()).exists() ? this.m50(var1) : false;
   }

   public void onQuit(@NotNull Player var1) {
      if (this.participants.contains(var1.getUniqueId())) {
         Match var2 = this.royalePlugin.game().match();
         MatchPlayer var3 = var2 == null ? null : var2.player(var1.getUniqueId());
         if (var3 != null) {
            if (var3.alive()) {
               if (var3.disconnected()) {
                  return;
               }
            }
         }

         this.participants.remove(var1.getUniqueId());
         this.m50(var1);
      }
   }

   public void releaseAll(long var1) {
      if (this.enabled() && !this.royalePlugin.config().getBoolean("minigame.stay-after-match", false)) {
         Bukkit.getScheduler().runTaskLater(this.royalePlugin, () -> {
            for (UUID var2 : new ArrayList<>(this.participants)) {
               Player var3 = Bukkit.getPlayer(var2);
               if (var3 != null && !this.royalePlugin.game().isMatchWorld(var3.getWorld())) {
                  this.exit(var3);
               }
            }
         }, var1);
      }
   }

   private boolean m50(@NotNull Player var1) {
      File var2 = this.file(var1.getUniqueId());
      if (!var2.exists()) {
         return false;
      } else {
         YamlConfiguration var3 = YamlConfiguration.loadConfiguration(var2);
         this.royalePlugin.game().resetPlayer(var1);
         PlayerInventory var4 = var1.getInventory();
         var4.setStorageContents(ItemGrid.items(var3.getList("contents"), 36));
         var4.setArmorContents(ItemGrid.items(var3.getList("armor"), 4));
         var4.setItemInOffHand(var3.getItemStack("offhand"));
         double var5 = var1.getMaxHealth();
         var1.setHealth(Math.max(1.0, Math.min(var5, var3.getDouble("health", var5))));
         var1.setFoodLevel(var3.getInt("food", 20));
         var1.setSaturation((float)var3.getDouble("saturation", 5.0));
         var1.setExp((float)var3.getDouble("exp", 0.0));
         var1.setLevel(var3.getInt("level", 0));
         List var7 = var3.getList("effects");
         if (var7 != null) {
            for (Object var9 : var7) {
               if (var9 instanceof PotionEffect var10) {
                  var1.addPotionEffect(var10);
               }
            }
         }

         GameMode var12;
         try {
            var12 = GameMode.valueOf(var3.getString("gamemode", "SURVIVAL"));
         } catch (IllegalArgumentException var11) {
            var12 = GameMode.SURVIVAL;
         }

         var1.setGameMode(var12);
         var1.setAllowFlight(var3.getBoolean("allow-flight", false) || var12 == GameMode.CREATIVE || var12 == GameMode.SPECTATOR);
         Location var13 = var3.getLocation("location");
         if (var13 == null || var13.getWorld() == null) {
            World var14 = (World)Bukkit.getWorlds().get(0);
            var13 = var14.getSpawnLocation();
         }

         var1.teleport(var13);
         var2.delete();
         return true;
      }
   }

   public void announce(@NotNull String var1, @NotNull String var2) {
      if (this.enabled() && this.royalePlugin.config().getBoolean("minigame.announce-chat", true)) {
         String var3 = this.royalePlugin.messages().prefix() + this.royalePlugin.messages().raw("minigame-announce", "{event}", var1, "{mode}", var2);
         Component var4 = TextCodec.component(this.royalePlugin.messages().raw("minigame-button"))
            .clickEvent(ClickEvent.runCommand("/royale join"))
            .hoverEvent(HoverEvent.showText(TextCodec.component(this.royalePlugin.messages().raw("minigame-hover"))));
         Component var5 = TextCodec.component(var3).append(Component.space()).append(var4);

         for (Player var7 : Bukkit.getOnlinePlayers()) {
            if (!this.participants.contains(var7.getUniqueId())) {
               var7.sendMessage(var5);
            }
         }
      }
   }
}
