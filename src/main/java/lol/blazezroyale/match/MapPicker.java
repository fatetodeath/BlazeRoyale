package lol.blazezroyale.match;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.game.GameMap;
import lol.blazezroyale.game.MapWall;
import lol.blazezroyale.game.Zone;
import lol.blazezroyale.player.BlockFaceParser;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.MapMeta;
import org.bukkit.map.MapPalette;
import org.bukkit.map.MapView;
import org.bukkit.map.MapView.Scale;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class MapPicker {
   public static final String TAG = "picker";
   private final RoyalePlugin plugin;
   public final Map<UUID, double[]> picks = new ConcurrentHashMap<>();
   public final Map<UUID, Integer> versions = new ConcurrentHashMap<>();
   private final Map<UUID, Long> touched = new ConcurrentHashMap<>();
   private final Map<UUID, int[]> frames = new HashMap<>();
   private final List<MapView> views = new ArrayList<>();
   public byte[] cells = new byte[0];
   public final byte white = MapPalette.matchColor(255, 255, 255);
   public final byte red = MapPalette.matchColor(255, 40, 40);
   public GameMap shown;
   public int size;
   public int generation;
   private int refreshTicks;

   public MapPicker(@NotNull RoyalePlugin var1) {
      this.plugin = var1;
   }

   public void touch(@NotNull UUID var1) {
      this.touched.put(var1, System.currentTimeMillis());
   }

   public boolean recent(@NotNull UUID var1) {
      Long var2 = this.touched.get(var1);
      return var2 != null && System.currentTimeMillis() - var2 < 250L;
   }

   public boolean shown() {
      return this.shown != null;
   }

   public boolean has(@NotNull GameMap var1) {
      return var1.picker() != null;
   }

   @Nullable
   public double[] pick(@NotNull UUID var1) {
      return this.picks.get(var1);
   }

   public void reset() {
      this.hide();
      this.picks.clear();
      this.versions.clear();
   }

   public void hide() {
      for (UUID var2 : new ArrayList<>(this.frames.keySet())) {
         Entity var3 = Bukkit.getEntity(var2);
         if (var3 != null) {
            var3.remove();
         }
      }

      this.frames.clear();
      this.shown = null;
   }

   public void show(@NotNull GameMap var1) {
      this.hide();
      MapWall var2 = var1.picker();
      if (var2 != null) {
         World var3 = Bukkit.getWorld(var2.world());
         BlockFace var4 = BlockFaceParser.face(var2.face());
         if (var3 != null && var4 != null) {
            this.shown = var1;
            int var16 = this.generation;
            this.generation = (var16 ^ 1) + ((var16 & 1) << 1);
            this.m68(var1);
            this.m174(var3, var2.size());
            int var5 = var4.getModZ();
            int var6 = -var4.getModX();

            for (int var7 = 0; var7 < this.size; var7++) {
               for (int var8 = 0; var8 < this.size; var8++) {
                  int var10000 = var2.x();
                  int var17 = var5 * var8;
                  var16 = var10000;
                  int var9 = (var16 | var17) + (var16 & var17);
                  var10000 = var2.y();
                  var16 = this.size;
                  var16 = (var16 & -2) - (~var16 & 1);
                  var17 = var16 - var7;
                  var16 = var10000;
                  int var10 = (var16 | var17) + (var16 & var17);
                  var10000 = var2.z();
                  var17 = var6 * var8;
                  var16 = var10000;
                  int var11 = (var16 ^ var17) + ((var16 & var17) << 1);
                  ItemStack var12 = new ItemStack(Material.FILLED_MAP);
                  MapMeta var13 = (MapMeta)var12.getItemMeta();
                  var16 = var7 * this.size;
                  var13.setMapView(this.views.get((var16 | var8) + (var16 & var8)));
                  var12.setItemMeta(var13);
                  int[] var14 = new int[]{var8, var7};

                  try {
                     var3.spawn(new Location(var3, (double)var9, (double)var10, (double)var11), ItemFrame.class, var4x -> {
                        var4x.setFacingDirection(var4, true);
                        var4x.setVisible(false);
                        var4x.setFixed(true);
                        var4x.setInvulnerable(true);
                        var4x.setPersistent(false);
                        var4x.setItem(var12, false);
                        var4x.getPersistentDataContainer().set(this.plugin.keys().entity(), PersistentDataType.STRING, "picker");
                        this.frames.put(var4x.getUniqueId(), var14);
                     });
                  } catch (RuntimeException var18) {
                     this.plugin.getLogger().warning("Could not place a picker frame at " + var9 + "," + var10 + "," + var11 + ": " + var18.getMessage());
                  }
               }
            }
         }
      }
   }

   private void m68(@NotNull GameMap var1) {
      World var2 = Bukkit.getWorld(var1.world());
      TerrainBuilder var3 = new TerrainBuilder(this.plugin, var2, var1);
      if (var2 != null && !var3.ready()) {
         var3.prepare();
      }

      MapWall var4 = var1.picker();
      int var5 = (var4 == null ? 3 : var4.size()) * 128;
      double var6 = (double)var1.radius() * 2.0 / (double)var5;
      double var8 = var1.centerX() - (double)var1.radius();
      double var10 = var1.centerZ() - (double)var1.radius();
      byte[] var12 = new byte[var5 * var5];

      for (int var13 = 0; var13 < var5; var13++) {
         for (int var14 = 0; var14 < var5; var14++) {
            int var15 = var3.smoothTerrain(var8 + ((double)var14 + 0.5) * var6, var10 + ((double)var13 + 0.5) * var6);
            int var16 = var13 * var5;
            int var10001 = (var16 ^ var14) + ((var16 & var14) << 1);
            var16 = var15 >> 16;
            int var10002 = var16 & 0xFF;
            var16 = var15 >> 8;
            var12[var10001] = MapPalette.matchColor(var10002, var16 & 0xFF, var15 + 255 - (var15 | 0xFF));
         }
      }

      this.cells = var12;
      if (!var3.ready() && var2 != null && this.refreshTicks < 12) {
         int var21 = this.refreshTicks;
         this.refreshTicks = (var21 | 1) + (var21 & 1);
         int var18 = this.generation;
         Bukkit.getScheduler().runTaskLater(this.plugin, () -> {
            if (this.shown == var1 && this.generation == var18) {
               this.m68(var1);
               int var3x = this.generation;
               this.generation = (var3x | 1) + (var3x & 1);
            }
         }, 120L);
      }
   }

   private void m174(@NotNull World var1, int var2) {
      if (this.size != var2 || this.views.size() != var2 * var2) {
         this.size = var2;
         this.views.clear();

         for (int var3 = 0; var3 < this.size; var3++) {
            for (int var4 = 0; var4 < this.size; var4++) {
               MapView var5 = Bukkit.createMap(var1);
               var5.setScale(Scale.CLOSEST);
               var5.setTrackingPosition(false);
               var5.setUnlimitedTracking(false);

               for (org.bukkit.map.MapRenderer var7 : (java.util.Collection<org.bukkit.map.MapRenderer>) (new ArrayList(var5.getRenderers()))) {
                  var5.removeRenderer(var7);
               }

               var5.addRenderer(new MapRenderer(this, var4, var3));
               this.views.add(var5);
            }
         }
      }
   }

   @Nullable
   public String choose(@NotNull Player var1, @NotNull ItemFrame var2, @NotNull Vector var3) {
      int[] var4 = this.frames.get(var2.getUniqueId());
      GameMap var5 = this.shown;
      if (var4 != null && var5 != null) {
         BlockFace var6 = var2.getFacing();
         double var7 = var3.getX() * (double)var6.getModZ() - var3.getZ() * (double)var6.getModX();
         double var9 = var3.getY();
         double var11 = Math.max(0.0, Math.min(0.999, var7 + 0.5));
         double var13 = Math.max(0.0, Math.min(0.999, 0.5 - var9));
         double var15 = var5.centerX() - (double)var5.radius() + ((double)var4[0] + var11) / (double)this.size * (double)var5.radius() * 2.0;
         double var17 = var5.centerZ() - (double)var5.radius() + ((double)var4[1] + var13) / (double)this.size * (double)var5.radius() * 2.0;
         this.picks.put(var1.getUniqueId(), new double[]{var15, var17});
         this.versions.merge(var1.getUniqueId(), 1, Integer::sum);
         String var19 = null;
         double var20 = Double.MAX_VALUE;

         for (Zone var23 : var5.pois()) {
            double var24 = var23.x() - var15;
            double var26 = var23.z() - var17;
            double var28 = Math.sqrt(var24 * var24 + var26 * var26);
            if (var28 <= Math.max(30.0, (double)var23.radius() * 1.5) && var28 < var20) {
               var20 = var28;
               var19 = var23.name();
            }
         }

         return var19 != null ? var19 : "X " + (int)var15 + ", Z " + (int)var17;
      } else {
         return null;
      }
   }
}
