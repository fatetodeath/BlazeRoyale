package lol.blazezroyale.minigame;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.animation.DeathAnimation;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.util.Transformation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

public abstract class EntityAnimation {
   private static final Set<Entity> SPAWNED = ConcurrentHashMap.newKeySet();
   public final RoyalePlugin plugin;
   private final DeathAnimation type;

   public static void removeAll() {
      for (Entity var1 : SPAWNED) {
         var1.remove();
      }

      SPAWNED.clear();
   }

   public EntityAnimation(@NotNull RoyalePlugin var1, @NotNull DeathAnimation var2) {
      this.plugin = var1;
      this.type = var2;
   }

   public abstract void play(@NotNull Location var1, @Nullable Player var2);

   @NotNull
   public DeathAnimation getType() {
      return this.type;
   }

   @NotNull
   public static Location ground(@NotNull Location var0) {
      Location var1 = var0.clone();
      Block var2 = var1.getBlock();

      for (int var3 = 0; var3 <= 6; var3++) {
         int var5 = -var3;
         Block var4 = var2.getRelative(0, (var5 & -2) - (~var5 & 1), 0);
         if (!var4.isPassable()) {
            var1.setY((double)var4.getY() + var4.getBoundingBox().getHeight());
            return var1;
         }
      }

      return var1;
   }

   @NotNull
   public BlockDisplay block(@NotNull Location var1, @NotNull Material var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      BlockDisplay var9 = (BlockDisplay)var1.getWorld().spawn(var1, BlockDisplay.class, var8x -> {
         var8x.setBlock(var2.createBlockData());
         var8x.setTransformation(transformation(var3, var4, var5, var6, var7, var8, 0.0F));
         this.m120(var8x);
      });
      SPAWNED.add(var9);
      return var9;
   }

   @NotNull
   public ItemDisplay item(@NotNull Location var1, @NotNull ItemStack var2, float var3) {
      ItemDisplay var4 = (ItemDisplay)var1.getWorld().spawn(var1, ItemDisplay.class, var3x -> {
         var3x.setItemStack(var2);
         var3x.setTransformation(transformation(0.0F, 0.0F, 0.0F, var3, var3, var3, 0.0F));
         this.m120(var3x);
      });
      SPAWNED.add(var4);
      return var4;
   }

   public void track(@NotNull Entity var1) {
      SPAWNED.add(var1);
   }

   private void m120(@NotNull Display var1) {
      var1.setPersistent(false);
      var1.setInterpolationDelay(0);
      var1.setInterpolationDuration(0);
      var1.setTeleportDuration(0);
      var1.setShadowRadius(0.0F);
   }

   @NotNull
   public static Transformation transformation(float var0, float var1, float var2, float var3, float var4, float var5, float var6) {
      return new Transformation(new Vector3f(var0, var1, var2), new AxisAngle4f(var6, 0.0F, 1.0F, 0.0F), new Vector3f(var3, var4, var5), new AxisAngle4f());
   }

   public static void animate(@NotNull Display var0, @NotNull Transformation var1, int var2) {
      if (!var0.isDead()) {
         var0.setInterpolationDelay(0);
         var0.setInterpolationDuration(var2);
         var0.setTransformation(var1);
      }
   }

   public static void glide(@NotNull Display var0, @NotNull Location var1, int var2) {
      if (!var0.isDead()) {
         var0.setTeleportDuration(Math.max(0, Math.min(59, var2)));
         var0.teleport(var1);
      }
   }

   public void later(long var1, @NotNull Runnable var3) {
      Bukkit.getScheduler().runTaskLater(this.plugin, var3, Math.max(1L, var1));
   }

   public void remove(@NotNull Entity... var1) {
      for (Entity var5 : var1) {
         SPAWNED.remove(var5);
         var5.remove();
      }
   }

   public void remove(@NotNull Iterable<? extends Entity> var1) {
      for (Entity var3 : var1) {
         SPAWNED.remove(var3);
         var3.remove();
      }
   }

   @NotNull
   public static ItemStack head(@Nullable Player var0) {
      ItemStack var1 = new ItemStack(Material.PLAYER_HEAD);
      if (var0 != null && var1.getItemMeta() instanceof SkullMeta var2) {
         var2.setPlayerProfile(var0.getPlayerProfile());
         var1.setItemMeta(var2);
         return var1;
      } else {
         return var1;
      }
   }

   public static void blockBurst(@NotNull Location var0, @NotNull Material var1, int var2, double var3) {
      World var5 = var0.getWorld();
      if (var5 != null) {
         try {
            var5.spawnParticle(Particle.BLOCK, var0, var2, var3, var3, var3, 0.0, var1.createBlockData());
         } catch (Throwable var7) {
         }
      }
   }

   public static void particle(@NotNull Location var0, @NotNull Particle var1, int var2, double var3, double var5) {
      World var7 = var0.getWorld();
      if (var7 != null) {
         try {
            var7.spawnParticle(var1, var0, var2, var3, var3, var3, var5);
         } catch (Throwable var9) {
         }
      }
   }

   public static void sound(@NotNull Location var0, @NotNull String var1, float var2, float var3) {
      World var4 = var0.getWorld();
      if (var4 != null) {
         var4.playSound(var0, var1, var2, var3);
      }
   }
}
