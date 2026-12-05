package lol.blazezroyale.mapart;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import lol.blazezroyale.core.ItemFactory;
import lol.blazezroyale.npc.MapArtWall;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

public final class BorderShrink {
   private final World world;
   private final double mapRadius;
   private final double mapX;
   private final double mapZ;
   private final double endgameScale;
   private final double endgameDrift;
   private final double endgameTurn;
   private final double endgameSpeed;
   private final int endgameMoves;
   private double endgameAngle = Double.NaN;
   private final List<BorderConfig> phases = new ArrayList<>();
   private final double finalDamage;
   private final double minShift;
   private final MapArtWall wall;
   private int index;
   private BorderPhase stage = BorderPhase.WAIT;
   private int ticksLeft;
   private int stageTicks;
   private double x;
   private double z;
   private double radius;
   private double fromX;
   private double fromZ;
   private double fromRadius;
   private double toX;
   private double toZ;
   private double toRadius;

   public void slowDown(double var1) {
      if (!(var1 <= 1.0)) {
         for (int var3 = 0; var3 < this.phases.size(); var3++) {
            BorderConfig var4 = this.phases.get(var3);
            this.phases
               .set(
                  var3,
                  new BorderConfig(
                     (int)Math.round((double)var4.waitSeconds() * var1),
                     Math.max(1, (int)Math.round((double)var4.shrinkSeconds() * var1)),
                     var4.radius(),
                     var4.damage()
                  )
               );
         }
      }
   }

   public BorderShrink(World var1, double var2, double var4, double var6, ConfigurationSection var8, List<Map<?, ?>> var9) {
      this.world = var1;
      this.mapRadius = var6;
      this.mapX = var2;
      this.mapZ = var4;
      this.x = var2;
      this.z = var4;
      this.radius = var6;
      this.finalDamage = var8 == null ? 10.0 : var8.getDouble("final-damage", 10.0);
      this.minShift = var8 == null ? 0.5 : Math.max(0.0, Math.min(1.0, var8.getDouble("min-shift", 0.5)));

      for (Map var12 : (java.util.Collection<Map>) (var9 != null ? var9 : (var8 == null ? List.of() : var8.getMapList("phases")))) {
         int var13 = var12.get("wait") instanceof Number var14 ? var14.intValue() : 60;
         int var24 = var12.get("shrink") instanceof Number var26 ? var26.intValue() : 60;
         String var27 = String.valueOf(var12.get("radius") == null ? "50%" : var12.get("radius"));
         double var29 = var12.get("damage") instanceof Number var18 ? var18.doubleValue() : 1.0;
         this.phases.add(new BorderConfig(Math.max(0, var13), Math.max(1, var24), var27, var29));
      }

      ConfigurationSection var20 = var8 == null ? null : var8.getConfigurationSection("endgame");
      boolean var21 = var9 == null && var20 != null && var20.getBoolean("enabled", true);
      this.endgameMoves = Math.max(0, var20.getInt("moves", 4));
      this.endgameScale = var20 == null ? 0.55 : Math.max(0.05, Math.min(0.95, var20.getDouble("scale", 0.55)));
      this.endgameDrift = var20 == null ? 1.0 : Math.max(0.0, var20.getDouble("drift", 1.0));
      this.endgameTurn = Math.toRadians(var20 == null ? 35.0 : Math.max(0.0, Math.min(180.0, var20.getDouble("turn", 35.0))));
      this.endgameSpeed = var20 == null ? 4.0 : Math.max(0.5, var20.getDouble("max-speed", 4.0));

      for (int var22 = 0; var22 < this.endgameMoves; var22++) {
         this.phases
            .add(new BorderConfig(Math.max(0, var20.getInt("wait", 8)), Math.max(1, var20.getInt("shrink", 25)), "endgame", var20.getDouble("damage", 8.0)));
      }

      boolean var23 = var8 == null || var8.getBoolean("wall.enabled", true);
      Material var25 = ItemFactory.block(var8 == null ? null : var8.getString("wall.block"), Material.PURPLE_STAINED_GLASS);
      Material var28 = ItemFactory.block(var8 == null ? null : var8.getString("wall.still-block"), Material.WHITE_STAINED_GLASS);
      this.wall = new MapArtWall(
         var1,
         var25,
         var28,
         var8 == null ? 0.2 : var8.getDouble("wall.thickness", 0.2),
         var8 == null ? 2.0 : var8.getDouble("wall.panel-width", 2.0),
         var8 == null ? 0.0 : var8.getDouble("wall.max-distance", 0.0)
      );
   }

