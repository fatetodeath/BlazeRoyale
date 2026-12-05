package lol.blazezroyale.mapart;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.jetbrains.annotations.NotNull;

public final class CardUuid {
   private CardUuid() {
   }

   @NotNull
   public static UUID cardId(@NotNull UUID var0) {
      return UUID.nameUUIDFromBytes(("royale-card:" + var0).getBytes(StandardCharsets.UTF_8));
   }
}
