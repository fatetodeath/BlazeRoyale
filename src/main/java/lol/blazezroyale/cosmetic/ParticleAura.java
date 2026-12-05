package lol.blazezroyale.cosmetic;

import java.util.ArrayList;
import java.util.concurrent.ThreadLocalRandom;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.animation.DeathAnimation;
import lol.blazezroyale.minigame.EntityAnimation;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ParticleAura extends EntityAnimation {
   public ParticleAura(@NotNull RoyalePlugin var1) {
      super(var1, DeathAnimation.BLOOD);
   }

   @Override
   public void play(@NotNull Location var1, @Nullable Player var2) {
      Location var3 = ground(var1);
      ThreadLocalRandom var4 = ThreadLocalRandom.current();
      blockBurst(var3.clone().add(0.0, 1.0, 0.0), Material.REDSTONE_BLOCK, 80, 0.35);
      sound(var3, "minecraft:entity.player.hurt", 1.0F, 0.6F);
      sound(var3, "minecraft:block.honey_block.break", 1.0F, 0.5F);
      ArrayList var5 = new ArrayList();

      for (int var6 = 0; var6 < 4; var6++) {
         float var7 = (float)var4.nextDouble(0.5, 1.2);
         float var8 = (float)var4.nextDouble(-0.5, 0.5);
         float var9 = (float)var4.nextDouble(-0.5, 0.5);
         float var10 = (float)var4.nextDouble(Math.PI);
         Material var11 = Material.REDSTONE_BLOCK;
         BlockDisplay var12 = this.block(var3, var11, var8, 0.01F + (float)var6 * 0.002F, var9, 0.01F, 0.01F, 0.01F);
         var5.add(var12);
         byte var13 = 1;
         this.later(
            (long)((var13 | var6) + (var13 & var6)),
            () -> animate(var12, transformation(var8 - var7 / 2.0F, 0.01F, var9 - var7 / 2.0F, var7, 0.01F, var7, var10), 3)
         );
      }

      this.later(100L, () -> {
         for (BlockDisplay var2x : (java.util.Collection<BlockDisplay>) (var5)) {
            animate(var2x, transformation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F), 30);
         }
      });
      this.later(131L, () -> this.remove(var5));
   }
}