   public void start() {
      this.index = 0;
      if (this.phases.isEmpty()) {
         this.stage = BorderPhase.FINAL;
      } else {
         this.m109();
         if (this.wall != null) {
            this.wall.rebuild(this.radius, this.radius, false);
         }
      }
   }

   private void m109() {
      BorderConfig var1 = this.phases.get(this.index);
      this.stage = BorderPhase.WAIT;
      this.stageTicks = var1.waitSeconds() * 20;
      this.ticksLeft = this.stageTicks;
      if ("endgame".equals(var1.radius())) {
         this.m146();
      } else {
         this.toRadius = Math.max(0.0, Math.min(this.radius, this.m315(var1.radius())));
         double var2 = Math.max(0.0, this.radius - this.toRadius);
         ThreadLocalRandom var4 = ThreadLocalRandom.current();
         double var5 = var4.nextDouble(Math.PI * 2);
         double var7 = (this.minShift + (1.0 - this.minShift) * Math.sqrt(var4.nextDouble())) * var2;
         this.toX = this.x + Math.cos(var5) * var7;
         this.toZ = this.z + Math.sin(var5) * var7;
      }
   }

   private void m146() {
      int var10000 = this.index;
      int var15 = this.phases.size();
      boolean var1 = var10000 >= var15 + -2 + 1;
      this.toRadius = 0.0;
      ThreadLocalRandom var2 = ThreadLocalRandom.current();
      this.endgameAngle = Double.isNaN(this.endgameAngle)
         ? var2.nextDouble(Math.PI * 2)
         : this.endgameAngle + var2.nextDouble(-this.endgameTurn, this.endgameTurn + 1.0E-6);
      double var3 = (double)this.phases.get(this.index).shrinkSeconds();
      double var5 = Math.min(this.radius * this.endgameDrift * var2.nextDouble(0.8, 1.2), this.endgameSpeed * var3 + (this.radius - this.toRadius));
      double var7 = Math.max(0.0, this.mapRadius - this.toRadius);
      double var9 = this.x + Math.cos(this.endgameAngle) * var5;
      double var11 = this.z + Math.sin(this.endgameAngle) * var5;
      if (Math.hypot(var9 - this.mapX, var11 - this.mapZ) > var7) {
         this.endgameAngle = Math.atan2(this.mapZ - this.z, this.mapX - this.x) + var2.nextDouble(-this.endgameTurn, this.endgameTurn + 1.0E-6);
         var9 = this.x + Math.cos(this.endgameAngle) * var5;
         var11 = this.z + Math.sin(this.endgameAngle) * var5;
      }

      double var13 = Math.hypot(var9 - this.mapX, var11 - this.mapZ);
      if (var13 > var7 && var13 > 0.0) {
         var9 = this.mapX + (var9 - this.mapX) * var7 / var13;
         var11 = this.mapZ + (var11 - this.mapZ) * var7 / var13;
      }

      this.toX = var9;
      this.toZ = var11;
   }

   public boolean continuing() {
      if (this.index > 0) {
         if (this.index < this.phases.size() && "endgame".equals(this.phases.get(this.index).radius())) {
            int var1 = this.index;
            if ("endgame".equals(this.phases.get(var1 + -2 + 1).radius())) {
               return true;
            }
         }
      }

      return false;
   }

   private double m315(String var1) {
      String var2 = var1.trim();
      return var2.endsWith("%") ? this.mapRadius * ItemFactory.parseDouble(var2, 50.0) / 100.0 : ItemFactory.parseDouble(var2, this.mapRadius / 2.0);
   }

   public boolean tick() {
      if (this.stage == BorderPhase.FINAL) {
         return false;
      } else {
         int var3 = this.ticksLeft;
         this.ticksLeft = var3 + -2 + 1;
         if (this.stage == BorderPhase.SHRINK) {
            double var1 = 1.0 - (double)Math.max(0, this.ticksLeft) / (double)Math.max(1, this.stageTicks);
            this.x = this.fromX + (this.toX - this.fromX) * var1;
            this.z = this.fromZ + (this.toZ - this.fromZ) * var1;
            this.radius = this.fromRadius + (this.toRadius - this.fromRadius) * var1;
         }

         if (this.ticksLeft > 0) {
            return false;
         } else if (this.stage == BorderPhase.WAIT) {
            BorderConfig var4 = this.phases.get(this.index);
            this.stage = BorderPhase.SHRINK;
            this.stageTicks = var4.shrinkSeconds() * 20;
            this.ticksLeft = this.stageTicks;
            this.fromX = this.x;
            this.fromZ = this.z;
            this.fromRadius = this.radius;
            if (this.wall != null) {
               this.wall.rebuild(this.radius, this.toRadius, true);
            }

            return true;
         } else {
            this.x = this.toX;
            this.z = this.toZ;
            this.radius = this.toRadius;
            var3 = this.index;
            this.index = (var3 ^ 1) + ((var3 & 1) << 1);
            if (this.index >= this.phases.size()) {
               this.stage = BorderPhase.FINAL;
            } else {
               this.m109();
               if (this.wall != null && this.stageTicks > 0) {
                  this.wall.rebuild(this.radius, this.radius, false);
               }
            }

            return false;
         }
      }
   }

