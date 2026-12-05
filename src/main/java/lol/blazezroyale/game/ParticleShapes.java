package lol.blazezroyale.game;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.animation.DeathAnimation;
import lol.blazezroyale.minigame.EntityAnimation;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.util.Transformation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ParticleShapes extends EntityAnimation {
   private static final float[][] PARTS = new float[][]{
      {0.0F, 0.0F, -0.125F, 0.25F, 0.75F, 0.25F, 1.0F},
      {-0.25F, 0.0F, -0.125F, 0.25F, 0.75F, 0.25F, 1.0F},
      {-0.25F, 0.75F, -0.125F, 0.5F, 0.75F, 0.25F, 4.0F},
      {0.25F, 0.75F, -0.125F, 0.25F, 0.75F, 0.25F, 5.0F},
      {-0.5F, 0.75F, -0.125F, 0.25F, 0.75F, 0.25F, 5.0F}
   };

   public ParticleShapes(@NotNull RoyalePlugin var1) {
      super(var1, DeathAnimation.STATUE);
   }

   @Override
   public void play(@NotNull Location var1, @Nullable Player var2) {
      Location var3 = ground(var1);
      var3.setPitch(0.0F);
      ArrayList var4 = new ArrayList();
      BlockDisplay var5 = this.block(var3, Material.POLISHED_ANDESITE, -0.45F, 0.0F, -0.45F, 0.9F, 0.14F, 0.9F);
      var4.add(var5);

      for (float[] var9 : PARTS) {
         BlockDisplay var10 = this.block(var3, Material.STONE, var9[0], 0.14F + var9[1], var9[2], var9[3], 0.001F, var9[5]);
         var4.add(var10);
         this.later((long)var9[6], () -> animate(var10, transformation(var9[0], 0.14F + var9[1], var9[2], var9[3], var9[4], var9[5], 0.0F), 6));
      }

      ItemDisplay var11 = this.item(var3.clone().add(0.0, 1.8900000005960464, 0.0), head(var2), 1.0F);
      var11.setRotation(var3.getYaw() + 180.0F, 0.0F);
      sound(var3, "minecraft:block.stone.place", 1.0F, 0.6F);

      for (int var12 = 0; var12 < 5; var12++) {
         double var13 = 0.14F + (double)var12 * 0.45;
         this.later((long)var12 * 2L + 1L, () -> {
            blockBurst(var3.clone().add(0.0, var13, 0.0), Material.STONE, 14, 0.25);
            sound(var3, "minecraft:block.stone.place", 0.8F, 0.7F + (float)var13 * 0.2F);
         });
      }

      this.later(12L, () -> {
         this.remove(new Entity[]{var11});
         BlockDisplay var4x = this.block(var3, Material.STONE, -0.25F, 1.64F, -0.25F, 0.5F, 0.5F, 0.5F);
         var4.add(var4x);
         blockBurst(var3.clone().add(0.0, 1.8900000005960464, 0.0), Material.STONE, 30, 0.3);
         sound(var3, "minecraft:block.stone.break", 1.0F, 0.5F);
         sound(var3, "minecraft:entity.zombie_villager.converted", 0.7F, 0.6F);
      });
      this.later(70L, () -> this.m200(var3, var4));
   }

   private void m200(@NotNull Location var1, @NotNull List<BlockDisplay> var2) {
      ThreadLocalRandom var3 = ThreadLocalRandom.current();
      sound(var1, "minecraft:block.stone.break", 1.2F, 0.6F);
      sound(var1, "minecraft:entity.generic.explode", 0.4F, 1.6F);
      blockBurst(var1.clone().add(0.0, 1.0, 0.0), Material.STONE, 60, 0.45);

      for (BlockDisplay var5 : var2) {
         Transformation var6 = var5.getTransformation();
         animate(
            var5,
            transformation(
               var6.getTranslation().x() + (float)var3.nextDouble(-0.6, 0.6),
               0.0F,
               var6.getTranslation().z() + (float)var3.nextDouble(-0.6, 0.6),
               0.0F,
               0.0F,
               0.0F,
               (float)var3.nextDouble(-1.2, 1.2)
            ),
            12
         );
      }

      this.later(13L, () -> this.remove(var2));
   }
}
