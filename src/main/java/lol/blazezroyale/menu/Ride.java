package lol.blazezroyale.menu;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import lol.blazezroyale.cosmetic.GhastType;
import lol.blazezroyale.cosmetic.SeatMover;
import lol.blazezroyale.mapart.RideKindResolver;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.EnderDragon;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.entity.EnderDragon.Phase;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Vector;

public final class Ride {
   private final World world;
   private final NamespacedKey tagKey;
   private final Vector start;
   private final Vector direction;
   private final Vector side;
   private final double length;
   private final double speed;
   private final RideKind kind;
   private final int jumpDelay;
   private final boolean silent;
   private final double seatHeight;
   private final double spacing;
   private final double formationSpacing;
   private final List<RideSeat> vehicles = new ArrayList<>();
   private final Map<UUID, RideAnimation> seats = new LinkedHashMap<>();
   private double travelled;
   private int age;
   private boolean launched;

   public Ride(World var1, NamespacedKey var2, double var3, double var5, double var7, double var9, ConfigurationSection var11) {
      this.world = var1;
      this.tagKey = var2;
      ThreadLocalRandom var12 = ThreadLocalRandom.current();
      double var13 = var12.nextDouble(Math.PI * 2);
      Vector var15 = new Vector(Math.cos(var13), 0.0, Math.sin(var13));
      Vector var16 = new Vector(-var15.getZ(), 0.0, var15.getX());
      double var17 = var7 * 0.85;
      double var19 = var12.nextDouble(-0.25, 0.25) * var7;
      double var21 = Math.sqrt(Math.max(1.0, var17 * var17 - var19 * var19));
      Vector var23 = new Vector(var3, var9, var5).add(var16.clone().multiply(var19));
      this.start = var23.clone().subtract(var15.clone().multiply(var21));
      this.direction = var15;
      this.side = var16;
      this.length = var21 * 2.0;
      this.speed = Math.max(0.2, var11 == null ? 1.0 : var11.getDouble("speed", 1.0));
      this.kind = RideKindResolver.resolveKind(var11 == null ? "DRAGON" : var11.getString("vehicle", "DRAGON"));
      this.jumpDelay = Math.max(0, var11 == null ? 3 : var11.getInt("jump-delay", 3)) * 20;
      this.silent = var11 == null || var11.getBoolean("silent", true);
      double var24 = var11 == null ? -1.0 : var11.getDouble("seat-height", -1.0);
      this.seatHeight = var24 >= 0.0 ? var24 : this.kind.seatHeight;
      double var26 = var11 == null ? -1.0 : var11.getDouble("seat-spacing", -1.0);
      this.spacing = var26 > 0.0 ? var26 : this.kind.spacing;
      this.formationSpacing = Math.max(4.0, var11 == null ? 26.0 : var11.getDouble("formation-spacing", 26.0));
   }

   public RideKind kind() {
      return this.kind;
   }

   public List<List<Player>> plan(List<List<Player>> var1, int var2) {
      int var3 = Math.max(1, var2);
      if (this.kind == RideKind.HAPPY_GHAST) {
         var3 = Math.min(var3, 4);
      }

      ArrayList var4 = new ArrayList();
      ArrayList var5 = new ArrayList();

      for (List var7 : var1) {
         if (!var5.isEmpty()) {
            int var10000 = var5.size();
            int var12 = var7.size();
            int var11 = var10000;
            if ((var11 | var12) + (var11 & var12) > var3) {
               var4.add(var5);
               var5 = new ArrayList();
            }
         }

         for (Player var9 : (java.util.Collection<Player>) (var7)) {
            if (var5.size() >= var3) {
               var4.add(var5);
               var5 = new ArrayList();
            }

            var5.add(var9);
         }
      }

      if (!var5.isEmpty()) {
         var4.add(var5);
      }

      this.vehicles.clear();

      for (int var13 = 0; var13 < var4.size(); var13++) {
         RideSeat var14 = new RideSeat();
         int var15 = ((var13 | 1) + (var13 & 1)) / 2;
         var14.lateral = (double)var15 * this.formationSpacing * (double)(var13 % 2 == 1 ? 1 : -1);
         var14.back = (double)var15 * this.formationSpacing * 0.45;

         for (Player var10 : (java.util.Collection<Player>) ((List)var4.get(var13))) {
            var14.riders.add(var10.getUniqueId());
         }

         this.vehicles.add(var14);
      }

      return var4;
   }

