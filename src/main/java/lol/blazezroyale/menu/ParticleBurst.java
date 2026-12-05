package lol.blazezroyale.menu;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.animation.DeathAnimation;
import lol.blazezroyale.minigame.EntityAnimation;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ParticleBurst extends EntityAnimation {
   public ParticleBurst(@NotNull RoyalePlugin var1) {
      super(var1, DeathAnimation.FROZEN);
   }

   @Override
   public void play(@NotNull Location var1, @Nullable Player var2) {
      Location var3 = ground(var1);
      var3.setPitch(0.0F);
      ArrayList var4 = new ArrayList();
      var4.add(this.block(var3, Material.LIGHT_BLUE_CONCRETE, -0.25F, 0.0F, -0.125F, 0.5F, 1.5F, 0.25F));
      var4.add(this.block(var3, Material.LIGHT_BLUE_CONCRETE, 0.25F, 0.75F, -0.125F, 0.2F, 0.75F, 0.25F));
      var4.add(this.block(var3, Material.LIGHT_BLUE_CONCRETE, -0.45F, 0.75F, -0.125F, 0.2F, 0.75F, 0.25F));
      ItemDisplay var5 = this.item(var3.clone().add(0.0, 1.75, 0.0), head(var2), 1.0F);
      var5.setRotation(var3.getYaw() + 180.0F, 0.0F);
      var4.add(var5);
      BlockDisplay var6 = this.block(var3, Material.ICE, -0.55F, 0.0F, -0.55F, 1.1F, 0.05F, 1.1F);
      this.later(1L, () -> animate(var6, transformation(-0.55F, 0.0F, -0.55F, 1.1F, 2.15F, 1.1F, 0.0F), 8));
      sound(var3, "minecraft:entity.player.hurt_freeze", 1.0F, 0.8F);
      sound(var3, "minecraft:block.glass.place", 1.0F, 0.6F);

      for (byte var7 = 0; var7 < 40; var7 += 3) {
         this.later((long)((var7 ^ 1) + ((var7 & 1) << 1)), () -> particle(var3.clone().add(0.0, 1.1, 0.0), Particle.SNOWFLAKE, 8, 0.6, 0.02));
      }

      this.later(10L, () -> sound(var3, "minecraft:block.powder_snow.place", 1.0F, 0.8F));
      this.later(45L, () -> this.m149(var3, var6, var4));
   }

   private void m149(@NotNull Location var1, @NotNull BlockDisplay var2, @NotNull List<Display> var3) {
      this.remove(new Entity[]{var2});
      this.remove(var3);
      sound(var1, "minecraft:block.glass.break", 1.4F, 0.8F);
      sound(var1, "minecraft:block.glass.break", 1.2F, 1.2F);
      blockBurst(var1.clone().add(0.0, 1.0, 0.0), Material.ICE, 70, 0.5);
      particle(var1.clone().add(0.0, 1.0, 0.0), Particle.SNOWFLAKE, 40, 0.6, 0.15);
      ThreadLocalRandom var4 = ThreadLocalRandom.current();
      ArrayList var5 = new ArrayList();

      for (int var6 = 0; var6 < 14; var6++) {
         float var7 = (float)var4.nextDouble(0.18, 0.38);
         Location var8 = var1.clone().add(var4.nextDouble(-0.4, 0.4), var4.nextDouble(0.2, 1.9), var4.nextDouble(-0.4, 0.4));
         BlockDisplay var9 = this.block(var8, var6 % 3 == 0 ? Material.PACKED_ICE : Material.ICE, -var7 / 2.0F, 0.0F, -var7 / 2.0F, var7, var7, var7);
         var5.add(var9);
         double var10 = var4.nextDouble(Math.PI * 2);
         double var12 = var4.nextDouble(1.2, 2.6);
         Location var14 = var8.clone().add(Math.cos(var10) * var12 * 0.5, 0.6, Math.sin(var10) * var12 * 0.5);
         Location var15 = var1.clone().add(Math.cos(var10) * var12, 0.0, Math.sin(var10) * var12);
         this.later(1L, () -> glide(var9, var14, 4));
         this.later(5L, () -> glide(var9, var15, 5));
         this.later(10L, () -> animate(var9, transformation(-var7 / 2.0F, 0.0F, -var7 / 2.0F, var7, var7 * 0.3F, var7, (float)var10), 3));
      }

      this.later(40L, () -> {
         for (BlockDisplay var2x : (java.util.Collection<BlockDisplay>) (var5)) {
            animate(var2x, transformation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F), 15);
         }
      });
      this.later(56L, () -> this.remove(var5));
   }
}
