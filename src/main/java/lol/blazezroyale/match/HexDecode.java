package lol.blazezroyale.match;

public final class HexDecode {
   private HexDecode() {
   }

   public static byte[] unhex(String var0) {
      int var1 = var0.length();
      byte[] var2 = new byte[var1 / 2];

      for (byte var3 = 0; var3 < var1; var3 += 2) {
         int var10001 = var3 / 2;
         int var10002 = Character.digit(var0.charAt(var3), 16) << 4;
         int var5 = Character.digit(var0.charAt((var3 ^ 1) + ((var3 & 1) << 1)), 16);
         int var4 = var10002;
         var2[var10001] = (byte)((var4 ^ var5) + ((var4 & var5) << 1));
      }

      return var2;
   }
}
