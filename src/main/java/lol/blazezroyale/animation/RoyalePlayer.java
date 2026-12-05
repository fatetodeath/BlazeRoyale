package lol.blazezroyale.animation;

import io.netty.channel.Channel;
import java.util.UUID;
import lol.blazezroyale.player.NpcMode;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class RoyalePlayer {
   private final UUID uniqueId;
   private final String name;
   private Channel channel;
   private NpcMode mode;
   private UUID ownerUniqueId;
   private Location wanderTarget;
   private Location glideTarget;
   private double dropProgress;
   private int wanderTicks;
   private int stuckTicks;
   private int strafeTicks;
   private float strafe;
   private boolean thanked;

   public RoyalePlayer(@NotNull UUID var1, @NotNull String var2, @NotNull NpcMode var3, @Nullable UUID var4) {
      this.uniqueId = var1;
      this.name = var2;
      this.mode = var3;
      this.ownerUniqueId = var4;
   }

   @NotNull
   public UUID getUniqueId() {
      return this.uniqueId;
   }

   @NotNull
   public String getName() {
      return this.name;
   }

   @Nullable
   public Player getBukkitPlayer() {
      return Bukkit.getPlayer(this.uniqueId);
   }

   @Nullable
   public Channel getChannel() {
      return this.channel;
   }

   public void setChannel(@Nullable Channel var1) {
      this.channel = var1;
   }

   @NotNull
   public NpcMode getMode() {
      return this.mode;
   }

   public void setMode(@NotNull NpcMode var1) {
      this.mode = var1;
   }

   @Nullable
   public UUID getOwnerUniqueId() {
      return this.ownerUniqueId;
   }

   public void setOwnerUniqueId(@Nullable UUID var1) {
      this.ownerUniqueId = var1;
   }

   @Nullable
   public Location getWanderTarget() {
      return this.wanderTarget;
   }

   public void setWanderTarget(@Nullable Location var1) {
      this.wanderTarget = var1;
   }

   @Nullable
   public Location getGlideTarget() {
      return this.glideTarget;
   }

   public void setGlideTarget(@Nullable Location var1) {
      this.glideTarget = var1;
   }

   public double getDropProgress() {
      return this.dropProgress;
   }

   public void setDropProgress(double var1) {
      this.dropProgress = var1;
   }

   public int getWanderTicks() {
      return this.wanderTicks;
   }

   public void setWanderTicks(int var1) {
      this.wanderTicks = var1;
   }

   public int getStuckTicks() {
      return this.stuckTicks;
   }

   public void setStuckTicks(int var1) {
      this.stuckTicks = var1;
   }

   public int getStrafeTicks() {
      return this.strafeTicks;
   }

   public void setStrafeTicks(int var1) {
      this.strafeTicks = var1;
   }

   public float getStrafe() {
      return this.strafe;
   }

   public void setStrafe(float var1) {
      this.strafe = var1;
   }

   public boolean isThanked() {
      return this.thanked;
   }

   public void setThanked(boolean var1) {
      this.thanked = var1;
   }
}
