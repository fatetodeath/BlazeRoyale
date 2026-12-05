package lol.blazezroyale.match;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.cosmetic.ItemAbility;
import lol.blazezroyale.player.BlockKey;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.TileState;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.BoundingBox;
import org.jetbrains.annotations.NotNull;

public final class FortService {
   private final RoyalePlugin plugin;
   private final Match match;
   private final List<ExpiringBlocks> forts = new ArrayList<>();
   private final Set<Long> fortBlocks = new HashSet<>();
   private final Map<Long, Location> pads = new HashMap<>();
   private final Map<Long, RegeneratingBlock> decaying = new HashMap<>();
   private final Map<Entity, Long> crystals = new HashMap<>();
   private final Set<Material> decayBlocks = new HashSet<>();
   private final boolean decayEnabled;
   private final boolean decayCrystals;
   private final long decayMillis;
   private int ticks;

   public FortService(RoyalePlugin var1, Match var2) {
      this.plugin = var1;
      this.match = var2;
      this.decayEnabled = var1.config().getBoolean("decay.enabled", true);
      this.decayCrystals = var1.config().getBoolean("decay.crystals", true);
      this.decayMillis = (long)Math.max(1, var1.config().getInt("decay.seconds", 30)) * 1000L;

      for (String var4 : var1.config().getStringList("decay.blocks")) {
         Material var5 = Material.matchMaterial(var4);
         if (var5 != null) {
            this.decayBlocks.add(var5);
         }
      }
   }

   public void placed(@NotNull Block var1) {
      if (this.decayEnabled && this.decayBlocks.contains(var1.getType())) {
         this.decaying.put(BlockKey.key(var1), new RegeneratingBlock(var1, var1.getType(), System.currentTimeMillis() + this.decayMillis));
      }
   }

   public void crystalPlaced(@NotNull Entity var1) {
      if (this.decayEnabled && this.decayCrystals) {
         this.crystals.put(var1, System.currentTimeMillis() + this.decayMillis);
      }
   }

   public void broken(@NotNull Block var1) {
      RegeneratingBlock var2 = this.decaying.remove(BlockKey.key(var1));
      if (var2 != null && var2.cracking) {
         this.m32(var1, 0.0F);
      }
   }

   public int buildFort(@NotNull Location var1, @NotNull Material var2, int var3, @NotNull List<int[]> var4) {
      ExpiringBlocks var5 = new ExpiringBlocks(System.currentTimeMillis() + (long)var3 * 1000L);
      Block var6 = var1.getBlock();
      int var7 = 0;

      for (int[] var9 : var4) {
         int var11 = this.place(var5, var6.getRelative(var9[0], var9[1], var9[2]), var2, var9[1] < 0);
         var7 = (var7 ^ var11) + ((var7 & var11) << 1);
      }

      if (var7 > 0) {
         this.forts.add(var5);
      }

      return var7;
   }

   private int place(ExpiringBlocks var1, Block var2, Material var3, boolean var4) {
      if (var2.getType() == var3) {
         return 1;
      } else if (!var2.getType().isAir() && !var2.isReplaceable() && !var2.isLiquid() && !this.m323(var2)) {
         return 0;
      } else if (var2.getY() <= var2.getWorld().getMinHeight() || var2.getY() >= var2.getWorld().getMaxHeight()) {
         return 0;
      } else if (!this.match.chests().isLootChest(var2) && !this.isPad(var2)) {
         if (!var2.getWorld().getNearbyEntities(BoundingBox.of(var2), var0 -> var0 instanceof LivingEntity).isEmpty()) {
            return 0;
         } else {
            var1.originals.put(var2, var2.getBlockData());
            var2.setType(var3, false);
            this.fortBlocks.add(BlockKey.key(var2));
            return 1;
         }
      } else {
         return 0;
      }
   }

