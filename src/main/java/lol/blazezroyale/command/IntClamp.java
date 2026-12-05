package lol.blazezroyale.command;

public final class IntClamp {
   private IntClamp() {
   }

   public static int clamp(int var0, int var1, int var2) {
      return Math.max(var1, Math.min(var2, var0));
   }
}
