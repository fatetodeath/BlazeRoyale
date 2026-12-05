package lol.blazezroyale.world;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import lol.blazezroyale.mapart.MapFileOps;
import lol.blazezroyale.npc.VoidChunkGenerator;
import net.kyori.adventure.util.TriState;
import org.bukkit.Bukkit;
import org.bukkit.Difficulty;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.World.Environment;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class WorldManager {
   private final JavaPlugin plugin;
   private String name;
   private CompletableFuture<Void> pendingDestroy = CompletableFuture.completedFuture(null);

   public WorldManager(JavaPlugin var1, String var2) {
      this.plugin = var1;
      this.name = var2;
   }

   public String name() {
      return this.name;
   }

   public void name(String var1) {
      this.name = var1;
   }

   public boolean isMatchWorld(World var1) {
      return var1 != null && var1.getName().equals(this.name);
   }

   public World world() {
      return Bukkit.getWorld(this.name);
   }

   public boolean destroying() {
      return !this.pendingDestroy.isDone();
   }

   public CompletableFuture<World> create(String var1) {
      CompletableFuture var2 = new CompletableFuture();
      this.pendingDestroy.whenComplete((var3, var4) -> Bukkit.getScheduler().runTask(this.plugin, () -> {
            if (Bukkit.getWorld(this.name) != null) {
               var2.completeExceptionally(new IllegalStateException("The match world " + this.name + " is still loaded."));
            } else {
               World var3x = Bukkit.getWorld(var1);
               File var4x = this.m207(var3x, var1);
               if (var4x != null && var4x.isDirectory()) {
                  Environment var5 = var3x != null ? var3x.getEnvironment() : Environment.NORMAL;
                  File var6 = new File(this.m60(var3x), this.name);
                  Bukkit.getScheduler().runTaskAsynchronously(this.plugin, () -> {
                     try {
                        MapFileOps.delete(var6);
                        MapFileOps.copy(var4x, var6);
                     } catch (IOException var6x) {
                        var2.completeExceptionally(var6x);
                        return;
                     }

                     Bukkit.getScheduler().runTask(this.plugin, () -> {
                        try {
                           var2.complete(this.m150(var5, var6));
                        } catch (Throwable var5x) {
                           var2.completeExceptionally(var5x);
                        }
                     });
                  });
               } else {
                  var2.completeExceptionally(new IllegalStateException("The template world " + var1 + " was not found."));
               }
            }
         }));
      return var2;
   }

   private World m150(Environment var1, File var2) {
      return this.m286(new WorldCreator(this.name).environment(var1).generator(new VoidChunkGenerator()), var2);
   }

   private World m286(WorldCreator var1, File var2) {
      try {
         var1.keepSpawnLoaded(TriState.FALSE);
      } catch (Throwable var6) {
      }

      World var3 = var1.createWorld();
      if (var3 == null) {
         throw new IllegalStateException("Paper refused to load the match world.");
      } else {
         try {
            if (var2 != null && !var3.getWorldFolder().getCanonicalFile().equals(var2.getCanonicalFile())) {
               this.plugin
                  .getLogger()
                  .warning("The match world loaded from " + var3.getWorldFolder() + " instead of " + var2 + ", so the map copy was not used.");
            }
         } catch (IOException var5) {
         }

         var3.setAutoSave(false);
         prepare(var3);
         return var3;
      }
   }

   public static void prepare(World var0) {
      var0.setDifficulty(Difficulty.HARD);
      var0.setTime(6000L);
      var0.setStorm(false);
      var0.setThundering(false);
      WorldRuleApply.set(var0, true, "doImmediateRespawn", "immediate_respawn");
      WorldRuleApply.set(var0, false, "doDaylightCycle", "advance_time");
      WorldRuleApply.set(var0, false, "doWeatherCycle", "advance_weather");
      WorldRuleApply.set(var0, false, "doMobSpawning", "spawn_mobs");
      WorldRuleApply.set(var0, false, "spawn_monsters");
      WorldRuleApply.set(var0, false, "announceAdvancements", "show_advancement_messages");
      WorldRuleApply.set(var0, false, "keepInventory", "keep_inventory");
      WorldRuleApply.set(var0, false, "showDeathMessages", "show_death_messages");
      WorldRuleApply.set(var0, false, "doFireTick");
      WorldRuleApply.set(var0, false, "mobGriefing", "mob_griefing");
      WorldRuleApply.set(var0, false, "doInsomnia", "spawn_phantoms");
      WorldRuleApply.set(var0, false, "doPatrolSpawning", "spawn_patrols");
      WorldRuleApply.set(var0, false, "doTraderSpawning", "spawn_wandering_traders");
      WorldRuleApply.set(var0, false, "spectatorsGenerateChunks", "spectators_generate_chunks");
      WorldRuleApply.set(var0, false, "locatorBar", "locator_bar");
   }

   public CompletableFuture<Void> destroy(Supplier<Location> var1) {
      CompletableFuture var2 = new CompletableFuture();
      this.pendingDestroy = var2;
      this.m70(var1, var2, 0);
      return var2;
   }

   private void m70(Supplier<Location> var1, CompletableFuture<Void> var2, int var3) {
      World var4 = Bukkit.getWorld(this.name);
      if (var4 == null) {
         this.m106(null, var2);
      } else {
         File var5 = var4.getWorldFolder();

         for (Player var8 : (java.util.Collection<Player>) (new ArrayList(var4.getPlayers()))) {
            if (!var8.isDead()) {
               var8.teleport((Location)var1.get());
            }
         }

         boolean var9 = var4.getPlayers().isEmpty();
         if (Bukkit.unloadWorld(var4, false)) {
            this.m106(var5, var2);
         } else if (var3 >= 20) {
            this.plugin.getLogger().warning("Could not unload the match world " + this.name + ", it stays loaded until the next restart.");
            var2.complete(null);
         } else {
            Bukkit.getScheduler().runTaskLater(this.plugin, () -> this.m70(var1, var2, (var3 | 1) + (var3 & 1)), 20L);
         }
      }
   }

   private void m106(File var1, CompletableFuture<Void> var2) {
      Set var3 = this.m99();
      if (var1 != null) {
         var3.add(var1);
      }

      Bukkit.getScheduler().runTaskAsynchronously(this.plugin, () -> {
         for (File var4 : (java.util.Collection<File>) (var3)) {
            try {
               MapFileOps.delete(var4);
            } catch (IOException var6) {
               this.plugin.getLogger().warning("Could not delete " + var4 + ": " + var6.getMessage());
            }
         }

         var2.complete(null);
      });
   }

   public void purgeLeftovers() {
      if (Bukkit.getWorld(this.name) == null) {
         for (File var2 : this.m99()) {
            try {
               MapFileOps.delete(var2);
            } catch (IOException var4) {
               this.plugin.getLogger().warning("Could not delete the old match world " + var2 + ": " + var4.getMessage());
            }
         }
      }
   }

   private Set<File> m99() {
      LinkedHashSet var1 = new LinkedHashSet();
      var1.add(new File(this.m60(null), this.name));
      var1.add(new File(Bukkit.getWorldContainer(), this.name));
      return var1;
   }

   private File m207(World var1, String var2) {
      if (var1 != null) {
         return var1.getWorldFolder();
      } else {
         File var3 = new File(Bukkit.getWorldContainer(), var2);
         if (var3.isDirectory()) {
            return var3;
         } else {
            File var4 = new File(this.m88(), var2);
            return var4.isDirectory() ? var4 : null;
         }
      }
   }

   private File m88() {
      List var1 = Bukkit.getWorlds();
      if (!var1.isEmpty()) {
         File var2 = ((World)var1.get(0)).getWorldFolder();
         File var3 = new File(var2, "dimensions" + File.separator + "minecraft");
         if (var3.isDirectory()) {
            return var3;
         }

         File var4 = var2.getParentFile();
         if (var4 != null && var4.getName().equals("minecraft") && var4.getParentFile() != null && var4.getParentFile().getName().equals("dimensions")) {
            return var4;
         }
      }

      return Bukkit.getWorldContainer();
   }

   public File parentFolder() {
      return this.m60(null);
   }

   private File m60(World var1) {
      List var2 = Bukkit.getWorlds();
      World var3 = var2.isEmpty() ? null : (World)var2.get(0);
      if (var1 != null && var1 != var3) {
         return var1.getWorldFolder().getParentFile();
      } else {
         File var4 = this.m88();
         if (!var4.equals(Bukkit.getWorldContainer())) {
            return var4;
         } else {
            for (World var6 : (java.util.Collection<World>) (var2)) {
               if (var6 != var3 && !var6.getName().equals(this.name) && var6.getEnvironment() == Environment.NORMAL) {
                  return var6.getWorldFolder().getParentFile();
               }
            }

            return Bukkit.getWorldContainer();
         }
      }
   }
}