   public Location seatLocation(Player var1) {
      for (RideSeat var3 : this.vehicles) {
         int var4 = var3.riders.indexOf(var1.getUniqueId());
         if (var4 >= 0) {
            double[] var5 = this.m81(var4, var3.riders.size());
            Vector var6 = this.m26(var3, 0.0)
               .add(this.side.clone().multiply(var5[0]))
               .add(this.direction.clone().multiply(var5[1]))
               .add(new Vector(0.0, this.seatHeight, 0.0));
            Location var7 = var6.toLocation(this.world);
            var7.setDirection(this.direction);
            return var7;
         }
      }

      Location var8 = this.start.toLocation(this.world);
      var8.setDirection(this.direction);
      return var8;
   }

   private double[] m81(int var1, int var2) {
      int var3 = Math.max(1, Math.min(this.kind.columns, var2));
      int var11 = (var2 | var3) + (var2 & var3);
      int var4 = (var11 + -2 + 1) / var3;
      int var5 = var1 / var3;
      int var6 = var1 % var3;
      double var7 = ((double)var6 - (double)(var3 + -2 + 1) / 2.0) * this.spacing;
      double var9 = ((double)(var4 + -2 + 1) / 2.0 - (double)var5) * this.spacing + this.kind.forwardShift;
      return new double[]{var7, var9};
   }

   private Vector m26(RideSeat var1, double var2) {
      return this.start.clone().add(this.direction.clone().multiply(var2 - var1.back)).add(this.side.clone().multiply(var1.lateral));
   }

   public Location startLocation() {
      Location var1 = this.start.toLocation(this.world);
      var1.setDirection(this.direction);
      return var1;
   }

   public void launch() {
      this.launched = true;
      float var1 = (float)Math.toDegrees(Math.atan2(-this.direction.getX(), this.direction.getZ()));

      for (RideSeat var3 : this.vehicles) {
         Location var4 = this.m26(var3, 0.0).toLocation(this.world);
         var4.setYaw(this.kind == RideKind.DRAGON ? var1 + 180.0F : var1);
         var3.entity = this.m258(var4);

         for (int var5 = 0; var5 < var3.riders.size(); var5++) {
            UUID var6 = var3.riders.get(var5);
            Player var7 = Bukkit.getPlayer(var6);
            if (var7 != null && var7.getWorld().equals(this.world)) {
               double[] var8 = this.m81(var5, var3.riders.size());
               RideAnimation var9 = new RideAnimation();
               var9.vehicle = var3;
               var9.side = var8[0];
               var9.forward = var8[1];
               Location var10 = this.m107(var3, var9, 0.0).toLocation(this.world);
               var10.setYaw(var1);
               var9.display = (ItemDisplay)this.world.spawn(var10, ItemDisplay.class, var1x -> {
                  var1x.setPersistent(false);
                  var1x.setTeleportDuration(3);
                  var1x.setInvulnerable(true);
                  var1x.getPersistentDataContainer().set(this.tagKey, PersistentDataType.STRING, "seat");
               });
               var7.setFlying(false);
               var7.setAllowFlight(false);
               var9.display.addPassenger(var7);
               this.seats.put(var6, var9);
            }
         }
      }
   }

