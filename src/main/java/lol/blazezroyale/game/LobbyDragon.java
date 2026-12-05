package lol.blazezroyale.game;

import lol.blazezroyale.party.VectorFromYaw;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.entity.EnderDragon;
import org.bukkit.entity.EnderDragon.Phase;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

public final class LobbyDragon {
   public static final String TAG = "lobby-dragon";
   private final NamespacedKey tagKey;
   private final Location center;
   private final double radius;
   private final double height;
   private final double step;
   private EnderDragon enderDragon;
   private double angle;
   private int age;

   public LobbyDragon(@NotNull NamespacedKey var1, @NotNull Location var2, double var3, double var5, double var7) {
      this.tagKey = var1;
      this.center = var2.clone();
      this.radius = Math.max(8.0, var3);
      this.height = var5;
      this.step = (Math.PI * 2) / Math.max(5.0, var7) / 20.0;
   }

   public void tick() {
      World var1 = this.center.getWorld();
      if (var1 != null && !var1.getPlayers().isEmpty()) {
         this.angle = (this.angle + this.step) % (Math.PI * 2);
         Location var2 = this.m178(this.angle);
         if (!var1.isChunkLoaded(var2.getBlockX() >> 4, var2.getBlockZ() >> 4)) {
            this.remove();
         } else {
            if (this.enderDragon == null || !this.enderDragon.isValid()) {
               this.enderDragon = this.spawn(var1, var2);
            }

            if (this.enderDragon.getPhase() != Phase.CIRCLING) {
               this.enderDragon.setPhase(Phase.CIRCLING);
            }

            this.enderDragon.teleport(var2);
            int var3;
            int var10000 = var3 = this.age;
            this.age = (var3 | 1) + (var3 & 1);
            if (var10000 % 20 == 0) {
               this.enderDragon.setVelocity(VectorFromYaw.direction(this.angle).multiply(this.radius * this.step));
            }
         }
      } else {
         this.remove();
      }
   }

   public void remove() {
      if (this.enderDragon != null && this.enderDragon.isValid()) {
         this.enderDragon.remove();
      }

      this.enderDragon = null;
   }

   @NotNull
   private Location m178(double var1) {
      Vector var3 = VectorFromYaw.direction(var1);
      Location var4 = this.center.clone().add(Math.cos(var1) * this.radius, this.height + Math.sin(var1 * 2.0) * 4.0, Math.sin(var1) * this.radius);
      var4.setYaw((float)Math.toDegrees(Math.atan2(-var3.getX(), var3.getZ())) + 180.0F);
      var4.setPitch(0.0F);
      return var4;
   }

   @NotNull
   private EnderDragon spawn(@NotNull World var1, @NotNull Location var2) {
      return (EnderDragon)var1.spawn(var2, EnderDragon.class, var1x -> {
         var1x.setPersistent(false);
         var1x.setSilent(true);
         var1x.setInvulnerable(true);
         var1x.setRemoveWhenFarAway(false);
         var1x.setCollidable(false);
         var1x.setPhase(Phase.CIRCLING);
         var1x.getPersistentDataContainer().set(this.tagKey, PersistentDataType.STRING, "lobby-dragon");
      });
   }
}
