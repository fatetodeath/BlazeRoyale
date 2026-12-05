package lol.blazezroyale.van;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import lol.blazezroyale.animation.BedrockCheck;
import lol.blazezroyale.command.PacketHook;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class CornerHudApi {
   private static final Set<Integer> CORNER_HUD_PROTOCOLS = Set.of(774, 775, 776);
   private static final Map<UUID, Integer> PROTOCOLS = new ConcurrentHashMap<>();
   public static Object api;
   public static Method playerVersion;
   public static boolean checked;

   private CornerHudApi() {
   }

   public static boolean supportsCornerHud(@NotNull Player var0) {
      if (BedrockCheck.bedrock(var0)) {
         return false;
      } else {
         int var1 = PROTOCOLS.computeIfAbsent(var0.getUniqueId(), PacketHook::protocol);
         return var1 < 0 || CORNER_HUD_PROTOCOLS.contains(var1);
      }
   }

   public static void forget(@NotNull UUID var0) {
      PROTOCOLS.remove(var0);
   }
}
