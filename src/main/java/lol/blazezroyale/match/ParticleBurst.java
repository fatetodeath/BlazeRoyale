package lol.blazezroyale.match;

import java.util.concurrent.ThreadLocalRandom;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.animation.DeathAnimation;
import lol.blazezroyale.minigame.EntityAnimation;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ParticleBurst extends EntityAnimation {
   public ParticleBurst(@NotNull RoyalePlugin var1) {
      super(var1, DeathAnimation.LIGHTNING);
   }

   @Override
   public void play(@NotNull Location var1, @Nullable Player var2) {
      Location var3 = ground(var1);
      ThreadLocalRandom var4 = ThreadLocalRandom.current();
      this.m62(var3);
      this.later(6L, () -> this.m62(var3.clone().add(var4.nextDouble(-0.8, 0.8), 0.0, var4.nextDouble(-0.8, 0.8))));
      this.later(13L, () -> this.m62(var3));
      BlockDisplay var5 = this.block(var3, Material.BLACK_CONCRETE, -0.05F, 0.01F, -0.05F, 0.1F, 0.02F, 0.1F);
      BlockDisplay var6 = this.block(var3, Material.MAGMA_BLOCK, -0.05F, 0.005F, -0.05F, 0.1F, 0.02F, 0.1F);
      this.later(1L, () -> {
         animate(var5, transformation(-0.9F, 0.01F, -0.9F, 1.8F, 0.02F, 1.8F, 0.4F), 4);
         animate(var6, transformation(-0.55F, 0.015F, -0.55F, 1.1F, 0.02F, 1.1F, 1.1F), 4);
      });

      for (byte var7 = 0; var7 < 50; var7 += 2) {
         byte var8 = var7;
         this.later((long)((var7 ^ 1) + ((var7 & 1) << 1)), () -> {
            Location var2x = var3.clone().add(0.0, 0.2 + (double)(var8 % 10) * 0.2, 0.0);
            particle(var2x, Particle.ELECTRIC_SPARK, 6, 0.35, 0.05);
            particle(var3.clone().add(0.0, 0.1, 0.0), Particle.LARGE_SMOKE, 2, 0.4, 0.01);
            if (var8 % 8 == 0) {
               particle(var3.clone().add(0.0, 0.2, 0.0), Particle.LAVA, 2, 0.4, 0.0);
            }
         });
      }

      this.later(80L, () -> {
         animate(var5, transformation(0.0F, 0.01F, 0.0F, 0.0F, 0.02F, 0.0F, 0.4F), 20);
         animate(var6, transformation(0.0F, 0.015F, 0.0F, 0.0F, 0.02F, 0.0F, 1.1F), 20);
      });
      this.later(101L, () -> this.remove(new Entity[]{var5, var6}));
   }

   private void m62(@NotNull Location var1) {
      if (var1.getWorld() != null) {
         var1.getWorld().strikeLightningEffect(var1);
         sound(var1, "minecraft:entity.lightning_bolt.thunder", 1.6F, 0.9F + (float)ThreadLocalRandom.current().nextDouble(0.2));
         sound(var1, "minecraft:entity.lightning_bolt.impact", 1.2F, 1.0F);
         particle(var1.clone().add(0.0, 1.0, 0.0), Particle.ELECTRIC_SPARK, 40, 0.5, 0.4);
      }
   }
}
