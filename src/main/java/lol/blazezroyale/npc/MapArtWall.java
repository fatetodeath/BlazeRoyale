package lol.blazezroyale.npc;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Set;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import lol.blazezroyale.command.Branding;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.entity.Display.Brightness;
import org.bukkit.entity.ItemDisplay.ItemDisplayTransform;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.util.Transformation;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class MapArtWall {
   private final World world;
   private final BlockData block;
   private final BlockData stillBlock;
   private final double thickness;
   private final double panelWidth;
   private final double maxDistance;
   private final double reach;
   private final double bottom;
   private final double anchor;
   private final double height;
   private final boolean textured;
   private final Map<String, ItemStack[]> panels = new HashMap<>();
   private final Map<Integer, Display> segments = new HashMap<>();
   private final Map<Integer, Integer> unused = new HashMap<>();
   private final List<Display> retired = new ArrayList<>();
   private int count;
   private int slices = 1;
   private boolean moving;
   private Object trackingConfig;
   private Field trackingField;
   private boolean trackingChecked;
   private int restoreRange = -1;

   public MapArtWall(@NotNull World var1, @NotNull Material var2, @NotNull Material var3, double var4, double var6, double var8) {
      this.world = var1;
      this.block = var2.createBlockData();
      this.stillBlock = var3.createBlockData();
      this.thickness = Math.max(0.02, var4);
      this.panelWidth = Math.max(0.5, var6);
      this.maxDistance = Math.max(0.0, var8);
      double var10 = (double)Math.max(2, var1.getViewDistance()) * 16.0 + 16.0;
      this.reach = this.maxDistance > 0.0 ? Math.min(this.maxDistance, var10) : var10;
      this.bottom = (double)var1.getMinHeight();
      int var12 = var1.getMaxHeight();
      this.anchor = (double)((var12 ^ 2) + ((var12 & 2) << 1));
      int var13 = var1.getMinHeight();
      var12 = var1.getMaxHeight();
      this.height = (double)(var12 - var13);
      this.textured = Branding.pack();
   }

   public void rebuild(double var1, double var3, boolean var5) {
      this.moving = var5;

      for (Display var7 : this.segments.values()) {
         this.retired.add(var7);
      }

      this.segments.clear();
      this.unused.clear();
      double var12 = Math.max(0.5, (Math.max(0.0, var1) + Math.max(0.0, var3)) / 2.0);
      double var8 = (Math.PI * 2) * var12 / this.panelWidth;
      byte var10 = 1;
      if (this.textured) {
         while (var10 < 16 && var8 * (double)var10 < 160.0) {
            var10 *= 2;
         }
      }

      int var11 = (int)Math.ceil(Math.max(160.0, var8 * (double)var10) / (double)var10) * var10;
      this.slices = var10;
      this.count = Math.min(4096 / var10 * var10, var11);
   }

   public void sync(List<Player> var1, double var2, double var4, double var6, double var8, double var10, double var12, int var14) {
      if (this.count <= 0) {
         this.rebuild(var6, var12, var14 > 0);
      }

      Set<Integer> var15 = new HashSet<>();
      double var16 = (Math.PI * 2) / (double)this.count;

      for (Player var19 : var1) {
         double var20 = this.m191(var19);
         Location var22 = var19.getLocation();
         double var23 = var22.getX() - var2;
         double var25 = var22.getZ() - var4;
         double var27 = Math.sqrt(var23 * var23 + var25 * var25);
         double var29 = Math.max(var6, var12);
         if (!(Math.abs(var27 - var29) > var20) || !(Math.abs(var27 - Math.min(var6, var12)) > var20)) {
            if (!(var27 < 1.0) && !(var6 <= var20)) {
               double var48 = Math.atan2(var25, var23);
               double var33 = (var27 * var27 + var6 * var6 - var20 * var20) / (2.0 * var27 * var6);
               double var35 = Math.acos(Math.max(-1.0, Math.min(1.0, var33))) + var16;
               int var37 = (int)Math.floor((var48 - var35) / var16);
               int var38 = (int)Math.ceil((var48 + var35) / var16);

               for (int var39 = var37; var39 <= var38; var39++) {
                  var15.add(Math.floorMod(var39, this.count));
               }
            }

            for (int var31 = 0; var31 < this.count; var31++) {
               var15.add(var31);
            }
            break;
         }
      }

      for (int var43 : var15) {
         this.unused.remove(var43);
         Display var46 = this.segments.get(var43);
         if (var46 == null || var46.isDead()) {
            var46 = this.spawn(var43, var2, var4, var6);
            this.segments.put(var43, var46);
         }

         if (var14 > 0) {
            this.place(var46, var43, var8, var10, var12, var14);
         } else {
            this.place(var46, var43, var2, var4, var6, 0);
         }
      }

      for (Display var44 : this.retired) {
         if (!var44.isDead()) {
            var44.remove();
         }
      }

      this.retired.clear();
      Iterator var42 = this.segments.entrySet().iterator();

      while (var42.hasNext()) {
         Entry var45 = (Entry)var42.next();
         if (!var15.contains(var45.getKey())) {
            int var47 = this.unused.merge((Integer)var45.getKey(), 1, Integer::sum);
            if (var47 >= 5 || ((Display)var45.getValue()).isDead()) {
               ((Display)var45.getValue()).remove();
               this.unused.remove(var45.getKey());
               var42.remove();
            }
         }
      }
   }

   @NotNull
   private ItemStack m272(int var1) {
      String var2 = this.moving ? "storm_panel_" : "storm_still_";
      int var3 = this.slices;
      ItemStack[] var4 = this.panels.computeIfAbsent(var2 + var3, var2x -> {
         ItemStack[] var3x = new ItemStack[var3];

         for (int var4x = 0; var4x < var3; var4x++) {
            ItemStack var5 = new ItemStack(Material.PAPER);

            try {
               ItemMeta var6 = var5.getItemMeta();
               var6.setItemModel(new NamespacedKey("royale", var2 + var3 + "_" + var4x));
               var5.setItemMeta(var6);
            } catch (Throwable var7) {
            }

            var3x[var4x] = var5;
         }

         return var3x;
      });
      return var4[Math.floorMod(var1, var3)].clone();
   }

   private double m191(Player var1) {
      int var2 = this.world.getViewDistance();

      try {
         var2 = Math.min(var2, var1.getClientViewDistance());
      } catch (Throwable var5) {
      }

      double var3 = (double)Math.max(2, var2) * 16.0 + 16.0;
      return this.maxDistance > 0.0 ? Math.min(this.maxDistance, var3) : var3;
   }

   private Display spawn(int var1, double var2, double var4, double var6) {
      if (this.restoreRange < 0) {
         this.restoreRange = this.m219();
      }

      return this.create(var1, var2, var4, var6);
   }

   private int m219() {
      if (!this.trackingChecked) {
         this.trackingChecked = true;

         try {
            Object var1 = this.world.getClass().getMethod("getHandle").invoke(this.world);
            Field var2 = null;

            for (Class var3 = var1.getClass(); var3 != null && var2 == null; var3 = var3.getSuperclass()) {
               try {
                  var2 = var3.getDeclaredField("spigotConfig");
               } catch (NoSuchFieldException var6) {
               }
            }

            if (var2 != null) {
               var2.setAccessible(true);
               Object var10 = var2.get(var1);
               Field var4 = var10.getClass().getField("displayTrackingRange");
               this.trackingConfig = var10;
               this.trackingField = var4;
            }
         } catch (Throwable var7) {
            this.trackingConfig = null;
            this.trackingField = null;
         }
      }

      if (this.trackingField == null) {
         return -1;
      } else {
         try {
            int var8 = this.trackingField.getInt(this.trackingConfig);
            int var9 = (int)Math.ceil(this.reach + 16.0);
            if (var8 < var9) {
               this.trackingField.setInt(this.trackingConfig, var9);
            }

            return var8;
         } catch (Throwable var5) {
            return -1;
         }
      }
   }

   private void m197(int var1) {
      if (var1 >= 0 && this.trackingField != null) {
         try {
            this.trackingField.setInt(this.trackingConfig, var1);
         } catch (Throwable var3) {
         }
      }
   }

   private Display create(int var1, double var2, double var4, double var6) {
      Location var8 = this.position(var1, var2, var4, var6);
      return this.textured ? (Display)this.world.spawn(var8, ItemDisplay.class, var4x -> {
         var4x.setPersistent(false);
         var4x.setItemStack(this.m272(var1));
         var4x.setItemDisplayTransform(ItemDisplayTransform.NONE);
         this.m89(var4x, var1, var6);
      }) : (Display)this.world.spawn(var8, BlockDisplay.class, var4x -> {
         var4x.setPersistent(false);
         var4x.setBlock(this.moving ? this.block : this.stillBlock);
         this.m89(var4x, var1, var6);
      });
   }

   private void m89(Display var1, int var2, double var3) {
      var1.setBrightness(new Brightness(15, 15));
      var1.setViewRange((float)((this.reach + 384.0) / 32.0));
      var1.setShadowRadius(0.0F);
      var1.setShadowStrength(0.0F);
      var1.setTransformation(this.m100(var2, var3));
   }

   private void place(Display var1, int var2, double var3, double var5, double var7, int var9) {
      Location var10 = this.position(var2, var3, var5, var7);
      var1.setTeleportDuration(Math.min(59, Math.max(0, var9)));
      var1.teleport(var10);
      var1.setInterpolationDelay(0);
      var1.setInterpolationDuration(Math.max(0, var9));
      var1.setTransformation(this.m100(var2, var7));
   }

   private Location position(int var1, double var2, double var4, double var6) {
      double var8 = (Math.PI * 2) * (double)var1 / (double)this.count;
      double var10 = var6 * Math.cos(Math.PI / (double)this.count);
      return new Location(this.world, var2 + var10 * Math.cos(var8), this.anchor, var4 + var10 * Math.sin(var8));
   }

   private Transformation m100(int var1, double var2) {
      double var4 = (Math.PI * 2) * (double)var1 / (double)this.count;
      float var6 = (float)Math.max(0.001, 2.0 * var2 * Math.sin(Math.PI / (double)this.count));
      if (this.textured) {
         Quaternionf var11 = new Quaternionf().rotateY((float)((-Math.PI / 2) - var4));
         Vector3f var12 = new Vector3f(0.0F, (float)(this.bottom + 192.0 - this.anchor), 0.0F);
         return new Transformation(var12, var11, new Vector3f(var6, 128.0F, 1.0F), new Quaternionf());
      } else {
         float var7 = (float)(-var4 - (Math.PI / 2));
         Quaternionf var8 = new Quaternionf().rotateY(var7);
         Vector3f var9 = new Vector3f(var6 / 2.0F, 0.0F, (float)this.thickness / 2.0F);
         var8.transform(var9);
         Vector3f var10 = new Vector3f(-var9.x, (float)(this.bottom - this.anchor), -var9.z);
         return new Transformation(var10, var8, new Vector3f(var6, (float)this.height, (float)this.thickness), new Quaternionf());
      }
   }

   public void clear() {
      this.m197(this.restoreRange);
      this.restoreRange = -1;

      for (Display var2 : this.segments.values()) {
         if (!var2.isDead()) {
            var2.remove();
         }
      }

      for (Display var4 : this.retired) {
         if (!var4.isDead()) {
            var4.remove();
         }
      }

      this.segments.clear();
      this.unused.clear();
      this.retired.clear();
   }
}
