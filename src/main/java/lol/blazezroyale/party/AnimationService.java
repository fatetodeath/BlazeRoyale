package lol.blazezroyale.party;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.command.Branding;
import lol.blazezroyale.match.Effects;
import lol.blazezroyale.player.LevelService;
import lol.blazezroyale.server.TextFormat;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;

public final class AnimationService {
   private final RoyalePlugin royalePlugin;
   private final Map<UUID, BukkitTask> animations = new ConcurrentHashMap<>();

   public AnimationService(@NotNull RoyalePlugin var1) {
      this.royalePlugin = var1;
   }

   public boolean isEnabled() {
      return this.royalePlugin.config().getBoolean("levels.show-as-xp-level", true);
   }

   public void show(@NotNull Player var1, int var2) {
      if (this.isEnabled()) {
         this.cancel(var1.getUniqueId());
         LevelService var3 = this.royalePlugin.levels();
         var1.setLevel(var3.level(var2));
         var1.setExp((float)var3.progress(var2));
      }
   }

   public void animate(@NotNull final Player var1, final int var2, final int var3, final int var4) {
      if (this.isEnabled() && !this.royalePlugin.getBotService().contains(var1.getUniqueId())) {
         this.cancel(var1.getUniqueId());
         final LevelService var5 = this.royalePlugin.levels();
         final UUID var6 = var1.getUniqueId();
         BukkitTask var7 = (new BukkitRunnable() {
               private int tick;
               private int lastLevel = var5.level(var2);

               public void run() {
                  if (!var1.isOnline()) {
                     this.stop();
                  } else {
                     int var7 = this.tick;
                     this.tick = (var7 ^ 1) + ((var7 & 1) << 1);
                     double var1x = Math.min(1.0, (double)this.tick / 50.0);
                     double var3x = 1.0 - Math.pow(1.0 - var1x, 3.0);
                     int var8;
                     int var10000 = var8 = var2;
                     var7 = var3;
                     var8 = (int)Math.round((double)(var7 - var8) * var3x);
                     var7 = var10000;
                     int var5x = (var7 ^ var8) + ((var7 & var8) << 1);
                     int var6x = var5.level(var5x);
                     var1.setLevel(var6x);
                     var1.setExp((float)var5.progress(var5x));
                     if (var6x > this.lastLevel) {
                        this.lastLevel = var6x;
                        Effects.sound(var1, "minecraft:entity.player.levelup", 0.8F, 1.2F);
                     } else if (this.tick % 4 == 0 && var1x < 1.0) {
                        Effects.sound(var1, "minecraft:entity.experience_orb.pickup", 0.25F, 0.9F + (float)var1x * 0.6F);
                     }

                     var1.sendActionBar(
                        Branding.forViewer(
                           var1,
                           TextFormat.mini(
                              AnimationService.this.royalePlugin.titles().getString("hud.xp-gained", ""),
                              "{gained}",
                              String.valueOf(var4),
                              "{level}",
                              String.valueOf(var6x),
                              "{progress}",
                              String.valueOf(var5.levelXp(var5x)),
                              "{needed}",
                              String.valueOf(var5.perLevel())
                           )
                        )
                     );
                     if (var1x >= 1.0) {
                        this.stop();
                     }
                  }
               }

               private void stop() {
                  int var1x = this.getTaskId();
                  this.cancel();
                  AnimationService.this.animations.computeIfPresent(var6, (var1xxx, var2xx) -> (BukkitTask)(var2xx.getTaskId() == var1x ? null : var2xx));
               }
            })
            .runTaskTimer(this.royalePlugin, 1L, 1L);
         this.animations.put(var6, var7);
      }
   }

   public void cancel(@NotNull UUID var1) {
      BukkitTask var2 = this.animations.remove(var1);
      if (var2 != null) {
         var2.cancel();
      }
   }

   public void cancelAll() {
      for (BukkitTask var2 : this.animations.values()) {
         var2.cancel();
      }

      this.animations.clear();
   }
}
