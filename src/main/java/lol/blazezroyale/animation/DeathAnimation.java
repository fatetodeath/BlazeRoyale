package lol.blazezroyale.animation;

import java.util.Locale;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.command.ParticleTrail;
import lol.blazezroyale.core.ParticleEffect;
import lol.blazezroyale.cosmetic.ParticleAura;
import lol.blazezroyale.game.ParticleShapes;
import lol.blazezroyale.match.ParticleBurst;
import lol.blazezroyale.minigame.EntityAnimation;
import lol.blazezroyale.party.ParticleDrop;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public enum DeathAnimation {
   STATUE("statue") {
      @NotNull
      @Override
      public EntityAnimation createAnimation(@NotNull RoyalePlugin var1) {
         return new ParticleShapes(var1);
      }
   },
   LIGHTNING("lightning") {
      @NotNull
      @Override
      public EntityAnimation createAnimation(@NotNull RoyalePlugin var1) {
         return new ParticleBurst(var1);
      }
   },
   FROZEN("frozen") {
      @NotNull
      @Override
      public EntityAnimation createAnimation(@NotNull RoyalePlugin var1) {
         return new lol.blazezroyale.menu.ParticleBurst(var1);
      }
   },
   GRAVESTONE("gravestone") {
      @NotNull
      @Override
      public EntityAnimation createAnimation(@NotNull RoyalePlugin var1) {
         return new ParticleTrail(var1);
      }
   },
   ROCKET("rocket") {
      @NotNull
      @Override
      public EntityAnimation createAnimation(@NotNull RoyalePlugin var1) {
         return new lol.blazezroyale.minigame.ParticleTrail(var1);
      }
   },
   SOULS("souls") {
      @NotNull
      @Override
      public EntityAnimation createAnimation(@NotNull RoyalePlugin var1) {
         return new ParticleEmber(var1);
      }
   },
   ANVIL("anvil") {
      @NotNull
      @Override
      public EntityAnimation createAnimation(@NotNull RoyalePlugin var1) {
         return new ParticleDrop(var1);
      }
   },
   BLOOD("blood") {
      @NotNull
      @Override
      public EntityAnimation createAnimation(@NotNull RoyalePlugin var1) {
         return new ParticleAura(var1);
      }
   },
   FIREWORK("firework") {
      @NotNull
      @Override
      public EntityAnimation createAnimation(@NotNull RoyalePlugin var1) {
         return new ParticleEffect(var1, this, "FIREWORK", 60, "minecraft:entity.firework_rocket.blast", "minecraft:entity.firework_rocket.twinkle");
      }
   },
   HEARTS("hearts") {
      @NotNull
      @Override
      public EntityAnimation createAnimation(@NotNull RoyalePlugin var1) {
         return new ParticleEffect(var1, this, "HEART", 16, "minecraft:entity.player.levelup", "");
      }
   },
   EXPLOSION("explosion") {
      @NotNull
      @Override
      public EntityAnimation createAnimation(@NotNull RoyalePlugin var1) {
         return new ParticleEffect(var1, this, "EXPLOSION", 3, "minecraft:entity.generic.explode", "");
      }
   };

   private final String name;

   private DeathAnimation(@NotNull String var3) {
      this.name = var3;
   }

   @NotNull
   public abstract EntityAnimation createAnimation(@NotNull RoyalePlugin var1);

   @NotNull
   public String getName() {
      return this.name;
   }

   @Nullable
   public static DeathAnimation getByName(@Nullable String var0) {
      if (var0 == null) {
         return null;
      } else {
         String var1 = var0.toLowerCase(Locale.ROOT);

         for (DeathAnimation var5 : values()) {
            if (var5.getName().equals(var1)) {
               return var5;
            }
         }

         return null;
      }
   }
}
