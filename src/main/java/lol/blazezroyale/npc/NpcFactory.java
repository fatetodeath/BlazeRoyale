package lol.blazezroyale.npc;

import io.netty.channel.Channel;
import io.netty.channel.ChannelHandler;
import io.netty.channel.embedded.EmbeddedChannel;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.InetSocketAddress;
import java.util.UUID;
import java.util.logging.Logger;
import lol.blazezroyale.core.PlayerNmsLookup;
import lol.blazezroyale.core.ReflectionFields;
import lol.blazezroyale.cosmetic.LogWarnOnce;
import lol.blazezroyale.match.HandleLookup;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class NpcFactory {
   private static Constructor<?> gameProfileConstructor;
   private static Constructor<?> serverPlayerConstructor;
   private static Constructor<?> connectionConstructor;
   private static Constructor<?> acceptTeleportConstructor;
   private static Method createDefaultInformation;
   private static Method createInitialCookie;
   private static Method getPlayerList;
   private static Method placeNewPlayer;
   private static Method removePlayer;
   private static Method doTick;
   private static Method setPos;
   private static Method setYRot;
   private static Method setXRot;
   private static Method setYHeadRot;
   private static Method setYBodyRot;
   private static Method setJumping;
   private static Method handleAcceptTeleport;
   private static Field channelField;
   private static Field addressField;
   private static Field preparingField;
   private static Field xxaField;
   private static Field zzaField;
   private static Field horizontalCollisionField;
   private static Field listenerField;
   private static Field awaitingPositionField;
   private static Field awaitingTeleportField;
   private static Object serverboundFlow;
   private static boolean resolved;
   private static boolean supported;
   public static boolean warned;

   private NpcFactory() {
   }

   public static boolean isSupported(@NotNull Logger var0) {
      if (resolved) {
         return supported;
      } else {
         resolved = true;

         try {
            Class var1 = Class.forName("net.minecraft.server.level.ServerPlayer");
            Class var2 = Class.forName("net.minecraft.network.Connection");
            Class var3 = Class.forName("net.minecraft.network.protocol.PacketFlow");
            Class var4 = Class.forName("com.mojang.authlib.GameProfile");
            Class var5 = Class.forName("net.minecraft.server.level.ClientInformation");
            Class var6 = Class.forName("net.minecraft.server.network.CommonListenerCookie");
            Class var7 = Class.forName("net.minecraft.world.entity.LivingEntity");
            Class var8 = Class.forName("net.minecraft.world.entity.Entity");
            Class var9 = Class.forName("net.minecraft.server.MinecraftServer");
            Class var10 = Class.forName("net.minecraft.server.players.PlayerList");
            Class var11 = Class.forName("net.minecraft.server.network.ServerGamePacketListenerImpl");
            Class var12 = Class.forName("net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket");
            gameProfileConstructor = var4.getConstructor(UUID.class, String.class);
            createDefaultInformation = var5.getMethod("createDefault");
            serverPlayerConstructor = PlayerNmsLookup.findServerPlayerConstructor(var1, var4, var5);
            connectionConstructor = var2.getConstructor(var3);
            serverboundFlow = var3.getField("SERVERBOUND").get(null);
            channelField = var2.getField("channel");
            addressField = var2.getField("address");
            preparingField = ReflectionFields.findField(var2, "preparing");
            createInitialCookie = var6.getMethod("createInitial", var4, boolean.class);
            getPlayerList = var9.getMethod("getPlayerList");
            placeNewPlayer = var10.getMethod("placeNewPlayer", var2, var1, var6);
            removePlayer = var10.getMethod("remove", var1);
            doTick = var1.getMethod("doTick");
            setPos = var8.getMethod("setPos", double.class, double.class, double.class);
            setYRot = var8.getMethod("setYRot", float.class);
            setXRot = var8.getMethod("setXRot", float.class);
            setYHeadRot = var1.getMethod("setYHeadRot", float.class);
            setYBodyRot = var1.getMethod("setYBodyRot", float.class);
            setJumping = var1.getMethod("setJumping", boolean.class);
            xxaField = var7.getField("xxa");
            zzaField = var7.getField("zza");
            horizontalCollisionField = var8.getField("horizontalCollision");
            listenerField = var1.getField("connection");
            awaitingPositionField = var11.getDeclaredField("awaitingPositionFromClient");
            awaitingPositionField.setAccessible(true);
            awaitingTeleportField = var11.getDeclaredField("awaitingTeleport");
            awaitingTeleportField.setAccessible(true);
            acceptTeleportConstructor = var12.getConstructor(int.class);
            handleAcceptTeleport = var11.getMethod("handleAcceptTeleportPacket", var12);
            supported = true;
         } catch (Throwable var13) {
            var0.warning("Test bots need Paper 1.20.5 or newer: " + var13);
            supported = false;
         }

         return supported;
      }
   }

   @Nullable
   public static Channel spawn(@NotNull String var0, @NotNull UUID var1, @NotNull Location var2, @NotNull Logger var3) {
      World var4 = var2.getWorld();
      if (var4 != null && isSupported(var3)) {
         EmbeddedChannel var5 = new EmbeddedChannel(new ChannelHandler[]{new PacketWriter()});

         try {
            Object var6 = Bukkit.getServer().getClass().getMethod("getServer").invoke(Bukkit.getServer());
            Object var7 = var4.getClass().getMethod("getHandle").invoke(var4);
            Object var8 = gameProfileConstructor.newInstance(var1, var0);
            Object var9 = serverPlayerConstructor.newInstance(var6, var7, var8, createDefaultInformation.invoke(null));
            setPos.invoke(var9, var2.getX(), var2.getY(), var2.getZ());
            setYRot.invoke(var9, var2.getYaw());
            setXRot.invoke(var9, var2.getPitch());
            Object var10 = connectionConstructor.newInstance(serverboundFlow);
            channelField.set(var10, var5);
            addressField.set(var10, new InetSocketAddress("127.0.0.1", 25565));
            if (preparingField != null) {
               preparingField.setBoolean(var10, false);
            }

            placeNewPlayer.invoke(getPlayerList.invoke(var6), var10, var9, createInitialCookie.invoke(null, var8, false));
            return var5;
         } catch (Throwable var11) {
            var3.warning("Could not spawn the test bot " + var0 + ": " + var11);
            var5.close();
            return null;
         }
      } else {
         return null;
      }
   }

   public static void remove(@NotNull Player var0, @Nullable Channel var1, @NotNull Logger var2) {
      try {
         Object var3 = Bukkit.getServer().getClass().getMethod("getServer").invoke(Bukkit.getServer());
         removePlayer.invoke(getPlayerList.invoke(var3), HandleLookup.handle(var0));
      } catch (Throwable var4) {
         var2.warning("Could not remove the test bot " + var0.getName() + ": " + var4);
      }

      if (var1 != null) {
         var1.close();
      }
   }

   public static void steer(@NotNull Player var0, float var1, float var2, boolean var3, float var4, float var5, @NotNull Logger var6) {
      try {
         Object var7 = HandleLookup.handle(var0);
         zzaField.setFloat(var7, var1);
         xxaField.setFloat(var7, var2);
         setJumping.invoke(var7, var3);
         setYRot.invoke(var7, var4);
         setXRot.invoke(var7, var5);
         setYHeadRot.invoke(var7, var4);
         setYBodyRot.invoke(var7, var4);
      } catch (Throwable var8) {
         LogWarnOnce.warnOnce(var6, "Could not steer the test bot " + var0.getName() + ": " + var8);
      }
   }

   public static void acceptTeleport(@NotNull Player var0, @NotNull Logger var1) {
      try {
         Object var2 = listenerField.get(HandleLookup.handle(var0));
         if (var2 == null || awaitingPositionField.get(var2) == null) {
            return;
         }

         handleAcceptTeleport.invoke(var2, acceptTeleportConstructor.newInstance(awaitingTeleportField.getInt(var2)));
      } catch (Throwable var3) {
         LogWarnOnce.warnOnce(var1, "Could not confirm a teleport for the test bot " + var0.getName() + ": " + var3);
      }
   }

   public static void tick(@NotNull Player var0, @NotNull Logger var1) {
      try {
         doTick.invoke(HandleLookup.handle(var0));
      } catch (Throwable var3) {
         LogWarnOnce.warnOnce(var1, "Could not tick the test bot " + var0.getName() + ": " + var3);
      }
   }

   public static boolean isBlocked(@NotNull Player var0, @NotNull Logger var1) {
      try {
         return horizontalCollisionField.getBoolean(HandleLookup.handle(var0));
      } catch (Throwable var3) {
         LogWarnOnce.warnOnce(var1, "Could not read the test bot " + var0.getName() + ": " + var3);
         return false;
      }
   }
}
