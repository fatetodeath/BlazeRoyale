package lol.blazezroyale.minigame;

import io.netty.channel.Channel;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.animation.RoyalePlayer;
import lol.blazezroyale.npc.NpcFactory;
import lol.blazezroyale.player.NpcMode;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class BotService {
   private final RoyalePlugin royalePlugin;
   private final Map<UUID, RoyalePlayer> bots = new ConcurrentHashMap<>();

   public BotService(@NotNull RoyalePlugin var1) {
      this.royalePlugin = var1;
   }

   public boolean isSupported() {
      return NpcFactory.isSupported(this.royalePlugin.getLogger());
   }

   @Nullable
   public RoyalePlayer spawn(@NotNull Location var1, @Nullable UUID var2) {
      String var3 = this.royalePlugin.getDisguiseService().pickName();
      UUID var4 = UUID.nameUUIDFromBytes(("OfflinePlayer:" + var3).getBytes(StandardCharsets.UTF_8));
      if (Bukkit.getPlayer(var4) == null && Bukkit.getPlayerExact(var3) == null) {
         NpcMode var5 = NpcMode.getByName(this.royalePlugin.config().getString("bots.default-mode", "fight"));
         RoyalePlayer var6 = new RoyalePlayer(var4, var3, var5 == null ? NpcMode.FIGHT : var5, var2);
         this.bots.put(var4, var6);
         Channel var7 = NpcFactory.spawn(var3, var4, var1, this.royalePlugin.getLogger());
         if (var7 == null) {
            this.bots.remove(var4);
            return null;
         } else {
            var6.setChannel(var7);
            return var6;
         }
      } else {
         return null;
      }
   }

   public boolean remove(@NotNull UUID var1) {
      RoyalePlayer var2 = this.bots.get(var1);
      if (var2 == null) {
         return false;
      } else {
         Player var3 = var2.getBukkitPlayer();
         if (var3 != null) {
            NpcFactory.remove(var3, var2.getChannel(), this.royalePlugin.getLogger());
         } else if (var2.getChannel() != null) {
            var2.getChannel().close();
         }

         this.bots.remove(var1);
         this.m91(var1);
         return true;
      }
   }

   public int removeAll() {
      int var1 = 0;

      for (UUID var3 : new ArrayList<>(this.bots.keySet())) {
         if (this.remove(var3)) {
            var1++;
         }
      }

      return var1;
   }

   public void forget(@NotNull UUID var1) {
      RoyalePlayer var2 = this.bots.remove(var1);
      if (var2 != null) {
         this.m91(var1);
         if (var2.getChannel() != null) {
            var2.getChannel().close();
         }
      }
   }

   public boolean contains(@NotNull UUID var1) {
      return this.bots.containsKey(var1);
   }

   @Nullable
   public RoyalePlayer getBot(@NotNull UUID var1) {
      return this.bots.get(var1);
   }

   @Nullable
   public RoyalePlayer getBot(@NotNull String var1) {
      for (RoyalePlayer var3 : this.bots.values()) {
         if (var3.getName().equalsIgnoreCase(var1)) {
            return var3;
         }
      }

      return null;
   }

   @NotNull
   public Collection<RoyalePlayer> getBots() {
      return Collections.unmodifiableCollection(this.bots.values());
   }

   private void m91(@NotNull UUID var1) {
      if (!this.royalePlugin.isEnabled()) {
         this.m133(var1);
      } else {
         Bukkit.getScheduler().runTaskLater(this.royalePlugin, () -> this.m133(var1), 40L);
      }
   }

   private void m133(@NotNull UUID var1) {
      File var2 = ((World)Bukkit.getWorlds().get(0)).getWorldFolder();
      String var3 = var1.toString();

      for (File var6 : List.of(
         new File(var2, "playerdata/" + var3 + ".dat"),
         new File(var2, "playerdata/" + var3 + ".dat_old"),
         new File(var2, "stats/" + var3 + ".json"),
         new File(var2, "advancements/" + var3 + ".json")
      )) {
         try {
            Files.deleteIfExists(var6.toPath());
         } catch (IOException var8) {
            this.royalePlugin.getLogger().warning("Could not delete " + var6.getName() + " of a test bot: " + var8.getMessage());
         }
      }
   }
}
