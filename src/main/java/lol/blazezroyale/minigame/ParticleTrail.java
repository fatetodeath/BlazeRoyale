package lol.blazezroyale.minigame;

import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.animation.DeathAnimation;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.FireworkEffect.Type;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Firework;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ParticleTrail extends EntityAnimation {
   public ParticleTrail(@NotNull RoyalePlugin var1) {
      super(var1, DeathAnimation.ROCKET);
   }

   @Override
   public void play(@NotNull Location var1, @Nullable Player var2) {
      Location var3 = ground(var1).add(0.0, 1.6, 0.0);
      var3.setPitch(0.0F);
      ItemDisplay var4 = this.item(var3, head(var2), 1.1F);
      sound(var3, "minecraft:entity.firework_rocket.launch", 1.5F, 0.8F);
      particle(var3, Particle.CLOUD, 20, 0.3, 0.05);
      double var5 = 0.0;

      for (int var7 = 1; var7 <= 14; var7++) {
         var5 += 0.35 + (double)var7 * 0.12;
         Location var8 = var3.clone().add(0.0, var5, 0.0);
         var8.setYaw(var3.getYaw() + (float)var7 * 40.0F);
         this.later((long)var7 * 2L, () -> {
            glide(var4, var8, 2);
            particle(var8.clone().add(0.0, -0.4, 0.0), Particle.FIREWORK, 6, 0.08, 0.02);
            particle(var8.clone().add(0.0, -0.4, 0.0), Particle.FLAME, 3, 0.05, 0.01);
         });
      }

      Location var9 = var3.clone().add(0.0, var5, 0.0);
      this.later(30L, () -> {
         this.remove(new Entity[]{var4});
         this.m164(var9);
      });
   }

   private void m164(@NotNull Location var1) {
      if (var1.getWorld() != null) {
         Firework var2 = (Firework)var1.getWorld()
            .spawn(
               var1,
               Firework.class,
               var1x -> {
                  FireworkMeta var2x = var1x.getFireworkMeta();
                  var2x.addEffect(
                     FireworkEffect.builder()
                        .with(Type.BALL_LARGE)
                        .withColor(new Color[]{Color.fromRGB(16733695), Color.fromRGB(11032055), Color.WHITE})
                        .withFade(Color.fromRGB(6091489))
                        .trail(true)
                        .flicker(true)
                        .build()
                  );
                  var2x.setPower(0);
                  var1x.setFireworkMeta(var2x);
                  var1x.getPersistentDataContainer().set(this.plugin.keys().item(), PersistentDataType.STRING, "cosmetic");
               }
            );
         this.track(var2);
         this.later(1L, () -> {
            if (var2.isValid()) {
               var2.detonate();
            }
         });
      }
   }
}