   private boolean m323(@NotNull Block var1) {
      Material var2 = var1.getType();
      if (var2.isSolid()) {
         if (var2.getHardness() >= 0.0F) {
            if (var2 != Material.BEDROCK) {
               if (var2 != Material.BARRIER) {
                  if (!(var1.getState() instanceof TileState) && !this.match.reboots().protects(var1)) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   public boolean isFortBlock(Block var1) {
      return this.fortBlocks.contains(BlockKey.key(var1));
   }

   public boolean isDecaying(@NotNull Block var1) {
      return this.decaying.containsKey(BlockKey.key(var1)) || this.fortBlocks.contains(BlockKey.key(var1));
   }

   public void addPad(Block var1) {
      this.pads.put(BlockKey.key(var1), var1.getLocation().add(0.5, 0.1, 0.5));
   }

   public boolean isPad(Block var1) {
      return this.pads.containsKey(BlockKey.key(var1));
   }

   public void removePad(Block var1) {
      this.pads.remove(BlockKey.key(var1));
   }

   public void tick() {
      int var9 = this.ticks;
      this.ticks = (var9 ^ 1) + ((var9 & 1) << 1);
      long var1 = System.currentTimeMillis();
      Iterator var3 = this.forts.iterator();

      while (var3.hasNext()) {
         ExpiringBlocks var4 = (ExpiringBlocks)var3.next();
         if (var4.expiresAt <= var1) {
            var3.remove();

            for (Entry var6 : var4.originals.entrySet()) {
               Block var7 = (Block)var6.getKey();
               this.fortBlocks.remove(BlockKey.key(var7));
               if (var7.getWorld().isChunkLoaded(var7.getX() >> 4, var7.getZ() >> 4)) {
                  Material var8 = Material.matchMaterial(this.plugin.customItems().section(ItemAbility.PORTAFORT).getString("block", "OBSIDIAN"));
                  if (var8 == null || var7.getType() == var8) {
                     var7.setBlockData((BlockData)var6.getValue(), false);
                     Effects.particle(var7.getWorld(), "POOF", var7.getLocation().add(0.5, 0.5, 0.5), 2, 0.2, 0.01);
                  }
               }
            }
         }
      }

      if (this.ticks % 5 == 0) {
         this.m312(var1);
      }

      if (this.ticks % 10 == 0) {
         for (Location var11 : this.pads.values()) {
            if (var11.getWorld() != null && var11.getWorld().isChunkLoaded(var11.getBlockX() >> 4, var11.getBlockZ() >> 4)) {
               Effects.particle(var11.getWorld(), "HAPPY_VILLAGER", var11, 2, 0.25, 0.0);
            }
         }
      }
   }

   private void m312(long var1) {
      Iterator var3 = this.decaying.values().iterator();

      while (var3.hasNext()) {
         RegeneratingBlock var4 = (RegeneratingBlock)var3.next();
         Block var5 = var4.block;
         if (var5.getType() != var4.material) {
            var3.remove();
            if (var4.cracking) {
               this.m32(var5, 0.0F);
            }
         } else {
            long var6 = var4.expiresAt - var1;
            if (var6 <= 3000L) {
               if (var6 > 0L) {
                  var4.cracking = true;
                  this.m32(var5, (float)Math.min(0.99, 1.0 - (double)var6 / 3000.0));
               } else {
                  var3.remove();
                  var5.setType(Material.AIR, false);
                  this.m32(var5, 0.0F);
                  Effects.particle(var5.getWorld(), "POOF", var5.getLocation().add(0.5, 0.5, 0.5), 3, 0.25, 0.01);
               }
            }
         }
      }

      Iterator var8 = this.crystals.entrySet().iterator();

      while (var8.hasNext()) {
         Entry var9 = (Entry)var8.next();
         Entity var10 = (Entity)var9.getKey();
         if (!var10.isValid()) {
            var8.remove();
         } else if ((Long)var9.getValue() <= var1) {
            var8.remove();
            Effects.particle(var10.getWorld(), "POOF", var10.getLocation().add(0.0, 0.5, 0.0), 4, 0.3, 0.01);
            var10.remove();
         }
      }
   }

   private void m32(@NotNull Block var1, float var2) {
      Location var3 = var1.getLocation();
      int var7 = (int)BlockKey.key(var1);
      int var4 = (var7 & -2147483648) + (var7 ^ Integer.MIN_VALUE);

      for (Player var6 : var1.getWorld().getPlayers()) {
         if (var6.getLocation().distanceSquared(var3) <= 2304.0) {
            var6.sendBlockDamage(var3, var2, var4);
         }
      }
   }

   public void cleanup() {
      this.forts.clear();
      this.fortBlocks.clear();
      this.pads.clear();
      this.decaying.clear();
      this.crystals.clear();
   }
}
