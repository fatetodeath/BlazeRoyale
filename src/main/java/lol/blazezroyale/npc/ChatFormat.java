package lol.blazezroyale.npc;

import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.entity.Player;

public final class ChatFormat {
   private ChatFormat() {
   }

   public static String apply(Player var0, String var1) {
      return PlaceholderAPI.setPlaceholders(var0, var1);
   }
}
