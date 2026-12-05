package lol.blazezroyale.npc;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.animation.RoyalePlayer;
import lol.blazezroyale.game.PartyCommands;
import lol.blazezroyale.game.Zone;
import lol.blazezroyale.mapart.BorderShrink;
import lol.blazezroyale.match.Match;
import lol.blazezroyale.menu.Ride;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class NpcBrain implements Runnable {
   private final RoyalePlugin royalePlugin;
   private int ticks;

   public NpcBrain(@NotNull RoyalePlugin var1) {
      this.royalePlugin = var1;
   }

   @Override
   public void run() {
      int var5 = this.ticks;
      this.ticks = (var5 | 1) + (var5 & 1);

      for (RoyalePlayer var3 : this.royalePlugin.getBotService().getBots()) {
         Player var4 = var3.getBukkitPlayer();
         if (var4 != null && !var4.isDead()) {
            if (this.ticks % 20 == 0) {
               this.m327(var4);
            }

            NpcFactory.acceptTeleport(var4, this.royalePlugin.getLogger());
            this.m177(var4, var3);
            NpcFactory.tick(var4, this.royalePlugin.getLogger());
         }
      }
   }

   private void m327(@NotNull Player var1) {
      List var2 = this.royalePlugin.parties().inviters(var1.getUniqueId());
      if (!var2.isEmpty()) {
         PartyCommands.accept(this.royalePlugin, var1, (UUID)var2.get(0));
      }
   }

   private void m177(@NotNull Player var1, @NotNull RoyalePlayer var2) {
      Match var3;
      label47: {
         var3 = this.royalePlugin.game().match();
         if (var3 != null) {
            if (!var3.ended() && var1.getWorld().equals(var3.world()) && var3.isAlive(var1)) {
               boolean var10000 = true;
               break label47;
            }
         }

         boolean var5 = false;
      }

      if (var1.getGameMode() == GameMode.SPECTATOR) {
         this.m15(var1);
      } else if (var3.riding(var1)) {
         this.m227(var1, var2, var3);
      } else if (var1.isGliding()) {
         this.glide(var1, var2, var3);
      } else {
         var2.setGlideTarget(null);
         if (var3.frozen()) {
            this.m15(var1);
         } else {
            switch (var2.getMode()) {
               case IDLE:
                  this.m15(var1);
                  break;
               case FOLLOW:
                  this.follow(var1, var2, var3);
                  break;
               case FIGHT:
                  this.fight(var1, var2, var3);
            }
         }
      }
   }

   private void m227(@NotNull Player var1, @NotNull RoyalePlayer var2, @NotNull Match var3) {
      this.m15(var1);
      ThreadLocalRandom var4 = ThreadLocalRandom.current();
      if (!var2.isThanked() && var4.nextInt(300) == 0) {
         var2.setThanked(true);
         var3.thank(var1);
      }

      Ride var5 = var3.bus();
      if (var5 != null && var5.canJump()) {
         if (var2.getDropProgress() <= 0.0) {
            var2.setDropProgress(0.15 + var4.nextDouble() * 0.7);
         }

         if (!((double)var5.progress() > var2.getDropProgress())) {
            var2.setDropProgress(0.0);
            var2.setThanked(false);
            var2.setGlideTarget(this.m94(var3));
            var3.drop(var1);
         }
      }
   }

   private void glide(@NotNull Player var1, @NotNull RoyalePlayer var2, @Nullable Match var3) {
      Location var4 = var2.getGlideTarget();
      if (var4 == null && var3 != null) {
         var4 = this.m94(var3);
         var2.setGlideTarget(var4);
      }

      if (var4 == null) {
         this.m13(var1, 0.0F, 0.0F, false, var1.getLocation().getYaw(), 30.0F);
      } else {
         Location var5 = var1.getLocation();
         double var6 = var4.getX() - var5.getX();
         double var8 = var4.getZ() - var5.getZ();
         double var10 = Math.hypot(var6, var8);
         this.m13(var1, 0.0F, 0.0F, false, this.m33(var6, var8), var10 > 40.0 ? 12.0F : 55.0F);
      }
   }

   @Nullable
   private Location m94(@NotNull Match var1) {
      ThreadLocalRandom var2 = ThreadLocalRandom.current();
      List var3 = var1.map().pois();
      if (!var3.isEmpty() && var2.nextInt(4) != 0) {
         Zone var9 = (Zone)var3.get(var2.nextInt(var3.size()));
         double var10 = var2.nextDouble(Math.PI * 2);
         double var11 = var2.nextDouble(Math.max(4.0, (double)var9.radius() * 0.7));
         return new Location(var1.world(), var9.x() + Math.cos(var10) * var11, var9.y(), var9.z() + Math.sin(var10) * var11);
      } else {
         BorderShrink var4 = var1.zone();
         double var5 = var2.nextDouble(Math.PI * 2);
         double var7 = Math.sqrt(var2.nextDouble()) * var4.radius() * 0.7;
         return new Location(var1.world(), var4.x() + Math.cos(var5) * var7, 64.0, var4.z() + Math.sin(var5) * var7);
      }
   }

   private void fight(@NotNull Player var1, @NotNull RoyalePlayer var2, @NotNull Match var3) {
      Player var4 = var3.pvp() ? this.m121(var1, var3, 40.0) : null;
      if (var4 != null) {
         this.m119(var1, var2, var4);
      } else {
         var1.setSprinting(false);
         if (this.m305(var1, var3)) {
            BorderShrink var5 = var3.zone();
            this.m59(var1, var2, new Location(var1.getWorld(), var5.x(), var1.getLocation().getY(), var5.z()), true);
         } else {
            this.m193(var1, var2, var3);
         }
      }
   }

   private void follow(@NotNull Player var1, @NotNull RoyalePlayer var2, @Nullable Match var3) {
      if (var3 != null) {
         if (var3.pvp()) {
            Player var4 = this.m121(var1, var3, 6.0);
            if (var4 != null) {
               this.m119(var1, var2, var4);
               return;
            }
         }
      }

      Player var8 = var2.getOwnerUniqueId() == null ? null : Bukkit.getPlayer(var2.getOwnerUniqueId());
      if (var8 != null && var8.getWorld().equals(var1.getWorld()) && var8.getGameMode() != GameMode.SPECTATOR) {
         double var5 = var8.getLocation().distance(var1.getLocation());
         if (var5 > 64.0 && var8.isOnGround()) {
            var1.teleport(var8.getLocation());
         } else if (var5 <= 3.0) {
            var1.setSprinting(false);
            Location var7 = var1.getLocation();
            this.m13(var1, 0.0F, 0.0F, false, this.m33(var8.getLocation().getX() - var7.getX(), var8.getLocation().getZ() - var7.getZ()), 0.0F);
         } else {
            this.m59(var1, var2, var8.getLocation(), var5 > 6.0);
         }
      } else {
         this.m15(var1);
      }
   }

   private void m119(@NotNull Player var1, @NotNull RoyalePlayer var2, @NotNull Player var3) {
      this.m285(var1);
      Location var4 = var1.getEyeLocation();
      Location var5 = var3.getLocation().add(0.0, var3.getHeight() * 0.6, 0.0);
      double var6 = var5.getX() - var4.getX();
      double var8 = var5.getY() - var4.getY();
      double var10 = var5.getZ() - var4.getZ();
      double var12 = Math.hypot(var6, var10);
      double var14 = var1.getLocation().distance(var3.getLocation());
      ThreadLocalRandom var16 = ThreadLocalRandom.current();
      int var19 = var2.getStrafeTicks();
      var2.setStrafeTicks((var19 & -2) - (~var19 & 1));
      if (var2.getStrafeTicks() <= 0) {
         var19 = var16.nextInt(3);
         var2.setStrafe((float)((var19 & -2) - (~var19 & 1)) * 0.6F);
         int var20 = var16.nextInt(25);
         byte var22 = 10;
         var2.setStrafeTicks((var22 ^ var20) + ((var22 & var20) << 1));
      }

      boolean var17 = NpcFactory.isBlocked(var1, this.royalePlugin.getLogger());
      boolean var18 = var1.isOnGround();
      if (var14 <= 3.0 && var1.getAttackCooldown() >= 0.9F) {
         var1.attack(var3);
         var1.swingMainHand();
      }

      var1.setSprinting(var14 > 3.5);
      this.m13(var1, var14 < 2.0 ? 0.0F : 1.0F, var2.getStrafe(), true, this.m33(var6, var10), (float)(-Math.toDegrees(Math.atan2(var8, var12))));
   }

   private void m193(@NotNull Player var1, @NotNull RoyalePlayer var2, @NotNull Match var3) {
      Location var4 = var2.getWanderTarget();
      int var5 = var2.getWanderTicks();
      var2.setWanderTicks((var5 ^ 1) + ((var5 & 1) << 1));
      if (var4 == null
         || !var4.getWorld().equals(var1.getWorld())
         || var4.distanceSquared(var1.getLocation()) < 9.0
         || var2.getWanderTicks() > 400
         || var2.getStuckTicks() > 60) {
         var4 = this.m281(var1, var3);
         var2.setWanderTarget(var4);
         var2.setWanderTicks(0);
         var2.setStuckTicks(0);
      }

      this.m59(var1, var2, var4, false);
   }

   @NotNull
   private Location m281(@NotNull Player var1, @NotNull Match var2) {
      ThreadLocalRandom var3 = ThreadLocalRandom.current();
      Location var4 = var1.getLocation();
      BorderShrink var5 = var2.zone();
      double var6 = var3.nextDouble(Math.PI * 2);
      double var8 = 10.0 + var3.nextDouble(20.0);
      double var10 = var4.getX() + Math.cos(var6) * var8;
      double var12 = var4.getZ() + Math.sin(var6) * var8;
      if (Math.hypot(var10 - var5.x(), var12 - var5.z()) > Math.max(1.0, var5.radius() - 6.0)) {
         var10 = var5.x();
         var12 = var5.z();
      }

      return new Location(var1.getWorld(), var10, var4.getY(), var12);
   }

   private void m59(@NotNull Player var1, @NotNull RoyalePlayer var2, @NotNull Location var3, boolean var4) {
      Location var5 = var1.getLocation();
      boolean var6 = NpcFactory.isBlocked(var1, this.royalePlugin.getLogger());
      int var7 = var2.getStuckTicks();
      var2.setStuckTicks((var7 | 1) + (var7 & 1));
      var1.setSprinting(var4);
      this.m13(var1, 1.0F, 0.0F, var1.isOnGround(), this.m33(var3.getX() - var5.getX(), var3.getZ() - var5.getZ()), 0.0F);
   }

   private void m15(@NotNull Player var1) {
      var1.setSprinting(false);
      Location var2 = var1.getLocation();
      this.m13(var1, 0.0F, 0.0F, false, var2.getYaw(), var2.getPitch());
   }

   private void m13(@NotNull Player var1, float var2, float var3, boolean var4, float var5, float var6) {
      NpcFactory.steer(var1, var2, var3, var4, var5, var6, this.royalePlugin.getLogger());
   }

   @Nullable
   private Player m121(@NotNull Player var1, @NotNull Match var2, double var3) {
      Player var5 = null;
      double var6 = var3 * var3;

      for (Player var9 : var2.alivePlayers()) {
         if (!var9.equals(var1) && var9.getWorld().equals(var1.getWorld()) && var9.getGameMode() != GameMode.SPECTATOR && !var2.teammates(var1, var9)) {
            double var10 = var9.getLocation().distanceSquared(var1.getLocation());
            if (var10 < var6) {
               var6 = var10;
               var5 = var9;
            }
         }
      }

      return var5;
   }

   private boolean m305(@NotNull Player var1, @NotNull Match var2) {
      BorderShrink var3 = var2.zone();
      Location var4 = var1.getLocation();
      return Math.hypot(var4.getX() - var3.x(), var4.getZ() - var3.z()) > Math.max(1.0, var3.radius() - 6.0);
   }

   private void m285(@NotNull Player var1) {
      PlayerInventory var2 = var1.getInventory();
      int var3 = -1;
      int var4 = 0;

      for (int var5 = 0; var5 < 9; var5++) {
         ItemStack var6 = var2.getItem(var5);
         int var7 = var6 == null ? 0 : this.m151(var6.getType());
         if (var7 > var4) {
            var3 = var5;
            var4 = var7;
         }
      }

      if (var3 >= 0 && var2.getHeldItemSlot() != var3) {
         var2.setHeldItemSlot(var3);
      }
   }

   private int m151(@NotNull Material var1) {
      String var2 = var1.name();
      int var3 = var2.startsWith("NETHERITE_")
         ? 6
         : (var2.startsWith("DIAMOND_") ? 5 : (var2.startsWith("IRON_") ? 4 : (var2.startsWith("STONE_") ? 3 : (var2.startsWith("GOLDEN_") ? 2 : 1))));
      if (var2.endsWith("_SWORD")) {
         byte var6 = 20;
         return (var6 ^ var3) + ((var6 & var3) << 1);
      } else if (var2.endsWith("_AXE")) {
         byte var4 = 10;
         return (var4 | var3) + (var4 & var3);
      } else {
         return var1 == Material.MACE ? 18 : 0;
      }
   }

   private float m33(double var1, double var3) {
      return (float)Math.toDegrees(Math.atan2(-var1, var3));
   }
}
