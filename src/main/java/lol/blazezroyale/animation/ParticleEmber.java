package lol.blazezroyale.animation;

import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.minigame.EntityAnimation;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ParticleEmber extends EntityAnimation {
   public ParticleEmber(@NotNull RoyalePlugin var1) {
      super(var1, DeathAnimation.SOULS);
   }

   @Override
   public void play(@NotNull Location var1, @Nullable Player var2) {
      Location var3 = ground(var1).add(0.0, 1.4, 0.0);
      var3.setPitch(0.0F);
      ItemDisplay var4 = this.item(var3, head(var2), 0.9F);
      sound(var3, "minecraft:particle.soul_escape", 2.0F, 0.8F);
      sound(var3, "minecraft:entity.allay.death", 0.6F, 0.6F);

      for (int var5 = 1; var5 <= 10; var5++) {
         int var6 = var5;
         Location var7 = var3.clone().add(0.0, (double)var5 * 0.32, 0.0);
         var7.setYaw(var3.getYaw() + (float)var5 * 36.0F);
         this.later((long)var5 * 5L, () -> {
            glide(var4, var7, 5);
            particle(var7, Particle.SOUL, 6, 0.25, 0.02);
            particle(var7.clone().add(0.0, -0.5, 0.0), Particle.SCULK_SOUL, 3, 0.2, 0.02);
            particle(var7.clone().add(0.0, -0.6, 0.0), Particle.SOUL_FIRE_FLAME, 4, 0.15, 0.01);
            if (var6 % 3 == 0) {
               sound(var7, "minecraft:particle.soul_escape", 1.4F, 0.9F + (float)var6 * 0.05F);
            }
         });
      }

      this.later(50L, () -> animate(var4, transformation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F), 10));
      this.later(61L, () -> {
         particle(var3.clone().add(0.0, 3.2, 0.0), Particle.SOUL, 25, 0.3, 0.05);
         this.remove(new Entity[]{var4});
      });
   }
}
