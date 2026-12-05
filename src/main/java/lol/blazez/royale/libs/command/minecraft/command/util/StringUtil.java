package lol.blazez.royale.libs.command.minecraft.command.util;

public final class StringUtil {
   public static boolean startsWithIgnoreCase(String var0, String var1) {
      return startsWith(var0, var1, true);
   }

   private static boolean startsWith(String var0, String var1, boolean var2) {
      if (var0 != null && var1 != null) {
         return var1.length() > var0.length() ? false : var0.regionMatches(var2, 0, var1, 0, var1.length());
      } else {
         return var0 == null && var1 == null;
      }
   }

   public static boolean isEmpty(String var0) {
      return var0 == null || var0.isEmpty();
   }

   public static int countMatches(String var0, String var1) {
      if (!isEmpty(var0) && !isEmpty(var1)) {
         int var2 = 0;
         int var3 = 0;

         while ((var3 = var0.indexOf(var1, var3)) != -1) {
            var2++;
            var3 += var1.length();
         }

         return var2;
      } else {
         return 0;
      }
   }

   public static String uncapitalize(String var0) {
      return var0 != null && var0.length() != 0 ? Character.toLowerCase(var0.charAt(0)) + var0.substring(1) : var0;
   }

   private StringUtil() {
   }
}
