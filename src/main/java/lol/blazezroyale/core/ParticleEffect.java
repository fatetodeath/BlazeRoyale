package lol.blazezroyale.core;

import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.animation.DeathAnimation;
import lol.blazezroyale.match.Effects;
import lol.blazezroyale.minigame.EntityAnimation;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ParticleEffect extends EntityAnimation {
   private final String particle;
   private final String firstSound;
   private final String secondSound;
   private final int count;

   public ParticleEffect(@NotNull RoyalePlugin var1, @NotNull DeathAnimation var2, @NotNull String var3, int var4, @NotNull String var5, @NotNull String var6) {
      super(var1, var2);
      this.particle = var3;
      this.count = var4;
      this.firstSound = var5;
      this.secondSound = var6;
   }

   @Override
   public void play(@NotNull Location var1, @Nullable Player var2) {
      Location var3 = var1.clone().add(0.0, 1.0, 0.0);
      Effects.particle(var3.getWorld(), this.particle, var3, this.count, 0.5, 0.2);
      sound(var3, this.firstSound, 1.4F, 1.0F);
      if (!this.secondSound.isEmpty()) {
         this.later(4L, () -> sound(var3, this.secondSound, 1.2F, 1.0F));
      }
   }
}
