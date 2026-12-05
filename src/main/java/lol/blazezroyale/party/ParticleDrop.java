package lol.blazezroyale.party;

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

public final class ParticleDrop extends EntityAnimation {
   private static final double[] DROP = new double[]{14.0, 13.2, 11.6, 9.2, 6.0, 2.0, 0.0};

   public ParticleDrop(@NotNull RoyalePlugin var1) {
      super(var1, DeathAnimation.ANVIL);
   }

   @Override
   public void play(@NotNull Location var1, @Nullable Player var2) {
      Location var3 = ground(var1);
      var3.setPitch(0.0F);
      BlockDisplay var4 = this.block(var3.clone().add(0.0, DROP[0], 0.0), Material.ANVIL, -0.5F, 0.0F, -0.5F, 1.0F, 1.0F, 1.0F);
      sound(var3, "minecraft:block.anvil.use", 0.6F, 0.5F);

      for (int var5 = 1; var5 < DROP.length; var5++) {
         Location var6 = var3.clone().add(0.0, DROP[var5], 0.0);
         this.later((long)var5 * 2L, () -> glide(var4, var6, 2));
      }

      int var7 = DROP.length;
      long var8 = (long)((var7 & -2) - (~var7 & 1)) * 2L + 1L;
      this.later(var8, () -> {
         sound(var3, "minecraft:block.anvil.land", 1.6F, 0.8F);
         sound(var3, "minecraft:entity.generic.explode", 0.5F, 1.4F);
         blockBurst(var3.clone().add(0.0, 0.2, 0.0), Material.ANVIL, 40, 0.5);
         blockBurst(var3.clone().add(0.0, 0.1, 0.0), Material.DIRT, 30, 0.6);
         particle(var3.clone().add(0.0, 0.2, 0.0), Particle.CLOUD, 25, 0.5, 0.08);
         animate(var4, transformation(-0.55F, 0.0F, -0.55F, 1.1F, 0.85F, 1.1F, 0.0F), 2);
      });
      this.later(var8 + 3L, () -> animate(var4, transformation(-0.5F, 0.0F, -0.5F, 1.0F, 1.0F, 1.0F, 0.0F), 3));
      this.later(var8 + 50L, () -> animate(var4, transformation(-0.5F, -1.0F, -0.5F, 1.0F, 1.0F, 1.0F, 0.0F), 20));
      this.later(var8 + 71L, () -> this.remove(new Entity[]{var4}));
   }
}
