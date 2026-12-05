package lol.blazezroyale.player;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public enum NpcMode {
   FIGHT("fight"),
   FOLLOW("follow"),
   IDLE("idle");

   private final String name;

   private NpcMode(@NotNull String var3) {
      this.name = var3;
   }

   @NotNull
   public String getName() {
      return this.name;
   }

   @Nullable
   public static NpcMode getByName(@NotNull String var0) {
      for (NpcMode var4 : values()) {
         if (var4.getName().equalsIgnoreCase(var0)) {
            return var4;
         }
      }

      return null;
   }
}
