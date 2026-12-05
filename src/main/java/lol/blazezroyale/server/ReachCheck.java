package lol.blazezroyale.server;

import io.papermc.paper.event.player.PrePlayerAttackEntityEvent;
import java.util.List;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.match.Match;
import org.bukkit.Bukkit;
import org.bukkit.FluidCollisionMode;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.EnderCrystal;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerAnimationType;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ReachCheck implements Listener {
   private static final List<String> REACH_KEYS = List.of("entity_interaction_range", "player.entity_interaction_range");
   private final RoyalePlugin royalePlugin;
   private Attribute reachAttribute;
   private boolean reachResolved;

   public ReachCheck(@NotNull RoyalePlugin var1) {
      this.royalePlugin = var1;
   }

   @EventHandler(
      priority = EventPriority.MONITOR,
      ignoreCancelled = true
   )
   public void onPlayerAnimation(@NotNull PlayerAnimationEvent var1) {
      if (var1.getAnimationType() == PlayerAnimationType.ARM_SWING && this.royalePlugin.config().getBoolean("crystals.fast-break", true)) {
         Player var2 = var1.getPlayer();
         Match var3 = this.royalePlugin.game().match();
         if (var3 != null
            && var2.getWorld().equals(var3.world())
            && var3.isAlive(var2)
            && var2.getGameMode() != GameMode.SPECTATOR
            && !var2.hasPotionEffect(PotionEffectType.WEAKNESS)) {
            EnderCrystal var4 = this.m224(var2);
            if (var4 != null) {
               var2.attack(var4);
            }
         }
      }
   }

   @EventHandler(
      ignoreCancelled = true
   )
   public void onPrePlayerAttackEntity(@NotNull PrePlayerAttackEntityEvent var1) {
      if (var1.getAttacked() instanceof EnderCrystal var2) {
         Location var5 = this.royalePlugin.lobby();
         Player var4 = var1.getPlayer();
         if (var5 != null && var5.getWorld() != null && var5.getWorld().equals(var4.getWorld())) {
            var1.setCancelled(true);
            var4.hideEntity(this.royalePlugin, var2);
            Bukkit.getScheduler().runTaskLater(this.royalePlugin, () -> {
               if (var4.isOnline() && var2.isValid()) {
                  var4.showEntity(this.royalePlugin, var2);
               }
            }, 2L);
         }
      }
   }

   @Nullable
   private EnderCrystal m224(@NotNull Player var1) {
      Location var2 = var1.getEyeLocation();
      Vector var3 = var2.getDirection();
      double var4 = this.m196(var1);
      RayTraceResult var6 = var1.getWorld().rayTraceEntities(var2, var3, var4, 0.0, var1x -> RayBlockCheck.blocksRay(var1, var1x));
      if (var6 != null && var6.getHitEntity() instanceof EnderCrystal var7 && var7.getTicksLived() >= 4) {
         RayTraceResult var10 = var1.getWorld().rayTraceBlocks(var2, var3, var4, FluidCollisionMode.NEVER, true);
         Vector var9 = var2.toVector();
         return var10 != null && var9.distanceSquared(var10.getHitPosition()) < var9.distanceSquared(var6.getHitPosition()) ? null : var7;
      } else {
         return null;
      }
   }

   private double m196(@NotNull Player var1) {
      if (!this.reachResolved) {
         this.reachResolved = true;

         for (String var3 : REACH_KEYS) {
            Attribute var4 = (Attribute)Registry.ATTRIBUTE.get(NamespacedKey.minecraft(var3));
            if (var4 != null) {
               this.reachAttribute = var4;
               break;
            }
         }
      }

      AttributeInstance var5 = this.reachAttribute == null ? null : var1.getAttribute(this.reachAttribute);
      return var5 == null ? 3.0 : var5.getValue();
   }
}