   public void syncWall(List<Player> var1) {
      if (this.wall != null) {
         if (this.stage == BorderPhase.SHRINK) {
            int var2 = Math.min(20, Math.max(1, this.ticksLeft));
            int var11 = this.ticksLeft;
            double var3 = 1.0 - (double)Math.max(0, var11 - var2) / (double)Math.max(1, this.stageTicks);
            double var5 = this.fromX + (this.toX - this.fromX) * var3;
            double var7 = this.fromZ + (this.toZ - this.fromZ) * var3;
            double var9 = this.fromRadius + (this.toRadius - this.fromRadius) * var3;
            this.wall.sync(var1, this.x, this.z, this.radius, var5, var7, var9, var2);
         } else {
            this.wall.sync(var1, this.x, this.z, this.radius, this.x, this.z, this.radius, 0);
         }
      }
   }

   public double distanceOutside(Location var1) {
      double var2 = var1.getX() - this.x;
      double var4 = var1.getZ() - this.z;
      return Math.sqrt(var2 * var2 + var4 * var4) - this.radius;
   }

   public boolean outside(Location var1) {
      return var1.getWorld() != null && var1.getWorld().equals(this.world) && this.distanceOutside(var1) > 0.0;
   }

   public double damage() {
      if (this.phases.isEmpty()) {
         return this.finalDamage;
      } else if (this.stage == BorderPhase.FINAL) {
         double var3;
         if (this.radius <= 0.5) {
            var3 = this.finalDamage;
         } else {
            List var4 = this.phases;
            int var2 = this.phases.size();
            var3 = ((BorderConfig)var4.get((var2 & -2) - (~var2 & 1))).damage();
         }

         return var3;
      } else {
         List var10000 = this.phases;
         int var10001 = this.index;
         int var1 = this.phases.size();
         return ((BorderConfig)var10000.get(Math.min(var10001, var1 + -2 + 1))).damage();
      }
   }

   public BorderPhase stage() {
      return this.stage;
   }

   public int phaseIndex() {
      return this.index;
   }

   public int phaseCount() {
      return this.phases.size();
   }

   public int secondsLeft() {
      return Math.max(0, (int)Math.ceil((double)this.ticksLeft / 20.0));
   }

   public int totalSecondsLeft() {
      if (this.stage != BorderPhase.FINAL && !this.phases.isEmpty()) {
         int var1 = this.secondsLeft();
         if (this.stage == BorderPhase.WAIT) {
            int var4 = this.phases.get(this.index).shrinkSeconds();
            var1 = (var1 | var4) + (var1 & var4);
         }

         int var3 = this.index;

         for (int var2 = (var3 | 1) + (var3 & 1); var2 < this.phases.size(); var2++) {
            int var6 = this.phases.get(var2).shrinkSeconds();
            var3 = this.phases.get(var2).waitSeconds();
            var6 = (var3 | var6) + (var3 & var6);
            var1 = (var1 ^ var6) + ((var1 & var6) << 1);
         }

         return var1;
      } else {
         return 0;
      }
   }

   public int totalSeconds() {
      int var1 = 0;

      for (BorderConfig var3 : this.phases) {
         int var5 = var3.shrinkSeconds();
         int var4 = var3.waitSeconds();
         var5 = (var4 ^ var5) + ((var4 & var5) << 1);
         var1 = (var1 ^ var5) + ((var1 & var5) << 1);
      }

      return var1;
   }

   public float progress() {
      return this.stage != BorderPhase.FINAL && this.stageTicks > 0
         ? (float)Math.max(0.0, Math.min(1.0, (double)this.ticksLeft / (double)this.stageTicks))
         : 0.0F;
   }

   public double x() {
      return this.x;
   }

   public double z() {
      return this.z;
   }

   public double radius() {
      return this.radius;
   }

   public double targetX() {
      return this.stage == BorderPhase.FINAL ? this.x : this.toX;
   }

   public double targetZ() {
      return this.stage == BorderPhase.FINAL ? this.z : this.toZ;
   }

   public double targetRadius() {
      return this.stage == BorderPhase.FINAL ? this.radius : this.toRadius;
   }

   public double mapRadius() {
      return this.mapRadius;
   }

   public void remove() {
      if (this.wall != null) {
         this.wall.clear();
      }
   }
}
