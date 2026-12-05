package lol.blazezroyale.game;

import lol.blazezroyale.van.GlowTeams;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class PacketSend {
   private PacketSend() {
   }

   public static void send(@NotNull Player var0, @NotNull Object var1) throws ReflectiveOperationException {
      Object var2 = var0.getClass().getMethod("getHandle").invoke(var0);
      GlowTeams.sendMethod.invoke(GlowTeams.connectionField.get(var2), var1);
   }
}
