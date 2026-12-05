package lol.blazezroyale.van;

import java.time.Duration;

public final class DurationTicks {
   private DurationTicks() {
   }

   public static Duration ticks(int var0) {
      return Duration.ofMillis((long)var0 * 50L);
   }
}
