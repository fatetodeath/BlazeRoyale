package lol.blazezroyale.game;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.command.ChunkKey;
import lol.blazezroyale.core.ItemFactory;
import lol.blazezroyale.match.Effects;
import lol.blazezroyale.server.TextFormat;
import net.kyori.adventure.text.Component;
import org.bukkit.Color;
import org.bukkit.HeightMap;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.block.Container;
import org.bukkit.block.DoubleChest;
import org.bukkit.block.Lidded;
import org.bukkit.block.data.Directional;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.Display.Billboard;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Transformation;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class AirdropService {
   public static final int AIRDROP_TIER = 4;
   private final RoyalePlugin plugin;
   private final World world;
   private final Map<Long, AirdropChest> chests = new HashMap<>();
   private final Map<Long, List<AirdropChest>> byChunk = new HashMap<>();
   private final Map<Material, Integer> naturalTiers = new HashMap<>();
   private final boolean holograms;
   private final boolean removeEmpty;
   private final boolean keepOpen;
   private final boolean replaceVanillaLoot;
   private final double distance;
   private final double height;
   private int generation;
   private final List<int[]> weights = new ArrayList<>();
   private int totalWeight;
   private static final BlockFace[] FACES = new BlockFace[]{BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST};

   public AirdropService(RoyalePlugin var1, World var2, GameMap var3) {
      this.plugin = var1;
      this.world = var2;
      this.holograms = var1.config().getBoolean("chests.hologram.enabled", true);
      this.removeEmpty = var1.config().getBoolean("chests.remove-empty", true);
      this.keepOpen = var1.config().getBoolean("chests.keep-open", true);
      this.replaceVanillaLoot = var1.config().getBoolean("chests.replace-vanilla-loot", true);
      this.distance = Math.max(8.0, var1.config().getDouble("chests.hologram.distance", 28.0));
      this.height = var1.config().getDouble("chests.hologram.height", 1.35);

      for (String var5 : var1.config().getStringList("chests.random-tiers")) {
         String[] var6 = var5.split(":");
         if (var6.length == 2) {
            int var7 = Math.max(1, Math.min(3, ItemFactory.parseInt(var6[0], 1)));
            int var8 = Math.max(0, ItemFactory.parseInt(var6[1], 0));
            this.weights.add(new int[]{var7, var8});
            int var9 = this.totalWeight;
            this.totalWeight = (var9 | var8) + (var9 & var8);
         }
      }

      for (String var13 : var1.config().getStringList("chests.scan-blocks")) {
         String[] var15 = var13.split(":");
         Material var17 = ItemFactory.block(var15[0], null);
         if (var17 != null) {
            this.naturalTiers.put(var17, var15.length > 1 ? ItemFactory.parseInt(var15[1], 0) : 0);
         }
      }

      for (ChestKey var14 : var3.chests()) {
         int var16 = var14.tier() <= 0 ? this.m63() : var14.tier();
         this.add(new AirdropChest(var14.x(), var14.y(), var14.z(), Math.max(1, Math.min(3, var16))));
      }
   }

   private int m63() {
      if (this.totalWeight <= 0) {
         return 1;
      } else {
         int var1 = ThreadLocalRandom.current().nextInt(this.totalWeight);

         for (int[] var3 : this.weights) {
            int var5 = var3[1];
            var1 -= var5;
            if (var1 < 0) {
               return var3[0];
            }
         }

         return 1;
      }
   }

   public CompletableFuture<Integer> scatter(double var1, double var3, double var5, int var7) {
      List<CompletableFuture<Boolean>> var8 = new ArrayList<>();

      for (int var9 = 0; var9 < var7; var9++) {
         var8.add(this.m240(var1, var3, var5, 0));
      }

      return CompletableFuture.allOf(var8.toArray(new CompletableFuture[0])).thenApply(var1x -> {
         int var2 = 0;

         for (CompletableFuture<Boolean> var4 : var8) {
            if (Boolean.TRUE.equals(var4.getNow(false))) {
               var2++;
            }
         }

         return var2;
      });
   }

   private CompletableFuture<Boolean> m240(double var1, double var3, double var5, int var7) {
      ThreadLocalRandom var8 = ThreadLocalRandom.current();
      double var9 = var8.nextDouble(Math.PI * 2);
      double var11 = Math.sqrt(var8.nextDouble()) * var5;
      int var13 = (int)Math.floor(var1 + Math.cos(var9) * var11);
      int var14 = (int)Math.floor(var3 + Math.sin(var9) * var11);
      return this.world
         .getChunkAtAsync(var13 >> 4, var14 >> 4)
         .thenCompose(
            var11x -> {
               Block var13x;
               label40: {
                  Block var12 = this.world.getHighestBlockAt(var13, var14, HeightMap.MOTION_BLOCKING_NO_LEAVES);
                  var13x = var12.getRelative(BlockFace.UP);
                  if (var12.getY() > this.world.getMinHeight()
                     && var12.getType().isSolid()
                     && !Tag.LOGS.isTagged(var12.getType())
                     && !Tag.LEAVES.isTagged(var12.getType())) {
                     if (!(var12.getState() instanceof Container)) {
                        if ((var13x.getType().isAir() || var13x.isReplaceable())
                           && !var13x.isLiquid()
                           && !this.chests.containsKey(GameMap.pack(var13x.getX(), var13x.getY(), var13x.getZ()))) {
                           boolean var10000 = true;
                           break label40;
                        }
                     }
                  }

                  boolean var18 = false;
               }

               var13x.setType(Material.CHEST, false);
               if (var13x.getBlockData() instanceof Directional var15) {
                  var15.setFacing(FACES[var8.nextInt(FACES.length)]);
                  var13x.setBlockData(var15, false);
               }

               AirdropChest var17 = new AirdropChest(var13x.getX(), var13x.getY(), var13x.getZ(), this.m63());
               var17.scattered = true;
               this.add(var17);
               return CompletableFuture.completedFuture(true);
            }
         );
   }

   private void add(AirdropChest var1) {
      this.chests.put(GameMap.pack(var1.x, var1.y, var1.z), var1);
      this.byChunk.computeIfAbsent(ChunkKey.chunkKey(var1.x >> 4, var1.z >> 4), var0 -> new ArrayList<>()).add(var1);
   }

   public int count() {
      return this.chests.size();
   }

   public int generation() {
      return this.generation;
   }

   public boolean isLootChest(Block var1) {
      return this.chests.containsKey(GameMap.pack(var1.getX(), var1.getY(), var1.getZ()));
   }

   public boolean adopt(@NotNull Block var1) {
      if (this.isLootChest(var1)) {
         return true;
      } else {
         Integer var2 = this.naturalTiers.get(var1.getType());
         if (this.replaceVanillaLoot && var2 != null) {
            this.add(new AirdropChest(var1.getX(), var1.getY(), var1.getZ(), var2 <= 0 ? this.m63() : Math.max(1, Math.min(3, var2))));
            return true;
         } else {
            return false;
         }
      }
   }

   private List<AirdropChest> m67(Inventory var1) {
      ArrayList var2 = new ArrayList();

      InventoryHolder var3;
      try {
         var3 = var1.getHolder(false);
      } catch (Throwable var12) {
         var3 = var1.getHolder();
      }

      if (var3 instanceof DoubleChest var4) {
         for (InventoryHolder var9 : new InventoryHolder[]{var4.getLeftSide(), var4.getRightSide()}) {
            if (var9 instanceof BlockState) {
               BlockState var10 = (BlockState)var9;
               AirdropChest var11 = this.chests.get(GameMap.pack(var10.getX(), var10.getY(), var10.getZ()));
               if (var11 != null) {
                  var2.add(var11);
               }
            }
         }
      } else if (var3 instanceof BlockState var5 && var5.getWorld().equals(this.world)) {
         AirdropChest var13 = this.chests.get(GameMap.pack(var5.getX(), var5.getY(), var5.getZ()));
         if (var13 != null) {
            var2.add(var13);
         }
      }

      return var2;
   }

   public void opened(Inventory var1) {
      List var2 = this.m67(var1);
      if (!var2.isEmpty()) {
         int var4 = 1;

         for (AirdropChest var7 : (java.util.Collection<AirdropChest>) (var2)) {
            if (!var7.airdrop) {
               if (var7.generation != this.generation) {
               }

               var4 = Math.max(var4, var7.tier);
            }
         }
      }
   }

   public void closed(@NotNull Inventory var1) {
      List var2 = this.m67(var1);
      if (!var2.isEmpty()) {
         boolean var3 = var1.isEmpty();

         for (AirdropChest var5 : (java.util.Collection<AirdropChest>) (var2)) {
            var5.opened = true;
            var5.looted = true;
            this.m28(var5);
            if (this.removeEmpty) {
               this.m233(var5);
            }
         }
      }
   }

   private void m233(@NotNull AirdropChest var1) {
      Block var2 = this.world.getBlockAt(var1.x, var1.y, var1.z);
      if (var2.getState() instanceof Container) {
         var1.removedData = var2.getBlockData();
         var2.setType(Material.AIR, false);
         Location var3 = var2.getLocation().add(0.5, 0.5, 0.5);
         Effects.particle(this.world, "POOF", var3, 10, 0.3, 0.02);
         Effects.sound(var3, "minecraft:block.wood.break", 0.8F, 1.2F);
      }
   }

   public void refill() {
      int var6 = this.generation;
      this.generation = (var6 | 1) + (var6 & 1);

      for (AirdropChest var2 : new ArrayList<>(this.chests.values())) {
         if (!var2.airdrop) {
            if (var2.scattered) {
               this.m241(var2);
            } else {
               var2.looted = false;
               var2.opened = false;
               Block var3 = this.world.getBlockAt(var2.x, var2.y, var2.z);
               if (var2.removedData == null) {
                  if (var3.getState() instanceof Lidded var4) {
                     var4.close();
                  }
               } else {
                  if (var3.getType().isAir() || var3.isReplaceable()) {
                     var3.setBlockData(var2.removedData, false);
                  }

                  var2.removedData = null;
               }
            }
         }
      }
   }

   private void m241(@NotNull AirdropChest var1) {
      this.m28(var1);
      this.chests.remove(GameMap.pack(var1.x, var1.y, var1.z));
      List var2 = this.byChunk.get(ChunkKey.chunkKey(var1.x >> 4, var1.z >> 4));
      if (var2 != null) {
         var2.remove(var1);
      }

      Block var3 = this.world.getBlockAt(var1.x, var1.y, var1.z);
      if (var3.getState() instanceof Container var4) {
         for (HumanEntity var6 : (java.util.Collection<HumanEntity>) (new ArrayList(var4.getInventory().getViewers()))) {
            var6.closeInventory();
         }

         var4.getInventory().clear();
         var3.setType(Material.AIR, false);
         Effects.particle(this.world, "POOF", var3.getLocation().add(0.5, 0.5, 0.5), 6, 0.3, 0.02);
      }
   }

   public void addAirdrop(Block var1) {
      AirdropChest var2 = new AirdropChest(var1.getX(), var1.getY(), var1.getZ(), 4);
      var2.airdrop = true;
      var2.generation = this.generation;
      this.add(var2);
      if (var1.getState() instanceof Container var3) {
         LootRoll var6 = this.plugin.loot().get("airdrop");
         if (var6 != null) {
            var6.fill(var3.getInventory(), this.plugin.customItems());
         }

         LootRoll var5 = this.plugin.game().emptyStart() ? this.plugin.loot().get("gear-airdrop") : null;
         if (var5 != null) {
            var5.add(var3.getInventory(), this.plugin.customItems());
         }
      }
   }

   public List<int[]> airdrops() {
      ArrayList var1 = new ArrayList();

      for (AirdropChest var3 : this.chests.values()) {
         if (var3.airdrop && !var3.looted) {
            var1.add(new int[]{var3.x, var3.z});
         }
      }

      return var1;
   }

   public void sync(List<Player> var1) {
      if (this.holograms) {
         HashSet var2 = new HashSet();
         int var3 = (int)Math.ceil(this.distance / 16.0);
         double var4 = this.distance * this.distance;

         for (Player var7 : var1) {
            Location var8 = var7.getLocation();
            int var9 = var8.getBlockX() >> 4;
            int var10 = var8.getBlockZ() >> 4;

            for (int var11 = -var3; var11 <= var3; var11++) {
               for (int var12 = -var3; var12 <= var3; var12++) {
                  List var13 = this.byChunk.get(ChunkKey.chunkKey((var9 | var11) + (var9 & var11), (var10 ^ var12) + ((var10 & var12) << 1)));
                  if (var13 != null) {
                     for (AirdropChest var15 : (java.util.Collection<AirdropChest>) (var13)) {
                        if (!var15.looted) {
                           double var16 = (double)var15.x + 0.5 - var8.getX();
                           double var18 = (double)var15.y + 0.5 - var8.getY();
                           double var20 = (double)var15.z + 0.5 - var8.getZ();
                           if (var16 * var16 + var18 * var18 + var20 * var20 <= var4) {
                              var2.add(var15);
                           }
                        }
                     }
                  }
               }
            }
         }

         for (AirdropChest var26 : (java.util.Collection<AirdropChest>) (var2)) {
            var26.idle = 0;
            if (var26.hologram == null || !var26.hologram.isValid()) {
               this.m223(var26);
            }
         }

         for (AirdropChest var27 : this.chests.values()) {
            if (var27.hologram != null && !var2.contains(var27)) {
               if (!var27.looted) {
                  int var22 = var27.idle;
                  if ((var27.idle = (var22 ^ 1) + ((var22 & 1) << 1)) < 4 && var27.hologram.isValid()) {
                     continue;
                  }
               }

               this.m28(var27);
            }
         }
      }
   }

   private void m223(AirdropChest var1) {
      List var2 = var1.airdrop
         ? this.plugin.titles().getStringList("hud.chest-hologram.airdrop")
         : this.plugin.titles().getStringList("hud.chest-hologram.tier-" + var1.tier);
      if (!var2.isEmpty()) {
         Component var3 = Component.empty();

         for (int var4 = 0; var4 < var2.size(); var4++) {
            if (var4 > 0) {
               var3 = var3.append(Component.newline());
            }

            var3 = var3.append(TextFormat.mini((String)var2.get(var4)));
         }

         Component var7 = var3;
         float var5 = (float)Math.max(0.1, this.plugin.config().getDouble("chests.hologram.scale", 0.75));
         Location var6 = new Location(this.world, (double)var1.x + 0.5, (double)var1.y + this.height, (double)var1.z + 0.5);
         if (this.world.isChunkLoaded(var1.x >> 4, var1.z >> 4)) {
            var1.hologram = (TextDisplay)this.world.spawn(var6, TextDisplay.class, var3x -> {
               var3x.setPersistent(false);
               var3x.text(var7);
               var3x.setTransformation(new Transformation(new Vector3f(), new Quaternionf(), new Vector3f(var5, var5, var5), new Quaternionf()));
               var3x.setBillboard(Billboard.CENTER);
               var3x.setBackgroundColor(Color.fromARGB(0, 0, 0, 0));
               var3x.setShadowed(true);
               var3x.setSeeThrough(false);
               var3x.setViewRange((float)(this.distance / 64.0 + 0.2));
               var3x.getPersistentDataContainer().set(this.plugin.keys().entity(), PersistentDataType.STRING, "hologram");
            });
         }
      }
   }

   private void m28(AirdropChest var1) {
      if (var1.hologram != null) {
         if (var1.hologram.isValid()) {
            var1.hologram.remove();
         }

         var1.hologram = null;
      }

      var1.idle = 0;
   }

   public void cleanup() {
      for (AirdropChest var2 : this.chests.values()) {
         this.m28(var2);
      }
   }
}
