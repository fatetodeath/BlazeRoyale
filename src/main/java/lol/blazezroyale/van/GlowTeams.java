package lol.blazezroyale.van;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Logger;
import lol.blazezroyale.game.PacketSend;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class GlowTeams {
   private static Constructor<?> iconConstructor;
   private static Constructor<?> vectorConstructor;
   private static Method trackMethod;
   private static Method updateMethod;
   private static Method untrackMethod;
   public static Method sendMethod;
   private static Field colorField;
   private static Field styleField;
   public static Field connectionField;
   private static Object bowtieStyle;
   private static boolean resolved;
   private static boolean supported;

   private GlowTeams() {
   }

   public static boolean isSupported(@NotNull Logger var0) {
      if (resolved) {
         return supported;
      } else {
         resolved = true;

         try {
            Class var1 = Class.forName("net.minecraft.network.protocol.game.ClientboundTrackedWaypointPacket");
            Class var2 = Class.forName("net.minecraft.world.waypoints.Waypoint$Icon");
            Class var3 = Class.forName("net.minecraft.world.waypoints.WaypointStyleAssets");
            Class var4 = Class.forName("net.minecraft.core.Vec3i");
            Class var5 = Class.forName("net.minecraft.network.protocol.Packet");
            Class var6 = Class.forName("net.minecraft.server.level.ServerPlayer");
            Class var7 = Class.forName("net.minecraft.server.network.ServerGamePacketListenerImpl");
            iconConstructor = var2.getConstructor();
            vectorConstructor = var4.getConstructor(int.class, int.class, int.class);
            trackMethod = var1.getMethod("addWaypointPosition", UUID.class, var2, var4);
            updateMethod = var1.getMethod("updateWaypointPosition", UUID.class, var2, var4);
            untrackMethod = var1.getMethod("removeWaypoint", UUID.class);
            colorField = var2.getField("color");
            styleField = var2.getField("style");
            bowtieStyle = var3.getField("BOWTIE").get(null);
            connectionField = var6.getField("connection");
            sendMethod = var7.getMethod("send", var5);
            supported = true;
         } catch (Throwable var8) {
            supported = false;
            var0.warning("Teammates cannot be shown on the locator bar on this server version: " + var8);
         }

         return supported;
      }
   }

   public static void track(@NotNull Player var0, @NotNull UUID var1, int var2, boolean var3, int var4, int var5, int var6, boolean var7) {
      if (supported) {
         try {
            Object var8 = iconConstructor.newInstance();
            colorField.set(var8, Optional.of(var2 + 16777215 - (var2 | 16777215)));
            styleField.set(var8, bowtieStyle);
            Object var9 = vectorConstructor.newInstance(var4, var5, var6);
            PacketSend.send(var0, trackMethod.invoke(null, var1, var8, var9));
         } catch (Throwable var11) {
         }
      }
   }

   public static void untrack(@NotNull Player var0, @NotNull UUID var1) {
      if (supported) {
         try {
            PacketSend.send(var0, untrackMethod.invoke(null, var1));
         } catch (Throwable var3) {
         }
      }
   }
}
