package lol.blazezroyale.match;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.core.ItemFactory;
import lol.blazezroyale.core.PointOfInterest;
import lol.blazezroyale.game.GameMap;
import lol.blazezroyale.game.Zone;
import lol.blazezroyale.mapart.BorderShrink;
import lol.blazezroyale.party.ThemeColors;
import lol.blazezroyale.party.TitleTiming;
import lol.blazezroyale.server.TextFormat;
import lol.blazezroyale.van.CrateMove;
import org.bukkit.Chunk;
import org.bukkit.HeightMap;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Directional;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Transformation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class MatchScheduler {
   private static final float PANEL_TILT = (float)Math.toRadians(27.0);
   private final RoyalePlugin plugin;
   private final Match match;
   private final World world;
   private final GameMap map;
   private final List<Integer> schedule = new ArrayList<>();
   private final List<CrateOpening> falling = new ArrayList<>();
   private final List<Chunk> tickets = new ArrayList<>();
   private final Material crateBlock;

   public MatchScheduler(RoyalePlugin var1, Match var2, World var3, GameMap var4) {
      this.plugin = var1;
      this.match = var2;
      this.world = var3;
      this.map = var4;
      this.crateBlock = ItemFactory.block(var1.config().getString("airdrops.block"), Material.CHEST);
      if (var1.config().getBoolean("airdrops.enabled", true)) {
         int var5 = Math.max(0, var1.config().getInt("airdrops.count", 3));
         int[] var6 = TextFormat.range(var1.config().getString("airdrops.first", "300-420"), 360);
         int[] var7 = TextFormat.range(var1.config().getString("airdrops.interval", "240-330"), 300);
         int var8 = TextFormat.roll(var6);

         for (int var9 = 0; var9 < var5; var9++) {
            this.schedule.add(var8);
            int var11 = TextFormat.roll(var7);
            var8 = (var8 ^ var11) + ((var8 & var11) << 1);
         }
      }
   }

   public void second(int var1) {
      while (!this.schedule.isEmpty() && this.schedule.get(0) <= var1) {
         this.schedule.remove(0);
         this.launch();
      }
   }

   public void launch() {
      BorderShrink var1 = this.match.zone();
      ThreadLocalRandom var2 = ThreadLocalRandom.current();
      ArrayList var3 = new ArrayList();

      for (Zone var5 : this.map.pois()) {
         double var6 = var5.x() - var1.targetX();
         double var8 = var5.z() - var1.targetZ();
         if (Math.sqrt(var6 * var6 + var8 * var8) <= Math.max(var1.targetRadius(), var1.radius() * 0.6)) {
            var3.add(var5);
         }
      }

      if (var3.isEmpty()) {
         for (Zone var13 : this.map.pois()) {
            double var15 = var13.x() - var1.x();
            double var21 = var13.z() - var1.z();
            if (Math.sqrt(var15 * var15 + var21 * var21) <= var1.radius()) {
               var3.add(var13);
            }
         }
      }

      int var12 = Math.max(1, this.plugin.config().getInt("airdrops.per-drop", 2));
      ArrayList var14 = new ArrayList();
      if (!var3.isEmpty()) {
         Collections.shuffle(var3);

         for (int var16 = 0; var16 < Math.min(var12, var3.size()); var16++) {
            Zone var7 = (Zone)var3.get(var16);
            double var22 = Math.max(0.0, (double)var7.radius() * 0.4);
            var14.add(new PointOfInterest(var7.name(), var7.x() + var2.nextDouble(-var22, var22 + 0.001), var7.z() + var2.nextDouble(-var22, var22 + 0.001)));
         }
      } else {
         if (this.plugin.config().getBoolean("airdrops.pois-only", true) && !this.map.pois().isEmpty()) {
            return;
         }

         for (int var17 = 0; var17 < var12; var17++) {
            double var19 = var2.nextDouble(Math.PI * 2);
            double var9 = Math.sqrt(var2.nextDouble()) * Math.max(1.0, var1.radius() * 0.8);
            var14.add(
               new PointOfInterest(this.plugin.messages().raw("airdrop-unknown-poi"), var1.x() + Math.cos(var19) * var9, var1.z() + Math.sin(var19) * var9)
            );
         }
      }

      for (PointOfInterest var20 : (java.util.Collection<PointOfInterest>) (var14)) {
         int var23 = (int)Math.floor(var20.x());
         int var24 = (int)Math.floor(var20.z());
         this.world.getChunkAtAsync(var23 >> 4, var24 >> 4).thenAccept(var3x -> {
            if (!this.match.ended()) {
               var3x.addPluginChunkTicket(this.plugin);
               this.tickets.add(var3x);
               Block var4 = this.world.getHighestBlockAt(var23, var24, HeightMap.MOTION_BLOCKING_NO_LEAVES);
               this.m278(var4.getRelative(BlockFace.UP).getLocation());
            }
         });
      }

      this.announce(var14);
   }

   private void announce(@NotNull List<PointOfInterest> var1) {
      if (!var1.isEmpty()) {
         for (Player var3 : this.world.getPlayers()) {
            PointOfInterest var4 = this.m266(var1, var3.getLocation());
            if (var4 != null) {
               this.plugin
                  .messages()
                  .send(
                     var3,
                     "airdrop",
                     "{poi}",
                     var4.poiName(),
                     "{x}",
                     String.valueOf((int)Math.floor(var4.x())),
                     "{z}",
                     String.valueOf((int)Math.floor(var4.z()))
                  );
               ThemeColors.show(
                  var3,
                  TextFormat.mini(this.plugin.titles().getString("titles.airdrop")),
                  TextFormat.mini(this.plugin.titles().getString("titles.airdrop-subtitle"), "{poi}", var4.poiName()),
                  new TitleTiming(5, 40, 10)
               );
            }
         }

         Effects.sound(this.world.getPlayers(), "minecraft:block.beacon.activate", 1.0F, 1.4F);
      }
   }

   @Nullable
   private PointOfInterest m266(@NotNull List<PointOfInterest> var1, @NotNull Location var2) {
      PointOfInterest var3 = null;
      double var4 = Double.MAX_VALUE;

      for (PointOfInterest var7 : var1) {
         double var8 = var7.distanceSquared(var2);
         if (var8 < var4) {
            var4 = var8;
            var3 = var7;
         }
      }

      return var3;
   }

   private void m278(@NotNull Location var1) {
      CrateOpening var2 = new CrateOpening();
      var2.target = var1;
      var2.total = Math.max(40, this.plugin.config().getInt("airdrops.fall-seconds", 14) * 20);
      var2.startY = var1.getY() + (double)Math.max(10, this.plugin.config().getInt("airdrops.fall-height", 60));
      Location var3 = var1.clone().add(0.5, var2.startY - var1.getY(), 0.5);
      var2.crate = this.m30(var3, this.m125(), new Vector3f(-0.5F, 0.0F, -0.5F), new Quaternionf(), new Vector3f(1.0F, 1.0F, 1.0F), var2);
      var2.crate.setTeleportDuration(2);
      this.m30(var3, Material.WHITE_WOOL.createBlockData(), new Vector3f(-0.75F, 5.4F, -0.75F), new Quaternionf(), new Vector3f(1.5F, 0.2F, 1.5F), var2);

      for (int var4 = 0; var4 < 8; var4++) {
         float var5 = (float)((Math.PI / 4) * (double)var4);
         Quaternionf var6 = new Quaternionf().rotateY(var5).rotateX(PANEL_TILT);
         Vector3f var7 = new Vector3f((float)(Math.sin((double)var5) * 0.7), 5.4F, (float)(Math.cos((double)var5) * 0.7));
         Vector3f var8 = var6.transform(new Vector3f(-0.6F, 0.0F, 0.0F));
         this.m30(var3, (var4 % 2 == 0 ? Material.RED_WOOL : Material.WHITE_WOOL).createBlockData(), var7.add(var8), var6, new Vector3f(1.2F, 0.2F, 1.5F), var2);
      }

      double var16 = 0.7 + 1.5 * Math.cos((double)PANEL_TILT);
      double var17 = 5.4 - 1.5 * Math.sin((double)PANEL_TILT);

      for (int var18 = 0; var18 < 4; var18++) {
         double var9 = (Math.PI / 4) + (Math.PI / 2) * (double)var18;
         Vector3f var11 = new Vector3f((float)(Math.signum(Math.sin(var9)) * 0.42), 1.0F, (float)(Math.signum(Math.cos(var9)) * 0.42));
         Vector3f var12 = new Vector3f((float)(Math.sin(var9) * var16 * 0.92), (float)var17, (float)(Math.cos(var9) * var16 * 0.92));
         Vector3f var13 = new Vector3f(var12).sub(var11);
         Quaternionf var14 = new Quaternionf().rotationTo(new Vector3f(0.0F, 1.0F, 0.0F), new Vector3f(var13).normalize());
         Vector3f var15 = var14.transform(new Vector3f(-0.025F, 0.0F, -0.025F));
         this.m30(var3, Material.WHITE_WOOL.createBlockData(), var11.add(var15), var14, new Vector3f(0.05F, var13.length(), 0.05F), var2);
      }

      for (DisplayTransform var20 : var2.parts) {
         if (var20.display() != var2.crate) {
            var2.crate.addPassenger(var20.display());
         }
      }

      this.falling.add(var2);
   }

   @NotNull
   private BlockDisplay m30(
      @NotNull Location var1, @NotNull BlockData var2, @NotNull Vector3f var3, @NotNull Quaternionf var4, @NotNull Vector3f var5, @NotNull CrateOpening var6
   ) {
      BlockDisplay var7 = (BlockDisplay)this.world.spawn(var1, BlockDisplay.class, var5x -> {
         var5x.setPersistent(false);
         var5x.setBlock(var2);
         var5x.setTransformation(new Transformation(var3, var4, var5, new Quaternionf()));
         var5x.getPersistentDataContainer().set(this.plugin.keys().entity(), PersistentDataType.STRING, "airdrop");
      });
      var6.parts.add(new DisplayTransform(var7, new Vector3f(var3), new Quaternionf(var4), new Vector3f(var5)));
      return var7;
   }

   private void m249(@NotNull CrateOpening var1) {
      double var2 = (double)var1.ticks / 20.0;
      Quaternionf var4 = new Quaternionf().rotateX((float)(0.11 * Math.sin(var2 * 2.1))).rotateZ((float)(0.08 * Math.sin(var2 * 1.4 + 1.0)));
      Vector3f var5 = new Vector3f(0.0F, 5.4F, 0.0F);

      for (DisplayTransform var7 : var1.parts) {
         BlockDisplay var8 = var7.display();
         if (var8.isValid()) {
            Vector3f var9 = var4.transform(new Vector3f(var7.translation()).sub(var5)).add(var5);
            var8.setInterpolationDelay(0);
            var8.setInterpolationDuration(10);
            var8.setTransformation(new Transformation(var9, new Quaternionf(var4).mul(var7.rotation()), var7.scale(), new Quaternionf()));
         }
      }
   }

   private void m140(@NotNull CrateOpening var1) {
      for (DisplayTransform var3 : var1.parts) {
         if (var3.display().isValid()) {
            var3.display().remove();
         }
      }

      var1.parts.clear();
   }

   public void tick() {
      Iterator var1 = this.falling.iterator();

      while (var1.hasNext()) {
         CrateOpening var2 = (CrateOpening)var1.next();
         int var9 = var2.ticks;
         var2.ticks = (var9 | 1) + (var9 & 1);
         double var3 = Math.min(1.0, (double)var2.ticks / (double)var2.total);
         double var5 = var2.startY - (var2.startY - var2.target.getY()) * var3;
         if (var2.ticks % 2 == 0 && var2.crate != null && var2.crate.isValid()) {
            Location var7 = var2.target.clone().add(0.5, 0.0, 0.5);
            var7.setY(var5);
            CrateMove.moveCrate(var2.crate, var7);
         }

         if (var2.ticks % 10 == 0) {
            this.m249(var2);
         }

         if (var2.ticks % 10 == 0) {
            for (double var10 = var2.target.getY(); var10 < var5; var10 += 2.5) {
               Effects.particle(this.world, "END_ROD", var2.target.clone().add(0.5, var10 - var2.target.getY(), 0.5), 1, 0.05, 0.0);
            }

            Effects.particle(this.world, "CLOUD", var2.target.clone().add(0.5, var5 - var2.target.getY() + 0.5, 0.5), 4, 0.4, 0.01);
         }

         if (var2.ticks >= var2.total) {
            var1.remove();
            this.m294(var2);
         }
      }
   }

   private void m294(CrateOpening var1) {
      this.m140(var1);

      Block var2;
      for (var2 = var1.target.getBlock(); !var2.getType().isAir() && !var2.isReplaceable(); var2 = var2.getRelative(BlockFace.UP)) {
         int var10000 = var2.getY();
         int var4 = this.world.getMaxHeight();
         if (var10000 >= (var4 & -2) - (~var4 & 1)) {
            break;
         }
      }

      var2.setBlockData(this.m125(), false);
      this.match.chests().addAirdrop(var2);
      Location var3 = var2.getLocation().add(0.5, 0.6, 0.5);
      Effects.particle(this.world, "EXPLOSION", var3, 2, 0.4, 0.0);
      Effects.particle(this.world, "CLOUD", var3, 30, 0.8, 0.05);
      Effects.sound(var3, "minecraft:entity.generic.explode", 1.2F, 1.4F);
   }

   @NotNull
   private BlockData m125() {
      BlockData var1 = this.crateBlock.createBlockData();
      if (var1 instanceof Directional var2 && var2.getFaces().contains(BlockFace.UP)) {
         var2.setFacing(BlockFace.UP);
      }

      return var1;
   }

   public void cleanup() {
      for (CrateOpening var2 : this.falling) {
         this.m140(var2);
      }

      this.falling.clear();

      for (Chunk var6 : this.tickets) {
         try {
            var6.removePluginChunkTicket(this.plugin);
         } catch (Throwable var4) {
         }
      }

      this.tickets.clear();
   }
}
