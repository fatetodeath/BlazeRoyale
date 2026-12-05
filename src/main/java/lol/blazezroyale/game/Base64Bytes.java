package lol.blazezroyale.game;

public final class Base64Bytes {
   private Base64Bytes() {
   }

   public static byte[] bytes(String var0) {
      int var1 = var0.length();
      byte[] var2 = new byte[var1 / 2];

      for (byte var3 = 0; var3 < var1; var3 += 2) {
         int var4 = Character.digit(var0.charAt(var3), 16);
         int var5 = Character.digit(var0.charAt((var3 | 1) + (var3 & 1)), 16);
         int var10001 = var3 / 2;
         int var6 = var4 << 4;
         var2[var10001] = (byte)((var6 | var5) + (var6 & var5));
      }

      return var2;
   }
}