   private Entity m258(Location var1) {
      Entity var2 = null;
      if (this.kind == RideKind.DRAGON) {
         var2 = this.world.spawn(var1, EnderDragon.class, var1x -> {
            var1x.setPersistent(false);
            var1x.setSilent(this.silent);
            var1x.setInvulnerable(true);
            var1x.setRemoveWhenFarAway(false);
            var1x.setCollidable(false);
            var1x.setPhase(Phase.CIRCLING);
            var1x.getPersistentDataContainer().set(this.tagKey, PersistentDataType.STRING, "bus");
         });
      } else if (this.kind == RideKind.HAPPY_GHAST) {
         EntityType var3 = GhastType.happyGhastType();
         if (var3 != null) {
            var2 = this.world.spawnEntity(var1, var3);
            var2.setPersistent(false);
            var2.setSilent(this.silent);
            var2.setInvulnerable(true);
            if (var2 instanceof Mob var4) {
               var4.setAware(false);
               var4.setRemoveWhenFarAway(false);
            }

            if (var2 instanceof LivingEntity var9) {
               var9.setCollidable(false);
               var9.setAI(false);
               EntityEquipment var5 = var9.getEquipment();
               Material var6 = Material.matchMaterial("PURPLE_HARNESS");
               if (var5 != null && var6 != null) {
                  try {
                     var5.setItem(EquipmentSlot.BODY, new ItemStack(var6));
                  } catch (Throwable var8) {
                  }
               }
            }

            var2.getPersistentDataContainer().set(this.tagKey, PersistentDataType.STRING, "bus");
         }
      }

      return var2;
   }

   private Vector m107(RideSeat var1, RideAnimation var2, double var3) {
      return this.m26(var1, var3)
         .add(this.side.clone().multiply(var2.side))
         .add(this.direction.clone().multiply(var2.forward))
         .add(new Vector(0.0, this.seatHeight, 0.0));
   }

   public void tick() {
      if (this.launched) {
         int var7 = this.age;
         this.age = (var7 ^ 1) + ((var7 & 1) << 1);
         this.travelled = this.travelled + this.speed;
         float var1 = (float)Math.toDegrees(Math.atan2(-this.direction.getX(), this.direction.getZ()));

         for (RideSeat var3 : this.vehicles) {
            if (var3.entity != null && var3.entity.isValid()) {
               Location var4 = this.m26(var3, this.travelled).toLocation(this.world);
               var4.setYaw(this.kind == RideKind.DRAGON ? var1 + 180.0F : var1);
               Entity var6 = var3.entity;
               if (var6 instanceof EnderDragon) {
                  EnderDragon var5 = (EnderDragon)var6;
                  if (var5.getPhase() != Phase.CIRCLING) {
                     var5.setPhase(Phase.CIRCLING);
                  }

                  var5.teleport(var4);
                  if (this.age % 20 == 1) {
                     var5.setVelocity(this.direction.clone().multiply(this.speed));
                  }
               } else {
                  var3.entity.teleport(var4);
               }
            }
         }

         for (RideAnimation var9 : this.seats.values()) {
            if (var9.display != null && var9.display.isValid()) {
               Location var10 = this.m107(var9.vehicle, var9, this.travelled + this.speed * 2.0).toLocation(this.world);
               var10.setYaw(var1);
               SeatMover.moveSeat(var9.display, var10);
            }
         }
      }
   }

   public boolean riding(UUID var1) {
      return this.seats.containsKey(var1);
   }

   public Collection<UUID> riders() {
      return new ArrayList<>(this.seats.keySet());
   }

   public boolean canJump() {
      return this.age >= this.jumpDelay;
   }

   public void release(UUID var1) {
      RideAnimation var2 = this.seats.remove(var1);
      if (var2 != null && var2.display != null) {
         if (var2.display.isValid()) {
            var2.display.eject();
            var2.display.remove();
         }
      }
   }

   public boolean done() {
      return this.travelled >= this.length;
   }

   public boolean emptied() {
      return this.launched && this.seats.isEmpty();
   }

   public float progress() {
      return (float)Math.max(0.0, Math.min(1.0, 1.0 - this.travelled / Math.max(1.0, this.length)));
   }

   public Location position() {
      Location var1 = this.start.clone().add(this.direction.clone().multiply(Math.min(this.travelled, this.length))).toLocation(this.world);
      var1.setDirection(this.direction);
      return var1;
   }

   public void removeVehicles() {
      for (RideSeat var2 : this.vehicles) {
         if (var2.entity != null && var2.entity.isValid()) {
            var2.entity.remove();
         }
      }
   }

   public void remove() {
      for (RideAnimation var2 : this.seats.values()) {
         if (var2.display != null && var2.display.isValid()) {
            var2.display.eject();
            var2.display.remove();
         }
      }

      this.seats.clear();
      this.removeVehicles();
   }
}
